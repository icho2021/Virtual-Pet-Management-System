package cat;

/**
 * An abstract base class for cat behavior axes.
 *
 * This class implements most of the common logic shared by all behaviors:
 *  - storing the name and current level,
 *  - clamping the level into [minLevel, maxLevel],
 *  - increase/decrease operations,
 *  - neutral/extreme checks.
 *
 * Concrete subclasses only need to:
 *  - provide the constants (neutral level, extreme threshold, min/max),
 *  - optionally override {@link #getMoodDelta()} if they want a special rule.
 */
public abstract class AbstractCatBehavior implements CatBehavior {

  /** Display name of this behavior axis. */
  protected final String behaviorName;

  /** Level considered neutral (for example 50). */
  protected final int neutralLevel;

  /** Level considered extreme (for example 100). */
  protected final int extremeThreshold;

  /** Minimum allowed level (for example 0). */
  protected final int minLevel;

  /** Maximum allowed level (for example 150). */
  protected final int maxLevel;

  /** Current numeric level. */
  protected int level;

  /**
   * Construct a new behavior axis with the given configuration and
   * an initial level.
   *
   * @param behaviorName              display name of the axis
   * @param neutralLevel      neutral level for this axis
   * @param extremeThreshold  threshold for extreme state
   * @param minLevel          minimum allowed level
   * @param maxLevel          maximum allowed level
   * @param initialLevel      initial level (will be clamped to [minLevel, maxLevel])
   */
  protected AbstractCatBehavior(String behaviorName,
                                int neutralLevel,
                                int extremeThreshold,
                                int minLevel,
                                int maxLevel,
                                int initialLevel) {
    this.behaviorName = behaviorName;
    this.neutralLevel = neutralLevel;
    this.extremeThreshold = extremeThreshold;
    this.minLevel = minLevel;
    this.maxLevel = maxLevel;
    setLevel(initialLevel);
  }

  @Override
  public String getBehaviorName() {
    return this.behaviorName;
  }

  @Override
  public int getLevel() {
    return this.level;
  }

  @Override
  public void setLevel(int level) {
    if (level < minLevel) {
      this.level = minLevel;
    } else if (level > maxLevel) {
      this.level = maxLevel;
    } else {
      this.level = level;
    }
  }

  @Override
  public void increase(int amount) {
    if (amount <= 0) {
      return;
    }
    setLevel(this.level + amount);
  }

  @Override
  public void decrease(int amount) {
    if (amount <= 0) {
      return;
    }
    setLevel(this.level - amount);
  }

  @Override
  public boolean isNeutral() {
    return this.level == neutralLevel;
  }

  @Override
  public boolean isExtreme() {
    return this.level >= extremeThreshold;
  }

  /**
   * Default mood delta implementation.
   *
   * This is a simple and generic rule:
   *  - when level == neutralLevel, delta = 0
   *  - when level > neutralLevel, delta is negative (worse mood)
   *  - when level < neutralLevel, delta is positive (better mood)
   *
   * Subclasses can override this method if they need a different mapping.
   *
   * @return mood contribution from this behavior
   */
  @Override
  public int getMoodDelta() {
    return neutralLevel - this.level;
  }
}
