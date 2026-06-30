package cat;

/**
 * A shy cat that prefers resting and being left alone.
 *
 * <p>It does not get bored easily when alone, but being forced to play
 * can make it tired and slightly annoyed.</p>
 */
public class ShyCatPersonality implements CatPersonality {
  @Override
  public String getName() {
    return "Shy";
  }

  @Override
  public void onFeed(CatModelImpl cat, int amount) {
    // Eats more slowly: normal hunger reduction.
    cat.changeHungerBy(-amount);

    // Eating can make the cat a little sleepy.
    cat.changeSleepyBy(amount / 2);

    // Feeding does not strongly change mood for this shy cat.
  }

  @Override
  public void onPlay(CatModelImpl cat, int minutes) {
    // Being forced to play is very tiring.
    cat.changeSleepyBy(2 * minutes);

    // And slightly annoying.
    cat.changeAngryBy(minutes);

    // Movement still affects hunger and dirtiness a bit.
    cat.changeHungerBy(minutes / 2);
    cat.changeDirtyBy(minutes / 2);
  }

  @Override
  public void onClean(CatModelImpl cat, int minutes) {
    // Cleaning is effective.
    cat.changeDirtyBy(-3 * minutes);

    // But the process is not very pleasant.
    cat.changeAngryBy(minutes / 2);
  }

  @Override
  public void onSleep(CatModelImpl cat, int minutes) {
    // Sleep is the main recovery method for a shy cat.
    cat.changeSleepyBy(-3 * minutes);

    // Sleeping in a safe space stabilises mood.
    cat.changeAngryBy(-minutes);

    // Sleep also slowly increases hunger.
    cat.changeHungerBy(minutes / 2);
  }
}
