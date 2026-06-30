package cat;

/**
 * Entry point for running the Swing Cat Tamagotchi game.
 *
 * This class only starts the Swing controller. All MVC wiring
 * happens inside {@link CatSwingController}.
 */
public class CatSwingMain {

  /**
   * Launch the Swing game.
   *
   * @param args ignored command-line arguments
   */
  public static void main(String[] args) {
    javax.swing.SwingUtilities.invokeLater(new Runnable() {
      @Override
      public void run() {
        new CatSwingController();
      }
    });
  }
}
