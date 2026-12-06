package interface_adapter.text_zoom;

import data_access.InMemoryTextZoomDataAccessObject;
import org.junit.Test;
import use_case.text_zoom.TextZoomInteractor;
import static org.junit.Assert.*;

public class TextZoomTest {
  @Test
  public void controllerPublishesEachStepAndClampsAtBothEnds() {
    TextZoomViewModel model = new TextZoomViewModel();
    TextZoomController controller = new TextZoomController(new TextZoomInteractor(
        new InMemoryTextZoomDataAccessObject(), new TextZoomPresenter(model)));
    controller.showCurrentLevel();
    assertEquals("100%", model.getState().label);
    for (int percent : new int[]{90, 75, 67, 50, 50}) {
      controller.zoomOut();
      assertState(model.getState(), percent);
    }
    for (int percent : new int[]{67, 75, 90, 100, 110, 125, 150, 175, 200, 200}) {
      controller.zoomIn();
      assertState(model.getState(), percent);
    }
  }

  private void assertState(TextZoomState state, int percent) {
    assertEquals(percent, state.percent);
    assertEquals(percent + "%", state.label);
    assertEquals(percent > 50, state.canZoomOut);
    assertEquals(percent < 200, state.canZoomIn);
  }
}
