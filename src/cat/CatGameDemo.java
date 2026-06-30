package cat;

/**
 * Console demo for the cat game model.
 *
 * <p>This demo focuses on showing:</p>
 * <ul>
 *   <li>How different {@link CatPersonality} strategies change the effect
 *       of the same actions.</li>
 *   <li>How switching personalities at runtime changes behaviour.</li>
 *   <li>How different sequences of actions can drive the cat into
 *       different {@link Mood} and {@link HealthState} values.</li>
 * </ul>
 */
public final class CatGameDemo {

  private CatGameDemo() {
    // not instantiated
  }

  /**
   * Entry point for running the console demo.
   *
   * <p>Runs several scenarios to illustrate how personalities, actions,
   * moods and health states interact in the cat model.</p>
   *
   * @param args command-line arguments (unused)
   */
  public static void main(String[] args) {
    System.out.println("====================================");
    System.out.println("   Cat Personality & Mood Demo");
    System.out.println("====================================");
    System.out.println();

    demoComparePersonalitiesFromFreshStart();
    demoSwitchPersonalityMidGame();
    demoDriveToDifferentMoodsAndHealth();

    System.out.println();
    System.out.println("=== Demo finished ===");
  }

  // ============================================================
  // Scenario 1: Compare personalities from a fresh start
  // ============================================================

  /**
   * Compare how different personalities react to the same sequence of actions.
   *
   * <p>For fairness, each personality uses a fresh {@link CatModelImpl}
   * instance starting from the same initial state.</p>
   */
  private static void demoComparePersonalitiesFromFreshStart() {
    System.out.println(">>> Scenario 1: Comparing personalities from a fresh start");
    System.out.println("    (Each personality gets the same actions)");
    System.out.println();

    CatPersonality[] personalities = new CatPersonality[] {
        new BigEaterCatPersonality(),
        new PlayfulCatPersonality(),
        new ShyCatPersonality()
    };
    String[] labels = new String[] {
        "BigEater",
        "Playful",
        "Shy"
    };

    for (int i = 0; i < personalities.length; i++) {
      CatModelImpl cat = new CatModelImpl("Mimi");
      cat.changePersonality(personalities[i]);

      System.out.println("---- Personality: " + labels[i] + " ----");
      System.out.println("Initial status:");
      printStatus(cat);

      System.out.println("Actions: feed(10), play(5), clean(3), sleep(4), tick()");
      cat.feed(10);
      cat.play(5);
      cat.clean(3);
      cat.sleep(4);
      cat.tick(); // let some time pass

      System.out.println("Status after actions under personality " + labels[i] + ":");
      printStatus(cat);
      System.out.println();
    }
  }

  // ============================================================
  // Scenario 2: Switch personality at runtime
  // ============================================================

  /**
   * Show that the same {@link CatModelImpl} instance can switch personalities
   * at runtime, and that the same action afterwards will have a different
   * effect.
   */
  private static void demoSwitchPersonalityMidGame() {
    System.out.println(">>> Scenario 2: Switching personality at runtime");
    System.out.println();

    CatModelImpl cat = new CatModelImpl("Mimi");

    // Start as BigEater
    cat.changePersonality(new BigEaterCatPersonality());
    System.out.println("Start as BigEater:");
    printStatus(cat);

    System.out.println("Apply feed(10) under BigEater:");
    cat.feed(10);
    printStatus(cat);

    // Record hunger after BigEater feed
    final int hungerAfterBigEaterFeed = cat.getHungerLevel();

    // Switch to Shy personality
    System.out.println("Switch personality to Shy at runtime.");
    cat.changePersonality(new ShyCatPersonality());

    System.out.println("Apply feed(10) again under Shy:");
    cat.feed(10);
    printStatus(cat);

    int hungerAfterShyFeed = cat.getHungerLevel();

    System.out.println("Observation:");
    System.out.println("  Hunger after BigEater feed(10) : " + hungerAfterBigEaterFeed);
    System.out.println("  Hunger after Shy feed(10)      : " + hungerAfterShyFeed);
    System.out.println("  (BigEater should reduce hunger more than Shy for the same feed)");
    System.out.println();
  }

  // ============================================================
  // Scenario 3: Drive the cat into different moods & health states
  // ============================================================

  /**
   * Run three small sub-scenarios to show how the cat can end up in
   * different moods and health states.
   *
   * <ul>
   *   <li>HAPPY (well cared for)</li>
   *   <li>ANGRY or SLEEPY (needs not met)</li>
   *   <li>SAD / DEAD (fully neglected)</li>
   * </ul>
   */
  private static void demoDriveToDifferentMoodsAndHealth() {
    System.out.println(">>> Scenario 3: Driving the cat into different moods/health");
    System.out.println();

    demoHappyPlayfulCat();
    demoAngryShyCat();
    demoNeglectedBigEaterCat();
  }

  /**
   * Try to keep a playful cat happy by feeding and playing regularly.
   */
  private static void demoHappyPlayfulCat() {
    System.out.println("---- 3a) Happy Playful cat ----");
    CatModelImpl cat = new CatModelImpl("Lulu");
    cat.changePersonality(new PlayfulCatPersonality());

    System.out.println("Initial status:");
    printStatus(cat);

    System.out.println("We will repeat 5 cycles of: feed(5), play(8), clean(2), sleep(3).");
    for (int i = 1; i <= 5; i++) {
      System.out.println("  Cycle " + i + "...");
      cat.feed(5);
      cat.play(8);
      cat.clean(2);
      cat.sleep(3);
      cat.tick(); // small time step
      printStatus(cat);
    }

    System.out.println("End of happy playful scenario. Final mood: " + cat.getMood());
    System.out.println();
  }

  /**
   * Make a shy cat angry and sleepy by forcing it to play repeatedly.
   */
  private static void demoAngryShyCat() {
    System.out.println("---- 3b) Angry / Sleepy Shy cat ----");
    CatModelImpl cat = new CatModelImpl("Neko");
    cat.changePersonality(new ShyCatPersonality());

    System.out.println("Initial status:");
    printStatus(cat);

    System.out.println("We will force the shy cat to play(5) several times.");
    for (int i = 1; i <= 6; i++) {
      System.out.println("  Forced play round " + i + ": play(5)");
      cat.play(5);
      cat.tick(); // let some time pass
      printStatus(cat);
      if (!cat.isAlive()) {
        break;
      }
    }

    System.out.println("End of shy cat scenario. Final mood: " + cat.getMood());
    System.out.println();
  }

  /**
   * Neglect a big eater cat by only letting time pass, to show sickness
   * and possibly death.
   */
  private static void demoNeglectedBigEaterCat() {
    System.out.println("---- 3c) Neglected BigEater cat (health deterioration) ----");
    CatModelImpl cat = new CatModelImpl("Kuro");
    cat.changePersonality(new BigEaterCatPersonality());

    System.out.println("Initial status:");
    printStatus(cat);

    System.out.println("We will neglect the cat and only call tick() up to 40 times.");
    for (int i = 1; i <= 40; i++) {
      cat.tick();
      if (i % 5 == 0 || !cat.isAlive()) {
        System.out.println("  After " + i + " ticks:");
        printStatus(cat);
      }
      if (!cat.isAlive()) {
        System.out.println("The cat has died due to extreme neglect.");
        break;
      }
    }

    System.out.println("End of neglected big eater scenario. Final mood: " + cat.getMood()
        + ", healthState: " + cat.getHealthState());
    System.out.println();
  }

  // ============================================================
  // Utility printing method
  // ============================================================

  /**
   * Print the main status fields of the cat to the console.
   *
   * @param cat the cat model whose status should be printed
   */
  private static void printStatus(CatModelImpl cat) {
    System.out.println("  Hunger: " + cat.getHungerLevel());
    System.out.println("  Sleepy: " + cat.getSleepyLevel());
    System.out.println("  Dirty : " + cat.getDirtyLevel());
    System.out.println("  Angry : " + cat.getAngryLevel());
    System.out.println("  Mood score: " + cat.getMoodScore()
        + " (" + cat.getMood() + ")");
    System.out.println("  Health: " + cat.getHealth()
        + " (" + cat.getHealthState() + ")");
    System.out.println("  Alive? " + cat.isAlive()
        + ", Sick? " + cat.isSick());
    System.out.println();
  }
}
