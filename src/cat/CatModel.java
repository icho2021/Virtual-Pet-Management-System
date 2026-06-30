package cat;

/**
 * The public interface for the Tamagotchi-style cat model.
 *
 * It defines:
 *  - what actions the player can take on the cat (commands),
 *  - and what information the outside world (view / controller / tests)
 *    can read from the cat.
 *
 * The model is responsible only for data and game rules. It does not know
 * anything about user input, printing, or GUI logic.
 */
public interface CatModel {

  // ---------- Commands: what the player can do ----------

  /**
   * Feed the cat.
   *
   * @param amount a positive number indicating how much food is given.
   *               A larger value should reduce hunger more.
   */
  void feed(int amount);

  /**
   * Play with the cat.
   *
   * @param minutes how long the play session lasts, in "minutes" or generic units
   */
  void play(int minutes);

  /**
   * Clean the cat (bath, grooming, etc.).
   *
   * @param minutes how long the cleaning session lasts
   */
  void clean(int minutes);

  /**
   * Let the cat sleep.
   *
   * @param minutes how long the cat sleeps
   */
  void sleep(int minutes);

  /**
   * Advance the simulation by one time step.
   * <p>
   * Typical effects:
   * - hunger, sleepiness, dirtiness, anger all increase a bit,
   * - health may go down if needs are extreme,
   * - overall mood is recalculated.
   * <p>
   * If the cat is no longer alive, this method has no effect.
   */
  void tick();

  // ---------- Read-only status: needs ----------

  int getHungerLevel();

  // CHANGED: method name to match implementation
  int getSleepyLevel();

  // CHANGED: method name to match implementation
  int getDirtyLevel();

  int getAngryLevel();

  // ---------- Read-only status: mood & health ----------

  /**
   * Get the numeric mood score of the cat.
   * <p>
   * Typical range: [-100, 100].
   * Positive = feels good, negative = feels bad, 0 = neutral.
   *
   * @return the current mood score
   */
  int getMoodScore();

  /**
   * Get the high-level mood state of the cat.
   * <p>
   * This value is derived from the numeric mood score and current needs, and
   * mapped into categories such as HAPPY / SAD / ANGRY / SLEEPY / BORED.
   *
   * @return the current mood category
   */
  Mood getMood();

  /**
   * Get the health value of the cat.
   * <p>
   * Range: [0, 100].
   * - 100 = perfectly healthy
   * - 0   = the cat is "dead" in the simulation
   *
   * @return current health value
   */
  int getHealth();

  /**
   * Whether the cat is currently sick.
   * <p>
   * A simple rule could be:
   * - health <= 30 and > 0 => sick
   *
   * @return true if the cat is sick, false otherwise
   */
  boolean isSick();

  /**
   * Whether the cat is still alive.
   * <p>
   * When health reaches 0, the cat is considered dead and
   * commands such as feed/play/clean/sleep/tick have no effect.
   *
   * @return true if the cat is alive, false if it has "died"
   */
  boolean isAlive();

  // ---------- Read-only status: basic info ----------

  /**
   * Get the cat's name.
   *
   * @return the name of this cat
   */
  String getName();

  /**
   * Get the high-level health state of the cat (HEALTHY, SICK, or DEAD).
   *
   * @return the current {@link HealthState} of the cat
   */
  HealthState getHealthState();
}
