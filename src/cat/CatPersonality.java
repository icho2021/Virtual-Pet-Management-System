package cat;

/**
 * A strategy interface that defines how a cat personality reacts
 * to each player action.
 *
 * <p>The personality does not store levels itself. It only decides
 * how to change the underlying behaviour axes (hunger, sleepiness,
 * dirtiness, anger) of a {@link CatModelImpl} when actions are
 * applied.</p>
 */
public interface CatPersonality {

  /**
   * Apply the effect of feeding.
   *
   * @param cat    the cat whose state should be updated
   * @param amount how much food is given (must be positive)
   */
  void onFeed(CatModelImpl cat, int amount);

  /**
   * Apply the effect of playing.
   *
   * @param cat     the cat whose state should be updated
   * @param minutes how long the play session lasts (must be positive)
   */
  void onPlay(CatModelImpl cat, int minutes);

  /**
   * Apply the effect of cleaning.
   *
   * @param cat     the cat whose state should be updated
   * @param minutes how long the cleaning session lasts (must be positive)
   */
  void onClean(CatModelImpl cat, int minutes);

  /**
   * Apply the effect of sleeping.
   *
   * @param cat     the cat whose state should be updated
   * @param minutes how long the sleep lasts (must be positive)
   */
  void onSleep(CatModelImpl cat, int minutes);

  /**
   * Get a short name for this personality, such as "BigEater", "Playful", or "Shy".
   *
   * @return the personality name
   */
  String getName();
}
