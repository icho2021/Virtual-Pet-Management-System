package cat;

import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Unit tests for the {@link ShyCatPersonality} strategy.
 *
 * <p>The goals of this test class are to verify that a shy cat:</p>
 * <ul>
 *   <li>does not enjoy being forced to play (more sleepy and more angry),</li>
 *   <li>recovers best through sleeping alone, and</li>
 *   <li>may find cleaning slightly annoying even though it reduces dirtiness.</li>
 * </ul>
 */
public class ShyCatPersonalityTest {

  /**
   * Verify that under Shy personality, play(10) makes the cat more sleepy
   * and slightly more angry (being forced to interact).
   */
  @Test
  public void testPlayIncreasesSleepinessAndAngerForShyCat() {
    CatModelImpl cat = new CatModelImpl("Neko");
    cat.changePersonality(new ShyCatPersonality());

    int sleepyBefore = cat.getSleepyLevel();
    int angryBefore = cat.getAngryLevel();

    cat.play(10);

    int sleepyAfter = cat.getSleepyLevel();
    int angryAfter = cat.getAngryLevel();

    assertTrue("Shy cat should become more sleepy when forced to play",
        sleepyAfter > sleepyBefore);
    assertTrue("Shy cat should become more annoyed when forced to play",
        angryAfter > angryBefore);
  }

  /**
   * Verify that under Shy personality, sleeping strongly reduces sleepiness
   * and calms the cat (reduces anger).
   */
  @Test
  public void testSleepStronglyReducesSleepinessAndAnger() {
    CatModelImpl cat = new CatModelImpl("Neko");
    cat.changePersonality(new ShyCatPersonality());

    // Make the cat both sleepy and a bit angry first.
    cat.changeSleepyBy(60);
    cat.changeAngryBy(30);

    int sleepyBefore = cat.getSleepyLevel();
    int angryBefore = cat.getAngryLevel();

    cat.sleep(20);

    int sleepyAfter = cat.getSleepyLevel();
    int angryAfter = cat.getAngryLevel();

    int sleepyDrop = sleepyBefore - sleepyAfter;
    int angryDrop = angryBefore - angryAfter;

    assertTrue("Shy cat should strongly reduce sleepiness when sleeping (drop > 30)",
        sleepyDrop > 30);
    assertTrue("Shy cat should also become calmer when sleeping (anger drops)",
        angryDrop > 0);
  }

  /**
   * Verify that under Shy personality, cleaning reduces dirtiness but
   * can slightly increase anger (the process is not very pleasant).
   */
  @Test
  public void testCleaningReducesDirtyButMayIncreaseAnger() {
    CatModelImpl cat = new CatModelImpl("Neko");
    cat.changePersonality(new ShyCatPersonality());

    cat.changeDirtyBy(50);
    int dirtyBefore = cat.getDirtyLevel();
    int angryBefore = cat.getAngryLevel();

    cat.clean(10);

    int dirtyAfter = cat.getDirtyLevel();
    int angryAfter = cat.getAngryLevel();

    assertTrue("Cleaning should reduce dirtiness for a shy cat",
        dirtyAfter < dirtyBefore);
    assertTrue("Cleaning may increase anger slightly for a shy cat",
        angryAfter >= angryBefore);
  }

  /**
   * Sanity check: a mild care sequence on a shy cat should keep it alive
   * and should not push health into a critical range immediately.
   */
  @Test
  public void testNormalCareKeepsShyCatAlive() {
    CatModelImpl cat = new CatModelImpl("Neko");
    cat.changePersonality(new ShyCatPersonality());

    // Record the initial health before applying a mild care sequence.
    final int initialHealth = cat.getHealth();

    cat.feed(10);
    cat.play(5);
    cat.clean(5);
    cat.sleep(10);
    cat.tick();

    assertTrue("Shy cat should remain alive after a mild care sequence",
        cat.isAlive());
    assertTrue("Health should not drop dramatically after mild care",
        cat.getHealth() >= initialHealth - 20);
  }
}
