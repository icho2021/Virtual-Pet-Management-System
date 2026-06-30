package cat;

/**
 * A basic implementation of the {@link CatModel} for a Tamagotchi-style cat game.
 *
 * <p>This model uses four {@link CatBehavior} axes to represent the cat's needs:
 * hunger, sleepiness, dirtiness, and anger. It also supports a pluggable
 * {@link CatPersonality} strategy that decides how user actions affect those
 * needs. The model maintains a numeric mood score and health value, and exposes
 * high-level {@link Mood} and {@link HealthState} views.</p>
 *
 * <p>The model is intentionally unaware of any user interface or input device.
 * Controllers and views should interact with it through the {@link CatModel}
 * interface and the extra public getters provided here.</p>
 */
public class CatModelImpl implements CatModel {

  // ********** Health constants **********

  /**
   * Maximum possible health value.
   */
  private static final int MAX_HEALTH = 100;

  /**
   * Minimum possible health value (dead).
   */
  private static final int MIN_HEALTH = 0;

  /**
   * If health is at or below this value (and above zero),
   * the cat is considered sick.
   */
  private static final int SICK_THRESHOLD = 60;

  // ********** Fields **********

  /**
   * Behaviour axes representing needs.
   */
  private final CatBehavior hungry;
  private final CatBehavior sleepy;
  private final CatBehavior dirty;
  private final CatBehavior angry;

  /**
   * Current personality strategy that decides how actions affect the needs.
   */
  private CatPersonality personality;

  /**
   * Overall mood score, in the range [-100, 100].
   */
  private int moodScore;

  /**
   * Health value in [0, 100].
   */
  private int health;

  /**
   * High-level health state derived from the numeric health value.
   */
  private HealthState healthState;

  /**
   * The cat's name.
   */
  private final String name;

  // ********** Constructor **********

  /**
   * Create a cat with the given name and default-neutral behaviour levels.
   *
   * @param name the cat's name (must be non-null and non-empty)
   * @throws IllegalArgumentException if the name is null or empty
   */
  public CatModelImpl(String name) {
    if (name == null || name.trim().isEmpty()) {
      throw new IllegalArgumentException("Cat name cannot be null or empty.");
    }

    this.name = name.trim();
    this.hungry = new HungryBehavior();
    this.sleepy = new SleepyBehavior();
    this.dirty = new DirtyBehavior();
    this.angry = new AngryBehavior();

    // Default personality strategy: a big eater cat.
    this.personality = new BigEaterCatPersonality();

    this.moodScore = 0; // neutral
    this.health = MAX_HEALTH;
    this.healthState = HealthState.HEALTHY;
  }


  // ********** Commands (CatModel interface) **********

  @Override
  public void feed(int amount) {
    if (!isAlive()) {
      return;
    }
    if (amount <= 0) {
      // Ignore non-positive feeding.
      return;
    }

    // Delegate the actual effect to the current personality strategy.
    personality.onFeed(this, amount);

    updateMoodScore();
    applyHealthFromNeeds();
  }

  @Override
  public void play(int minutes) {
    if (!isAlive()) {
      return;
    }
    if (minutes <= 0) {
      return;
    }

    // Delegate to personality.
    personality.onPlay(this, minutes);

    updateMoodScore();
    applyHealthFromNeeds();
  }

  @Override
  public void clean(int minutes) {
    if (!isAlive()) {
      return;
    }
    if (minutes <= 0) {
      return;
    }

    // Delegate to personality.
    personality.onClean(this, minutes);

    updateMoodScore();
    applyHealthFromNeeds();
  }

  @Override
  public void sleep(int minutes) {
    if (!isAlive()) {
      return;
    }
    if (minutes <= 0) {
      return;
    }

    // Delegate to personality.
    personality.onSleep(this, minutes);

    updateMoodScore();
    applyHealthFromNeeds();
  }

  @Override
  public void tick() {
    if (!isAlive()) {
      return;
    }

    // Time passes: needs gradually increase even if the player does nothing.
    hungry.increase(5);
    sleepy.increase(3);
    dirty.increase(4);
    angry.increase(1);

    updateMoodScore();
    applyHealthFromNeeds();
  }

  // ********** Getters (CatModel interface) **********

  @Override
  public int getHungerLevel() {
    return hungry.getLevel();
  }

  @Override
  public int getSleepyLevel() {
    return sleepy.getLevel();
  }

  @Override
  public int getDirtyLevel() {
    return dirty.getLevel();
  }

  @Override
  public int getAngryLevel() {
    return angry.getLevel();
  }

  @Override
  public int getMoodScore() {
    return moodScore;
  }

  @Override
  public int getHealth() {
    return health;
  }

  @Override
  public boolean isSick() {
    return healthState == HealthState.SICK;
  }

  @Override
  public boolean isAlive() {
    return healthState != HealthState.DEAD;
  }

  @Override
  public String getName() {
    return name;
  }

  @Override
  public Mood getMood() {
    if (healthState == HealthState.DEAD) {
      return Mood.SAD;
    }
    if (angry.isExtreme()) {
      return Mood.ANGRY;
    }
    if (sleepy.isExtreme()) {
      return Mood.SLEEPY;
    }
    if (moodScore > 20) {
      return Mood.HAPPY;
    }
    if (moodScore < -20) {
      return Mood.SAD;
    }
    return Mood.BORED;
  }

  // ********** Extra public helpers (not in interface) **********

  /**
   * Get the current high-level health state.
   *
   * @return the current health state (HEALTHY, SICK, or DEAD)
   */
  public HealthState getHealthState() {
    return healthState;
  }

  /**
   * Change the current personality strategy of this cat.
   *
   * <p>This is not part of the {@link CatModel} interface, but it is useful
   * for tests and for controllers that want to let the user choose a
   * personality at runtime.</p>
   *
   * @param newPersonality the new personality to use
   * @throws IllegalArgumentException if {@code newPersonality} is null
   */
  public void changePersonality(CatPersonality newPersonality) {
    if (newPersonality == null) {
      throw new IllegalArgumentException("Personality cannot be null.");
    }
    this.personality = newPersonality;
  }

  /**
   * Provide intensive care for the cat.
   * This is used by the Swing "Heal" button.
   *
   * It moves all needs back to a safe mid-range and lifts health
   * above the sick threshold so that a very sick cat does not die
   * immediately when the player tries to help it.
   */
  public void heal() {
    if (!isAlive()) {
      return;
    }

    // 1) Bring extreme needs down into a safer range (0..60).
    int hungerLevel = hungry.getLevel();
    if (hungerLevel > 60) {
      hungry.decrease(hungerLevel - 60);
    }

    int sleepyLevel = sleepy.getLevel();
    if (sleepyLevel > 60) {
      sleepy.decrease(sleepyLevel - 60);
    }

    int dirtyLevel = dirty.getLevel();
    if (dirtyLevel > 60) {
      dirty.decrease(dirtyLevel - 60);
    }

    int angryLevel = angry.getLevel();
    if (angryLevel > 60) {
      angry.decrease(angryLevel - 60);
    }

    // 2) Give a small health boost if we are very low.
    if (health <= SICK_THRESHOLD + 5) {
      health = Math.min(MAX_HEALTH, SICK_THRESHOLD + 15);
    }

    // 3) Recompute mood and health with the normal rules.
    updateMoodScore();
    applyHealthFromNeeds();
  }


  // ********** Package-private helpers for personalities **********

  /**
   * Change the hunger level by the given delta.
   * Positive delta means "become more hungry",
   * negative delta means "become more full".
   *
   * <p>This method is intended for use by {@link CatPersonality} strategies.</p>
   *
   * @param delta the amount to change hunger by
   */
  void changeHungerBy(int delta) {
    if (delta > 0) {
      hungry.increase(delta);
    } else if (delta < 0) {
      hungry.decrease(-delta);
    }
  }

  /**
   * Change the sleepiness level by the given delta.
   *
   * @param delta the amount to change sleepiness by
   */
  void changeSleepyBy(int delta) {
    if (delta > 0) {
      sleepy.increase(delta);
    } else if (delta < 0) {
      sleepy.decrease(-delta);
    }
  }

  /**
   * Change the dirtiness level by the given delta.
   *
   * @param delta the amount to change dirtiness by
   */
  void changeDirtyBy(int delta) {
    if (delta > 0) {
      dirty.increase(delta);
    } else if (delta < 0) {
      dirty.decrease(-delta);
    }
  }

  /**
   * Change the anger level by the given delta.
   *
   * @param delta the amount to change anger by
   */
  void changeAngryBy(int delta) {
    if (delta > 0) {
      angry.increase(delta);
    } else if (delta < 0) {
      angry.decrease(-delta);
    }
  }

  // ********** Internal helpers: mood & health **********

  /**
   * Recompute the overall mood score based on the four behaviour axes.
   *
   * <p>The current policy is to sum the mood deltas from each behaviour and
   * clamp the result into the range [-100, 100].</p>
   */
  private void updateMoodScore() {
    int total =
        hungry.getMoodDelta()
            + sleepy.getMoodDelta()
            + dirty.getMoodDelta()
            + angry.getMoodDelta();

    if (total > 100) {
      total = 100;
    } else if (total < -100) {
      total = -100;
    }

    this.moodScore = total;
  }

  /**
   * Update the numeric health and the {@link HealthState} based on current needs.
   *
   * <p>Design rules (numbers can be tuned but are kept simple here):</p>
   * <ul>
   *   <li>Each behaviour in an extreme state applies a health penalty.</li>
   *   <li>If hunger, dirtiness and sleepiness are all extreme at the same time,
   *       we apply an extra penalty to model long-term neglect.</li>
   *   <li>If there is no extreme need, health slowly recovers when the mood
   *       score is non-negative.</li>
   * </ul>
   */
  private void applyHealthFromNeeds() {
    int penalty = 0;

    if (hungry.isExtreme()) {
      penalty += 8;
    }
    if (sleepy.isExtreme()) {
      penalty += 6;
    }
    if (dirty.isExtreme()) {
      penalty += 6;
    }
    if (angry.isExtreme()) {
      penalty += 4;
    }

    // Special case: very neglected cat (hungry + dirty + sleepy all extreme).
    if (hungry.isExtreme() && dirty.isExtreme() && sleepy.isExtreme()) {
      penalty += 20;
    }

    if (penalty > 0) {
      this.health -= penalty;
    } else {
      // No extreme needs: natural recovery.
      if (this.moodScore >= 0) {
        this.health += 2;
      } else {
        this.health += 1;
      }
    }

    // Clamp health to [MIN_HEALTH, MAX_HEALTH].
    if (this.health > MAX_HEALTH) {
      this.health = MAX_HEALTH;
    } else if (this.health < MIN_HEALTH) {
      this.health = MIN_HEALTH;
    }

    // Update high-level health state.
    if (this.health == 0) {
      this.healthState = HealthState.DEAD;
    } else if (this.health <= SICK_THRESHOLD) {
      this.healthState = HealthState.SICK;
    } else {
      this.healthState = HealthState.HEALTHY;
    }
  }

  /**
   * Get the name of the current personality strategy.
   *
   * @return the personality name, such as "BigEater", "Playful", or "Shy"
   */
  public String getPersonalityName() {
    return personality == null ? "" : personality.getName();
  }
}
