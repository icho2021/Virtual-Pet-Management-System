package cat;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Controller for the Swing cat Tamagotchi game.
 *
 * The controller connects the view and the model: it listens to
 * user actions in the view, calls methods on the model, and then
 * asks the view to refresh.
 */
public class CatSwingController {

  private CatModel model;
  private final CatSwingView view;
  private String currentPersonalityName = "BigEater";

  /**
   * Construct the controller and wire all listeners.
   */
  public CatSwingController() {
    this.view = new CatSwingView();
    hookUpListeners();
  }

  private void hookUpListeners() {
    view.addStartListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        handleStart();
      }
    });

    view.addFeedListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        handleFeed();
      }
    });

    view.addPlayListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        handlePlay();
      }
    });

    view.addCleanListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        handleClean();
      }
    });

    view.addSleepListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        handleSleep();
      }
    });

    view.addTickListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        handleTick();
      }
    });

    view.addChangePersonalityListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        handleChangePersonality();
      }
    });

    view.addHealListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        handleHeal();
      }
    });

    view.addResetListener(new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        handleReset();
      }
    });
  }

  // ---------- Handlers for each user action ----------

  private void handleStart() {
    String name = view.getInitialName();
    if (name == null || name.trim().isEmpty()) {
      view.appendMessage("Please enter a cat name to start the game.");
      return;
    }
    name = name.trim();
    currentPersonalityName = view.getInitialPersonality();

    model = new CatModelImpl(name);
    applyCurrentPersonality();

    view.showGameScreen();
    view.resetActionInputs(); // reset input fields to defaults
    view.clearMessages();
    view.appendMessage("A new cat named " + name + " has joined the game.");
    view.setGamePersonalitySelection(currentPersonalityName);
    view.updatePersonalityDescription(currentPersonalityName);
    refreshView("start");
  }

  private void handleFeed() {
    if (!ensureModelStarted()) {
      return;
    }
    int amount = view.getFeedAmount();
    if (amount <= 0) {
      view.appendMessage("Feed amount must be a positive number.");
      return;
    }

    if (!model.isAlive()) {
      view.appendMessage("Your cat is already dead. Actions have no effect.");
      return;
    }

    model.feed(amount);
    view.appendMessage("You fed " + model.getName() + " by " + amount + " units.");
    refreshView("feed");
  }

  private void handlePlay() {
    if (!ensureModelStarted()) {
      return;
    }
    int minutes = view.getPlayMinutes();
    if (minutes <= 0) {
      view.appendMessage("Play minutes must be positive.");
      return;
    }

    if (!model.isAlive()) {
      view.appendMessage("Your cat is already dead. Actions have no effect.");
      return;
    }

    model.play(minutes);
    view.appendMessage("You played with " + model.getName()
        + " for " + minutes + " minutes.");
    refreshView("play");
  }

  private void handleClean() {
    if (!ensureModelStarted()) {
      return;
    }
    int minutes = view.getCleanMinutes();
    if (minutes <= 0) {
      view.appendMessage("Clean minutes must be positive.");
      return;
    }

    if (!model.isAlive()) {
      view.appendMessage("Your cat is already dead. Actions have no effect.");
      return;
    }

    model.clean(minutes);
    view.appendMessage("You cleaned " + model.getName()
        + " for " + minutes + " minutes.");
    refreshView("clean");
  }

  private void handleSleep() {
    if (!ensureModelStarted()) {
      return;
    }
    int minutes = view.getSleepMinutes();
    if (minutes <= 0) {
      view.appendMessage("Sleep minutes must be positive.");
      return;
    }

    if (!model.isAlive()) {
      view.appendMessage("Your cat is already dead. Actions have no effect.");
      return;
    }

    model.sleep(minutes);
    view.appendMessage(model.getName() + " slept for "
        + minutes + " minutes.");
    refreshView("sleep");
  }

  private void handleTick() {
    if (!ensureModelStarted()) {
      return;
    }

    if (!model.isAlive()) {
      view.appendMessage("Your cat is already dead. Time passes, but nothing changes.");
      return;
    }

    model.tick();
    view.appendMessage("Time passes...");
    refreshView("tick");

    if (!model.isAlive()) {
      view.appendMessage("Your cat has died. Game over.");
    }
  }

  private void handleChangePersonality() {
    if (!ensureModelStarted()) {
      return;
    }
    String selected = view.getSelectedGamePersonality();
    if (selected == null) {
      return;
    }
    currentPersonalityName = selected;
    applyCurrentPersonality();
    view.updatePersonalityDescription(currentPersonalityName);
    view.appendMessage("Personality changed to " + currentPersonalityName + ".");
    refreshView("personality");
  }

  /**
   * Heal action: wrap the model's intensive-care logic.
   * Does not directly change needs in the controller.
   */
  private void handleHeal() {
    if (!ensureModelStarted()) {
      return;
    }
    if (!model.isAlive()) {
      view.appendMessage("It is too late. Your cat has already passed away.");
      return;
    }

    if (model instanceof CatModelImpl) {
      ((CatModelImpl) model).heal();
      view.appendMessage("You took " + model.getName()
          + " to the vet. Needs improved and health may recover.");
      refreshView("heal");
    } else {
      view.appendMessage("Heal is not supported for this model.");
    }
  }

  /**
   * Reset the game while keeping the current cat name and personality.
   */
  private void handleReset() {
    if (!ensureModelStarted()) {
      return;
    }
    String name = model.getName();
    model = new CatModelImpl(name);
    applyCurrentPersonality();
    view.setGamePersonalitySelection(currentPersonalityName);
    view.updatePersonalityDescription(currentPersonalityName);
    view.resetActionInputs();
    view.clearMessages();
    view.appendMessage("Game has been reset. " + name + " starts with a fresh state.");
    refreshView("reset");
  }

  // ---------- Helper methods ----------

  private boolean ensureModelStarted() {
    if (model == null) {
      view.appendMessage("Please start the game first.");
      return false;
    }
    return true;
  }

  /**
   * Refresh all parts of the view after a model change.
   */
  private void refreshView(String lastAction) {
    if (model == null) {
      return;
    }

    // Derive high-level health state for status text and pixel cat.
    HealthState healthState;
    if (!model.isAlive()) {
      healthState = HealthState.DEAD;
    } else if (model.isSick()) {
      healthState = HealthState.SICK;
    } else {
      healthState = HealthState.HEALTHY;
    }

    // -------- Status text (NO raw needs here) --------
    StringBuilder sb = new StringBuilder();
    sb.append("Name: ").append(model.getName()).append('\n');
    sb.append("Health: ").append(model.getHealth())
        .append(" (").append(healthState).append(")\n");
    sb.append("Mood: ").append(model.getMood())
        .append(" (score ").append(model.getMoodScore()).append(")\n");
    sb.append("Personality: ").append(currentPersonalityName).append('\n');

    view.setStatusText(sb.toString());

    // -------- Bars show the detailed needs --------
    view.updateBars(
        model.getHungerLevel(),
        model.getSleepyLevel(),
        model.getDirtyLevel(),
        model.getAngryLevel(),
        model.getHealth());

    // -------- Pixel cat animation --------
    view.updatePixelCat(
        model.getMood(),
        healthState,
        model.getHungerLevel(),
        model.getSleepyLevel(),
        model.getDirtyLevel(),
        model.getAngryLevel(),
        currentPersonalityName,
        lastAction);
  }

  /**
   * Apply the current personality to the underlying model by casting
   * to CatModelImpl. This keeps the CatModel interface simple.
   */
  private void applyCurrentPersonality() {
    if (!(model instanceof CatModelImpl)) {
      return;
    }
    CatPersonality personality;
    if ("Playful".equals(currentPersonalityName)) {
      personality = new PlayfulCatPersonality();
    } else if ("Shy".equals(currentPersonalityName)) {
      personality = new ShyCatPersonality();
    } else {
      personality = new BigEaterCatPersonality();
      currentPersonalityName = "BigEater";
    }
    ((CatModelImpl) model).changePersonality(personality);
  }
}
