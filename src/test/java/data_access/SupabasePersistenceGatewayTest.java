package data_access;

import com.google.gson.*;
import com.sun.net.httpserver.HttpServer;
import org.junit.*;
import use_case.cloud.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.Assert.*;

/** Real Java HTTP against loopback fixtures only. Never calls a live Supabase project. */
public class SupabasePersistenceGatewayTest {
  private HttpServer server;
  private SupabaseGateway gateway;
  private final String user = UUID.randomUUID().toString();
  private final String setId = UUID.randomUUID().toString();
  private final Queue<Reply> replies = new ConcurrentLinkedQueue<>();
  private final List<Request> calls = Collections.synchronizedList(new ArrayList<>());
  @Before public void setup() throws Exception {
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/", exchange -> {
      calls.add(new Request(exchange.getRequestMethod(), exchange.getRequestURI().toString(),
          exchange.getRequestHeaders().getFirst("apikey"), exchange.getRequestHeaders().getFirst("Authorization"),
          new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)));
      Reply reply = replies.poll();
      if (reply == null) { reply = new Reply(500, "{\"error\":\"Unexpected fixture call\"}"); }
      byte[] bytes = reply.body.getBytes(StandardCharsets.UTF_8);
      exchange.getResponseHeaders().set("Content-Type", "application/json");
      exchange.sendResponseHeaders(reply.status, reply.status == 204 ? -1 : bytes.length);
      if (reply.status != 204) { exchange.getResponseBody().write(bytes); }
      exchange.close();
    });
    server.start();
    gateway = new SupabaseGateway(new SupabaseConfig("http://127.0.0.1:" + server.getAddress().getPort(), "sb_publishable_fixture"));
  }
  @After public void cleanup() { if (server != null) { server.stop(0); } }
  private void reply(int status, String body) { replies.add(new Reply(status, body)); }
  private String session(String uid, String access, int expires) {
    return "{\"user\":{\"id\":\"" + uid + "\",\"email\":\"student@example.test\"},"
        + "\"access_token\":\"" + access + "\",\"refresh_token\":\"fixture-refresh\",\"expires_in\":" + expires + "}";
  }
  private void login() throws Exception {
    reply(200, session(user, "fixture-access", 3600));
    assertEquals(user, gateway.login("student@example.test", "fixture-password".toCharArray(), null).getId());
  }
  @Test public void publicKeyNeverSentAsBearerAndDataUsesAuthenticatedJwt() throws Exception {
    login(); workspace(setRows(setId, "Course", 2), "[]");
    assertEquals("Course", gateway.loadWorkspace(user).get(0).name);
    assertEquals("sb_publishable_fixture", calls.get(0).key); assertNull(calls.get(0).authorization);
    assertEquals("Bearer fixture-access", calls.get(1).authorization);
    assertEquals("/auth/v1/token?grant_type=password", calls.get(0).path);
    assertTrue(calls.get(1).path.startsWith("/rest/v1/uc5_study_sets?"));
  }
  @Test public void expiredSessionRefreshesBeforeDataAndRetriesUnauthorizedOnce() throws Exception {
    reply(200, session(user, "old", 0)); gateway.login("student@example.test", "fixture".toCharArray(), null);
    reply(200, session(user, "new", 3600)); reply(401, "{}");
    reply(200, session(user, "newer", 3600)); workspace("[]", "[]");
    assertTrue(gateway.loadWorkspace(user).isEmpty());
    assertEquals("/auth/v1/token?grant_type=refresh_token", calls.get(1).path);
    assertNull(calls.get(1).authorization);
    assertEquals("Bearer new", calls.get(2).authorization);
    assertEquals("Bearer newer", calls.get(4).authorization);
  }
  @Test public void rpcDeltaCarriesStableOperationAndIdenticalRetryPayload() throws Exception {
    login();
    SetSnapshot snapshot = new SetSnapshot(setId, "Course", 0,
        List.of(new SetSnapshot.Card(UUID.randomUUID().toString(), "Question", "Answer", 0)));
    SaveRequest save = new SaveRequest(user, snapshot, null);
    reply(503, "{\"message\":\"fixture-token-must-not-leak\"}");
    CloudException failure = assertThrows(CloudException.class, () -> gateway.save(save));
    assertFalse(failure.getMessage().contains("fixture-token"));
    reply(200, "1"); assertEquals(1, gateway.save(save));
    assertEquals(calls.get(1).body, calls.get(2).body);
    JsonObject body = JsonParser.parseString(calls.get(2).body).getAsJsonObject();
    assertEquals(save.operationId, body.get("p_operation_id").getAsString());
    assertEquals(snapshot.cards.get(0).id, body.getAsJsonArray("p_upserts").get(0).getAsJsonObject().get("id").getAsString());
    assertEquals("/rest/v1/rpc/uc5_save_set", calls.get(2).path);
  }
  @Test public void workspaceReconstructsStableCardOrderAndIncludesEmptySets() throws Exception {
    login(); String first = UUID.randomUUID().toString(), second = UUID.randomUUID().toString();
    String empty = UUID.randomUUID().toString();
    String sets = "[" + setRow(setId, "Course", 2) + "," + setRow(empty, "Empty", 5) + "]";
    workspace(sets, "[" + cardRow(second, setId, 1) + "," + cardRow(first, setId, 0) + "]");
    List<SetSnapshot> result = gateway.loadWorkspace(user);
    assertEquals(2, result.size()); assertEquals(2, result.get(0).revision);
    assertEquals(first, result.get(0).cards.get(0).id); assertEquals(second, result.get(0).cards.get(1).id);
    assertEquals("A", result.get(0).toEntity().getCardsList().getCards().get(0).getAnswer());
    assertTrue(result.get(1).cards.isEmpty()); assertEquals(5, result.get(1).revision);
    for (Request call : calls.subList(1, calls.size())) {
      assertEquals("GET", call.method); assertEquals("Bearer fixture-access", call.authorization);
      assertTrue(call.path.contains("user_id=eq." + user));
      assertFalse(call.path.contains("/rpc/"));
    }
  }
  @Test public void bulkPaginationContinuesThroughServerCappedPagesForSetsAndCards() throws Exception {
    login();
    List<String> sets = new ArrayList<>(), cards = new ArrayList<>();
    for (int i = 1; i <= 501; i++) {
      String id = new UUID(0, i).toString();
      sets.add(setRow(id, "Course " + i, i));
      cards.add(cardRow(new UUID(1, i * 2L).toString(), id, 0));
      cards.add(cardRow(new UUID(1, i * 2L + 1).toString(), id, 1));
    }
    pages(sets, 73); pages(cards, 73); pages(sets, 73);
    List<SetSnapshot> result = gateway.loadWorkspace(user);
    assertEquals(501, result.size()); assertEquals(1002, result.stream().mapToInt(set -> set.cards.size()).sum());
    assertEquals(501, result.get(500).revision); assertEquals(2, result.get(500).cards.size());
    assertEquals(32, calls.size()); // Login + two metadata scans + one bulk card scan.
    assertTrue(calls.get(2).path.endsWith("offset=73"));
    assertTrue(calls.stream().anyMatch(call -> call.path.contains("uc5_flashcards?") && call.path.endsWith("offset=949")));
    assertTrue(replies.isEmpty());
  }
  @Test public void changedRevisionOrMembershipDuringDownloadRejectsWholeWorkspace() throws Exception {
    login();
    reply(200, setRows(setId, "Course", 2)); reply(200, "[]"); reply(200, "[]");
    reply(200, setRows(setId, "Course", 3)); reply(200, "[]");
    assertTrue(assertThrows(CloudException.class, () -> gateway.loadWorkspace(user)).getMessage().contains("changed during loading"));
    reply(200, setRows(setId, "Course", 2)); reply(200, "[]"); reply(200, "[]"); reply(200, "[]");
    assertThrows(CloudException.class, () -> gateway.loadWorkspace(user));
  }
  @Test public void latePageFailureAndInvalidCardsNeverReturnPartialWorkspace() throws Exception {
    login();
    reply(200, setRows(setId, "Course", 2)); reply(503, "{\"message\":\"private\"}");
    assertThrows(CloudException.class, () -> gateway.loadWorkspace(user));
    String id = UUID.randomUUID().toString();
    for (String badCards : List.of(
        "[" + cardRow(id, setId, 1) + "]", // missing leading position
        "[" + cardRow(id, setId, 0) + "," + cardRow(id, setId, 1) + "]", // duplicate card
        "[" + cardRow(id, UUID.randomUUID().toString(), 0) + "]", // unknown parent
        "[" + cardRow(id, setId, 0).replace("\"position\":0", "\"position\":0.5") + "]",
        "[" + cardRow(id, setId, 0).replace("\"answer\":\"A\"", "\"answer\":42") + "]")) {
      workspace(setRows(setId, "Course", 2), badCards);
      assertThrows(CloudException.class, () -> gateway.loadWorkspace(user));
      replies.clear(); // Some invalid payloads are rejected before the metadata recheck.
    }
  }
  @Test public void repeatedPagesAndWrongAccountRowsFailInsteadOfInstallingAnIncompleteList() throws Exception {
    login();
    reply(200, setRows(setId, "Course", 2)); reply(200, setRows(setId, "Course", 2));
    assertThrows(CloudException.class, () -> gateway.loadWorkspace(user));
    reply(200, setRows(setId, "Course", 2).replace(user, UUID.randomUUID().toString()));
    assertThrows(CloudException.class, () -> gateway.loadWorkspace(user));
    int sent = calls.size();
    assertThrows(CloudException.class, () -> gateway.loadWorkspace(UUID.randomUUID().toString()));
    assertEquals(sent, calls.size());
  }
  @Test public void malformedJsonAndValidJsonWithWrongShapesAreSanitized() throws Exception {
    login();
    for (String body : List.of("{}", "null", "[{}]", "[{\"id\":\"bad\",\"name\":\"sensitive\"}]")) {
      reply(200, body);
      CloudException failure = assertThrows(CloudException.class, () -> gateway.loadWorkspace(user));
      assertTrue(failure.getMessage().contains("unexpected response")); assertFalse(failure.getMessage().contains("sensitive"));
    }
  }
  @Test public void conflictAndExpiredRefreshDoNotExposeResponseBody() throws Exception {
    login(); reply(409, "{\"token\":\"sensitive\"}");
    CloudException error = assertThrows(CloudException.class, () -> gateway.save(
        new SaveRequest(user, new SetSnapshot(setId, "Course", 0, List.of()), null)));
    assertTrue(error.getMessage().contains("cloud copy changed")); assertFalse(error.getMessage().contains("sensitive"));
    reply(401, "{}"); reply(401, "{\"message\":\"sensitive\"}");
    CloudException expired = assertThrows(CloudException.class, () -> gateway.loadWorkspace(user));
    assertTrue(expired.getMessage().contains("same account"));
    assertTrue(gateway.requiresRenewal());
    login();
    assertFalse(gateway.requiresRenewal());
  }
  @Test public void exactUuidDeleteUsesAuthenticatedRequestAndIsIdempotentWhenAlreadyAbsent() throws Exception {
    login(); reply(204, ""); gateway.delete(user, setId);
    Request deletion = calls.get(1);
    assertEquals("DELETE", deletion.method);
    assertEquals("/rest/v1/uc5_study_sets?id=eq." + setId, deletion.path);
    assertEquals("sb_publishable_fixture", deletion.key);
    assertEquals("Bearer fixture-access", deletion.authorization); assertEquals("", deletion.body);
    reply(204, ""); gateway.delete(user, setId);
    assertEquals(deletion.path, calls.get(2).path); assertEquals("DELETE", calls.get(2).method);
    int sent = calls.size();
    assertThrows(CloudException.class, () -> gateway.delete(UUID.randomUUID().toString(), setId));
    assertThrows(CloudException.class, () -> gateway.delete(user, "eq.anything&user_id=not.is.null"));
    assertThrows(CloudException.class, () -> gateway.delete(user, "1-1-1-1-1"));
    assertEquals(sent, calls.size());
    gateway.forgetSession(); assertThrows(CloudException.class, () -> gateway.delete(user, setId));
    assertEquals(sent, calls.size());
  }
  @Test public void deleteRetriesAuthorizationWithSameExactTargetAndRetainsSanitizedFailures() throws Exception {
    login(); reply(401, "{}"); reply(200, session(user, "renewed", 3600)); reply(200, "[]");
    gateway.delete(user, setId);
    assertEquals("DELETE", calls.get(1).method); assertEquals("DELETE", calls.get(3).method);
    assertEquals(calls.get(1).path, calls.get(3).path);
    assertEquals("Bearer renewed", calls.get(3).authorization);
    reply(503, "{\"message\":\"sensitive-fixture-value\"}");
    CloudException failure = assertThrows(CloudException.class, () -> gateway.delete(user, setId));
    assertFalse(failure.getMessage().contains("sensitive-fixture-value"));
    reply(200, "[]"); gateway.delete(user, setId);
    assertEquals(calls.get(4).path, calls.get(5).path);
  }
  private String setRow(String id, String name, long revision) {
    JsonObject row = new JsonObject();
    row.addProperty("id", id); row.addProperty("user_id", user);
    row.addProperty("name", name); row.addProperty("revision", revision);
    return row.toString();
  }
  private String setRows(String id, String name, long revision) { return "[" + setRow(id, name, revision) + "]"; }
  private String cardRow(String id, String parent, int position) {
    JsonObject row = new JsonObject();
    row.addProperty("id", id); row.addProperty("study_set_id", parent);
    row.addProperty("question", "Q"); row.addProperty("answer", "A"); row.addProperty("position", position);
    JsonObject owner = new JsonObject(); owner.addProperty("user_id", user); row.add("uc5_study_sets", owner);
    return row.toString();
  }
  private void workspace(String sets, String cards) {
    reply(200, sets); if (!sets.equals("[]")) { reply(200, "[]"); }
    reply(200, cards); if (!cards.equals("[]")) { reply(200, "[]"); }
    reply(200, sets); if (!sets.equals("[]")) { reply(200, "[]"); }
  }
  private void pages(List<String> rows, int cap) {
    for (int offset = 0; offset < rows.size(); offset += cap) {
      reply(200, "[" + String.join(",", rows.subList(offset, Math.min(offset + cap, rows.size()))) + "]");
    }
    reply(200, "[]");
  }
  private static final class Reply {
    final int status; final String body;
    Reply(int status, String body) { this.status = status; this.body = body; }
  }
  private static final class Request {
    final String method, path, key, authorization, body;
    Request(String method, String path, String key, String authorization, String body) {
      this.method = method; this.path = path; this.key = key; this.authorization = authorization; this.body = body;
    }
  }
}
