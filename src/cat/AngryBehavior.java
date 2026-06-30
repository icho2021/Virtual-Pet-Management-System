package cat;

/**
 * The "anger" behavior axis of the cat.
 *
 * Level convention (example values):
 *  - 0   : very calm
 *  - 50  : neutral
 *  - 100 : extremely angry (extreme state)
 */
public class AngryBehavior extends AbstractCatBehavior {

  private static final int NEUTRAL_LEVEL = 50;
  private static final int EXTREME_THRESHOLD = 100;
  private static final int MIN_LEVEL = 0;
  private static final int MAX_LEVEL = 150;

  /**
   * Construct an anger behavior with neutral level by default.
   */
  public AngryBehavior() {
    super("Anger",
        NEUTRAL_LEVEL,
        EXTREME_THRESHOLD,
        MIN_LEVEL,
        MAX_LEVEL,
        NEUTRAL_LEVEL);
  }

  /**
   * Construct an anger behavior with a given initial level.
   *
   * @param initialLevel initial level, will be clamped into [MIN, MAX]
   */
  public AngryBehavior(int initialLevel) {
    super("Anger",
        NEUTRAL_LEVEL,
        EXTREME_THRESHOLD,
        MIN_LEVEL,
        MAX_LEVEL,
        initialLevel);
  }
}
