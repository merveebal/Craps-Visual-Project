import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class CrapsUI extends JFrame {

    private static final int STARTING_BALANCE = 1000;

    private static final Color BG_DARK = new Color(24, 30, 38);
    private static final Color BG_PANEL = new Color(34, 42, 54);
    private static final Color TABLE_GREEN = new Color(22, 82, 56);
    private static final Color GOLD = new Color(235, 190, 80);
    private static final Color TEXT_LIGHT = new Color(240, 244, 248);
    private static final Color TEXT_GRAY = new Color(170, 182, 195);
    private static final Color GREEN = new Color(46, 204, 113);
    private static final Color RED = new Color(231, 76, 60);
    private static final Color DISABLED_BG = new Color(62, 68, 78);

    private GameEngine engine;
    private Player player;

    private JLabel balanceLabel;
    private JLabel betLabel;
    private JLabel targetLabel;
    private JLabel probLabel;

    private DicePanel dicePanel;
    private JLabel sumLabel;
    private JLabel statusLabel;

    private JLabel rollsLabel;
    private JLabel winsLabel;
    private JLabel lossesLabel;
    private JLabel streakLabel;
    private JLabel winRateLabel;
    private JTextArea historyArea;
    private SumChartPanel sumChart;        // Person 3: sum distribution chart

    private Timer rollTimer;               // Person 3: dice roll animation
    private boolean animating = false;
    private static final int ROLL_FRAMES = 14;
    private static final int FRAME_MS = 55;

    private JTextField betField;
    private JButton chip10Btn;
    private JButton chip50Btn;
    private JButton chip100Btn;
    private JButton maxBetBtn;
    private JButton placeBetBtn;
    private JButton rollBtn;
    private JButton newRoundBtn;

    public CrapsUI() {
        engine = new GameEngine();
        player = new Player(STARTING_BALANCE);

        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            UIManager.put("Button.disabledText", new Color(175, 184, 194));
        } catch (Exception ignored) {
        }

        setTitle("Craps Game Simulation");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setMinimumSize(new Dimension(820, 540));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
        add(buildStatsPanel(), BorderLayout.EAST);
        add(buildControls(), BorderLayout.SOUTH);

        updateUIState();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout(10, 5));
        header.setBackground(BG_PANEL);
        header.setBorder(new EmptyBorder(10, 14, 10, 14));

        JLabel title = new JLabel("CRAPS SIMULATION");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(GOLD);
        header.add(title, BorderLayout.WEST);

        JPanel infoPanel = new JPanel(new GridLayout(1, 4, 12, 0));
        infoPanel.setOpaque(false);

        balanceLabel = makeInfoLabel("Balance: 1000", GOLD);
        betLabel = makeInfoLabel("Points: 0", TEXT_LIGHT);
        targetLabel = makeInfoLabel("Target: NONE", TEXT_GRAY);
        probLabel = makeInfoLabel("Chance: -%", GREEN);

        infoPanel.add(balanceLabel);
        infoPanel.add(betLabel);
        infoPanel.add(targetLabel);
        infoPanel.add(probLabel);

        header.add(infoPanel, BorderLayout.EAST);
        return header;
    }

    private JLabel makeInfoLabel(String text, Color color) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 14));
        label.setForeground(color);
        return label;
    }

    private JPanel buildTable() {
        JPanel table = new JPanel(new BorderLayout(10, 10));
        table.setBackground(TABLE_GREEN);
        table.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(46, 125, 91), 2),
                new EmptyBorder(16, 16, 16, 16)
        ));

        statusLabel = new JLabel("Enter your points and click Set Points to start.", SwingConstants.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 15));
        statusLabel.setForeground(TEXT_LIGHT);
        statusLabel.setOpaque(true);
        statusLabel.setBackground(new Color(16, 58, 40));
        statusLabel.setBorder(new EmptyBorder(10, 12, 10, 12));

        JPanel centerBox = new JPanel(new BorderLayout());
        centerBox.setOpaque(false);
        dicePanel = new DicePanel();
        sumLabel = new JLabel("Sum: -", SwingConstants.CENTER);
        sumLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        sumLabel.setForeground(GOLD);
        centerBox.add(dicePanel, BorderLayout.CENTER);
        centerBox.add(sumLabel, BorderLayout.SOUTH);

        JLabel rules = new JLabel(
                "<html><center>First Roll: 7 or 11 = Win | 2, 3, 12 = Lose | Other = Target Point<br>"
                        + "Point Phase: Hit Target = Win | Roll 7 = Lose</center></html>",
                SwingConstants.CENTER
        );
        rules.setFont(new Font("SansSerif", Font.PLAIN, 12));
        rules.setForeground(TEXT_LIGHT);

        table.add(statusLabel, BorderLayout.NORTH);
        table.add(centerBox, BorderLayout.CENTER);
        table.add(rules, BorderLayout.SOUTH);
        return table;
    }

    private JPanel buildStatsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setPreferredSize(new Dimension(250, 0));
        panel.setBackground(BG_PANEL);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("STATISTICS");
        title.setFont(new Font("SansSerif", Font.BOLD, 14));
        title.setForeground(GOLD);

        JPanel grid = new JPanel(new GridLayout(5, 2, 4, 6));
        grid.setOpaque(false);

        rollsLabel = makeStatValue("0", TEXT_LIGHT);
        winsLabel = makeStatValue("0", GREEN);
        lossesLabel = makeStatValue("0", RED);
        streakLabel = makeStatValue("0", TEXT_LIGHT);
        winRateLabel = makeStatValue("0.0%", TEXT_LIGHT);

        grid.add(makeStatName("Total Rolls:"));
        grid.add(rollsLabel);
        grid.add(makeStatName("Wins:"));
        grid.add(winsLabel);
        grid.add(makeStatName("Losses:"));
        grid.add(lossesLabel);
        grid.add(makeStatName("Current Streak:"));
        grid.add(streakLabel);
        grid.add(makeStatName("Win Rate:"));
        grid.add(winRateLabel);

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(title, BorderLayout.NORTH);
        top.add(grid, BorderLayout.CENTER);

        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setLineWrap(true);
        historyArea.setWrapStyleWord(true);
        historyArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        historyArea.setBackground(BG_DARK);
        historyArea.setForeground(TEXT_LIGHT);

        JScrollPane scroll = new JScrollPane(historyArea);
        scroll.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(60, 72, 88)),
                "Roll History",
                0, 0,
                new Font("SansSerif", Font.BOLD, 11),
                TEXT_GRAY
        ));

        sumChart = new SumChartPanel();

        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.setOpaque(false);
        center.add(sumChart, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);

        panel.add(top, BorderLayout.NORTH);
        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private JLabel makeStatName(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(TEXT_GRAY);
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));
        return label;
    }

    private JLabel makeStatValue(String text, Color color) {
        JLabel label = new JLabel(text, SwingConstants.RIGHT);
        label.setForeground(color);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        return label;
    }

    private JPanel buildControls() {
        JPanel controls = new JPanel(new BorderLayout(10, 5));
        controls.setBackground(BG_PANEL);
        controls.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel betPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        betPanel.setOpaque(false);

        JLabel betText = new JLabel("Points:");
        betText.setForeground(TEXT_LIGHT);
        betText.setFont(new Font("SansSerif", Font.BOLD, 13));
        betPanel.add(betText);

        betField = new JTextField("50", 6);
        betField.setFont(new Font("SansSerif", Font.BOLD, 14));
        betField.setHorizontalAlignment(JTextField.CENTER);
        betField.addActionListener(e -> placeBet());
        betPanel.add(betField);

        chip10Btn = makeButton("+10", new Color(55, 71, 90), TEXT_LIGHT);
        chip50Btn = makeButton("+50", new Color(55, 71, 90), TEXT_LIGHT);
        chip100Btn = makeButton("+100", new Color(55, 71, 90), TEXT_LIGHT);
        maxBetBtn = makeButton("Max", new Color(55, 71, 90), GOLD);
        placeBetBtn = makeButton("Set Points", GOLD, Color.BLACK);

        chip10Btn.addActionListener(e -> addBet(10));
        chip50Btn.addActionListener(e -> addBet(50));
        chip100Btn.addActionListener(e -> addBet(100));
        maxBetBtn.addActionListener(e -> betField.setText(String.valueOf(player.getBalance())));
        placeBetBtn.addActionListener(e -> placeBet());

        betPanel.add(chip10Btn);
        betPanel.add(chip50Btn);
        betPanel.add(chip100Btn);
        betPanel.add(maxBetBtn);
        betPanel.add(placeBetBtn);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        actionPanel.setOpaque(false);

        rollBtn = makeButton("Roll Dice", GREEN, Color.WHITE);
        rollBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        rollBtn.addActionListener(e -> rollDice());

        newRoundBtn = makeButton("New Round", new Color(55, 71, 90), TEXT_LIGHT);
        newRoundBtn.addActionListener(e -> newRound());

        actionPanel.add(rollBtn);
        actionPanel.add(newRoundBtn);

        controls.add(betPanel, BorderLayout.WEST);
        controls.add(actionPanel, BorderLayout.EAST);
        return controls;
    }

    private JButton makeButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        return btn;
    }

    private void addBet(int amount) {
        int current = 0;
        try {
            current = Integer.parseInt(betField.getText().trim());
        } catch (NumberFormatException ignored) {
        }
        int updated = Math.min(player.getBalance(), Math.max(0, current) + amount);
        betField.setText(String.valueOf(updated));
    }

    private void placeBet() {
        if (player.getBalance() <= 0) {
            askResetBalance();
            return;
        }
        if (engine.isGameOver()) {
            engine.resetGame();
        }

        int amount;
        try {
            amount = Integer.parseInt(betField.getText().trim());
        } catch (NumberFormatException e) {
            statusLabel.setText("Please enter a valid number.");
            statusLabel.setForeground(RED);
            return;
        }

        if (!player.placeBet(amount)) {
            statusLabel.setText("Invalid points! Enter between 1 and " + player.getBalance() + ".");
            statusLabel.setForeground(RED);
            return;
        }

        statusLabel.setText("Points set (" + amount + "). Click Roll Dice!");
        statusLabel.setForeground(GOLD);
        updateUIState();
    }

    private void rollDice() {
        if (animating || player.getCurrentBet() <= 0 || engine.isGameOver()) {
            return;
        }

        // The real result is decided now; the animation only shows it.
        int[] dice = engine.rollDice();
        final int d1 = dice[0];
        final int d2 = dice[1];

        animating = true;
        rollBtn.setEnabled(false);       // no double clicks while rolling
        newRoundBtn.setEnabled(false);
        statusLabel.setText("Rolling...");
        statusLabel.setForeground(TEXT_LIGHT);
        sumLabel.setText("Sum: ...");

        final java.util.Random rnd = new java.util.Random();
        final int[] frame = {0};

        rollTimer = new Timer(FRAME_MS, e -> {
            frame[0]++;
            if (frame[0] < ROLL_FRAMES) {
                // tumble: random faces, shake that calms down over time
                double strength = 1.0 - (double) frame[0] / ROLL_FRAMES;
                dicePanel.setDice(rnd.nextInt(6) + 1, rnd.nextInt(6) + 1);
                dicePanel.setTumble(
                        (rnd.nextDouble() - 0.5) * 1.2 * strength,
                        (rnd.nextDouble() - 0.5) * 1.2 * strength,
                        (int) ((rnd.nextInt(21) - 10) * strength),
                        (int) (-Math.abs(rnd.nextInt(25)) * strength));
            } else {
                ((Timer) e.getSource()).stop();
                dicePanel.setTumble(0, 0, 0, 0);
                dicePanel.setDice(d1, d2);
                animating = false;
                showResult(d1, d2);
            }
        });
        rollTimer.start();
    }

    private void showResult(int d1, int d2) {
        int sum = d1 + d2;
        sumLabel.setText("Sum: " + sum);
        sumChart.recordSum(sum);

        int prevTarget = engine.getTargetPoint();
        int prevWins = engine.getWinCount();
        int prevLosses = engine.getLoseCount();

        engine.checkResult(d1, d2);

        String message;
        Color color = GOLD;

        if (prevTarget == 0) {
            if (engine.getWinCount() > prevWins) {
                player.winBet();
                message = "You won on the first roll! (" + sum + ")";
                color = GREEN;
            } else if (engine.getLoseCount() > prevLosses) {
                player.loseBet();
                message = "Craps! You lost. (" + sum + ")";
                color = RED;
            } else {
                message = "Target point: " + engine.getTargetPoint() + " (Win chance: " + engine.getPointProbability() + "%)";
            }
        } else {
            if (engine.getWinCount() > prevWins) {
                player.winBet();
                message = "You hit the target (" + prevTarget + "), you won!";
                color = GREEN;
            } else if (engine.getLoseCount() > prevLosses) {
                player.loseBet();
                message = "Rolled 7, you lost!";
                color = RED;
            } else {
                message = "Keep rolling! Target: " + engine.getTargetPoint() + " (Chance: " + engine.getPointProbability() + "%)";
            }
        }

        statusLabel.setText(message);
        statusLabel.setForeground(color);

        historyArea.append("#" + engine.getTotalRolls() + " [" + d1 + "+" + d2 + "=" + sum + "] " + message + "\n");
        historyArea.setCaretPosition(historyArea.getDocument().getLength());

        updateUIState();

        if (engine.isGameOver() && player.getBalance() <= 0) {
            askResetBalance();
        }
    }

    private void newRound() {
        if (player.getBalance() <= 0) {
            askResetBalance();
            return;
        }
        engine.resetGame();
        dicePanel.setDice(0, 0);
        sumLabel.setText("Sum: -");
        statusLabel.setText("New round ready. Set your points!");
        statusLabel.setForeground(TEXT_LIGHT);
        updateUIState();
    }

    private void askResetBalance() {
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Your balance is 0! Reset balance to " + STARTING_BALANCE + "?",
                "Out of Balance",
                JOptionPane.YES_NO_OPTION
        );
        if (choice == JOptionPane.YES_OPTION) {
            player = new Player(STARTING_BALANCE);
            engine.resetGame();
            dicePanel.setDice(0, 0);
            sumLabel.setText("Sum: -");
            betField.setText("50");
            historyArea.append("--- Balance reset to " + STARTING_BALANCE + " ---\n");
            statusLabel.setText("Balance reset. Set your points to play.");
            statusLabel.setForeground(GOLD);
            updateUIState();
        }
    }

    private void updateUIState() {
        balanceLabel.setText("Balance: " + player.getBalance());
        betLabel.setText("Points: " + player.getCurrentBet());

        int target = engine.getTargetPoint();
        targetLabel.setText("Target: " + (target == 0 ? "NONE" : target));
        targetLabel.setForeground(target == 0 ? TEXT_GRAY : GOLD);
        probLabel.setText("Chance: " + (target == 0 ? "-%" : engine.getPointProbability() + "%"));

        int wins = engine.getWinCount();
        int losses = engine.getLoseCount();
        int totalGames = wins + losses;
        double rate = totalGames == 0 ? 0.0 : (wins * 100.0) / totalGames;

        rollsLabel.setText(String.valueOf(engine.getTotalRolls()));
        winsLabel.setText(String.valueOf(wins));
        lossesLabel.setText(String.valueOf(losses));
        streakLabel.setText(String.valueOf(engine.getCurrentStreak()));
        winRateLabel.setText(String.format("%.1f%%", rate));

        boolean roundActive = player.getCurrentBet() > 0 && !engine.isGameOver();
        boolean canBet = !roundActive && !animating;

        betField.setEnabled(canBet);
        chip10Btn.setEnabled(canBet);
        chip50Btn.setEnabled(canBet);
        chip100Btn.setEnabled(canBet);
        maxBetBtn.setEnabled(canBet);
        placeBetBtn.setEnabled(canBet);
        placeBetBtn.setBackground(canBet ? GOLD : DISABLED_BG);

rollBtn.setEnabled(roundActive && !animating);
        rollBtn.setBackground(roundActive && !animating ? GREEN : DISABLED_BG);
        newRoundBtn.setEnabled(engine.isGameOver() && !animating);
    }

    private static class DicePanel extends JPanel {
        private int die1 = 0;
        private int die2 = 0;

        // Person 3: tumble state used during the roll animation
        private double angle1 = 0, angle2 = 0;
        private int shakeX = 0, shakeY = 0;

        public DicePanel() {
            setOpaque(false);
            setPreferredSize(new Dimension(280, 140));
        }

        public void setDice(int d1, int d2) {
            die1 = d1;
            die2 = d2;
            repaint();
        }

        public void setTumble(double a1, double a2, int dx, int dy) {
            angle1 = a1;
            angle2 = a2;
            shakeX = dx;
            shakeY = dy;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int size = 90;
            int gap = 30;
            int startX = (getWidth() - (size * 2 + gap)) / 2;
            int startY = (getHeight() - size) / 2;

            drawRotated(g2, startX + shakeX, startY + shakeY, size, die1, angle1);
            drawRotated(g2, startX + size + gap - shakeX, startY + shakeY, size, die2, angle2);
        }

        private void drawRotated(Graphics2D g2, int x, int y, int size, int value, double angle) {
            Graphics2D g = (Graphics2D) g2.create();
            g.rotate(angle, x + size / 2.0, y + size / 2.0);
            drawDie(g, x, y, size, value);
            g.dispose();
        }

        private void drawDie(Graphics2D g2, int x, int y, int size, int value) {
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(x, y, size, size, 16, 16);
            g2.setColor(Color.GRAY);
            g2.drawRoundRect(x, y, size, size, 16, 16);

            if (value < 1 || value > 6) {
                g2.setColor(Color.GRAY);
                g2.setFont(new Font("SansSerif", Font.BOLD, 28));
                g2.drawString("?", x + size / 2 - 8, y + size / 2 + 10);
                return;
            }

            int dot = 14;
            int left = x + size / 4 - dot / 2;
            int midX = x + size / 2 - dot / 2;
            int right = x + (size * 3) / 4 - dot / 2;
            int top = y + size / 4 - dot / 2;
            int midY = y + size / 2 - dot / 2;
            int bottom = y + (size * 3) / 4 - dot / 2;

            g2.setColor(value == 1 ? RED : Color.BLACK);

            if (value == 1 || value == 3 || value == 5) {
                g2.fillOval(midX, midY, dot, dot);
            }
            if (value >= 2) {
                g2.fillOval(left, top, dot, dot);
                g2.fillOval(right, bottom, dot, dot);
            }
            if (value >= 4) {
                g2.fillOval(right, top, dot, dot);
                g2.fillOval(left, bottom, dot, dot);
            }
            if (value == 6) {
                g2.fillOval(left, midY, dot, dot);
                g2.fillOval(right, midY, dot, dot);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CrapsUI ui = new CrapsUI();
            ui.setVisible(true);
        });
    }
}
