package cat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Unit tests focused on the {@link CatPersonality} strategy implementations.
 *
 * <p>The goals of this test suite are to verify that:</p>
 * <ul>
 *   <li>Each personality (BigEater, Playful, Shy) has a distinct effect
 *       on the cat's needs for the same high-level actions.</li>
 *   <li>Feeding, playing, cleaning and sleeping are all routed through
 *       the current {@link CatPersonality} and update the underlying
 *       behaviour axes as intended.</li>
 *   <li>Switching personalities changes the effect of the same action
 *       on the same {@link CatModelImpl} instance (dynamic strategy).</li>
 * </ul>
 */
public class CatPersonalityStrategyTest {

  // ------------------------------------------------------------------
  // 1. BigEater vs Shy: feeding should reduce hunger more for BigEater
  // ------------------------------------------------------------------

  /**
   * Verify that for the same feed(10) call, the BigEater personality
   * reduces hunger more than the Shy personality.
   *
   * <p>This test uses two separate cats, both starting from a comparable
   * hunger level. It focuses on the relative difference rather than
   * exact numeric values.</p>
   */
  @Test
  public void testBigEaterReducesHungerMoreThanShyOnFeed() {
    // Cat 1: BigEater.
    CatModelImpl bigEaterCat = new CatModelImpl("Mimi");
    bigEaterCat.changePersonality(new BigEaterCatPersonality());

    // Increase hunger to a noticeable level before feeding.
    bigEaterCat.changeHungerBy(50);
    final int hungerBeforeBigEater = bigEaterCat.getHungerLevel();

    bigEaterCat.feed(10);
    final int hungerAfterBigEater = bigEaterCat.getHungerLevel();
    final int hungerDropBigEater = hungerBeforeBigEater - hungerAfterBigEater;

    // Cat 2: Shy.
    CatModelImpl shyCat = new CatModelImpl("Neko");
    shyCat.changePersonality(new ShyCatPersonality());

    shyCat.changeHungerBy(50);
    final int hungerBeforeShy = shyCat.getHungerLevel();

    shyCat.feed(10);
    final int hungerAfterShy = shyCat.getHungerLevel();
    final int hungerDropShy = hungerBeforeShy - hungerAfterShy;

    assertTrue("BigEater should reduce hunger more than Shy for feed(10)",
        hungerDropBigEater > hungerDropShy);
    assertTrue("Feeding with Shy personality should still reduce hunger",
        hungerDropShy > 0);
  }

  // ------------------------------------------------------------------
  // 2. Playful vs BigEater: playing should reduce anger more for Playful
  // ------------------------------------------------------------------

  /**
   * Verify that for the same play(10) call, the Playful personality
   * reduces anger (boredom) more than the BigEater personality.
   *
   * <p>We start from a relatively high anger level and compare the
   * drop in anger caused by playing.</p>
   */
  @Test
  public void testPlayfulPlayReducesAngerMoreThanBigEater() {
    // Cat 1: Playful.
    CatModelImpl playfulCat = new CatModelImpl("Lulu");
    playfulCat.changePersonality(new PlayfulCatPersonality());

    // Make the cat quite angry to emphasise the effect.
    playfulCat.changeAngryBy(60);
    final int angryBeforePlayful = playfulCat.getAngryLevel();

    playfulCat.play(10);
    final int angryAfterPlayful = playfulCat.getAngryLevel();
    final int dropPlayful = angryBeforePlayful - angryAfterPlayful;

    // Cat 2: BigEater.
    CatModelImpl bigEaterCat = new CatModelImpl("Kuro");
    bigEaterCat.changePersonality(new BigEaterCatPersonality());

    bigEaterCat.changeAngryBy(60);
    final int angryBeforeBigEater = bigEaterCat.getAngryLevel();

    bigEaterCat.play(10);
    final int angryAfterBigEater = bigEaterCat.getAngryLevel();
    final int dropBigEater = angryBeforeBigEater - angryAfterBigEater;

    assertTrue("Playful personality should reduce anger more than BigEater when playing",
        dropPlayful > dropBigEater);
    assertTrue("Playing with Playful personality should reduce anger at all",
        dropPlayful > 0);
  }

  // ------------------------------------------------------------------
  // 3. Shy: being forced to play should increase sleepiness and anger
  // ------------------------------------------------------------------

  /**
   * Verify that under the Shy personality, playing makes the cat
   * more sleepy and slightly more angry (being forced to interact).
   */
  @Test
  public void testShyPlayIncreasesSleepinessAndAnger() {
    CatModelImpl shyCat = new CatModelImpl("Neko");
    shyCat.changePersonality(new ShyCatPersonality());

    final int sleepyBefore = shyCat.getSleepyLevel();
    final int angryBefore = shyCat.getAngryLevel();

    shyCat.play(10);

    final int sleepyAfter = shyCat.getSleepyLevel();
    final int angryAfter = shyCat.getAngryLevel();

    assertTrue("Shy cat should become more sleepy when forced to play",
        sleepyAfter > sleepyBefore);
    assertTrue("Shy cat should become slightly more annoyed when forced to play",
        angryAfter > angryBefore);
  }

  // ------------------------------------------------------------------
  // 4. Runtime switch: same cat, different personalities
  // ------------------------------------------------------------------

  /**
   * Verify that switching personalities at runtime on the same
   * {@link CatModelImpl} instance changes the effect of the same action.
   *
   * <p>This is a dynamic Strategy test. We use BigEater and Shy:
   * from the same hunger level, feed(10) should drop hunger more
   * under BigEater than under Shy.</p>
   */
  @Test
  public void testSwitchPersonalityRuntimeChangesBehaviour() {
    CatModelImpl cat = new CatModelImpl("Mimi");

    // Set up with a reasonably high hunger level.
    cat.changeHungerBy(60);

    // 1) BigEater feed(10).
    cat.changePersonality(new BigEaterCatPersonality());
    final int hungerBeforeBigEater = cat.getHungerLevel();
    cat.feed(10);
    final int hungerAfterBigEater = cat.getHungerLevel();
    final int dropBigEater = hungerBeforeBigEater - hungerAfterBigEater;

    // Reset hunger to a similar level for fair comparison.
    // Here we bump hunger back up using changeHungerBy, so that
    // the second measurement starts from roughly the same range.
    cat.changeHungerBy(60);
    final int hungerBeforeShy = cat.getHungerLevel();

    // 2) Shy feed(10).
    cat.changePersonality(new ShyCatPersonality());
    cat.feed(10);
    final int hungerAfterShy = cat.getHungerLevel();
    final int dropShy = hungerBeforeShy - hungerAfterShy;

    assertTrue("Runtime switch: BigEater should reduce hunger more than Shy for feed(10)",
        dropBigEater > dropShy);
  }

  // ------------------------------------------------------------------
  // 5. Sanity: personalities should not make the cat instantly dead
  // ------------------------------------------------------------------

  /**
   * Sanity check: normal actions under any personality should not
   * instantly kill the cat.
   */
  @Test
  public void testNormalActionsUnderAllPersonalitiesKeepCatAlive() {
    CatModelImpl bigEaterCat = new CatModelImpl("Big");
    bigEaterCat.changePersonality(new BigEaterCatPersonality());

    CatModelImpl playfulCat = new CatModelImpl("Play");
    playfulCat.changePersonality(new PlayfulCatPersonality());

    CatModelImpl shyCat = new CatModelImpl("Shy");
    shyCat.changePersonality(new ShyCatPersonality());

    // Apply a small sequence of normal actions to each cat.
    applySmallCareSequence(bigEaterCat);
    applySmallCareSequence(playfulCat);
    applySmallCareSequence(shyCat);

    assertTrue("BigEater cat should remain alive after normal care sequence",
        bigEaterCat.isAlive());
    assertTrue("Playful cat should remain alive after normal care sequence",
        playfulCat.isAlive());
    assertTrue("Shy cat should remain alive after normal care sequence",
        shyCat.isAlive());
  }

  /**
   * Helper: apply a small sequence of normal care actions.
   *
   * @param cat the cat model to which the sequence is applied
   */
  private void applySmallCareSequence(CatModelImpl cat) {
    cat.feed(10);
    cat.play(5);
    cat.clean(3);
    cat.sleep(4);
    cat.tick();
  }
}
