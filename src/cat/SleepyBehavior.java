package cat;

/**
 * The "sleepiness" behavior axis of the cat.
 *
 * Level convention (example values):
 *  - 0   : fully rested
 *  - 50  : neutral
 *  - 100 : extremely sleepy (extreme state)
 */
public class SleepyBehavior extends AbstractCatBehavior {

  private static final int NEUTRAL_LEVEL = 50;
  private static final int EXTREME_THRESHOLD = 100;
  private static final int MIN_LEVEL = 0;
  private static final int MAX_LEVEL = 150;

  /**
   * Construct a sleepiness behavior with neutral level by default.
   */
  public SleepyBehavior() {
    super("Sleepiness",
        NEUTRAL_LEVEL,
        EXTREME_THRESHOLD,
        MIN_LEVEL,
        MAX_LEVEL,
        NEUTRAL_LEVEL);
  }

  /**
   * Construct a sleepiness behavior with a given initial level.
   *
   * @param initialLevel initial level, will be clamped into [MIN, MAX]
   */
  public SleepyBehavior(int initialLevel) {
    super("Sleepiness",
        NEUTRAL_LEVEL,
        EXTREME_THRESHOLD,
        MIN_LEVEL,
        MAX_LEVEL,
        initialLevel);
  }

  // For now we use the default getMoodDelta() from AbstractCatBehavior.
}
