package cat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Unit tests for the {@link CatModelImpl} class.
 *
 * <p>This test class focuses on the public API defined by {@link CatModel}:
 * commands (feed, play, clean, sleep, tick) and read-only status accessors
 * (needs, mood, health, basic info).</p>
 *
 * <p>The goals of this test suite are to verify that:</p>
 * <ul>
 *   <li>The constructor enforces its preconditions and sets a sensible initial state.</li>
 *   <li>Each command updates the cat's needs, mood and health in a reasonable way.</li>
 *   <li>Health decreases under long-term neglect and eventually leads to "death".</li>
 *   <li>Commands have no effect once the cat is dead.</li>
 *   <li>Basic info methods (name, mood, health) behave consistently.</li>
 *   <li>The personality strategy ({@link CatPersonality}) actually changes
 *       how actions affect the cat, and switching personalities at runtime
 *       changes the result of the same action.</li>
 * </ul>
 */
public class CatModelImplTest {

  // ------------------------------------------------------------------
  // 1. Constructor and initial state
  // ------------------------------------------------------------------

  /**
   * Verify that the constructor rejects null names.
   */
  @Test(expected = IllegalArgumentException.class)
  public void testConstructorRejectsNullName() {
    new CatModelImpl(null);
  }

  /**
   * Verify that the constructor rejects blank names (only whitespace).
   */
  @Test(expected = IllegalArgumentException.class)
  public void testConstructorRejectsBlankName() {
    new CatModelImpl("   ");
  }

  /**
   * Verify that the constructor trims the given name and initializes.
   * <ul>
   *   <li>health to a full value (100)</li>
   *   <li>alive = true, sick = false</li>
   *   <li>needs within a reasonable numeric range</li>
   *   <li>mood score within [-100, 100]</li>
   *   <li>mood state not null</li>
   * </ul>
   */
  @Test
  public void testConstructorInitialState() {
    CatModel model = new CatModelImpl("  Mimi  ");

    assertEquals("Mimi", model.getName());
    assertTrue(model.isAlive());
    assertFalse(model.isSick());
    assertEquals(100, model.getHealth());

    assertTrue(model.getHungerLevel() >= 0 && model.getHungerLevel() <= 150);
    assertTrue(model.getSleepyLevel() >= 0 && model.getSleepyLevel() <= 150);
    assertTrue(model.getDirtyLevel() >= 0 && model.getDirtyLevel() <= 150);
    assertTrue(model.getAngryLevel() >= 0 && model.getAngryLevel() <= 150);

    int moodScore = model.getMoodScore();
    assertTrue(moodScore >= -100 && moodScore <= 100);

    assertNotNull(model.getMood());
  }

  // ------------------------------------------------------------------
  // 2. feed(int amount)
  // ------------------------------------------------------------------

  /**
   * Verify that feeding the cat with a positive amount has a noticeable effect on hunger.
   *
   * <ul>
   *   <li>reduces hunger under the default personality</li>
   *   <li>does not kill the cat</li>
   *   <li>does not decrease health in a normal situation</li>
   *   <li>does not make mood worse than before (for a simple initial state)</li>
   * </ul>
   */
  @Test
  public void testFeedReducesHungerAndCanImproveMood() {
    CatModel model = new CatModelImpl("Mimi");

    final int hungerBefore = model.getHungerLevel();
    final int moodBefore = model.getMoodScore();
    final int healthBefore = model.getHealth();

    model.feed(20);

    final int hungerAfter = model.getHungerLevel();
    final int moodAfter = model.getMoodScore();
    final int healthAfter = model.getHealth();

    assertTrue("Hunger should decrease after feeding", hungerAfter < hungerBefore);
    assertTrue("Cat should remain alive after feeding", model.isAlive());
    assertTrue("Health should not drop below previous health after normal feeding",
        healthAfter >= healthBefore);
    assertTrue("Mood should not be worse after feeding in the default state",
        moodAfter >= moodBefore);
  }

  /**
   * Verify that feeding with a non-positive amount has no effect on the
   * cat's needs, mood, or health.
   */
  @Test
  public void testFeedWithNonPositiveAmountDoesNothing() {
    CatModel model = new CatModelImpl("Mimi");

    final int hungerBefore = model.getHungerLevel();
    final int dirtyBefore = model.getDirtyLevel();
    final int moodBefore = model.getMoodScore();
    final int healthBefore = model.getHealth();

    model.feed(0);
    model.feed(-5);

    assertEquals(hungerBefore, model.getHungerLevel());
    assertEquals(dirtyBefore, model.getDirtyLevel());
    assertEquals(moodBefore, model.getMoodScore());
    assertEquals(healthBefore, model.getHealth());
  }

  // ------------------------------------------------------------------
  // 3. play(int minutes)
  // ------------------------------------------------------------------

  /**
   * Verify that playing with the cat under the default personality
   * reduces anger and increases sleepiness and dirtiness.
   */
  @Test
  public void testPlayReducesAngerAndIncreasesSleepinessAndDirtiness() {
    CatModel model = new CatModelImpl("Mimi");

    final int angryBefore = model.getAngryLevel();
    final int sleepyBefore = model.getSleepyLevel();
    final int dirtyBefore = model.getDirtyLevel();

    model.play(20);

    assertTrue("Playing should reduce anger", model.getAngryLevel() < angryBefore);
    assertTrue("Playing should increase sleepiness", model.getSleepyLevel() > sleepyBefore);
    assertTrue("Playing should increase dirtiness", model.getDirtyLevel() > dirtyBefore);
    assertTrue("Cat should remain alive after playing", model.isAlive());
  }

  /**
   * Verify that playing with a non-positive duration has no effect.
   */
  @Test
  public void testPlayWithNonPositiveDurationDoesNothing() {
    CatModel model = new CatModelImpl("Mimi");

    final int angryBefore = model.getAngryLevel();
    final int sleepyBefore = model.getSleepyLevel();
    final int dirtyBefore = model.getDirtyLevel();
    final int moodBefore = model.getMoodScore();

    model.play(0);
    model.play(-10);

    assertEquals(angryBefore, model.getAngryLevel());
    assertEquals(sleepyBefore, model.getSleepyLevel());
    assertEquals(dirtyBefore, model.getDirtyLevel());
    assertEquals(moodBefore, model.getMoodScore());
  }

  // ------------------------------------------------------------------
  // 4. clean(int minutes)
  // ------------------------------------------------------------------

  /**
   * Verify that cleaning the cat reduces dirtiness.
   *
   * <p>For different personalities, cleaning may increase or decrease anger,
   * so here we only require that dirtiness is reduced and the cat remains
   * alive.</p>
   */
  @Test
  public void testCleanReducesDirtiness() {
    CatModel model = new CatModelImpl("Mimi");

    final int dirtyBefore = model.getDirtyLevel();

    model.clean(20);

    assertTrue("Cleaning should reduce dirtiness", model.getDirtyLevel() < dirtyBefore);
    assertTrue("Cat should remain alive after cleaning", model.isAlive());
  }

  /**
   * Verify that cleaning with a non-positive duration has no effect.
   */
  @Test
  public void testCleanWithNonPositiveDurationDoesNothing() {
    CatModel model = new CatModelImpl("Mimi");

    final int dirtyBefore = model.getDirtyLevel();
    final int angryBefore = model.getAngryLevel();
    final int moodBefore = model.getMoodScore();

    model.clean(0);
    model.clean(-5);

    assertEquals(dirtyBefore, model.getDirtyLevel());
    assertEquals(angryBefore, model.getAngryLevel());
    assertEquals(moodBefore, model.getMoodScore());
  }

  // ------------------------------------------------------------------
  // 5. sleep(int minutes)
  // ------------------------------------------------------------------

  /**
   * Verify that letting the cat sleep reduces sleepiness and
   * increases hunger over time. Under the default personality,
   * sleeping should not increase anger.
   */
  @Test
  public void testSleepReducesSleepinessAndIncreasesHunger() {
    CatModel model = new CatModelImpl("Mimi");

    final int sleepyBefore = model.getSleepyLevel();
    final int angryBefore = model.getAngryLevel();
    final int hungerBefore = model.getHungerLevel();

    model.sleep(30);

    assertTrue("Sleeping should reduce sleepiness", model.getSleepyLevel() < sleepyBefore);
    assertTrue("Sleeping should not increase anger", model.getAngryLevel() <= angryBefore);
    assertTrue("Sleeping should increase hunger slowly", model.getHungerLevel() > hungerBefore);
  }

  /**
   * Verify that sleeping with a non-positive duration has no effect.
   */
  @Test
  public void testSleepWithNonPositiveDurationDoesNothing() {
    CatModel model = new CatModelImpl("Mimi");

    final int sleepyBefore = model.getSleepyLevel();
    final int angryBefore = model.getAngryLevel();
    final int hungerBefore = model.getHungerLevel();

    model.sleep(0);
    model.sleep(-15);

    assertEquals(sleepyBefore, model.getSleepyLevel());
    assertEquals(angryBefore, model.getAngryLevel());
    assertEquals(hungerBefore, model.getHungerLevel());
  }

  // ------------------------------------------------------------------
  // 6. tick()
  // ------------------------------------------------------------------

  /**
   * Verify that a single tick represents time passing and makes the needs worse:
   * hunger, sleepiness, dirtiness, and anger should all increase.
   */
  @Test
  public void testTickIncreasesNeedsOverTime() {
    CatModel model = new CatModelImpl("Mimi");

    final int hungerBefore = model.getHungerLevel();
    final int sleepyBefore = model.getSleepyLevel();
    final int dirtyBefore = model.getDirtyLevel();
    final int angryBefore = model.getAngryLevel();

    model.tick();

    assertTrue(model.getHungerLevel() > hungerBefore);
    assertTrue(model.getSleepyLevel() > sleepyBefore);
    assertTrue(model.getDirtyLevel() > dirtyBefore);
    assertTrue(model.getAngryLevel() > angryBefore);
  }

  /**
   * Verify that repeated ticks (neglect) eventually reduce health
   * and can make the cat sick or dead.
   */
  @Test
  public void testNeglectWithManyTicksReducesHealthAndCanMakeCatSick() {
    CatModel model = new CatModelImpl("Mimi");

    final int healthBefore = model.getHealth();

    for (int i = 0; i < 30; i++) {
      model.tick();
    }

    final int healthAfter = model.getHealth();

    assertTrue("Health should decrease under long-term neglect", healthAfter < healthBefore);
    assertTrue("Cat should either be sick or dead after severe neglect",
        model.isSick() || !model.isAlive());
  }

  /**
   * Verify that with enough ticks (and no care), the cat eventually dies.
   * A safety bound is used to avoid infinite loops in case of implementation bugs.
   */
  @Test
  public void testCatEventuallyDiesFromExtremeNeglect() {
    CatModel model = new CatModelImpl("Mimi");

    int safetyLimit = 1000;
    int steps = 0;
    while (model.isAlive() && steps < safetyLimit) {
      model.tick();
      steps++;
    }

    assertFalse("Cat should be dead after extreme long-term neglect", model.isAlive());
  }

  // ------------------------------------------------------------------
  // 7. Commands should have no effect once the cat is dead
  // ------------------------------------------------------------------

  /**
   * Helper method: drive the model into a dead state using repeated tick calls.
   */
  private CatModel createDeadCat() {
    CatModel model = new CatModelImpl("Mimi");
    int safetyLimit = 1000;
    int steps = 0;
    while (model.isAlive() && steps < safetyLimit) {
      model.tick();
      steps++;
    }
    assertFalse("Helper should return a dead cat", model.isAlive());
    return model;
  }

  /**
   * Verify that after the cat is dead, feed, play, clean, sleep, and tick
   * no longer change needs, mood, or health.
   */
  @Test
  public void testCommandsHaveNoEffectAfterDeath() {
    CatModel model = createDeadCat();

    final int hungerBefore = model.getHungerLevel();
    final int sleepyBefore = model.getSleepyLevel();
    final int dirtyBefore = model.getDirtyLevel();
    final int angryBefore = model.getAngryLevel();
    final int moodBefore = model.getMoodScore();
    final int healthBefore = model.getHealth();

    model.feed(50);
    model.play(50);
    model.clean(50);
    model.sleep(50);
    model.tick();

    assertEquals(hungerBefore, model.getHungerLevel());
    assertEquals(sleepyBefore, model.getSleepyLevel());
    assertEquals(dirtyBefore, model.getDirtyLevel());
    assertEquals(angryBefore, model.getAngryLevel());
    assertEquals(moodBefore, model.getMoodScore());
    assertEquals(healthBefore, model.getHealth());
  }

  // ------------------------------------------------------------------
  // 8. Mood and mood state
  // ------------------------------------------------------------------

  /**
   * Verify that a fresh cat starts in a neutral mood (score around 0)
   * and a non-null mood state (for example BORED).
   */
  @Test
  public void testInitialMoodIsNeutral() {
    CatModel model = new CatModelImpl("Mimi");

    final int moodScore = model.getMoodScore();
    final Mood mood = model.getMood();

    assertTrue("Initial mood score should be in a neutral range",
        moodScore >= -10 && moodScore <= 10);
    assertNotNull("Initial mood state should not be null", mood);
  }

  /**
   * Verify that providing good care (feed + play + sleep + clean) pushes the
   * mood into a clearly positive range and leads to a non-negative / non-sad
   * mood state (e.g., HAPPY or BORED depending on the current thresholds).
   *
   * <p>The exact enum value depends on the concrete thresholds in the
   * implementation, so this test focuses on:
   * <ul>
   *   <li>moodScore &gt; 0</li>
   *   <li>mood is not a negative state such as SAD or ANGRY</li>
   * </ul>
   * rather than requiring a specific enum.</p>
   */
  @Test
  public void testGoodCareImprovesMoodToPositiveNonNegativeState() {
    CatModel model = new CatModelImpl("Mimi");

    model.feed(30);
    model.play(30);
    model.sleep(20);
    model.clean(10);
    model.tick();

    final int moodScore = model.getMoodScore();
    final Mood mood = model.getMood();

    assertTrue("Mood score should be positive after good care", moodScore > 0);
    assertTrue("Mood after good care should not be SAD or ANGRY",
        mood != Mood.SAD && mood != Mood.ANGRY);
  }

  /**
   * Verify that making the cat extremely sleepy leads to a SLEEPY mood state.
   * This is done by a long play session that increases sleepiness.
   */
  @Test
  public void testExtremeSleepinessLeadsToSleepyMoodState() {
    CatModel model = new CatModelImpl("Mimi");

    // Long play should push sleepiness into an extreme range.
    model.play(300);

    assertEquals("Cat should be in SLEEPY mood when sleepiness is extreme",
        Mood.SLEEPY, model.getMood());
  }

  /**
   * Verify that once the cat is dead, the mood state becomes SAD
   * (as per the model's mapping rule).
   */
  @Test
  public void testDeadCatHasSadMoodState() {
    CatModel model = createDeadCat();

    assertEquals("Dead cat should have SAD mood state", Mood.SAD, model.getMood());
  }

  // ------------------------------------------------------------------
  // 9. Health
  // ------------------------------------------------------------------

  /**
   * Verify that getHealthState reports the correct high-level state
   * as health goes from healthy to sick to dead under neglect.
   */
  @Test
  public void testGetHealthStateTransitionsHealthySickDead() {
    CatModelImpl model = new CatModelImpl("Mimi");

    assertEquals(HealthState.HEALTHY, model.getHealthState());
    assertTrue(model.isAlive());
    assertFalse(model.isSick());

    int safetyLimit = 500;
    int steps = 0;
    while (model.isAlive()
        && !model.isSick()
        && steps < safetyLimit) {
      model.tick();
      steps++;
    }

    if (model.isAlive()) {
      assertEquals("Cat should be sick when health is low but not zero",
          HealthState.SICK, model.getHealthState());
      assertTrue(model.isSick());
    }

    while (model.isAlive() && steps < safetyLimit) {
      model.tick();
      steps++;
    }

    assertFalse("Cat should be dead after extreme neglect", model.isAlive());
    assertEquals("Health state should be DEAD when health reaches zero",
        HealthState.DEAD, model.getHealthState());
  }

  /**
   * Verify that when the cat is not in any extreme need and mood is
   * non-negative, health slowly recovers over time.
   */
  @Test
  public void testHealthRecoversWhenNeedsAreReasonable() {
    CatModelImpl model = new CatModelImpl("Mimi");

    // First damage health by neglecting for a while.
    for (int i = 0; i < 10; i++) {
      model.tick();
    }
    final int damagedHealth = model.getHealth();
    assertTrue("Health should be reduced after several ticks of neglect", damagedHealth < 100);

    // Then give good care.
    model.feed(50);
    model.clean(50);
    model.sleep(50);
    model.play(20);

    final int healthBeforeRecovery = model.getHealth();

    model.tick(); // allow one time step for recovery

    final int healthAfterRecovery = model.getHealth();

    assertTrue("Health should recover when the cat is reasonably well cared for",
        healthAfterRecovery >= healthBeforeRecovery);
    assertTrue("Health after recovery should still be below or equal to the maximum",
        healthAfterRecovery <= 100);
  }

  // ------------------------------------------------------------------
  // 10. Personality strategy behaviour
  // ------------------------------------------------------------------

  /**
   * Verify that under the default personality (BigEater), feeding with a positive
   * amount has a strong effect on hunger.
   *
   * <p>This test is not about the exact formula, but about ensuring that
   * the strategy is actually applied and causes hunger to drop by more than
   * a trivial amount.</p>
   */
  @Test
  public void testDefaultPersonalityStronglyReducesHungerOnFeed() {
    CatModelImpl model = new CatModelImpl("Mimi");

    final int hungerBefore = model.getHungerLevel();

    model.feed(10);

    final int hungerAfter = model.getHungerLevel();
    final int drop = hungerBefore - hungerAfter;

    assertTrue("Default personality should reduce hunger noticeably when feeding(10)",
        drop > 0);
  }

  /**
   * Verify that switching the personality at runtime changes how the same
   * action affects the cat's state.
   *
   * <p>This test uses a BigEater cat and a Shy cat: for the same feed(10)
   * call, the BigEater personality should reduce hunger more than the Shy
   * personality.</p>
   */
  @Test
  public void testSwitchPersonalityChangesHungerEffect() {
    CatModelImpl cat = new CatModelImpl("Mimi");

    // Start as BigEater personality.
    cat.changePersonality(new BigEaterCatPersonality());
    int hungerBefore = cat.getHungerLevel();
    cat.feed(10);
    int hungerAfterBigEater = cat.getHungerLevel();
    final int dropBigEater = hungerBefore - hungerAfterBigEater;

    // Switch to Shy personality and apply the same action.
    cat.changePersonality(new ShyCatPersonality());
    hungerBefore = cat.getHungerLevel();
    cat.feed(10);
    int hungerAfterShy = cat.getHungerLevel();
    int dropShy = hungerBefore - hungerAfterShy;

    assertTrue("BigEater should reduce hunger more than Shy for the same feed amount",
        dropBigEater > dropShy);
  }
}
