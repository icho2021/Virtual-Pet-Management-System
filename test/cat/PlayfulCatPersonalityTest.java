package cat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Unit tests for the {@link PlayfulCatPersonality} strategy.
 *
 * <p>The goals of this test class are to verify that a playful cat:</p>
 * <ul>
 *   <li>gets a strong anger/boredom reduction when playing,</li>
 *   <li>pays for playtime with more sleepiness, hunger and dirtiness, and</li>
 *   <li>benefits from cleaning as both hygiene and social interaction.</li>
 * </ul>
 */
public class PlayfulCatPersonalityTest {

  /**
   * Verify that under Playful personality, play(10) strongly reduces anger
   * and increases sleepiness, hunger and dirtiness.
   */
  @Test
  public void testPlayStronglyReducesAngerAndIncreasesNeeds() {
    CatModelImpl cat = new CatModelImpl("Lulu");
    cat.changePersonality(new PlayfulCatPersonality());

    // Make the cat obviously bored/angry first.
    cat.changeAngryBy(60);

    final int angryBefore = cat.getAngryLevel();
    final int sleepyBefore = cat.getSleepyLevel();
    final int hungerBefore = cat.getHungerLevel();
    final int dirtyBefore = cat.getDirtyLevel();

    cat.play(10);

    final int angryAfter = cat.getAngryLevel();
    final int sleepyAfter = cat.getSleepyLevel();
    final int hungerAfter = cat.getHungerLevel();
    final int dirtyAfter = cat.getDirtyLevel();

    final int angryDrop = angryBefore - angryAfter;

    assertTrue("Playful play(10) should strongly reduce anger (drop > 20)",
        angryDrop > 20);
    assertTrue("Playing should make the playful cat more sleepy",
        sleepyAfter > sleepyBefore);
    assertTrue("Playing should make the playful cat more hungry",
        hungerAfter > hungerBefore);
    assertTrue("Playing should make the playful cat more dirty",
        dirtyAfter > dirtyBefore);
  }

  /**
   * Verify that under Playful personality, cleaning reduces dirtiness
   * and also improves mood by reducing anger a bit (grooming as interaction).
   */
  @Test
  public void testCleaningReducesDirtyAndImprovesMood() {
    CatModelImpl cat = new CatModelImpl("Lulu");
    cat.changePersonality(new PlayfulCatPersonality());

    // Make the cat quite dirty and a little angry.
    cat.changeDirtyBy(50);
    cat.changeAngryBy(20);

    final int dirtyBefore = cat.getDirtyLevel();
    final int angryBefore = cat.getAngryLevel();

    cat.clean(10);

    final int dirtyAfter = cat.getDirtyLevel();
    final int angryAfter = cat.getAngryLevel();

    assertTrue("Cleaning should reduce dirtiness for a playful cat",
        dirtyAfter < dirtyBefore);
    assertTrue("Cleaning should also help reduce anger for a playful cat",
        angryAfter < angryBefore);
  }

  /**
   * Verify that for a playful cat, sleeping mainly restores energy and
   * can slightly increase boredom/anger if there is no interaction.
   */
  @Test
  public void testSleepRestoresEnergyButMayIncreaseBoredom() {
    CatModelImpl cat = new CatModelImpl("Lulu");
    cat.changePersonality(new PlayfulCatPersonality());

    cat.changeSleepyBy(40); // make it tired

    final int sleepyBefore = cat.getSleepyLevel();
    final int angryBefore = cat.getAngryLevel();

    cat.sleep(20);

    final int sleepyAfter = cat.getSleepyLevel();
    final int angryAfter = cat.getAngryLevel();

    assertTrue("Sleeping should noticeably reduce sleepiness for a playful cat",
        sleepyAfter < sleepyBefore);
    assertTrue("Sleeping without interaction may increase boredom slightly",
        angryAfter >= angryBefore);
  }

  /**
   * Sanity check: a normal sequence of care with a playful cat
   * should keep it alive and generally in a non-negative mood score.
   */
  @Test
  public void testNormalCareKeepsPlayfulCatHappyEnough() {
    CatModelImpl cat = new CatModelImpl("Lulu");
    cat.changePersonality(new PlayfulCatPersonality());

    cat.feed(10);
    cat.play(15);
    cat.clean(5);
    cat.sleep(10);
    cat.tick();

    assertTrue("Playful cat should remain alive after normal care",
        cat.isAlive());
    assertTrue("Playful cat should not have extremely negative mood after normal care",
        cat.getMoodScore() > -50);
  }
}
