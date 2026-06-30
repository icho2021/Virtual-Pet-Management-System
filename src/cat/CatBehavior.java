package cat;

/**
 * A single "behavior axis" (for example: Hunger, Sleepiness, Dirtiness, Anger)
 * for the Tamagotchi-style cat.
 *
 * This interface does NOT care which axis it is. It only defines that:
 *  - the axis has a name,
 *  - it has a numeric level,
 *  - the level can go up and down,
 *  - we can ask whether it is neutral or extreme,
 *  - and we can compute how it affects the cat's mood.
 */
public interface CatBehavior {

  /**
   * Get the display name of this behavior axis
   * (e.g., "Hunger", "Sleepiness").
   *
   * @return the name of this behavior axis
   */
  String getBehaviorName();

  /**
   * Get the current numeric level of this behavior.
   *
   * The exact range is defined by the concrete implementation, but a common
   * convention in this project is:
   *  - 0   = very low,
   *  - 50  = neutral,
   *  - 100 = extreme.
   *
   * @return the current level value
   */
  int getLevel();

  /**
   * Force the level to a specific value.
   *
   * Implementations should clamp this value into [min, max] so that the model
   * cannot break the internal range.
   *
   * @param level the new level value
   */
  void setLevel(int level);

  /**
   * Increase the level by the given amount.
   *
   * Implementations should treat non-positive amounts as "no change" and
   * clamp the result into the allowed range.
   *
   * @param amount amount to increase the level by
   */
  void increase(int amount);

  /**
   * Decrease the level by the given amount.
   *
   * Implementations should treat non-positive amounts as "no change" and
   * clamp the result into the allowed range.
   *
   * @param amount amount to decrease the level by
   */
  void decrease(int amount);

  /**
   * Whether this behavior is currently neutral.
   *
   * Typically this means level == NEUTRAL_LEVEL.
   *
   * @return true if the level is neutral, false otherwise
   */
  boolean isNeutral();

  /**
   * Whether this behavior is currently in an extreme state.
   *
   * For example:
   *  - extremely hungry,
   *  - extremely sleepy,
   *  - extremely dirty,
   *  - extremely angry.
   *
   * Implementations are free to define what "extreme" means, but in this
   * project we usually check level >= EXTREME_THRESHOLD.
   *
   * @return true if this behavior is extreme, false otherwise
   */
  boolean isExtreme();

  /**
   * Compute how this behavior affects the cat's overall mood.
   *
   * For example:
   *  - If hunger is very high, it can return a large negative number.
   *  - If sleepiness is low and the cat is well-rested,
   *    it may contribute a positive value.
   *
   * The concrete behavior class decides the exact formula.
   *
   * @return a mood delta (can be positive or negative)
   */
  int getMoodDelta();
}
