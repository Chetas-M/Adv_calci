import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.Map;

public class AdvancedCalculator extends JFrame implements ActionListener {

    // Calculator components
    private JTextField displayField;
    private JButton[] numberButtons = new JButton[10];
    private JButton[] operatorButtons = new JButton[8];
    private JButton addButton, subButton, mulButton, divButton;
    private JButton decButton, equButton, delButton, clrButton;
    private JPanel calculatorPanel, converterPanel, mainPanel;
    private JTabbedPane tabbedPane;

    // Calculator variables
    private double num1 = 0, num2 = 0, result = 0;
    private char operator;
    private DecimalFormat df = new DecimalFormat("#.########");

    // Unit converter components
    private JComboBox<String> categoryCombo, fromUnitCombo, toUnitCombo;
    private JTextField inputField, outputField;
    private JButton convertButton;

    // Unit conversion data
    private Map<String, Map<String, Double>> conversionData;

    public AdvancedCalculator() {
        initializeConversionData();
        setupUI();
        setupCalculator();
        setupConverter();
    }

    private void initializeConversionData() {
        conversionData = new HashMap<>();

        // Length conversions (to meters)
        Map<String, Double> length = new HashMap<>();
        length.put("Meters", 1.0);
        length.put("Kilometers", 1000.0);
        length.put("Centimeters", 0.01);
        length.put("Millimeters", 0.001);
        length.put("Inches", 0.0254);
        length.put("Feet", 0.3048);
        length.put("Yards", 0.9144);
        length.put("Miles", 1609.34);
        conversionData.put("Length", length);

        // Weight conversions (to grams)
        Map<String, Double> weight = new HashMap<>();
        weight.put("Grams", 1.0);
        weight.put("Kilograms", 1000.0);
        weight.put("Pounds", 453.592);
        weight.put("Ounces", 28.3495);
        weight.put("Tons", 1000000.0);
        conversionData.put("Weight", weight);

        // Temperature conversions (special handling needed)
        Map<String, Double> temperature = new HashMap<>();
        temperature.put("Celsius", 1.0);
        temperature.put("Fahrenheit", 1.0);
        temperature.put("Kelvin", 1.0);
        conversionData.put("Temperature", temperature);

        // Area conversions (to square meters)
        Map<String, Double> area = new HashMap<>();
        area.put("Square Meters", 1.0);
        area.put("Square Kilometers", 1000000.0);
        area.put("Square Feet", 0.092903);
        area.put("Square Inches", 0.00064516);
        area.put("Acres", 4046.86);
        area.put("Hectares", 10000.0);
        conversionData.put("Area", area);
    }

    private void setupUI() {
        setTitle("Advanced Calculator & Unit Converter");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 600);
        setLocationRelativeTo(null);
        setResizable(false);

        // Set look and feel - removed to avoid compatibility issues
        // The calculator will use the default Java Swing appearance

        // Create main panel with gradient background
        mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                int w = getWidth(), h = getHeight();
                Color color1 = new Color(74, 144, 226);
                Color color2 = new Color(180, 214, 255);
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, h, color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        mainPanel.setLayout(new BorderLayout());

        // Create tabbed pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));
        tabbedPane.setBackground(Color.WHITE);

        // Create panels for calculator and converter
        calculatorPanel = new JPanel();
        calculatorPanel.setOpaque(false);
        converterPanel = new JPanel();
        converterPanel.setOpaque(false);

        tabbedPane.addTab("Calculator", calculatorPanel);
        tabbedPane.addTab("Unit Converter", converterPanel);

        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        add(mainPanel);
    }

    private void setupCalculator() {
        calculatorPanel.setLayout(new BorderLayout());
        calculatorPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Display field
        displayField = new JTextField();
        displayField.setFont(new Font("Arial", Font.BOLD, 24));
        displayField.setHorizontalAlignment(JTextField.RIGHT);
        displayField.setEditable(false);
        displayField.setBackground(Color.WHITE);
        displayField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createRaisedBevelBorder(),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        displayField.setText("0");

        calculatorPanel.add(displayField, BorderLayout.NORTH);

        // Button panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new GridLayout(5, 4, 5, 5));
        buttonPanel.setBorder(new EmptyBorder(20, 0, 0, 0));

        // Initialize operator buttons
        addButton = createStyledButton("+", new Color(255, 149, 0));
        subButton = createStyledButton("-", new Color(255, 149, 0));
        mulButton = createStyledButton("×", new Color(255, 149, 0));
        divButton = createStyledButton("÷", new Color(255, 149, 0));
        decButton = createStyledButton(".", new Color(142, 142, 147));
        equButton = createStyledButton("=", new Color(255, 149, 0));
        delButton = createStyledButton("⌫", new Color(255, 59, 48));
        clrButton = createStyledButton("C", new Color(255, 59, 48));

        operatorButtons[0] = addButton;
        operatorButtons[1] = subButton;
        operatorButtons[2] = mulButton;
        operatorButtons[3] = divButton;
        operatorButtons[4] = decButton;
        operatorButtons[5] = equButton;
        operatorButtons[6] = delButton;
        operatorButtons[7] = clrButton;

        // Add action listeners to operator buttons
        for (JButton button : operatorButtons) {
            button.addActionListener(this);
        }

        // Initialize number buttons
        for (int i = 0; i < 10; i++) {
            numberButtons[i] = createStyledButton(String.valueOf(i), new Color(142, 142, 147));
            numberButtons[i].addActionListener(this);
        }

        // Add buttons to panel (calculator layout)
        buttonPanel.add(clrButton);
        buttonPanel.add(delButton);
        buttonPanel.add(createStyledButton("±", new Color(142, 142, 147)));
        buttonPanel.add(divButton);

        buttonPanel.add(numberButtons[7]);
        buttonPanel.add(numberButtons[8]);
        buttonPanel.add(numberButtons[9]);
        buttonPanel.add(mulButton);

        buttonPanel.add(numberButtons[4]);
        buttonPanel.add(numberButtons[5]);
        buttonPanel.add(numberButtons[6]);
        buttonPanel.add(subButton);

        buttonPanel.add(numberButtons[1]);
        buttonPanel.add(numberButtons[2]);
        buttonPanel.add(numberButtons[3]);
        buttonPanel.add(addButton);

        buttonPanel.add(numberButtons[0]);
        buttonPanel.add(decButton);
        buttonPanel.add(createStyledButton("√", new Color(142, 142, 147)));
        buttonPanel.add(equButton);

        calculatorPanel.add(buttonPanel, BorderLayout.CENTER);
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                if (getModel().isPressed()) {
                    g2.setColor(bgColor.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(bgColor.brighter());
                } else {
                    g2.setColor(bgColor);
                }

                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2.dispose();
                super.paintComponent(g);
            }
        };

        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(80, 60));

        return button;
    }

    private void setupConverter() {
        converterPanel.setLayout(new GridBagLayout());
        converterPanel.setBorder(new EmptyBorder(30, 30, 30, 30));
        GridBagConstraints gbc = new GridBagConstraints();

        // Title
        JLabel titleLabel = new JLabel("Unit Converter");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 30, 0);
        converterPanel.add(titleLabel, gbc);

        // Category selection
        gbc.gridwidth = 1;
        gbc.insets = new Insets(5, 5, 5, 5);

        JLabel categoryLabel = new JLabel("Category:");
        categoryLabel.setForeground(Color.WHITE);
        categoryLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0; gbc.gridy = 1;
        converterPanel.add(categoryLabel, gbc);

        categoryCombo = new JComboBox<>(new String[]{"Length", "Weight", "Temperature", "Area"});
        categoryCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        categoryCombo.addActionListener(this);
        gbc.gridx = 1; gbc.gridy = 1;
        converterPanel.add(categoryCombo, gbc);

        // Input value
        JLabel inputLabel = new JLabel("Value:");
        inputLabel.setForeground(Color.WHITE);
        inputLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0; gbc.gridy = 2;
        converterPanel.add(inputLabel, gbc);

        inputField = new JTextField(15);
        inputField.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1; gbc.gridy = 2;
        converterPanel.add(inputField, gbc);

        // From unit
        JLabel fromLabel = new JLabel("From:");
        fromLabel.setForeground(Color.WHITE);
        fromLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0; gbc.gridy = 3;
        converterPanel.add(fromLabel, gbc);

        fromUnitCombo = new JComboBox<>();
        fromUnitCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1; gbc.gridy = 3;
        converterPanel.add(fromUnitCombo, gbc);

        // To unit
        JLabel toLabel = new JLabel("To:");
        toLabel.setForeground(Color.WHITE);
        toLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0; gbc.gridy = 4;
        converterPanel.add(toLabel, gbc);

        toUnitCombo = new JComboBox<>();
        toUnitCombo.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1; gbc.gridy = 4;
        converterPanel.add(toUnitCombo, gbc);

        // Convert button
        convertButton = createStyledButton("Convert", new Color(52, 199, 89));
        convertButton.addActionListener(this);
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 5, 5, 5);
        converterPanel.add(convertButton, gbc);

        // Output field
        JLabel outputLabel = new JLabel("Result:");
        outputLabel.setForeground(Color.WHITE);
        outputLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 6;
        gbc.insets = new Insets(20, 5, 5, 5);
        converterPanel.add(outputLabel, gbc);

        outputField = new JTextField(15);
        outputField.setFont(new Font("Arial", Font.PLAIN, 14));
        outputField.setEditable(false);
        outputField.setBackground(Color.WHITE);
        gbc.gridx = 1; gbc.gridy = 6;
        converterPanel.add(outputField, gbc);

        // Initialize with length units
        updateUnitCombos();
    }

    private void updateUnitCombos() {
        String category = (String) categoryCombo.getSelectedItem();
        fromUnitCombo.removeAllItems();
        toUnitCombo.removeAllItems();

        if (conversionData.containsKey(category)) {
            for (String unit : conversionData.get(category).keySet()) {
                fromUnitCombo.addItem(unit);
                toUnitCombo.addItem(unit);
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // Handle number button clicks
        for (int i = 0; i < 10; i++) {
            if (e.getSource() == numberButtons[i]) {
                if (displayField.getText().equals("0")) {
                    displayField.setText(String.valueOf(i));
                } else {
                    displayField.setText(displayField.getText().concat(String.valueOf(i)));
                }
            }
        }

        // Handle decimal point
        if (e.getSource() == decButton) {
            if (!displayField.getText().contains(".")) {
                displayField.setText(displayField.getText().concat("."));
            }
        }

        // Handle operators
        if (e.getSource() == addButton) {
            num1 = Double.parseDouble(displayField.getText());
            operator = '+';
            displayField.setText("");
        }
        if (e.getSource() == subButton) {
            num1 = Double.parseDouble(displayField.getText());
            operator = '-';
            displayField.setText("");
        }
        if (e.getSource() == mulButton) {
            num1 = Double.parseDouble(displayField.getText());
            operator = '*';
            displayField.setText("");
        }
        if (e.getSource() == divButton) {
            num1 = Double.parseDouble(displayField.getText());
            operator = '/';
            displayField.setText("");
        }

        // Handle equals
        if (e.getSource() == equButton) {
            if (!displayField.getText().isEmpty()) {
                num2 = Double.parseDouble(displayField.getText());

                switch (operator) {
                    case '+':
                        result = num1 + num2;
                        break;
                    case '-':
                        result = num1 - num2;
                        break;
                    case '*':
                        result = num1 * num2;
                        break;
                    case '/':
                        if (num2 != 0) {
                            result = num1 / num2;
                        } else {
                            displayField.setText("Error");
                            return;
                        }
                        break;
                }

                displayField.setText(df.format(result));
                num1 = result;
            }
        }

        // Handle clear
        if (e.getSource() == clrButton) {
            displayField.setText("0");
            num1 = 0;
            num2 = 0;
            result = 0;
        }

        // Handle delete
        if (e.getSource() == delButton) {
            String temp = displayField.getText();
            if (temp.length() > 1) {
                displayField.setText(temp.substring(0, temp.length() - 1));
            } else {
                displayField.setText("0");
            }
        }

        // Handle category change
        if (e.getSource() == categoryCombo) {
            updateUnitCombos();
        }

        // Handle conversion
        if (e.getSource() == convertButton) {
            performConversion();
        }
    }

    private void performConversion() {
        try {
            double inputValue = Double.parseDouble(inputField.getText());
            String category = (String) categoryCombo.getSelectedItem();
            String fromUnit = (String) fromUnitCombo.getSelectedItem();
            String toUnit = (String) toUnitCombo.getSelectedItem();

            double result = 0;

            if (category.equals("Temperature")) {
                result = convertTemperature(inputValue, fromUnit, toUnit);
            } else {
                Map<String, Double> units = conversionData.get(category);
                double fromFactor = units.get(fromUnit);
                double toFactor = units.get(toUnit);

                // Convert to base unit, then to target unit
                result = (inputValue * fromFactor) / toFactor;
            }

            outputField.setText(df.format(result));

        } catch (NumberFormatException ex) {
            outputField.setText("Invalid input");
        }
    }

    private double convertTemperature(double value, String from, String to) {
        // Convert to Celsius first
        double celsius = value;
        if (from.equals("Fahrenheit")) {
            celsius = (value - 32) * 5.0 / 9.0;
        } else if (from.equals("Kelvin")) {
            celsius = value - 273.15;
        }

        // Convert from Celsius to target
        if (to.equals("Fahrenheit")) {
            return celsius * 9.0 / 5.0 + 32;
        } else if (to.equals("Kelvin")) {
            return celsius + 273.15;
        }

        return celsius;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new AdvancedCalculator().setVisible(true);
        });
    }
}