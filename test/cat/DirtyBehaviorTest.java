package cat;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Unit tests for the {@link DirtyBehavior} class.
 *
 * <p>This test class exercises all public methods provided by the
 * {@link CatBehavior} interface through the concrete {@link DirtyBehavior}
 * implementation, including:</p>
 * <ul>
 *   <li>Constructors and initial state</li>
 *   <li>Level setters (setLevel, increase, decrease)</li>
 *   <li>State queries (isNeutral, isExtreme)</li>
 *   <li>Mood contribution (getMoodDelta)</li>
 * </ul>
 *
 * <p>Semantic assumptions for dirtiness:</p>
 * <ul>
 *   <li>0   : completely clean</li>
 *   <li>50  : neutral dirtiness level</li>
 *   <li>100 : extremely dirty (extreme state)</li>
 * </ul>
 */
public class DirtyBehaviorTest {

  // ------------------------------------------------------------------
  // 1. Constructors and initial state
  // ------------------------------------------------------------------

  /**
   * Verify that the no-argument constructor initializes the dirtiness behavior to.
   * <ul>
   *   <li>behavior name = "Dirtiness" (or similar)</li>
   *   <li>level = neutral (50)</li>
   *   <li>neutral flag = true</li>
   *   <li>extreme flag = false</li>
   *   <li>mood delta = 0</li>
   * </ul>
   *
   * <p>If you choose a different display name in {@link DirtyBehavior},
   * update the expected string in this test accordingly.</p>
   */
  @Test
  public void testDefaultConstructorInitialState() {
    DirtyBehavior dirty = new DirtyBehavior();

    assertEquals("Dirtiness", dirty.getBehaviorName());
    assertEquals(50, dirty.getLevel());
    assertTrue(dirty.isNeutral());
    assertFalse(dirty.isExtreme());
    assertEquals(0, dirty.getMoodDelta());
  }

  /**
   * Verify that the constructor with a valid initial level inside the
   * [min, max] range stores the given value without clamping.
   */
  @Test
  public void testConstructorWithInitialLevelInsideRange() {
    DirtyBehavior dirty = new DirtyBehavior(80);

    assertEquals("Dirtiness", dirty.getBehaviorName());
    assertEquals(80, dirty.getLevel());
    assertFalse(dirty.isNeutral());
    assertFalse(dirty.isExtreme());
  }

  /**
   * Verify that the constructor clamps initial levels below the minimum
   * into the allowed range, i.e., values lower than 0 become 0.
   */
  @Test
  public void testConstructorClampsInitialLevelBelowMin() {
    DirtyBehavior dirty = new DirtyBehavior(-10);

    assertEquals(0, dirty.getLevel());
    assertFalse(dirty.isNeutral());
    assertFalse(dirty.isExtreme());
  }

  /**
   * Verify that the constructor clamps initial levels above the maximum
   * into the allowed range, i.e., values greater than 150 become 150.
   */
  @Test
  public void testConstructorClampsInitialLevelAboveMax() {
    DirtyBehavior dirty = new DirtyBehavior(999);

    assertEquals(150, dirty.getLevel());
    assertTrue(dirty.isExtreme());
  }

  // ------------------------------------------------------------------
  // 2. setLevel(int)
  // ------------------------------------------------------------------

  /**
   * Verify that {@link DirtyBehavior#setLevel(int)} always clamps the
   * given value into the allowed range [0, 150].
   */
  @Test
  public void testSetLevelClampsToRange() {
    DirtyBehavior dirty = new DirtyBehavior();

    dirty.setLevel(-5);
    assertEquals(0, dirty.getLevel());

    dirty.setLevel(200);
    assertEquals(150, dirty.getLevel());

    dirty.setLevel(80);
    assertEquals(80, dirty.getLevel());
  }

  // ------------------------------------------------------------------
  // 3. increase(int)
  // ------------------------------------------------------------------

  /**
   * Verify that {@link DirtyBehavior#increase(int)} with a positive amount
   * raises the dirtiness level and clamps it at the maximum when necessary.
   */
  @Test
  public void testIncreaseRaisesLevelAndClampsAtMax() {
    DirtyBehavior dirty = new DirtyBehavior(140);

    dirty.increase(5);
    assertEquals(145, dirty.getLevel());

    dirty.increase(20); // 145 + 20 = 165 -> should clamp to 150
    assertEquals(150, dirty.getLevel());
  }

  /**
   * Verify that {@link DirtyBehavior#increase(int)} does nothing when the
   * amount is zero or negative.
   */
  @Test
  public void testIncreaseWithNonPositiveAmountDoesNothing() {
    DirtyBehavior dirty = new DirtyBehavior(60);

    dirty.increase(0);
    assertEquals(60, dirty.getLevel());

    dirty.increase(-10);
    assertEquals(60, dirty.getLevel());
  }

  // ------------------------------------------------------------------
  // 4. decrease(int)
  // ------------------------------------------------------------------

  /**
   * Verify that {@link DirtyBehavior#decrease(int)} with a positive amount
   * decreases the dirtiness level and clamps it at the minimum when necessary.
   */
  @Test
  public void testDecreaseLowersLevelAndClampsAtMin() {
    DirtyBehavior dirty = new DirtyBehavior(10);

    dirty.decrease(3);
    assertEquals(7, dirty.getLevel());

    dirty.decrease(100); // 7 - 100 = -93 -> should clamp to 0
    assertEquals(0, dirty.getLevel());
  }

  /**
   * Verify that {@link DirtyBehavior#decrease(int)} does nothing when the
   * amount is zero or negative.
   */
  @Test
  public void testDecreaseWithNonPositiveAmountDoesNothing() {
    DirtyBehavior dirty = new DirtyBehavior(40);

    dirty.decrease(0);
    assertEquals(40, dirty.getLevel());

    dirty.decrease(-5);
    assertEquals(40, dirty.getLevel());
  }

  // ------------------------------------------------------------------
  // 5. isNeutral()
  // ------------------------------------------------------------------

  /**
   * Verify that {@link DirtyBehavior#isNeutral()} returns true only when
   * the level is exactly equal to the neutral level (50).
   */
  @Test
  public void testIsNeutralOnlyAtExactNeutralLevel() {
    DirtyBehavior dirty = new DirtyBehavior(49);
    assertFalse(dirty.isNeutral());

    dirty.setLevel(50);
    assertTrue(dirty.isNeutral());

    dirty.setLevel(51);
    assertFalse(dirty.isNeutral());
  }

  // ------------------------------------------------------------------
  // 6. isExtreme()
  // ------------------------------------------------------------------

  /**
   * Verify that {@link DirtyBehavior#isExtreme()} returns true when the
   * level is at or above the extreme threshold (100), and false otherwise.
   */
  @Test
  public void testIsExtremeTrueAtOrAboveThreshold() {
    DirtyBehavior dirty = new DirtyBehavior(99);
    assertFalse(dirty.isExtreme());

    dirty.setLevel(100);
    assertTrue(dirty.isExtreme());

    dirty.setLevel(120);
    assertTrue(dirty.isExtreme());
  }

  // ------------------------------------------------------------------
  // 7. getMoodDelta()
  // ------------------------------------------------------------------

  /**
   * Verify that {@link DirtyBehavior#getMoodDelta()} follows the rule:
   * <ul>
   *   <li>neutral level (50) -> delta = 0</li>
   *   <li>very clean (low level)   -> positive delta (good mood)</li>
   *   <li>very dirty (high level)  -> negative delta (bad mood)</li>
   * </ul>
   * This method checks a few representative points based on the formula:
   * {@code moodDelta = NEUTRAL_LEVEL - level}.
   */
  @Test
  public void testGetMoodDeltaPositiveWhenCleanNegativeWhenVeryDirty() {
    DirtyBehavior dirty = new DirtyBehavior();

    // Neutral: 50 - 50 = 0
    assertEquals(0, dirty.getMoodDelta());

    // Very clean: 50 - 0 = +50
    dirty.setLevel(0);
    assertEquals(50, dirty.getMoodDelta());

    // Very dirty: 50 - 100 = -50
    dirty.setLevel(100);
    assertEquals(-50, dirty.getMoodDelta());
  }
}
