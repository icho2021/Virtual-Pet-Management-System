package cat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Unit tests for the {@link AngryBehavior} class.
 *
 * <p>This test class exercises all public methods provided by the
 * {@link CatBehavior} interface through the concrete {@link AngryBehavior}
 * implementation, including:</p>
 * <ul>
 *   <li>Constructors and initial state</li>
 *   <li>Level setters (setLevel, increase, decrease)</li>
 *   <li>State queries (isNeutral, isExtreme)</li>
 *   <li>Mood contribution (getMoodDelta)</li>
 * </ul>
 */
public class AngryBehaviorTest {

  // ------------------------------------------------------------------
  // 1. Constructors and initial state
  // ------------------------------------------------------------------

  /**
   * Verify that the no-argument constructor initializes the behavior to.
   * <ul>
   *   <li>name = "Anger"</li>
   *   <li>level = neutral (50)</li>
   *   <li>neutral flag = true</li>
   *   <li>extreme flag = false</li>
   *   <li>mood delta = 0</li>
   * </ul>
   */
  @Test
  public void testDefaultConstructorInitialState() {
    AngryBehavior anger = new AngryBehavior();

    assertEquals("Anger", anger.getBehaviorName());
    assertEquals(50, anger.getLevel());
    assertTrue(anger.isNeutral());
    assertFalse(anger.isExtreme());
    assertEquals(0, anger.getMoodDelta());
  }

  /**
   * Verify that the constructor with a valid initial level inside the
   * [min, max] range stores the given value without clamping.
   */
  @Test
  public void testConstructorWithInitialLevelInsideRange() {
    AngryBehavior anger = new AngryBehavior(80);

    assertEquals("Anger", anger.getBehaviorName());
    assertEquals(80, anger.getLevel());
    assertFalse(anger.isNeutral());
    assertFalse(anger.isExtreme());
  }

  /**
   * Verify that the constructor clamps initial levels below the minimum
   * into the allowed range, i.e., values lower than 0 become 0.
   */
  @Test
  public void testConstructorClampsInitialLevelBelowMin() {
    AngryBehavior anger = new AngryBehavior(-10);

    assertEquals(0, anger.getLevel());
    assertFalse(anger.isNeutral());
    assertFalse(anger.isExtreme());
  }

  /**
   * Verify that the constructor clamps initial levels above the maximum
   * into the allowed range, i.e., values greater than 150 become 150.
   */
  @Test
  public void testConstructorClampsInitialLevelAboveMax() {
    AngryBehavior anger = new AngryBehavior(999);

    assertEquals(150, anger.getLevel());
    assertTrue(anger.isExtreme());
  }

  // ------------------------------------------------------------------
  // 2. setLevel(int)
  // ------------------------------------------------------------------

  /**
   * Verify that {@link AngryBehavior#setLevel(int)} always clamps the
   * given value into the allowed range [0, 150].
   */
  @Test
  public void testSetLevelClampsToRange() {
    AngryBehavior anger = new AngryBehavior();

    anger.setLevel(-5);
    assertEquals(0, anger.getLevel());

    anger.setLevel(200);
    assertEquals(150, anger.getLevel());

    anger.setLevel(80);
    assertEquals(80, anger.getLevel());
  }

  // ------------------------------------------------------------------
  // 3. increase(int)
  // ------------------------------------------------------------------

  /**
   * Verify that {@link AngryBehavior#increase(int)} with a positive amount
   * raises the level and clamps it at the maximum when necessary.
   */
  @Test
  public void testIncreaseRaisesLevelAndClampsAtMax() {
    AngryBehavior anger = new AngryBehavior(140);

    anger.increase(5);
    assertEquals(145, anger.getLevel());

    anger.increase(20); // 145 + 20 = 165 -> should clamp to 150
    assertEquals(150, anger.getLevel());
  }

  /**
   * Verify that {@link AngryBehavior#increase(int)} does nothing when the
   * amount is zero or negative.
   */
  @Test
  public void testIncreaseWithNonPositiveAmountDoesNothing() {
    AngryBehavior anger = new AngryBehavior(60);

    anger.increase(0);
    assertEquals(60, anger.getLevel());

    anger.increase(-10);
    assertEquals(60, anger.getLevel());
  }

  // ------------------------------------------------------------------
  // 4. decrease(int)
  // ------------------------------------------------------------------

  /**
   * Verify that {@link AngryBehavior#decrease(int)} with a positive amount
   * decreases the level and clamps it at the minimum when necessary.
   */
  @Test
  public void testDecreaseLowersLevelAndClampsAtMin() {
    AngryBehavior anger = new AngryBehavior(10);

    anger.decrease(3);
    assertEquals(7, anger.getLevel());

    anger.decrease(100); // 7 - 100 = -93 -> should clamp to 0
    assertEquals(0, anger.getLevel());
  }

  /**
   * Verify that {@link AngryBehavior#decrease(int)} does nothing when the
   * amount is zero or negative.
   */
  @Test
  public void testDecreaseWithNonPositiveAmountDoesNothing() {
    AngryBehavior anger = new AngryBehavior(40);

    anger.decrease(0);
    assertEquals(40, anger.getLevel());

    anger.decrease(-5);
    assertEquals(40, anger.getLevel());
  }

  // ------------------------------------------------------------------
  // 5. isNeutral()
  // ------------------------------------------------------------------

  /**
   * Verify that {@link AngryBehavior#isNeutral()} returns true only when
   * the level is exactly equal to the neutral level (50).
   */
  @Test
  public void testIsNeutralOnlyAtExactNeutralLevel() {
    AngryBehavior anger = new AngryBehavior(49);
    assertFalse(anger.isNeutral());

    anger.setLevel(50);
    assertTrue(anger.isNeutral());

    anger.setLevel(51);
    assertFalse(anger.isNeutral());
  }

  // ------------------------------------------------------------------
  // 6. isExtreme()
  // ------------------------------------------------------------------

  /**
   * Verify that {@link AngryBehavior#isExtreme()} returns true when the
   * level is at or above the extreme threshold (100), and false otherwise.
   */
  @Test
  public void testIsExtremeTrueAtOrAboveThreshold() {
    AngryBehavior anger = new AngryBehavior(99);
    assertFalse(anger.isExtreme());

    anger.setLevel(100);
    assertTrue(anger.isExtreme());

    anger.setLevel(120);
    assertTrue(anger.isExtreme());
  }

  // ------------------------------------------------------------------
  // 7. getMoodDelta()
  // ------------------------------------------------------------------

  /**
   * Verify that {@link AngryBehavior#getMoodDelta()} follows the rule:
   * <ul>
   *   <li>neutral level (50) -> delta = 0</li>
   *   <li>calm (low level)   -> positive delta</li>
   *   <li>angry (high level) -> negative delta</li>
   * </ul>
   * This method checks a few representative points.
   */
  @Test
  public void testGetMoodDeltaPositiveWhenCalmNegativeWhenAngry() {
    AngryBehavior anger = new AngryBehavior();

    // Neutral: 50 - 50 = 0
    assertEquals(0, anger.getMoodDelta());

    // Very calm: 50 - 0 = +50
    anger.setLevel(0);
    assertEquals(50, anger.getMoodDelta());

    // Very angry: 50 - 100 = -50
    anger.setLevel(100);
    assertEquals(-50, anger.getMoodDelta());
  }
}
