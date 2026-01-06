package calculator;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class CalculatorClient extends JFrame {
    private JTextField displayField;
    private double firstNumber;
    private String operator;
    private boolean operatorPressed;
    private Calculator calculator;

    public CalculatorClient() {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            calculator = (Calculator) registry.lookup("Calculator");
        } catch (Exception e) {
            e.printStackTrace();
        }

        createUI();
    }

    private void createUI() {
        setTitle("RMI Calculator");
        setSize(400, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        displayField = new JTextField();
        displayField.setEditable(false);
        displayField.setFont(new Font("Arial", Font.BOLD, 24));
        displayField.setPreferredSize(new Dimension(400, 50)); // Set preferred size for the display

        // Create a cute border for the display
        Border cuteBorder = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.BLACK, 5), // Outer border
                BorderFactory.createEmptyBorder(10, 10, 10, 10) // Inner padding
        );
        displayField.setBorder(cuteBorder);

        add(displayField, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new GridLayout(5, 4, 10, 10));

        // Number buttons
        for (int i = 1; i <= 9; i++) {
            addButton(buttonPanel, String.valueOf(i));
        }

        addButton(buttonPanel, "0");
        addButton(buttonPanel, ".");
        addButton(buttonPanel, "=");
        addButton(buttonPanel, "+");
        addButton(buttonPanel, "-");
        addButton(buttonPanel, "*");
        addButton(buttonPanel, "/");
        addButton(buttonPanel, "C");

        add(buttonPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    private void addButton(JPanel panel, String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.addActionListener(new ButtonClickListener());
        panel.add(button);
    }

    private class ButtonClickListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String command = e.getActionCommand();
            switch (command) {
                case "C":
                    displayField.setText("");
                    firstNumber = 0;
                    operator = null;
                    operatorPressed = false;
                    break;
                case "=":
                    try {
                        double secondNumber = Double.parseDouble(displayField.getText());
                        double result = 0;
                        if (operator != null) {
                            switch (operator) {
                                case "+":
                                    result = calculator.add(firstNumber, secondNumber);
                                    break;
                                case "-":
                                    result = calculator.subtract(firstNumber, secondNumber);
                                    break;
                                case "*":
                                    result = calculator.multiply(firstNumber, secondNumber);
                                    break;
                                case "/":
                                    result = calculator.divide(firstNumber, secondNumber);
                                    break;
                            }
                            displayField.setText(String.valueOf(result));
                            operator = null; // Clear operator after calculation
                        }
                    } catch (Exception ex) {
                        displayField.setText("Error");
                    }
                    break;
                case "+":
                case "-":
                case "*":
                case "/":
                    try {
                        if (!operatorPressed) {
                            firstNumber = Double.parseDouble(displayField.getText());
                            operatorPressed = true;
                        }
                        operator = command; // Store the operator
                        displayField.setText(displayField.getText() + " " + operator + " "); // Show operator in display
                    } catch (NumberFormatException ex) {
                        displayField.setText("Error");
                    }
                    break;
                default:
                    // Append number or dot
                    if (operatorPressed) {
                        displayField.setText(""); // Clear the display if an operator was pressed
                        operatorPressed = false; // Reset after operator
                    }
                    displayField.setText(displayField.getText() + command);
                    break;
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(CalculatorClient::new);
    }
}