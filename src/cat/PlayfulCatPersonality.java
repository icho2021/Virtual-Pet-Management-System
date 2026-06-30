package cat;

/**
 * A playful cat that gets bored easily and needs longer play sessions
 * to stay happy.
 *
 * <p>It is very sensitive to the "angry" axis (used here as boredom /
 * social need). Playing for longer strongly improves mood.</p>
 */
public class PlayfulCatPersonality implements CatPersonality {
  @Override
  public String getName() {
    return "Playful";
  }

  @Override
  public void onFeed(CatModelImpl cat, int amount) {
    // Feeding is important but not the main source of happiness.
    cat.changeHungerBy(-2 * amount);

    // Eating only slightly improves mood.
    cat.changeAngryBy(-amount / 4);
  }

  @Override
  public void onPlay(CatModelImpl cat, int minutes) {
    // Core behaviour: long play sessions greatly reduce boredom.
    cat.changeAngryBy(-3 * minutes);

    // Playing makes the cat tired.
    cat.changeSleepyBy(minutes);

    // And also a bit hungry.
    cat.changeHungerBy(minutes);

    // Rolling around adds dirtiness.
    cat.changeDirtyBy(minutes);
  }

  @Override
  public void onClean(CatModelImpl cat, int minutes) {
    // Cleaning is effective.
    cat.changeDirtyBy(-3 * minutes);

    // Being groomed also counts as interaction and improves mood.
    cat.changeAngryBy(-minutes);
  }

  @Override
  public void onSleep(CatModelImpl cat, int minutes) {
    // Sleep mainly restores energy.
    cat.changeSleepyBy(-2 * minutes);

    // Sleeping too long without interaction can feel a bit boring.
    cat.changeAngryBy(minutes / 2);

    // Sleep also slowly increases hunger.
    cat.changeHungerBy(minutes / 2);
  }
}