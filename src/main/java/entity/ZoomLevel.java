package entity;

/** The supported reading sizes, ordered from smallest to largest. */
public enum ZoomLevel {
  P50(50), P67(67), P75(75), P90(90), NORMAL(100),
  P110(110), P125(125), P150(150), P175(175), P200(200);

  private static final ZoomLevel[] STEPS = values();
  private final int percent;

  ZoomLevel(int percent) {
    this.percent = percent;
  }

  public int percent() {
    return percent;
  }

  public ZoomLevel smaller() {
    return STEPS[Math.max(0, ordinal() - 1)];
  }

  public ZoomLevel larger() {
    return STEPS[Math.min(STEPS.length - 1, ordinal() + 1)];
  }
}
