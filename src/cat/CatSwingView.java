package cat;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.awt.geom.QuadCurve2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.TitledBorder;

/**
 * Swing-based view for the cat Tamagotchi game.
 *
 * <p>The view is responsible only for GUI widgets. It does not know any game rules.
 * All logic is done in the controller and the model.
 */
public class CatSwingView {

  private final JFrame frame;
  private final CardLayout cardLayout;
  private final JPanel rootPanel;

  // Start screen components
  private final JTextField nameField;
  private final JComboBox<String> startPersonalityCombo;
  private final JButton startButton;

  // Game screen components
  private final JTextArea statusArea;

  private final JTextField feedField;
  private final JTextField playField;
  private final JTextField cleanField;
  private final JTextField sleepField;

  private final JButton feedButton;
  private final JButton playButton;
  private final JButton cleanButton;
  private final JButton sleepButton;

  private final JButton tickButton;
  private final JComboBox<String> gamePersonalityCombo;
  private final JButton changePersonalityButton;
  private final JButton healButton;
  private final JButton resetButton;

  private final JTextArea messagesArea;
  private final JTextArea personalityDescriptionArea;

  private final JProgressBar hungerBar;
  private final JProgressBar sleepyBar;
  private final JProgressBar dirtyBar;
  private final JProgressBar angryBar;
  private final JProgressBar healthBar;

  private final PixelCatPanel pixelCatPanel;

  /**
   * Create the view and build all Swing components.
   */
  public CatSwingView() {
    frame = new JFrame("Cat Tamagotchi Game");
    frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

    cardLayout = new CardLayout();
    rootPanel = new JPanel(cardLayout);

    // -----------------------
    // Start screen
    // -----------------------
    JPanel startPanel = new JPanel(new GridBagLayout());
    startPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

    GridBagConstraints gc = new GridBagConstraints();
    gc.gridx = 0;
    gc.gridy = 0;
    gc.insets = new Insets(10, 10, 10, 10);
    gc.anchor = GridBagConstraints.WEST;

    JLabel titleLabel = createLabel("Start Your Cat", true);
    gc.gridwidth = 2;
    startPanel.add(titleLabel, gc);

    gc.gridy++;
    gc.gridwidth = 1;
    JLabel nameLabel = createLabel("Cat name:", false);
    startPanel.add(nameLabel, gc);

    gc.gridx = 1;
    nameField = new JTextField(15);
    nameField.setForeground(Color.BLACK);
    startPanel.add(nameField, gc);

    gc.gridx = 0;
    gc.gridy++;
    JLabel personalityLabel = createLabel("Personality:", false);
    startPanel.add(personalityLabel, gc);

    gc.gridx = 1;
    String[] personalities = new String[] {"BigEater", "Playful", "Shy"};
    startPersonalityCombo = new JComboBox<>(personalities);
    startPersonalityCombo.setForeground(Color.BLACK);
    startPanel.add(startPersonalityCombo, gc);

    gc.gridx = 0;
    gc.gridy++;
    gc.gridwidth = 2;
    gc.anchor = GridBagConstraints.CENTER;
    startButton = new JButton("Start Game");
    startButton.setForeground(Color.BLACK);
    startPanel.add(startButton, gc);

    // -----------------------
    // Game screen
    // -----------------------
    JPanel gamePanel = new JPanel(new BorderLayout(10, 10));
    gamePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    // Top: status + pixel cat
    final JPanel topPanel = new JPanel(new BorderLayout(10, 10));

    // status text area
    statusArea = new JTextArea(6, 30);
    statusArea.setEditable(false);
    statusArea.setForeground(Color.BLACK);
    statusArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

    // needs & health bars
    final JPanel needsPanel = new JPanel(new GridBagLayout());
    GridBagConstraints nc = new GridBagConstraints();
    nc.gridx = 0;
    nc.gridy = 0;
    nc.insets = new Insets(4, 4, 4, 4);
    nc.anchor = GridBagConstraints.WEST;

    hungerBar = createLabeledBar("Hunger", needsPanel, nc);
    sleepyBar = createLabeledBar("Sleepiness", needsPanel, nc);
    dirtyBar = createLabeledBar("Dirtiness", needsPanel, nc);
    angryBar = createLabeledBar("Anger", needsPanel, nc);
    healthBar = createLabeledBar("Health", needsPanel, nc);

    // merge status + bars
    JPanel statusPanel = new JPanel(new BorderLayout(5, 5));
    statusPanel.setBorder(createTitledBorder("Cat Status"));
    statusPanel.add(statusArea, BorderLayout.CENTER);
    statusPanel.add(needsPanel, BorderLayout.SOUTH);

    topPanel.add(statusPanel, BorderLayout.CENTER);

    // Pixel cat on the right
    pixelCatPanel = new PixelCatPanel();
    pixelCatPanel.setPreferredSize(new Dimension(260, 260));
    pixelCatPanel.setBorder(createTitledBorder("Cat"));
    topPanel.add(pixelCatPanel, BorderLayout.EAST);

    gamePanel.add(topPanel, BorderLayout.NORTH);

    // Actions panel
    JPanel actionsPanel = new JPanel();
    actionsPanel.setBorder(createTitledBorder("Actions"));
    actionsPanel.setLayout(new java.awt.GridLayout(4, 1, 4, 4));

    feedField = new JTextField("10", 5);
    playField = new JTextField("10", 5);
    cleanField = new JTextField("10", 5);
    sleepField = new JTextField("10", 5);
    feedField.setForeground(Color.BLACK);
    playField.setForeground(Color.BLACK);
    cleanField.setForeground(Color.BLACK);
    sleepField.setForeground(Color.BLACK);

    feedButton = new JButton("Feed");
    playButton = new JButton("Play");
    cleanButton = new JButton("Clean");
    sleepButton = new JButton("Sleep");
    feedButton.setForeground(Color.BLACK);
    playButton.setForeground(Color.BLACK);
    cleanButton.setForeground(Color.BLACK);
    sleepButton.setForeground(Color.BLACK);

    addActionRow(actionsPanel, "Feed amount:", feedField, feedButton);
    addActionRow(actionsPanel, "Play minutes:", playField, playButton);
    addActionRow(actionsPanel, "Clean minutes:", cleanField, cleanButton);
    addActionRow(actionsPanel, "Sleep minutes:", sleepField, sleepButton);

    gamePanel.add(actionsPanel, BorderLayout.CENTER);

    // Time & personality panel
    JPanel timePersonalityPanel = new JPanel();
    timePersonalityPanel.setBorder(createTitledBorder("Time & Personality"));

    tickButton = new JButton("Tick");
    tickButton.setForeground(Color.BLACK);

    gamePersonalityCombo = new JComboBox<>(personalities);
    gamePersonalityCombo.setForeground(Color.BLACK);

    changePersonalityButton = new JButton("Change Personality");
    changePersonalityButton.setForeground(Color.BLACK);

    healButton = new JButton("Heal");
    healButton.setForeground(Color.BLACK);

    resetButton = new JButton("Reset Game");
    resetButton.setForeground(Color.BLACK);

    timePersonalityPanel.add(tickButton);
    timePersonalityPanel.add(new JLabel("Personality:"));
    timePersonalityPanel.add(gamePersonalityCombo);
    timePersonalityPanel.add(changePersonalityButton);
    timePersonalityPanel.add(healButton);
    timePersonalityPanel.add(resetButton);

    // Personality description
    personalityDescriptionArea = new JTextArea(4, 60);
    personalityDescriptionArea.setEditable(false);
    personalityDescriptionArea.setForeground(Color.BLACK);
    personalityDescriptionArea.setLineWrap(true);
    personalityDescriptionArea.setWrapStyleWord(true);
    personalityDescriptionArea.setBorder(createTitledBorder("Personality Details"));

    // Messages area
    messagesArea = new JTextArea(6, 60);
    messagesArea.setEditable(false);
    messagesArea.setForeground(Color.BLACK);
    messagesArea.setLineWrap(true);
    messagesArea.setWrapStyleWord(true);
    JScrollPane scrollPane = new JScrollPane(messagesArea);
    scrollPane.setBorder(createTitledBorder("Messages"));

    JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
    bottomPanel.add(timePersonalityPanel, BorderLayout.NORTH);
    bottomPanel.add(personalityDescriptionArea, BorderLayout.CENTER);
    bottomPanel.add(scrollPane, BorderLayout.SOUTH);

    gamePanel.add(bottomPanel, BorderLayout.SOUTH);

    // Assemble root
    rootPanel.add(startPanel, "start");
    rootPanel.add(gamePanel, "game");

    frame.getContentPane().add(rootPanel);
    frame.pack();
    frame.setLocationRelativeTo(null);
    frame.setVisible(true);

    showStartScreen();
  }

  // ---------- Helper widget creation ----------

  /**
   * Create a label with consistent styling.
   *
   * @param text   the label text
   * @param isTitle whether this label is a title-style label
   * @return the created label
   */
  private JLabel createLabel(String text, boolean isTitle) {
    JLabel label = new JLabel(text);
    label.setForeground(Color.BLACK);
    if (isTitle) {
      label.setFont(label.getFont().deriveFont(Font.BOLD, 18f));
    }
    return label;
  }

  /**
   * Create a titled border with consistent title color.
   *
   * @param title the title text
   * @return the titled border
   */
  private TitledBorder createTitledBorder(String title) {
    TitledBorder border = BorderFactory.createTitledBorder(title);
    border.setTitleColor(Color.BLACK);
    return border;
  }

  /**
   * Create a labeled progress bar and add it into the given panel using the supplied
   * GridBagConstraints, advancing the {@code.gridy} of the constraints.
   *
   * @param labelText label text for the bar
   * @param panel     panel to which label and bar are added
   * @param nc        constraints used for placement (mutated)
   * @return the created progress bar
   */
  private JProgressBar createLabeledBar(String labelText, JPanel panel, GridBagConstraints nc) {
    JLabel label = createLabel(labelText + ":", false);
    nc.gridx = 0;
    nc.weightx = 0.0;
    panel.add(label, nc);

    JProgressBar bar = new JProgressBar(0, 150);
    if ("Health".equals(labelText)) {
      bar.setMaximum(100);
    }
    bar.setPreferredSize(new Dimension(200, 16));
    bar.setForeground(Color.BLACK);
    bar.setStringPainted(true);
    bar.setString("0");

    nc.gridx = 1;
    nc.weightx = 1.0;
    nc.fill = GridBagConstraints.HORIZONTAL;
    panel.add(bar, nc);

    nc.gridy++;
    return bar;
  }

  /**
   * Add one row of label + text field + button to an actions panel.
   *
   * @param panel     the parent panel
   * @param labelText label text
   * @param field     user input field
   * @param button    action button
   */
  private void addActionRow(JPanel panel, String labelText,
                            JTextField field, JButton button) {
    JPanel row = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
    JLabel label = createLabel(labelText, false);
    row.add(label);
    row.add(field);
    row.add(button);
    panel.add(row);
  }

  // ---------- Public API used by the controller ----------

  /**
   * Show the start screen card.
   */
  public void showStartScreen() {
    cardLayout.show(rootPanel, "start");
  }

  /**
   * Show the main game screen card.
   */
  public void showGameScreen() {
    cardLayout.show(rootPanel, "game");
  }

  /**
   * Get the initial cat name entered by the user.
   *
   * @return trimmed cat name string
   */
  public String getInitialName() {
    return nameField.getText().trim();
  }

  /**
   * Get the initial personality selection for starting the game.
   *
   * @return the selected personality name
   */
  public String getInitialPersonality() {
    return (String) startPersonalityCombo.getSelectedItem();
  }

  /**
   * Get the personality selected in the game screen combo box.
   *
   * @return the personality name currently selected for in-game changes
   */
  public String getSelectedGamePersonality() {
    return (String) gamePersonalityCombo.getSelectedItem();
  }

  /**
   * Set the selection in the game personality combo box.
   *
   * @param personalityName the personality name to select
   */
  public void setGamePersonalitySelection(String personalityName) {
    gamePersonalityCombo.setSelectedItem(personalityName);
  }

  /**
   * Get the feed amount entered by the user.
   *
   * @return non-negative integer amount, or 0 if invalid
   */
  public int getFeedAmount() {
    return parseIntOrZero(feedField.getText());
  }

  /**
   * Get the play minutes entered by the user.
   *
   * @return non-negative minutes, or 0 if invalid
   */
  public int getPlayMinutes() {
    return parseIntOrZero(playField.getText());
  }

  /**
   * Get the clean minutes entered by the user.
   *
   * @return non-negative minutes, or 0 if invalid
   */
  public int getCleanMinutes() {
    return parseIntOrZero(cleanField.getText());
  }

  /**
   * Get the sleep minutes entered by the user.
   *
   * @return non-negative minutes, or 0 if invalid
   */
  public int getSleepMinutes() {
    return parseIntOrZero(sleepField.getText());
  }

  /**
   * Parse an integer from the given text, returning zero on error or negative values.
   *
   * @param text the textual representation of an integer
   * @return non-negative integer, or zero on invalid input
   */
  private int parseIntOrZero(String text) {
    try {
      int value = Integer.parseInt(text.trim());
      if (value < 0) {
        return 0;
      }
      return value;
    } catch (NumberFormatException e) {
      return 0;
    }
  }

  /**
   * Reset all action input fields to reasonable default values.
   * Used when starting or resetting the game.
   */
  public void resetActionInputs() {
    feedField.setText("10");
    playField.setText("10");
    cleanField.setText("10");
    sleepField.setText("10");
  }

  /**
   * Set the status text describing the current cat state.
   *
   * @param text multi-line status description
   */
  public void setStatusText(String text) {
    statusArea.setText(text);
  }

  /**
   * Update all need / health progress bars.
   *
   * @param hunger hunger level
   * @param sleepy sleepiness level
   * @param dirty  dirtiness level
   * @param angry  anger level
   * @param health health value in [0, 100]
   */
  public void updateBars(int hunger, int sleepy, int dirty, int angry, int health) {
    hungerBar.setMaximum(150);
    sleepyBar.setMaximum(150);
    dirtyBar.setMaximum(150);
    angryBar.setMaximum(150);
    healthBar.setMaximum(100);

    hungerBar.setValue(hunger);
    sleepyBar.setValue(sleepy);
    dirtyBar.setValue(dirty);
    angryBar.setValue(angry);
    healthBar.setValue(health);

    hungerBar.setString(String.valueOf(hunger));
    sleepyBar.setString(String.valueOf(sleepy));
    dirtyBar.setString(String.valueOf(dirty));
    angryBar.setString(String.valueOf(angry));
    healthBar.setString(String.valueOf(health));
  }

  /**
   * Update the pixel cat panel based on the current model state.
   *
   * @param mood         cat mood
   * @param healthState  health state
   * @param hunger       hunger level
   * @param sleepy       sleepiness level
   * @param dirty        dirtiness level
   * @param angry        anger level
   * @param personality  personality name
   * @param lastAction   last action applied to the cat
   */
  public void updatePixelCat(Mood mood,
                             HealthState healthState,
                             int hunger,
                             int sleepy,
                             int dirty,
                             int angry,
                             String personality,
                             String lastAction) {
    pixelCatPanel.setState(mood, healthState, hunger, sleepy, dirty, angry,
        personality, lastAction);
  }

  /**
   * Update the personality description text area for the given personality.
   *
   * @param personalityName the personality name to describe
   */
  public void updatePersonalityDescription(String personalityName) {
    StringBuilder sb = new StringBuilder();
    if ("BigEater".equals(personalityName)) {
      sb.append("Current personality: BigEater (Pear Tabby Cat)\n");
      sb.append("- Gets hungry faster than other cats.\n");
      sb.append("- Feeding is very effective but needs frequent meals.\n");
      sb.append("- Long play sessions consume a lot of energy and hunger.\n");
    } else if ("Playful".equals(personalityName)) {
      sb.append("Current personality: Playful (Orange Tabby Cat)\n");
      sb.append("- Anger/boredom rises quickly if you do not play.\n");
      sb.append("- Long play sessions greatly improve mood.\n");
      sb.append("- Sleeping too long can make it bored again.\n");
    } else if ("Shy".equals(personalityName)) {
      sb.append("Current personality: Shy (Cow Cat)\n");
      sb.append("- Does not need a lot of play to stay calm.\n");
      sb.append("- Enjoys quiet time and sleep; too much play may increase anger.\n");
      sb.append("- Sleeping and gentle care keep this cat happy.\n");
    } else {
      sb.append("Current personality: ").append(personalityName).append("\n");
    }
    personalityDescriptionArea.setText(sb.toString());
  }

  /**
   * Append a message to the messages text area and scroll to the bottom.
   *
   * @param message message line to append
   */
  public void appendMessage(String message) {
    messagesArea.append(message + "\n");
    messagesArea.setCaretPosition(messagesArea.getDocument().getLength());
  }

  /**
   * Clear all messages from the messages text area.
   */
  public void clearMessages() {
    messagesArea.setText("");
  }

  /**
   * Add an ActionListener for the start button on the start screen.
   *
   * @param listener the listener to add
   */
  public void addStartListener(ActionListener listener) {
    startButton.addActionListener(listener);
  }

  /**
   * Add an ActionListener for the feed button.
   *
   * @param listener the listener to add
   */
  public void addFeedListener(ActionListener listener) {
    feedButton.addActionListener(listener);
  }

  /**
   * Add an ActionListener for the play button.
   *
   * @param listener the listener to add
   */
  public void addPlayListener(ActionListener listener) {
    playButton.addActionListener(listener);
  }

  /**
   * Add an ActionListener for the clean button.
   *
   * @param listener the listener to add
   */
  public void addCleanListener(ActionListener listener) {
    cleanButton.addActionListener(listener);
  }

  /**
   * Add an ActionListener for the sleep button.
   *
   * @param listener the listener to add
   */
  public void addSleepListener(ActionListener listener) {
    sleepButton.addActionListener(listener);
  }

  /**
   * Add an ActionListener for the tick button (advance time).
   *
   * @param listener the listener to add
   */
  public void addTickListener(ActionListener listener) {
    tickButton.addActionListener(listener);
  }

  /**
   * Add an ActionListener for the change-personality button.
   *
   * @param listener the listener to add
   */
  public void addChangePersonalityListener(ActionListener listener) {
    changePersonalityButton.addActionListener(listener);
  }

  /**
   * Add an ActionListener for the heal button.
   *
   * @param listener the listener to add
   */
  public void addHealListener(ActionListener listener) {
    healButton.addActionListener(listener);
  }

  /**
   * Add an ActionListener for the reset-game button.
   *
   * @param listener the listener to add
   */
  public void addResetListener(ActionListener listener) {
    resetButton.addActionListener(listener);
  }

  // ---------- Inner class: tiny pixel cat drawing ----------

  /**
   * Small custom panel that paints a pixel-style cat.
   *
   * <p>The cat's color is driven by personality, and its expression is driven
   * by mood + health + last action.
   */
  private static class PixelCatPanel extends JPanel {

    private Mood mood = Mood.BORED;
    private HealthState healthState = HealthState.HEALTHY;
    private int hunger;
    private int sleepy;
    private int dirty;
    private int angry;
    private String personalityName = "BigEater";
    private String lastAction = "start";

    PixelCatPanel() {
      setPreferredSize(new Dimension(260, 260));
      setBackground(new Color(248, 248, 255));
    }

    void setState(Mood mood,
                  HealthState healthState,
                  int hunger,
                  int sleepy,
                  int dirty,
                  int angry,
                  String personalityName,
                  String lastAction) {

      this.mood = (mood == null) ? Mood.BORED : mood;
      this.healthState = (healthState == null) ? HealthState.HEALTHY : healthState;
      this.hunger = hunger;
      this.sleepy = sleepy;
      this.dirty = dirty;
      this.angry = angry;
      if (personalityName != null) {
        this.personalityName = personalityName;
      }
      if (lastAction != null) {
        this.lastAction = lastAction;
      }
      repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
      super.paintComponent(g);
      Graphics2D g2 = (Graphics2D) g.create();
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
          RenderingHints.VALUE_ANTIALIAS_ON);

      int w = getWidth();
      int h = getHeight();

      // ---------- background ----------
      g2.setColor(getBackground());
      g2.fillRect(0, 0, w, h);

      // soft floor
      g2.setColor(new Color(235, 235, 245));
      g2.fillRoundRect(20, h - 60, w - 40, 40, 20, 20);

      boolean dead = (healthState == HealthState.DEAD);
      boolean sick = (healthState == HealthState.SICK);

      // ---------- choose body color by personality / health ----------
      Color body;
      Color stripeColor = null;
      boolean shyCowCat = false;

      if (dead) {
        body = new Color(140, 140, 140);
      } else if (sick) {
        // sick: overall green cat with sick spots
        body = new Color(176, 220, 170);
      } else if ("Playful".equalsIgnoreCase(personalityName)) {
        // orange tabby with stripes
        body = new Color(245, 180, 90);
        stripeColor = body.darker();
      } else if ("Shy".equalsIgnoreCase(personalityName)) {
        // cow cat: black base + white face + white chest
        body = new Color(20, 20, 25);
        shyCowCat = true;
      } else {
        // BigEater: pear-tabby, brown with darker stripes
        body = new Color(193, 146, 95);
        stripeColor = new Color(155, 112, 70);
      }

      // ---------- base geometry ----------
      int bodyWidth = Math.min(w, h) * 2 / 5;
      int bodyHeight = bodyWidth;
      int bodyX = w / 2 - bodyWidth / 2;
      int bodyY = h / 2 - bodyHeight / 2 + 20;

      int headSize = bodyWidth * 3 / 4;
      final int headX = w / 2 - headSize / 2;
      final int headY = bodyY - headSize + 10;

      // ---------- tail: S-shaped curve ----------
      g2.setStroke(new BasicStroke(bodyWidth / 8.0f,
          BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
      g2.setColor(body.darker());
      int tailBaseX = bodyX + bodyWidth;
      int tailBaseY = bodyY + bodyHeight / 2;
      int tailLen = bodyHeight; // length of tail

      QuadCurve2D.Float c1 = new QuadCurve2D.Float(
          tailBaseX, tailBaseY,
          tailBaseX + tailLen / 3.0f, tailBaseY - tailLen / 1.8f,
          tailBaseX + tailLen * 2 / 3.0f, tailBaseY - tailLen / 3.0f);

      QuadCurve2D.Float c2 = new QuadCurve2D.Float(
          tailBaseX + tailLen * 2 / 3.0f, tailBaseY - tailLen / 3.0f,
          tailBaseX + tailLen, tailBaseY + tailLen / 6.0f,
          tailBaseX + tailLen * 1.1f, tailBaseY - tailLen / 4.0f);

      g2.draw(c1);
      g2.draw(c2);

      g2.setStroke(new BasicStroke(1.0f));

      // ---------- body ----------
      g2.setColor(body);
      g2.fillRoundRect(bodyX, bodyY, bodyWidth, bodyHeight,
          bodyWidth / 2, bodyHeight / 2);

      // stripes (for BigEater + Playful, when not sick or dead)
      if (!dead && !sick && stripeColor != null) {
        g2.setColor(stripeColor);
        int stripeH = bodyHeight / 9;
        g2.fillRoundRect(bodyX + bodyWidth / 5, bodyY + stripeH,
            bodyWidth / 2, stripeH, 8, 8);
        g2.fillRoundRect(bodyX + bodyWidth / 3, bodyY + 3 * stripeH,
            bodyWidth / 2, stripeH, 8, 8);
        g2.fillRoundRect(bodyX + bodyWidth / 4, bodyY + 5 * stripeH,
            bodyWidth / 2, stripeH, 8, 8);
      }

      // sick spots
      if (!dead && sick) {
        Color sickSpot = new Color(120, 170, 120);
        g2.setColor(sickSpot);
        g2.fillOval(bodyX + bodyWidth / 5, bodyY + bodyHeight / 5,
            bodyWidth / 4, bodyHeight / 4);
        g2.fillOval(bodyX + bodyWidth / 2, bodyY + bodyHeight / 2,
            bodyWidth / 3, bodyHeight / 3);
      }

      // ---------- paws ----------
      g2.setColor(body.darker());
      int pawSize = bodyWidth / 5;
      int pawY = bodyY + bodyHeight - pawSize / 2;
      int leftPawX = bodyX + bodyWidth / 5;
      int rightPawX = bodyX + bodyWidth - bodyWidth / 5 - pawSize;
      int backPawOffset = pawSize / 3;

      g2.fillOval(leftPawX, pawY, pawSize, pawSize);
      g2.fillOval(rightPawX, pawY, pawSize, pawSize);
      g2.fillOval(leftPawX + backPawOffset, pawY - backPawOffset, pawSize, pawSize);
      g2.fillOval(rightPawX - backPawOffset, pawY - backPawOffset, pawSize, pawSize);

      // ---------- head ----------
      g2.setColor(body);
      g2.fillOval(headX, headY, headSize, headSize);

      // ears with slightly more spacing, placed more to the sides
      Polygon leftEar = new Polygon();
      leftEar.addPoint(headX + headSize / 8, headY + headSize / 3);
      leftEar.addPoint(headX + headSize / 4, headY - headSize / 6);
      leftEar.addPoint(headX + headSize / 2 - headSize / 6, headY + headSize / 4);

      Polygon rightEar = new Polygon();
      rightEar.addPoint(headX + headSize - headSize / 8, headY + headSize / 3);
      rightEar.addPoint(headX + headSize - headSize / 4, headY - headSize / 6);
      rightEar.addPoint(headX + headSize / 2 + headSize / 6, headY + headSize / 4);

      g2.setColor(body.darker());
      g2.fillPolygon(leftEar);
      g2.fillPolygon(rightEar);

      // inner ears
      g2.setColor(new Color(255, 204, 213));
      int innerEarShift = headSize / 18;
      Polygon leftInner = new Polygon();
      leftInner.addPoint(headX + headSize / 8 + innerEarShift,
          headY + headSize / 3);
      leftInner.addPoint(headX + headSize / 4,
          headY - headSize / 6 + innerEarShift);
      leftInner.addPoint(headX + headSize / 2 - headSize / 6 - innerEarShift,
          headY + headSize / 4);
      Polygon rightInner = new Polygon();
      rightInner.addPoint(headX + headSize - headSize / 8 - innerEarShift,
          headY + headSize / 3);
      rightInner.addPoint(headX + headSize - headSize / 4,
          headY - headSize / 6 + innerEarShift);
      rightInner.addPoint(headX + headSize / 2 + headSize / 6 + innerEarShift,
          headY + headSize / 4);
      g2.fillPolygon(leftInner);
      g2.fillPolygon(rightInner);

      // ---------- shy cow cat white patches ----------
      if (!dead && !sick && shyCowCat) {
        g2.setColor(Color.WHITE);
        // chest oval
        int chestW = bodyWidth / 2;
        int chestH = bodyHeight / 3;
        int chestX = bodyX + bodyWidth / 2 - chestW / 2;
        int chestY = bodyY + bodyHeight / 2;
        g2.fillOval(chestX, chestY, chestW, chestH);

        // face circle in the middle
        int faceSize = headSize / 2;
        int faceX = headX + headSize / 2 - faceSize / 2;
        int faceY = headY + headSize / 3;
        g2.fillOval(faceX, faceY, faceSize, faceSize);
      }

      // ---------- face (eyes + mouth by mood/health/action) ----------
      int eyeRadius = headSize / 8;
      int eyeY = headY + headSize / 2 - eyeRadius;
      int eyeLeftX = headX + headSize / 3 - eyeRadius;
      int eyeRightX = headX + 2 * headSize / 3 - eyeRadius;

      boolean sleepingNow =
          (mood == Mood.SLEEPY) || "sleep".equalsIgnoreCase(lastAction);

      if (dead) {
        g2.setColor(Color.BLACK);
        int crossSize = eyeRadius + 4;
        g2.drawLine(eyeLeftX, eyeY, eyeLeftX + crossSize, eyeY + crossSize);
        g2.drawLine(eyeLeftX + crossSize, eyeY, eyeLeftX, eyeY + crossSize);
        g2.drawLine(eyeRightX, eyeY, eyeRightX + crossSize, eyeY + crossSize);
        g2.drawLine(eyeRightX + crossSize, eyeY, eyeRightX, eyeY + crossSize);
      } else if (sleepingNow) {
        // closed eyes when sleeping
        g2.setColor(Color.BLACK);
        int lineY = eyeY + eyeRadius;
        g2.drawLine(eyeLeftX, lineY, eyeLeftX + eyeRadius * 2, lineY);
        g2.drawLine(eyeRightX, lineY, eyeRightX + eyeRadius * 2, lineY);
      } else if (mood == Mood.ANGRY) {
        g2.setColor(Color.BLACK);
        g2.fillOval(eyeLeftX, eyeY, eyeRadius * 2, eyeRadius * 2);
        g2.fillOval(eyeRightX, eyeY, eyeRadius * 2, eyeRadius * 2);
        g2.drawLine(eyeLeftX, eyeY, eyeLeftX + eyeRadius * 2, eyeY - eyeRadius / 2);
        g2.drawLine(eyeRightX, eyeY - eyeRadius / 2,
            eyeRightX + eyeRadius * 2, eyeY);
      } else {
        g2.setColor(Color.WHITE);
        g2.fillOval(eyeLeftX, eyeY, eyeRadius * 2, eyeRadius * 2);
        g2.fillOval(eyeRightX, eyeY, eyeRadius * 2, eyeRadius * 2);
        g2.setColor(Color.BLACK);
        int pupilRadius = eyeRadius * 3 / 4;
        int pupilOffsetX = 0;
        if ("play".equalsIgnoreCase(lastAction)) {
          pupilOffsetX = eyeRadius / 3;
        } else if ("feed".equalsIgnoreCase(lastAction)) {
          pupilOffsetX = -eyeRadius / 4;
        }
        g2.fillOval(eyeLeftX + eyeRadius / 2 + pupilOffsetX,
            eyeY + eyeRadius / 2, pupilRadius, pupilRadius);
        g2.fillOval(eyeRightX + eyeRadius / 2 + pupilOffsetX,
            eyeY + eyeRadius / 2, pupilRadius, pupilRadius);
        g2.setColor(Color.WHITE);
        int hlSize = eyeRadius / 2;
        g2.fillOval(eyeLeftX + eyeRadius, eyeY + eyeRadius / 2, hlSize, hlSize);
        g2.fillOval(eyeRightX + eyeRadius, eyeY + eyeRadius / 2, hlSize, hlSize);
      }

      int noseSize = headSize / 10;
      int noseX = w / 2 - noseSize / 2;
      int noseY = headY + headSize * 2 / 3 - noseSize;
      g2.setColor(new Color(250, 160, 180));
      g2.fillOval(noseX, noseY, noseSize, noseSize);

      g2.setColor(Color.BLACK);
      int mouthWidth = headSize / 4;
      int mouthY = noseY + noseSize;
      if (dead) {
        g2.drawLine(w / 2 - mouthWidth / 2, mouthY,
            w / 2 + mouthWidth / 2, mouthY);
      } else if (mood == Mood.HAPPY && !sleepingNow) {
        g2.drawArc(w / 2 - mouthWidth / 2, mouthY - 4,
            mouthWidth, mouthWidth / 2 + 4, 180, 180);
      } else if (mood == Mood.SAD && !sleepingNow) {
        g2.drawArc(w / 2 - mouthWidth / 2, mouthY,
            mouthWidth, mouthWidth / 2 + 4, 0, 180);
      } else if (mood == Mood.ANGRY && !sleepingNow) {
        g2.drawLine(w / 2 - mouthWidth / 3, mouthY + 4,
            w / 2 + mouthWidth / 3, mouthY);
      } else {
        g2.drawLine(w / 2 - mouthWidth / 3, mouthY,
            w / 2 + mouthWidth / 3, mouthY);
      }

      // blush (no blush when sick/dead)
      if (!dead && !sick && (mood == Mood.HAPPY
          || "Playful".equalsIgnoreCase(personalityName))) {
        g2.setColor(new Color(255, 190, 190, 180));
        int blushR = headSize / 10;
        g2.fillOval(eyeLeftX, mouthY - blushR, blushR * 2, blushR);
        g2.fillOval(eyeRightX + eyeRadius, mouthY - blushR, blushR * 2, blushR);
      }

      // tired shadows when sleepy
      if (!dead && sleepingNow) {
        g2.setColor(new Color(120, 120, 120, 80));
        g2.fillOval(eyeLeftX, eyeY + eyeRadius, eyeRadius * 2, eyeRadius);
        g2.fillOval(eyeRightX, eyeY + eyeRadius, eyeRadius * 2, eyeRadius);
      }

      // tears when sad/sick
      if (!dead && (mood == Mood.SAD || sick)
          && healthState != HealthState.HEALTHY) {
        g2.setColor(new Color(150, 200, 255, 200));
        int tearX = eyeRightX + eyeRadius;
        int tearY = eyeY + eyeRadius * 2;
        g2.fillOval(tearX, tearY, eyeRadius / 2, eyeRadius);
      }

      // dirt spots
      if (dirty >= 70 && !dead) {
        g2.setColor(new Color(130, 100, 70, 200));
        g2.fillOval(bodyX + bodyWidth / 5, bodyY + bodyHeight / 4,
            bodyWidth / 6, bodyHeight / 5);
        g2.fillOval(bodyX + bodyWidth / 2, bodyY + bodyHeight / 2,
            bodyWidth / 5, bodyHeight / 4);
      }

      // anger cloud
      if (angry >= 70 && !dead) {
        g2.setColor(new Color(220, 90, 90, 220));
        int bx = headX + headSize + 5;
        int by = headY + headSize / 3;
        g2.fillOval(bx, by, 16, 16);
        g2.fillOval(bx + 8, by - 6, 14, 14);
        g2.fillOval(bx + 12, by + 4, 12, 12);
      }

      // ---------- action icons ----------
      if (!dead) {
        if ("feed".equalsIgnoreCase(lastAction)) {
          g2.setColor(new Color(210, 130, 80));
          int bx = w / 2 - bodyWidth / 4;
          int by = bodyY + bodyHeight - 10;
          g2.fillRoundRect(bx, by, bodyWidth / 2, 14, 10, 10);
          g2.setColor(new Color(255, 230, 180));
          g2.fillRoundRect(bx + 6, by - 6, bodyWidth / 2 - 12, 8, 8, 8);
        } else if ("play".equalsIgnoreCase(lastAction)) {
          g2.setColor(new Color(200, 120, 220));
          int r = bodyWidth / 6;
          int bx = bodyX - r;
          int by = bodyY + bodyHeight - r * 2;
          g2.fillOval(bx, by, r * 2, r * 2);
          g2.setColor(new Color(240, 210, 245));
          g2.drawArc(bx, by, r * 2, r * 2, 20, 140);
          g2.drawArc(bx, by, r * 2, r * 2, 200, 120);
        } else if ("clean".equalsIgnoreCase(lastAction)) {
          g2.setColor(new Color(200, 230, 255, 180));
          g2.fillOval(bodyX - 10, bodyY - 20, 20, 20);
          g2.fillOval(bodyX + bodyWidth - 20, bodyY - 30, 24, 24);
          g2.fillOval(bodyX + bodyWidth / 2, bodyY - 16, 16, 16);
        } else if ("sleep".equalsIgnoreCase(lastAction)) {
          g2.setColor(new Color(120, 120, 160));
          g2.setFont(getFont().deriveFont(Font.BOLD, 16f));
          g2.drawString("Z", headX + headSize + 5, headY + 20);
          g2.drawString("Z", headX + headSize + 15, headY + 40);
        } else if ("heal".equalsIgnoreCase(lastAction)) {
          // bandage on head
          g2.setColor(new Color(240, 240, 240));
          int bw2 = headSize / 3;
          int bh2 = headSize / 10;
          int bx2 = headX + headSize / 3;
          int by2 = headY + headSize / 5;
          g2.fillRoundRect(bx2, by2, bw2, bh2, 8, 8);

          // green heal plus on bandage
          g2.setColor(new Color(60, 170, 60));
          int cx = bx2 + bw2 / 2 - bh2 / 4;
          int cy = by2 + bh2 / 2 - bh2 / 4;
          int plusSize = bh2 / 2 + 2;
          // vertical bar
          g2.fillRect(cx, cy - plusSize / 3, plusSize / 3, plusSize);
          // horizontal bar
          g2.fillRect(cx - plusSize / 3, cy, plusSize, plusSize / 3);

          // floating green heal icon (like HP buff)
          int crossSize = headSize / 7;
          int crossX = headX - crossSize - 6;
          int crossY = headY + headSize / 3;
          g2.fillRect(crossX + crossSize / 3, crossY,
              crossSize / 3, crossSize);
          g2.fillRect(crossX, crossY + crossSize / 3,
              crossSize, crossSize / 3);

          // syringe: on right-bottom side, needle into the cat's butt
          int sx = bodyX + bodyWidth + 6;          // syringe barrel start (right of body)
          int sy = bodyY + bodyHeight * 2 / 3;     // roughly at butt height
          int barrelW = bodyWidth / 3;
          int barrelH = bodyHeight / 8;

          // barrel
          g2.setColor(new Color(230, 230, 230));
          g2.fillRoundRect(sx, sy, barrelW, barrelH, 6, 6);
          g2.setColor(new Color(180, 220, 250));
          g2.fillRect(sx + 4, sy + 4, barrelW - 8, barrelH - 8);

          // needle pointing left into the body
          g2.setColor(Color.GRAY);
          int needleStartX = sx;
          int needleEndX = bodyX + bodyWidth - 2;
          int needleY = sy + barrelH / 2;
          g2.drawLine(needleStartX, needleY, needleEndX, needleY);
        }
      }

      g2.dispose();
    }
  }
}
