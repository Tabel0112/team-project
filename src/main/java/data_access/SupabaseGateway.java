package data_access;

import com.google.gson.*;
import entity.User;
import use_case.cloud.*;
import use_case.login.LoginDataAccessInterface;
import use_case.load_study_sets.LoadStudySetsDataAccessInterface;
import use_case.save_study_set.SaveAllStudySetsDataAccessInterface;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Java 11 HTTP adapter. Public API key identifies the app; the access JWT identifies the user. */
public final class SupabaseGateway implements LoginDataAccessInterface,
    LoadStudySetsDataAccessInterface, SaveAllStudySetsDataAccessInterface {
  private static final String SESSION_EXPIRED_MESSAGE =
      "Your session expired. Log out and log in again to save or load. Logging out discards unsaved local changes.";

  private final SupabaseConfig config;
  private final HttpClient http;
  private final Gson gson = new Gson();
  // Tokens remain only in memory, never User, disk, response messages, or logs.
  private Session session;

  public SupabaseGateway(SupabaseConfig config) {
    this(config, HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build());
  }
  public SupabaseGateway(SupabaseConfig config, HttpClient http) {
    this.config = config; this.http = http;
  }
  @Override public synchronized User login(String email, char[] password, String requiredUserId)
      throws CloudException {
    JsonObject body = new JsonObject();
    body.addProperty("email", email); body.addProperty("password", new String(password));
    Session candidate;
    try {
      candidate = decodeSession(request("POST", "/auth/v1/token?grant_type=password", body, null).getAsJsonObject());
    } catch (RuntimeException exception) { throw malformed(); }
    if (requiredUserId != null && !requiredUserId.equals(candidate.user.getId())) {
      throw new CloudException("Log in to the same account to keep your drafts, or log out and discard them first.");
    }
    session = candidate;
    return candidate.user;
  }
  @Override public synchronized void signup(String email, char[] password) throws CloudException {
    JsonObject body = new JsonObject();
    body.addProperty("email", email); body.addProperty("password", new String(password));
    request("POST", "/auth/v1/signup", body, null);
  }
  @Override public synchronized void forgetSession() { session = null; }

  @Override public synchronized WorkspaceSnapshot loadWorkspace(String userId) throws CloudException {
    requireUser(userId);
    try {
      String owner = UUID.fromString(userId).toString();
      Map<String, SetSnapshot> before = readSets(owner);
      OrderRow order = readOrder(owner);
      Map<String, List<SetSnapshot.Card>> cards = new LinkedHashMap<>();
      for (String id : before.keySet()) { cards.put(id, new ArrayList<>()); }
      Set<String> cardIds = new HashSet<>();
      int offset = 0;
      while (true) {
        // A flat account-scoped read avoids both N+1 requests and nested-card row limits.
        JsonArray rows = authorized(owner, "GET", "/rest/v1/uc5_flashcards"
            + "?select=id,study_set_id,question,answer,position,uc5_study_sets!inner(user_id)"
            + "&uc5_study_sets.user_id=eq." + owner
            + "&order=study_set_id,position,id&limit=500&offset=" + offset, null).getAsJsonArray();
        if (rows.size() == 0) { break; }
        for (JsonElement row : rows) {
          JsonObject card = row.getAsJsonObject();
          String id = uuid(card, "id");
          String setId = uuid(card, "study_set_id");
          if (!cards.containsKey(setId) || !cardIds.add(id)
              || !owner.equals(uuid(card.getAsJsonObject("uc5_study_sets"), "user_id"))) {
            throw new IllegalArgumentException();
          }
          cards.get(setId).add(new SetSnapshot.Card(id, requiredText(card, "question"),
              requiredText(card, "answer"), Math.toIntExact(integer(card, "position"))));
        }
        // Continue until empty, even if the server caps pages below our requested limit.
        offset = Math.addExact(offset, rows.size());
      }
      Map<String, SetSnapshot> after = readSets(owner);
      if (!before.keySet().equals(after.keySet())) { throw workspaceChanged(); }
      Map<String, SetSnapshot> validated = new LinkedHashMap<>();
      for (SetSnapshot set : before.values()) {
        SetSnapshot checked = after.get(set.id);
        // Existing Save transactions increase revision for every card or name change.
        // Rechecking all metadata detects changes during the paginated download.
        if (set.revision != checked.revision || !set.name.equals(checked.name)) {
          throw workspaceChanged();
        }
        List<SetSnapshot.Card> ordered = cards.get(set.id);
        ordered.sort(Comparator.comparingInt(card -> card.position));
        validated.put(set.id, new SetSnapshot(set.id, set.name, set.revision, ordered));
      }
      OrderRow checkedOrder = readOrder(owner);
      if (order.revision != checkedOrder.revision || !order.setIds.equals(checkedOrder.setIds)) {
        throw workspaceChanged();
      }
      List<SetSnapshot> result = new ArrayList<>();
      for (String id : order.setIds) {
        SetSnapshot set = validated.remove(id);
        if (set != null) { result.add(set); }
      }
      // Unranked sets follow the saved IDs in the deterministic order returned by readSets.
      result.addAll(validated.values());
      return new WorkspaceSnapshot(order.revision, result);
    } catch (RuntimeException exception) { throw malformed(); }
  }

  private OrderRow readOrder(String owner) throws CloudException {
    JsonArray rows = authorized(owner, "GET", "/rest/v1/uc5_study_set_orders"
        + "?select=user_id,revision,set_ids&user_id=eq." + owner, null).getAsJsonArray();
    if (rows.size() == 0) { return new OrderRow(0, List.of()); }
    if (rows.size() != 1) { throw new IllegalArgumentException(); }
    JsonObject row = rows.get(0).getAsJsonObject();
    long revision = integer(row, "revision");
    if (revision <= 0 || !owner.equals(uuid(row, "user_id"))) { throw new IllegalArgumentException(); }
    List<String> ids = new ArrayList<>();
    Set<String> seen = new HashSet<>();
    for (JsonElement value : row.getAsJsonArray("set_ids")) {
      if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) {
        throw new IllegalArgumentException();
      }
      String id = canonicalUuid(value.getAsString());
      if (!seen.add(id)) { throw new IllegalArgumentException(); }
      ids.add(id);
    }
    return new OrderRow(revision, ids);
  }

  private static final class OrderRow {
    final long revision;
    final List<String> setIds;

    OrderRow(long revision, List<String> setIds) {
      this.revision = revision;
      this.setIds = setIds;
    }
  }

  private Map<String, SetSnapshot> readSets(String owner) throws CloudException {
    Map<String, SetSnapshot> result = new LinkedHashMap<>();
    int offset = 0;
    while (true) {
      JsonArray rows = authorized(owner, "GET", "/rest/v1/uc5_study_sets?select=id,user_id,name,revision"
          + "&user_id=eq." + owner + "&order=id&limit=500&offset=" + offset, null).getAsJsonArray();
      if (rows.size() == 0) { break; }
      for (JsonElement row : rows) {
        JsonObject set = row.getAsJsonObject();
        String id = uuid(set, "id");
        long revision = integer(set, "revision");
        if (!owner.equals(uuid(set, "user_id")) || revision <= 0 || result.containsKey(id)) {
          throw new IllegalArgumentException();
        }
        result.put(id, new SetSnapshot(id, requiredText(set, "name"), revision, List.of()));
      }
      offset = Math.addExact(offset, rows.size());
    }
    return result;
  }
  private static CloudException workspaceChanged() {
    return new CloudException("Your saved study sets changed during loading. "
        + "Local changes were kept; use Refresh to retry.");
  }
  private static String requiredText(JsonObject json, String field) {
    JsonElement value = json.get(field);
    if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()
        || value.getAsString().isBlank()) { throw new IllegalArgumentException(); }
    return value.getAsString();
  }
  private static long integer(JsonObject json, String field) {
    return integer(json.get(field));
  }
  private static long integer(JsonElement value) {
    if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
      throw new IllegalArgumentException();
    }
    return value.getAsBigDecimal().longValueExact();
  }
  @Override public synchronized long save(SaveRequest request) throws CloudException {
    JsonObject body = new JsonObject();
    body.addProperty("p_operation_id", request.operationId);
    body.addProperty("p_set_id", request.snapshot.id);
    body.addProperty("p_name", request.snapshot.name);
    body.addProperty("p_expected_revision", request.expectedRevision);
    body.add("p_upserts", gson.toJsonTree(request.upserts));
    body.add("p_deleted_ids", gson.toJsonTree(request.deletedIds));
    JsonElement response = authorized(request.userId, "POST", "/rest/v1/rpc/uc5_save_set", body);
    try {
      long revision = response.getAsLong();
      if (revision != request.expectedRevision + 1) { throw new IllegalArgumentException(); }
      return revision;
    } catch (RuntimeException exception) { throw malformed(); }
  }
  @Override public synchronized long saveOrder(StudySetOrderRequest request) throws CloudException {
    JsonObject body = new JsonObject();
    body.addProperty("p_operation_id", request.operationId);
    body.addProperty("p_expected_revision", request.expectedRevision);
    body.add("p_set_ids", gson.toJsonTree(request.setIds));
    JsonElement response = authorized(request.userId, "POST", "/rest/v1/rpc/uc5_save_study_set_order", body);
    try {
      long revision = integer(response);
      if (revision != Math.addExact(request.expectedRevision, 1)) { throw new IllegalArgumentException(); }
      return revision;
    } catch (RuntimeException exception) { throw malformed(); }
  }
  @Override public synchronized void delete(String userId, String setId) throws CloudException {
    String id;
    try {
      id = UUID.fromString(setId).toString();
      if (!id.equalsIgnoreCase(setId)) { throw new IllegalArgumentException(); }
    } catch (RuntimeException exception) {
      throw new CloudException("The study set ID is invalid. Its deletion was kept for review.");
    }
    // PostgREST DELETE is idempotent for an already absent row. RLS verifies ownership.
    authorized(userId, "DELETE", "/rest/v1/uc5_study_sets?id=eq." + id, null);
  }

  private JsonElement authorized(String userId, String method, String path, JsonObject body)
      throws CloudException {
    requireUser(userId);
    if (session.expiresAt <= Instant.now().getEpochSecond() + 30) { refresh(); }
    try {
      return request(method, path, body, session.accessToken);
    } catch (Unauthorized exception) {
      refresh();
      try { return request(method, path, body, session.accessToken); }
      catch (Unauthorized expired) { throw new CloudException(SESSION_EXPIRED_MESSAGE); }
    }
  }
  private void requireUser(String userId) throws CloudException {
    if (session == null || !session.user.getId().equals(userId)) {
      throw new CloudException("Log out and log in again to save or load. Logging out discards unsaved local changes.");
    }
  }
  private void refresh() throws CloudException {
    JsonObject body = new JsonObject(); body.addProperty("refresh_token", session.refreshToken);
    Session previous = session;
    try {
      Session candidate = decodeSession(request("POST", "/auth/v1/token?grant_type=refresh_token", body, null)
          .getAsJsonObject());
      if (!candidate.user.getId().equals(previous.user.getId())) { throw malformed(); }
      session = candidate;
    } catch (Unauthorized exception) {
      throw new CloudException(SESSION_EXPIRED_MESSAGE);
    } catch (RuntimeException exception) { throw malformed(); }
  }
  private Session decodeSession(JsonObject json) throws CloudException {
    try {
      JsonObject identity = json.getAsJsonObject("user");
      User user = new User(uuid(identity, "id"), string(identity, "email"));
      String access = string(json, "access_token");
      String refresh = string(json, "refresh_token");
      if (access.isBlank() || refresh.isBlank()) { throw new IllegalArgumentException(); }
      return new Session(user, access, refresh, Instant.now().getEpochSecond() + json.get("expires_in").getAsLong());
    } catch (RuntimeException exception) { throw malformed(); }
  }
  private JsonElement request(String method, String path, JsonObject body, String token)
      throws CloudException {
    if (!config.valid()) {
      throw new CloudException("Configure SUPABASE_URL and a public SUPABASE_ANON_KEY "
          + "in the environment or ignored .env file.");
    }
    try {
      HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(config.url + path))
          .timeout(Duration.ofSeconds(25)).header("apikey", config.publicKey)
          .header("Accept", "application/json");
      if (token != null) { builder.header("Authorization", "Bearer " + token); }
      if (body == null) { builder.method(method, HttpRequest.BodyPublishers.noBody()); }
      else { builder.header("Content-Type", "application/json")
          .method(method, HttpRequest.BodyPublishers.ofString(gson.toJson(body))); }
      HttpResponse<String> response = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
      int status = response.statusCode();
      if (status == 401 || status == 403) { throw new Unauthorized(); }
      if (status < 200 || status >= 300) {
        if (status == 409 || isConflict(response.body())) {
          throw new CloudException("The cloud copy changed. Your local changes were kept. "
              + "Save in one app at a time; reconcile this draft before reloading.");
        }
        if (path.startsWith("/auth/")) {
          throw new CloudException("Authentication failed. Check your credentials, email confirmation, "
              + "and account settings, then try again.");
        }
        throw new CloudException("Cloud request failed. Check database setup and access, "
            + "then retry; local changes were kept.");
      }
      return response.body().isBlank() ? JsonNull.INSTANCE : JsonParser.parseString(response.body());
    } catch (IOException exception) {
      throw new CloudException("Could not reach the cloud. Check your connection and retry; local changes were kept.");
    } catch (InterruptedException exception) {
      Thread.currentThread().interrupt();
      throw new CloudException("The request was interrupted. Retry when ready; local changes were kept.");
    } catch (RuntimeException exception) { throw malformed(); }
  }
  private boolean isConflict(String body) {
    try { return "40001".equals(JsonParser.parseString(body).getAsJsonObject().get("code").getAsString()); }
    catch (RuntimeException exception) { return false; }
  }
  private static String string(JsonObject json, String field) { return json.get(field).getAsString(); }
  private static String uuid(JsonObject json, String field) {
    return canonicalUuid(requiredText(json, field));
  }
  private static String canonicalUuid(String value) {
    String canonical = UUID.fromString(value).toString();
    if (!canonical.equalsIgnoreCase(value)) { throw new IllegalArgumentException(); }
    return canonical;
  }
  private static CloudException malformed() {
    return new CloudException("The cloud returned an unexpected response. "
        + "Local changes were kept; check setup before retrying.");
  }
  private static final class Session {
    final User user;
    final String accessToken;
    final String refreshToken;
    final long expiresAt;
    Session(User user, String accessToken, String refreshToken, long expiresAt) {
      this.user = user; this.accessToken = accessToken; this.refreshToken = refreshToken; this.expiresAt = expiresAt;
    }
  }
  private static final class Unauthorized extends CloudException {
    Unauthorized() {
      super("Authentication failed or your session expired. "
          + "Check your email and password, or log out and log in again.");
    }
  }
}
