package cat;

/**
 * A cat that loves eating and feels hungry very easily.
 *
 * <p>It gets hungry quickly when playing or sleeping, and needs
 * frequent or large meals to stay full.</p>
 */
public class BigEaterCatPersonality implements CatPersonality {
  @Override
  public String getName() {
    return "BigEater";
  }

  @Override
  public void onFeed(CatModelImpl cat, int amount) {
    // Eats a lot: feeding strongly reduces hunger.
    cat.changeHungerBy(-3 * amount);

    // A full cat is calmer.
    cat.changeAngryBy(-amount);

    // Eating can make the cat slightly dirty.
    cat.changeDirtyBy(amount / 2);
  }

  @Override
  public void onPlay(CatModelImpl cat, int minutes) {
    // Very energetic: playing makes this cat hungry quickly.
    cat.changeHungerBy(2 * minutes);

    // Playing causes some tiredness.
    cat.changeSleepyBy(minutes);

    // Playing also improves mood a bit.
    cat.changeAngryBy(-minutes);

    // Running around adds a bit of dirtiness.
    cat.changeDirtyBy(minutes / 2);
  }

  @Override
  public void onClean(CatModelImpl cat, int minutes) {
    // Cleaning is effective.
    cat.changeDirtyBy(-3 * minutes);

    // Being taken care of slightly improves mood.
    cat.changeAngryBy(-minutes / 2);
  }

  @Override
  public void onSleep(CatModelImpl cat, int minutes) {
    // Sleep restores energy moderately.
    cat.changeSleepyBy(-2 * minutes);

    // Big eater gets hungry quickly even while sleeping.
    cat.changeHungerBy(minutes);
  }
}
