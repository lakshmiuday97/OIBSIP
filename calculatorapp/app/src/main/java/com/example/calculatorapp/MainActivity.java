package com.example.calculatorapp;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.google.android.material.button.MaterialButton;
import java.text.DecimalFormat;

/**
 * MainActivity for a functional Calculator Android Application.
 * This class handles all user interactions and mathematical evaluations.
 */
public class MainActivity extends AppCompatActivity {

    private TextView tvDisplay;
    private StringBuilder currentExpression;
    private boolean isError = false;
    private boolean hasResult = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Handle edge-to-edge system bars
        View mainView = findViewById(R.id.main);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        initializeVariables();
        initializeViews();
        setupButtonListeners();
    }

    /**
     * Initializes internal variables.
     */
    private void initializeVariables() {
        currentExpression = new StringBuilder("0");
    }

    /**
     * Finds and initializes view components.
     */
    private void initializeViews() {
        tvDisplay = findViewById(R.id.tvDisplay);
    }

    /**
     * Sets up click listeners for all calculator buttons.
     */
    private void setupButtonListeners() {
        // Number buttons 0-9
        int[] numberIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        };
        for (int id : numberIds) {
            findViewById(id).setOnClickListener(v -> {
                MaterialButton b = (MaterialButton) v;
                appendNumber(b.getText().toString());
            });
        }

        // Operator buttons
        findViewById(R.id.btnPlus).setOnClickListener(v -> appendOperator("+"));
        findViewById(R.id.btnMinus).setOnClickListener(v -> appendOperator("−"));
        findViewById(R.id.btnMultiply).setOnClickListener(v -> appendOperator("×"));
        findViewById(R.id.btnDivide).setOnClickListener(v -> appendOperator("÷"));

        // Special buttons
        findViewById(R.id.btnDot).setOnClickListener(v -> appendDecimal());
        findViewById(R.id.btnClear).setOnClickListener(v -> clearCalculator());
        findViewById(R.id.btnBackspace).setOnClickListener(v -> backspace());
        findViewById(R.id.btnEqual).setOnClickListener(v -> evaluateExpression());
    }

    /**
     * Appends a digit to the current expression.
     */
    private void appendNumber(String number) {
        if (isError) {
            resetAfterError();
        } else if (hasResult) {
            // If user starts typing a number after a result, start a new calculation
            currentExpression.setLength(0);
            hasResult = false;
        }

        if (currentExpression.toString().equals("0")) {
            currentExpression.setLength(0);
        }

        currentExpression.append(number);
        updateDisplay();
    }

    /**
     * Appends an operator, handling consecutive operators by replacement.
     */
    private void appendOperator(String operator) {
        if (isError) return;
        
        hasResult = false;
        String expression = currentExpression.toString();

        if (expression.isEmpty() || expression.equals("0")) {
            if (operator.equals("−")) {
                currentExpression.setLength(0);
                currentExpression.append("−");
            }
            updateDisplay();
            return;
        }

        if (isOperator(getLastChar())) {
            // Replace the last operator with the new one
            currentExpression.setLength(currentExpression.length() - 1);
        }

        currentExpression.append(operator);
        updateDisplay();
    }

    /**
     * Handles decimal point input, preventing multiple dots in one number.
     */
    private void appendDecimal() {
        if (isError || hasResult) {
            currentExpression.setLength(0);
            currentExpression.append("0");
            isError = false;
            hasResult = false;
        }

        String expression = currentExpression.toString();
        String[] parts = expression.split("[+−×÷]");
        String lastPart = parts.length > 0 ? parts[parts.length - 1] : "";

        if (!lastPart.contains(".")) {
            if (lastPart.isEmpty() || isOperator(getLastChar())) {
                currentExpression.append("0");
            }
            currentExpression.append(".");
        }
        updateDisplay();
    }

    /**
     * Resets the entire calculator.
     */
    private void clearCalculator() {
        currentExpression.setLength(0);
        currentExpression.append("0");
        isError = false;
        hasResult = false;
        updateDisplay();
    }

    /**
     * Deletes the last entered character.
     */
    private void backspace() {
        if (isError) {
            resetAfterError();
            return;
        }

        if (currentExpression.length() > 0) {
            currentExpression.setLength(currentExpression.length() - 1);
        }

        if (currentExpression.length() == 0) {
            currentExpression.append("0");
        }
        updateDisplay();
    }

    /**
     * Resets state after an error occurs.
     */
    private void resetAfterError() {
        currentExpression.setLength(0);
        isError = false;
        hasResult = false;
    }

    /**
     * Evaluates the expression and handles errors.
     */
    private void evaluateExpression() {
        if (isError || currentExpression.length() == 0) return;

        String expr = currentExpression.toString();
        
        // Trim trailing operators
        while (!expr.isEmpty() && isOperator(expr.charAt(expr.length() - 1))) {
            expr = expr.substring(0, expr.length() - 1);
        }

        if (expr.isEmpty() || expr.equals("−")) return;

        try {
            double result = parseAndCalculate(expr);
            
            if (Double.isInfinite(result) || Double.isNaN(result)) {
                displayError();
            } else {
                DecimalFormat df = new DecimalFormat("0.#######");
                String formatted = df.format(result);
                currentExpression.setLength(0);
                currentExpression.append(formatted);
                hasResult = true;
                updateDisplay();
            }
        } catch (Exception e) {
            displayError();
        }
    }

    /**
     * Internal calculator logic using recursive descent parsing.
     */
    private double parseAndCalculate(String expression) {
        final String formula = expression.replace('−', '-').replace('×', '*').replace('÷', '/');
        
        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < formula.length()) ? formula.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < formula.length()) throw new RuntimeException("Unexpected: " + (char)ch);
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if      (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if      (eat('*')) x *= parseFactor();
                    else if (eat('/')) {
                        double v = parseFactor();
                        if (v == 0) throw new ArithmeticException("Divide by zero");
                        x /= v;
                    }
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();

                double x;
                int startPos = this.pos;
                if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(formula.substring(startPos, this.pos));
                } else {
                    throw new RuntimeException("Unexpected: " + (char)ch);
                }
                return x;
            }
        }.parse();
    }

    private void displayError() {
        tvDisplay.setText(getString(R.string.error_message));
        isError = true;
        currentExpression.setLength(0);
        currentExpression.append("0");
    }

    private void updateDisplay() {
        tvDisplay.setText(currentExpression.toString());
    }

    private char getLastChar() {
        if (currentExpression.length() == 0) return ' ';
        return currentExpression.charAt(currentExpression.length() - 1);
    }

    private boolean isOperator(char c) {
        return c == '+' || c == '−' || c == '×' || c == '÷';
    }
}
