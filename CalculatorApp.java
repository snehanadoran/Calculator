package calculator;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.math.BigDecimal;
import java.math.MathContext;

/**
 * A simple desktop calculator built with Java Swing.
 * Supports +, -, ×, ÷, decimal numbers, clear, backspace, and sign change.
 */
public class CalculatorApp extends JFrame {
    private final JTextField display = new JTextField("0");
    private BigDecimal storedValue = BigDecimal.ZERO;
    private String pendingOperator = null;
    private boolean startNewNumber = true;

    public CalculatorApp() {
        super("Java Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(340, 460);
        setMinimumSize(new Dimension(300, 400));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        display.setEditable(false);
        display.setHorizontalAlignment(SwingConstants.RIGHT);
        display.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 30));
        display.setBorder(BorderFactory.createEmptyBorder(16, 12, 12, 12));
        add(display, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(5, 4, 7, 7));
        buttons.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        String[] labels = {
            "C", "⌫", "±", "÷",
            "7", "8", "9", "×",
            "4", "5", "6", "−",
            "1", "2", "3", "+",
            "0", ".", "=", "%"
        };

        for (String label : labels) {
            JButton button = new JButton(label);
            button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 19));
            button.setFocusPainted(false);
            button.addActionListener(this::handleButton);
            if ("÷×−+ =".contains(label) && !label.isBlank()) {
                button.setBackground(new Color(220, 232, 250));
            }
            buttons.add(button);
        }
        add(buttons, BorderLayout.CENTER);
    }

    private void handleButton(ActionEvent event) {
        String command = ((JButton) event.getSource()).getText();
        try {
            switch (command) {
                case "C" -> clear();
                case "⌫" -> backspace();
                case "±" -> changeSign();
                case "." -> addDecimalPoint();
                case "+" -> chooseOperator("+");
                case "−" -> chooseOperator("-");
                case "×" -> chooseOperator("*");
                case "÷" -> chooseOperator("/");
                case "=" -> calculateResult();
                case "%" -> percent();
                default -> enterDigit(command);
            }
        } catch (ArithmeticException ex) {
            display.setText("Cannot divide by zero");
            storedValue = BigDecimal.ZERO;
            pendingOperator = null;
            startNewNumber = true;
        }
    }

    private void enterDigit(String digit) {
        if (startNewNumber || display.getText().equals("0") ||
                display.getText().equals("Cannot divide by zero")) {
            display.setText(digit);
            startNewNumber = false;
        } else {
            display.setText(display.getText() + digit);
        }
    }

    private void addDecimalPoint() {
        if (startNewNumber) {
            display.setText("0.");
            startNewNumber = false;
        } else if (!display.getText().contains(".")) {
            display.setText(display.getText() + ".");
        }
    }

    private void chooseOperator(String operator) {
        BigDecimal current = readDisplay();
        if (pendingOperator != null && !startNewNumber) {
            current = apply(storedValue, current, pendingOperator);
            display.setText(format(current));
        }
        storedValue = current;
        pendingOperator = operator;
        startNewNumber = true;
    }

    private void calculateResult() {
        if (pendingOperator == null) return;
        BigDecimal current = readDisplay();
        BigDecimal result = apply(storedValue, current, pendingOperator);
        display.setText(format(result));
        storedValue = result;
        pendingOperator = null;
        startNewNumber = true;
    }

    private BigDecimal apply(BigDecimal left, BigDecimal right, String operator) {
        return switch (operator) {
            case "+" -> left.add(right);
            case "-" -> left.subtract(right);
            case "*" -> left.multiply(right);
            case "/" -> {
                if (right.compareTo(BigDecimal.ZERO) == 0) {
                    throw new ArithmeticException("division by zero");
                }
                yield left.divide(right, MathContext.DECIMAL64);
            }
            default -> right;
        };
    }

    private void percent() {
        BigDecimal value = readDisplay().divide(BigDecimal.valueOf(100), MathContext.DECIMAL64);
        display.setText(format(value));
        startNewNumber = true;
    }

    private void changeSign() {
        BigDecimal value = readDisplay().negate();
        display.setText(format(value));
    }

    private void backspace() {
        if (startNewNumber || display.getText().length() <= 1 ||
                display.getText().equals("Cannot divide by zero")) {
            display.setText("0");
            startNewNumber = true;
            return;
        }
        String value = display.getText();
        value = value.substring(0, value.length() - 1);
        if (value.isEmpty() || value.equals("-")) value = "0";
        display.setText(value);
    }

    private void clear() {
        display.setText("0");
        storedValue = BigDecimal.ZERO;
        pendingOperator = null;
        startNewNumber = true;
    }

    private BigDecimal readDisplay() {
        String text = display.getText();
        if (text.equals("Cannot divide by zero")) return BigDecimal.ZERO;
        return new BigDecimal(text);
    }

    private String format(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CalculatorApp().setVisible(true));
    }
}
