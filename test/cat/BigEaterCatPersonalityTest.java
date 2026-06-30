package cat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Unit tests for the {@link BigEaterCatPersonality} strategy.
 *
 * <p>The goals of this test class are to verify that a "big eater" cat:</p>
 * <ul>
 *   <li>has a strong hunger reduction when being fed,</li>
 *   <li>gets hungry quickly when playing or sleeping, and</li>
 *   <li>stays alive under normal sequences of actions.</li>
 * </ul>
 */
public class BigEaterCatPersonalityTest {

  /**
   * Verify that under BigEater personality, feed(10) strongly reduces hunger
   * and slightly calms the cat while making it a bit dirty.
   */
  @Test
  public void testFeedStronglyReducesHungerAndLowersAnger() {
    CatModelImpl cat = new CatModelImpl("Mimi");
    cat.changePersonality(new BigEaterCatPersonality());

    // Prepare a noticeable hunger and anger level so the effect is visible.
    cat.changeHungerBy(60);
    cat.changeAngryBy(20);

    final int hungerBefore = cat.getHungerLevel();
    final int angryBefore = cat.getAngryLevel();
    final int dirtyBefore = cat.getDirtyLevel();

    cat.feed(10);

    final int hungerAfter = cat.getHungerLevel();
    final int angryAfter = cat.getAngryLevel();
    final int dirtyAfter = cat.getDirtyLevel();

    final int hungerDrop = hungerBefore - hungerAfter;

    assertTrue("BigEater feed(10) should strongly reduce hunger (drop > 20)",
        hungerDrop > 20);
    assertTrue("Feeding should not make the cat more angry under BigEater",
        angryAfter <= angryBefore);
    assertTrue("Feeding should make the cat at least slightly dirty",
        dirtyAfter >= dirtyBefore);
    assertTrue("Normal feeding should not kill the cat", cat.isAlive());
  }

  /**
   * Verify that under BigEater personality, playing makes the cat
   * more hungry, more sleepy, and more dirty, while reducing anger.
   */
  @Test
  public void testPlayMakesBigEaterHungrySleepyDirtyButLessAngry() {
    CatModelImpl cat = new CatModelImpl("Mimi");
    cat.changePersonality(new BigEaterCatPersonality());

    final int hungerBefore = cat.getHungerLevel();
    final int sleepyBefore = cat.getSleepyLevel();
    final int dirtyBefore = cat.getDirtyLevel();
    final int angryBefore = cat.getAngryLevel();

    cat.play(10);

    final int hungerAfter = cat.getHungerLevel();
    final int sleepyAfter = cat.getSleepyLevel();
    final int dirtyAfter = cat.getDirtyLevel();
    final int angryAfter = cat.getAngryLevel();

    assertTrue("Playing should make a BigEater more hungry",
        hungerAfter > hungerBefore);
    assertTrue("Playing should make the cat more sleepy",
        sleepyAfter > sleepyBefore);
    assertTrue("Playing should make the cat more dirty",
        dirtyAfter > dirtyBefore);
    assertTrue("Playing should reduce anger for BigEater",
        angryAfter < angryBefore);
  }

  /**
   * Verify that under BigEater personality, sleeping restores energy
   * but increases hunger.
   */
  @Test
  public void testSleepRestoresEnergyButIncreasesHunger() {
    CatModelImpl cat = new CatModelImpl("Mimi");
    cat.changePersonality(new BigEaterCatPersonality());

    // Make the cat tired so the effect is clear.
    cat.changeSleepyBy(50);

    final int sleepyBefore = cat.getSleepyLevel();
    final int hungerBefore = cat.getHungerLevel();

    cat.sleep(20);

    final int sleepyAfter = cat.getSleepyLevel();
    final int hungerAfter = cat.getHungerLevel();

    assertTrue("Sleeping should noticeably reduce sleepiness for BigEater",
        sleepyAfter < sleepyBefore);
    assertTrue("Sleeping should increase hunger for BigEater",
        hungerAfter > hungerBefore);
  }

  /**
   * Sanity check: a short sequence of normal actions under BigEater
   * should keep the cat alive and with non-negative health.
   */
  @Test
  public void testNormalCareKeepsBigEaterAlive() {
    CatModelImpl cat = new CatModelImpl("Mimi");
    cat.changePersonality(new BigEaterCatPersonality());

    final int initialHealth = cat.getHealth();

    cat.feed(10);
    cat.play(5);
    cat.clean(3);
    cat.sleep(4);
    cat.tick();

    assertTrue("BigEater cat should remain alive after a normal care sequence",
        cat.isAlive());
    assertTrue("Health should remain non-negative",
        cat.getHealth() >= 0);
    assertTrue("Health should not drop dramatically after mild care",
        cat.getHealth() >= initialHealth - 20);
  }
}
