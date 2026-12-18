
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;

public class Main extends JFrame {

    private JTextField display;
    private DefaultListModel<String> historyModel;

    private double firstNumber = 0;
    private String operator = "";
    private boolean startNewNumber = true;

    private final Color LAVENDER = new Color(235, 199, 247);
    private final Color WHITE = new Color(250, 250, 250);
    private final Color BUTTON = new Color(239, 243, 245);
    private final Color PINK = new Color(224, 159, 195);
    private final Color TEXT = new Color(55, 55, 65);

    private final DecimalFormat format = new DecimalFormat("0.##########");

    public Main() {

        setTitle("Pink Calculator");
        setSize(700, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        getContentPane().setBackground(LAVENDER);
        setLayout(new GridBagLayout());

        // Main calculator card
        RoundedPanel calculator = new RoundedPanel(35, WHITE);
        calculator.setLayout(new BorderLayout(15, 25));
        calculator.setBorder(
            BorderFactory.createEmptyBorder(35, 25, 30, 25)
        );
        calculator.setPreferredSize(new Dimension(350, 560));

        // Display
        display = new JTextField("0");
        display.setEditable(false);
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setFont(new Font("Arial", Font.PLAIN, 42));
        display.setForeground(new Color(100, 100, 100));
        display.setBackground(new Color(239, 247, 246));
        display.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );
        display.setPreferredSize(new Dimension(300, 80));

        calculator.add(display, BorderLayout.NORTH);

        // Calculator buttons
        JPanel buttonsPanel = new JPanel(new GridBagLayout());
        buttonsPanel.setOpaque(false);

        String[][] buttons = {
            {"clr", "DEL", "%", "/"},
            {"7", "8", "9", "*"},
            {"4", "5", "6", "-"},
            {"1", "2", "3", "+"},
            {".", "0", "="}
        };

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 7, 7, 7);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;

        for (int row = 0; row < buttons.length; row++) {

            for (int col = 0; col < buttons[row].length; col++) {

                String value = buttons[row][col];

                RoundButton button = new RoundButton(
                    value,
                    value.equals("=") ? PINK : BUTTON
                );

                button.setFont(new Font("Arial", Font.PLAIN, 17));

                gbc.gridx = col;
                gbc.gridy = row;

                // Equals button takes two columns
                if (value.equals("=")) {
                    gbc.gridwidth = 2;
                } else {
                    gbc.gridwidth = 1;
                }

                button.addActionListener(e -> handleButton(value));

                buttonsPanel.add(button, gbc);
            }
        }

        calculator.add(buttonsPanel, BorderLayout.CENTER);

        // History panel
        RoundedPanel history = new RoundedPanel(30, WHITE);
        history.setLayout(new BorderLayout(10, 15));
        history.setBorder(
            BorderFactory.createEmptyBorder(25, 18, 25, 18)
        );
        history.setPreferredSize(new Dimension(270, 560));

        JLabel historyTitle = new JLabel("History");
        historyTitle.setFont(new Font("Arial", Font.BOLD, 23));
        historyTitle.setForeground(TEXT);

        historyModel = new DefaultListModel<>();

        JList<String> historyList = new JList<>(historyModel);
        historyList.setFont(new Font("Arial", Font.PLAIN, 14));
        historyList.setForeground(TEXT);
        historyList.setBackground(new Color(247, 249, 249));
        historyList.setSelectionBackground(PINK);
        historyList.setFixedCellHeight(38);

        JScrollPane scrollPane = new JScrollPane(historyList);
        scrollPane.setBorder(null);

        JButton clearHistory = new JButton("Clear History");
        clearHistory.setFont(new Font("Arial", Font.PLAIN, 13));
        clearHistory.setForeground(TEXT);
        clearHistory.setBackground(BUTTON);
        clearHistory.setFocusPainted(false);
        clearHistory.setBorderPainted(false);
        clearHistory.setCursor(new Cursor(Cursor.HAND_CURSOR));

        clearHistory.addActionListener(e -> historyModel.clear());

        history.add(historyTitle, BorderLayout.NORTH);
        history.add(scrollPane, BorderLayout.CENTER);
        history.add(clearHistory, BorderLayout.SOUTH);

        // Add both cards to the window
        GridBagConstraints mainGbc = new GridBagConstraints();
        mainGbc.insets = new Insets(12, 10, 12, 10);
        mainGbc.gridy = 0;

        mainGbc.gridx = 0;
        add(calculator, mainGbc);

        mainGbc.gridx = 1;
        add(history, mainGbc);
    }

    // Handle button clicks
    private void handleButton(String value) {

        switch (value) {

            case "clr":
                display.setText("0");
                firstNumber = 0;
                operator = "";
                startNewNumber = true;
                break;

            case "DEL":
                if (!startNewNumber) {
                    String current = display.getText();

                    if (current.length() > 1) {
                        display.setText(
                            current.substring(0, current.length() - 1)
                        );
                    } else {
                        display.setText("0");
                        startNewNumber = true;
                    }
                }
                break;

            case "%":
                double percentage = getNumber() / 100;
                display.setText(format.format(percentage));
                startNewNumber = true;
                break;

            case "+":
            case "-":
            case "*":
            case "/":
                firstNumber = getNumber();
                operator = value;
                startNewNumber = true;
                break;

            case "=":
                calculate();
                break;

            case ".":
                if (startNewNumber) {
                    display.setText("0.");
                    startNewNumber = false;
                } else if (!display.getText().contains(".")) {
                    display.setText(display.getText() + ".");
                }
                break;

            default:
                if (startNewNumber || display.getText().equals("0")) {
                    display.setText(value);
                    startNewNumber = false;
                } else {
                    display.setText(display.getText() + value);
                }
                break;
        }
    }

    // Perform calculation
    private void calculate() {

        if (operator.isEmpty()) {
            return;
        }

        double secondNumber = getNumber();
        double result = 0;

        String expression = format.format(firstNumber)
                + " " + operator + " "
                + format.format(secondNumber);

        switch (operator) {

            case "+":
                result = firstNumber + secondNumber;
                break;

            case "-":
                result = firstNumber - secondNumber;
                break;

            case "*":
                result = firstNumber * secondNumber;
                break;

            case "/":
                if (secondNumber == 0) {
                    display.setText("Cannot divide by 0");
                    operator = "";
                    startNewNumber = true;
                    return;
                }
                result = firstNumber / secondNumber;
                break;
        }

        display.setText(format.format(result));

        // Save calculation in history
        historyModel.insertElementAt(
            expression + " = " + format.format(result), 0
        );

        firstNumber = result;
        operator = "";
        startNewNumber = true;
    }

    private double getNumber() {
        try {
            return Double.parseDouble(display.getText());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // Rounded calculator panels
    class RoundedPanel extends JPanel {

        private int radius;
        private Color backgroundColor;

        public RoundedPanel(int radius, Color color) {
            this.radius = radius;
            this.backgroundColor = color;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            // Soft shadow
            g2.setColor(new Color(150, 130, 160, 45));
            g2.fillRoundRect(
                5, 7, getWidth() - 12, getHeight() - 12,
                radius, radius
            );

            // White rounded background
            g2.setColor(backgroundColor);
            g2.fillRoundRect(
                0, 0, getWidth() - 10, getHeight() - 12,
                radius, radius
            );

            g2.dispose();

            super.paintComponent(g);
        }
    }

    // Rounded buttons with shadows and press animation
    class RoundButton extends JButton {

        private Color buttonColor;
        private boolean pressed = false;

        public RoundButton(String text, Color color) {

            super(text);

            this.buttonColor = color;

            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setForeground(TEXT);
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            addMouseListener(new MouseAdapter() {

                @Override
                public void mousePressed(MouseEvent e) {
                    pressed = true;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    pressed = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int offset = pressed ? 3 : 0;

            // Button shadow
            g2.setColor(new Color(150, 150, 160, 45));
            g2.fillRoundRect(
                3, 6, getWidth() - 9, getHeight() - 9,
                40, 40
            );

            // Button background
            g2.setColor(buttonColor);
            g2.fillRoundRect(
                0, offset, getWidth() - 10,
                getHeight() - 12, 40, 40
            );

            g2.dispose();

            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            try {
                UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
                );
            } catch (Exception e) {
                e.printStackTrace();
            }

            new Main().setVisible(true);
        });
    }
}
