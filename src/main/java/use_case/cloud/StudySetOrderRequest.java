package use_case.cloud;

import java.util.List;
import java.util.UUID;

/** One immutable account order commit, retained verbatim until the cloud acknowledges it. */
public final class StudySetOrderRequest {
  public final String operationId;
  public final String userId;
  public final long expectedRevision;
  public final List<String> setIds;

  public StudySetOrderRequest(String userId, long expectedRevision, List<String> setIds) {
    this.operationId = UUID.randomUUID().toString();
    this.userId = userId;
    this.expectedRevision = expectedRevision;
    this.setIds = List.copyOf(setIds);
  }
}
