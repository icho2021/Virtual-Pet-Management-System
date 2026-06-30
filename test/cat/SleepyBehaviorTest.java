package cat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Unit tests for the {@link SleepyBehavior} class.
 *
 * <p>This test class exercises all public methods provided by the
 * {@link CatBehavior} interface through the concrete {@link SleepyBehavior}
 * implementation, including:</p>
 * <ul>
 *   <li>Constructors and initial state</li>
 *   <li>Level setters (setLevel, increase, decrease)</li>
 *   <li>State queries (isNeutral, isExtreme)</li>
 *   <li>Mood contribution (getMoodDelta)</li>
 * </ul>
 *
 * <p>Semantic assumptions for sleepiness:</p>
 * <ul>
 *   <li>0   : not sleepy at all</li>
 *   <li>50  : neutral sleepiness level</li>
 *   <li>100 : extremely sleepy (extreme state)</li>
 * </ul>
 */
public class SleepyBehaviorTest {

  // ------------------------------------------------------------------
  // 1. Constructors and initial state
  // ------------------------------------------------------------------

  /**
   * Verify that the no-argument constructor initializes the sleepiness behavior to.
   * <ul>
   *   <li>behavior name = "Sleepiness" (or similar)</li>
   *   <li>level = neutral (50)</li>
   *   <li>neutral flag = true</li>
   *   <li>extreme flag = false</li>
   *   <li>mood delta = 0</li>
   * </ul>
   *
   * <p>If you choose a different display name in {@link SleepyBehavior},
   * update the expected string in this test accordingly.</p>
   */
  @Test
  public void testDefaultConstructorInitialState() {
    SleepyBehavior sleepy = new SleepyBehavior();

    assertEquals("Sleepiness", sleepy.getBehaviorName());
    assertEquals(50, sleepy.getLevel());
    assertTrue(sleepy.isNeutral());
    assertFalse(sleepy.isExtreme());
    assertEquals(0, sleepy.getMoodDelta());
  }

  /**
   * Verify that the constructor with a valid initial level inside the
   * [min, max] range stores the given value without clamping.
   */
  @Test
  public void testConstructorWithInitialLevelInsideRange() {
    SleepyBehavior sleepy = new SleepyBehavior(80);

    assertEquals("Sleepiness", sleepy.getBehaviorName());
    assertEquals(80, sleepy.getLevel());
    assertFalse(sleepy.isNeutral());
    assertFalse(sleepy.isExtreme());
  }

  /**
   * Verify that the constructor clamps initial levels below the minimum
   * into the allowed range, i.e., values lower than 0 become 0.
   */
  @Test
  public void testConstructorClampsInitialLevelBelowMin() {
    SleepyBehavior sleepy = new SleepyBehavior(-10);

    assertEquals(0, sleepy.getLevel());
    assertFalse(sleepy.isNeutral());
    assertFalse(sleepy.isExtreme());
  }

  /**
   * Verify that the constructor clamps initial levels above the maximum
   * into the allowed range, i.e., values greater than 150 become 150.
   */
  @Test
  public void testConstructorClampsInitialLevelAboveMax() {
    SleepyBehavior sleepy = new SleepyBehavior(999);

    assertEquals(150, sleepy.getLevel());
    assertTrue(sleepy.isExtreme());
  }

  // ------------------------------------------------------------------
  // 2. setLevel(int)
  // ------------------------------------------------------------------

  /**
   * Verify that {@link SleepyBehavior#setLevel(int)} always clamps the
   * given value into the allowed range [0, 150].
   */
  @Test
  public void testSetLevelClampsToRange() {
    SleepyBehavior sleepy = new SleepyBehavior();

    sleepy.setLevel(-5);
    assertEquals(0, sleepy.getLevel());

    sleepy.setLevel(200);
    assertEquals(150, sleepy.getLevel());

    sleepy.setLevel(80);
    assertEquals(80, sleepy.getLevel());
  }

  // ------------------------------------------------------------------
  // 3. increase(int)
  // ------------------------------------------------------------------

  /**
   * Verify that {@link SleepyBehavior#increase(int)} with a positive amount
   * raises the sleepiness level and clamps it at the maximum when necessary.
   */
  @Test
  public void testIncreaseRaisesLevelAndClampsAtMax() {
    SleepyBehavior sleepy = new SleepyBehavior(140);

    sleepy.increase(5);
    assertEquals(145, sleepy.getLevel());

    sleepy.increase(20); // 145 + 20 = 165 -> should clamp to 150
    assertEquals(150, sleepy.getLevel());
  }

  /**
   * Verify that {@link SleepyBehavior#increase(int)} does nothing when the
   * amount is zero or negative.
   */
  @Test
  public void testIncreaseWithNonPositiveAmountDoesNothing() {
    SleepyBehavior sleepy = new SleepyBehavior(60);

    sleepy.increase(0);
    assertEquals(60, sleepy.getLevel());

    sleepy.increase(-10);
    assertEquals(60, sleepy.getLevel());
  }

  // ------------------------------------------------------------------
  // 4. decrease(int)
  // ------------------------------------------------------------------

  /**
   * Verify that {@link SleepyBehavior#decrease(int)} with a positive amount
   * decreases the sleepiness level and clamps it at the minimum when necessary.
   */
  @Test
  public void testDecreaseLowersLevelAndClampsAtMin() {
    SleepyBehavior sleepy = new SleepyBehavior(10);

    sleepy.decrease(3);
    assertEquals(7, sleepy.getLevel());

    sleepy.decrease(100); // 7 - 100 = -93 -> should clamp to 0
    assertEquals(0, sleepy.getLevel());
  }

  /**
   * Verify that {@link SleepyBehavior#decrease(int)} does nothing when the
   * amount is zero or negative.
   */
  @Test
  public void testDecreaseWithNonPositiveAmountDoesNothing() {
    SleepyBehavior sleepy = new SleepyBehavior(40);

    sleepy.decrease(0);
    assertEquals(40, sleepy.getLevel());

    sleepy.decrease(-5);
    assertEquals(40, sleepy.getLevel());
  }

  // ------------------------------------------------------------------
  // 5. isNeutral()
  // ------------------------------------------------------------------

  /**
   * Verify that {@link SleepyBehavior#isNeutral()} returns true only when
   * the level is exactly equal to the neutral level (50).
   */
  @Test
  public void testIsNeutralOnlyAtExactNeutralLevel() {
    SleepyBehavior sleepy = new SleepyBehavior(49);
    assertFalse(sleepy.isNeutral());

    sleepy.setLevel(50);
    assertTrue(sleepy.isNeutral());

    sleepy.setLevel(51);
    assertFalse(sleepy.isNeutral());
  }

  // ------------------------------------------------------------------
  // 6. isExtreme()
  // ------------------------------------------------------------------

  /**
   * Verify that {@link SleepyBehavior#isExtreme()} returns true when the
   * level is at or above the extreme threshold (100), and false otherwise.
   */
  @Test
  public void testIsExtremeTrueAtOrAboveThreshold() {
    SleepyBehavior sleepy = new SleepyBehavior(99);
    assertFalse(sleepy.isExtreme());

    sleepy.setLevel(100);
    assertTrue(sleepy.isExtreme());

    sleepy.setLevel(120);
    assertTrue(sleepy.isExtreme());
  }

  // ------------------------------------------------------------------
  // 7. getMoodDelta()
  // ------------------------------------------------------------------

  /**
   * Verify that {@link SleepyBehavior#getMoodDelta()} follows the rule:
   * <ul>
   *   <li>neutral level (50) -> delta = 0</li>
   *   <li>well-rested (low level)   -> positive delta (good mood)</li>
   *   <li>very sleepy (high level)  -> negative delta (bad mood)</li>
   * </ul>
   * This method checks a few representative points based on the formula:
   * {@code moodDelta = NEUTRAL_LEVEL - level}.
   */
  @Test
  public void testGetMoodDeltaPositiveWhenRestedNegativeWhenVerySleepy() {
    SleepyBehavior sleepy = new SleepyBehavior();

    // Neutral: 50 - 50 = 0
    assertEquals(0, sleepy.getMoodDelta());

    // Not sleepy at all: 50 - 0 = +50
    sleepy.setLevel(0);
    assertEquals(50, sleepy.getMoodDelta());

    // Extremely sleepy: 50 - 100 = -50
    sleepy.setLevel(100);
    assertEquals(-50, sleepy.getMoodDelta());
  }
}
