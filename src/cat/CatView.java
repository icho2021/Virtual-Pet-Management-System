package cat;

import java.io.IOException;

/**
 * View interface for rendering the cat game to the user.
 *
 * <p>The view is responsible only for <strong>displaying</strong> information.
 * It does not read input, and it never calls methods that mutate the model.</p>
 */
public interface CatView {

  /**
   * Render the full status of the given cat model to the user.
   *
   * <p>An implementation might print health, mood, and all four needs
   * (hunger, sleepy, dirty, angry), but the exact formatting is up to
   * the concrete view class.</p>
   *
   * @param model the cat model whose status should be rendered
   * @throws IOException if the view fails to append output
   */
  void renderStatus(CatModel model) throws IOException;

  /**
   * Render a single message (such as a prompt, error, or info line).
   *
   * @param message the textual message to show
   * @throws IOException if the view fails to append output
   */
  void renderMessage(String message) throws IOException;
}
