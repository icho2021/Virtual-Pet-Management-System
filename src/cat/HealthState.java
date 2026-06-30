package cat;

/**
 * High-level health state of the cat.
 *
 * This is derived from the numeric health value:
 *   HEALTHY : health > SICK_THRESHOLD
 *   SICK    : 0 < health <= SICK_THRESHOLD
 *   DEAD    : health == 0
 */
public enum HealthState {
  HEALTHY,
  SICK,
  DEAD
}
