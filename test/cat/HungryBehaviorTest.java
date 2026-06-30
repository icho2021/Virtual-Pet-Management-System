package cat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Unit tests for the {@link HungryBehavior} class.
 *
 * <p>This test class exercises all public methods provided by the
 * {@link CatBehavior} interface through the concrete {@link HungryBehavior}
 * implementation, including:</p>
 * <ul>
 *   <li>Constructors and initial state</li>
 *   <li>Level setters (setLevel, increase, decrease)</li>
 *   <li>State queries (isNeutral, isExtreme)</li>
 *   <li>Mood contribution (getMoodDelta)</li>
 * </ul>
 *
 * <p>Semantic assumptions for hunger:</p>
 * <ul>
 *   <li>0   : not hungry at all</li>
 *   <li>50  : neutral hunger level</li>
 *   <li>100 : extremely hungry (extreme state)</li>
 * </ul>
 */
public class HungryBehaviorTest {

  // ------------------------------------------------------------------
  // 1. Constructors and initial state
  // ------------------------------------------------------------------

  /**
   * Verify that the no-argument constructor initializes the hunger behavior.
   * <ul>
   *   <li>behavior name = "Hunger"</li>
   *   <li>level = neutral (50)</li>
   *   <li>neutral flag = true</li>
   *   <li>extreme flag = false</li>
   *   <li>mood delta = 0</li>
   * </ul>
   */
  @Test
  public void testDefaultConstructorInitialState() {
    HungryBehavior hunger = new HungryBehavior();

    // If you change the display name in HungryBehavior, update this expected value.
    assertEquals("Hunger", hunger.getBehaviorName());
    assertEquals(50, hunger.getLevel());
    assertTrue(hunger.isNeutral());
    assertFalse(hunger.isExtreme());
    assertEquals(0, hunger.getMoodDelta());
  }

  /**
   * Verify that the constructor with a valid initial level inside the
   * [min, max] range stores the given value without clamping.
   */
  @Test
  public void testConstructorWithInitialLevelInsideRange() {
    HungryBehavior hunger = new HungryBehavior(80);

    assertEquals("Hunger", hunger.getBehaviorName());
    assertEquals(80, hunger.getLevel());
    assertFalse(hunger.isNeutral());
    assertFalse(hunger.isExtreme());
  }

  /**
   * Verify that the constructor clamps initial levels below the minimum
   * into the allowed range, i.e., values lower than 0 become 0.
   */
  @Test
  public void testConstructorClampsInitialLevelBelowMin() {
    HungryBehavior hunger = new HungryBehavior(-10);

    assertEquals(0, hunger.getLevel());
    assertFalse(hunger.isNeutral());
    assertFalse(hunger.isExtreme());
  }

  /**
   * Verify that the constructor clamps initial levels above the maximum
   * into the allowed range, i.e., values greater than 150 become 150.
   */
  @Test
  public void testConstructorClampsInitialLevelAboveMax() {
    HungryBehavior hunger = new HungryBehavior(999);

    assertEquals(150, hunger.getLevel());
    assertTrue(hunger.isExtreme());
  }

  /**
   * Verify that {@link HungryBehavior#setLevel(int)} always clamps the
   * given value into the allowed range [0, 150].
   */
  @Test
  public void testSetLevelClampsToRange() {
    HungryBehavior hunger = new HungryBehavior();

    hunger.setLevel(-5);
    assertEquals(0, hunger.getLevel());

    hunger.setLevel(200);
    assertEquals(150, hunger.getLevel());

    hunger.setLevel(80);
    assertEquals(80, hunger.getLevel());
  }

  /**
   * Verify that {@link HungryBehavior#increase(int)} with a positive amount
   * raises the hunger level and clamps it at the maximum when necessary.
   */
  @Test
  public void testIncreaseRaisesLevelAndClampsAtMax() {
    HungryBehavior hunger = new HungryBehavior(140);

    hunger.increase(5);
    assertEquals(145, hunger.getLevel());

    hunger.increase(20); // 145 + 20 = 165 -> should clamp to 150
    assertEquals(150, hunger.getLevel());
  }

  /**
   * Verify that {@link HungryBehavior#increase(int)} does nothing when the
   * amount is zero or negative.
   */
  @Test
  public void testIncreaseWithNonPositiveAmountDoesNothing() {
    HungryBehavior hunger = new HungryBehavior(60);

    hunger.increase(0);
    assertEquals(60, hunger.getLevel());

    hunger.increase(-10);
    assertEquals(60, hunger.getLevel());
  }

  /**
   * Verify that {@link HungryBehavior#decrease(int)} with a positive amount
   * decreases the hunger level and clamps it at the minimum when necessary.
   */
  @Test
  public void testDecreaseLowersLevelAndClampsAtMin() {
    HungryBehavior hunger = new HungryBehavior(10);

    hunger.decrease(3);
    assertEquals(7, hunger.getLevel());

    hunger.decrease(100); // 7 - 100 = -93 -> should clamp to 0
    assertEquals(0, hunger.getLevel());
  }

  /**
   * Verify that {@link HungryBehavior#decrease(int)} does nothing when the
   * amount is zero or negative.
   */
  @Test
  public void testDecreaseWithNonPositiveAmountDoesNothing() {
    HungryBehavior hunger = new HungryBehavior(40);

    hunger.decrease(0);
    assertEquals(40, hunger.getLevel());

    hunger.decrease(-5);
    assertEquals(40, hunger.getLevel());
  }

  /**
   * Verify that {@link HungryBehavior#isNeutral()} returns true only when
   * the level is exactly equal to the neutral level (50).
   */
  @Test
  public void testIsNeutralOnlyAtExactNeutralLevel() {
    HungryBehavior hunger = new HungryBehavior(49);
    assertFalse(hunger.isNeutral());

    hunger.setLevel(50);
    assertTrue(hunger.isNeutral());

    hunger.setLevel(51);
    assertFalse(hunger.isNeutral());
  }

  /**
   * Verify that {@link HungryBehavior#isExtreme()} returns true when the
   * level is at or above the extreme threshold (100), and false otherwise.
   */
  @Test
  public void testIsExtremeTrueAtOrAboveThreshold() {
    HungryBehavior hunger = new HungryBehavior(99);
    assertFalse(hunger.isExtreme());

    hunger.setLevel(100);
    assertTrue(hunger.isExtreme());

    hunger.setLevel(120);
    assertTrue(hunger.isExtreme());
  }

  /**
   * Verify that {@link HungryBehavior#getMoodDelta()} follows the rule:
   * <ul>
   *   <li>neutral level (50) -> delta = 0</li>
   *   <li>low hunger (level close to 0)   -> positive delta (good mood)</li>
   *   <li>high hunger (level high)        -> negative delta (bad mood)</li>
   * </ul>
   * This method checks a few representative points based on the formula:
   * {@code moodDelta = NEUTRAL_LEVEL - level}.
   */
  @Test
  public void testGetMoodDeltaPositiveWhenNotHungryNegativeWhenVeryHungry() {
    HungryBehavior hunger = new HungryBehavior();

    assertEquals(0, hunger.getMoodDelta());

    hunger.setLevel(0);
    assertEquals(50, hunger.getMoodDelta());

    hunger.setLevel(100);
    assertEquals(-50, hunger.getMoodDelta());
  }
}
