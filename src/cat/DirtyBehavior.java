package cat;

/**
 * The "dirtiness" behavior axis of the cat.
 *
 * Level convention (example values):
 *  - 0   : completely clean
 *  - 50  : neutral / acceptable
 *  - 100 : extremely dirty (extreme state)
 */
public class DirtyBehavior extends AbstractCatBehavior {

  private static final int NEUTRAL_LEVEL = 50;
  private static final int EXTREME_THRESHOLD = 100;
  private static final int MIN_LEVEL = 0;
  private static final int MAX_LEVEL = 150;

  /**
   * Construct a dirtiness behavior with neutral level by default.
   */
  public DirtyBehavior() {
    super("Dirtiness",
        NEUTRAL_LEVEL,
        EXTREME_THRESHOLD,
        MIN_LEVEL,
        MAX_LEVEL,
        NEUTRAL_LEVEL);
  }

  /**
   * Construct a dirtiness behavior with a given initial level.
   *
   * @param initialLevel initial level, will be clamped into [MIN, MAX]
   */
  public DirtyBehavior(int initialLevel) {
    super("Dirtiness",
        NEUTRAL_LEVEL,
        EXTREME_THRESHOLD,
        MIN_LEVEL,
        MAX_LEVEL,
        initialLevel);
  }

  // For now we use the default getMoodDelta() from AbstractCatBehavior.
}
