package cat;

/**
 * The "hunger" behavior axis of the cat.
 *
 * Level convention (you can adjust these constants later if needed):
 *  - 0   : not hungry at all
 *  - 50  : neutral
 *  - 100 : extremely hungry (extreme state)
 */
public class HungryBehavior extends AbstractCatBehavior {

  private static final int NEUTRAL_LEVEL = 50;
  private static final int EXTREME_THRESHOLD = 100;
  private static final int MIN_LEVEL = 0;
  private static final int MAX_LEVEL = 150;

  /**
   * Construct a hunger behavior with neutral level by default.
   */
  public HungryBehavior() {
    super("Hunger",
        NEUTRAL_LEVEL,
        EXTREME_THRESHOLD,
        MIN_LEVEL,
        MAX_LEVEL,
        NEUTRAL_LEVEL);
  }

  /**
   * Construct a hunger behavior with a given initial level.
   *
   * @param initialLevel initial hunger level, will be clamped into [MIN, MAX]
   */
  public HungryBehavior(int initialLevel) {
    super("Hunger",
        NEUTRAL_LEVEL,
        EXTREME_THRESHOLD,
        MIN_LEVEL,
        MAX_LEVEL,
        initialLevel);
  }
}
