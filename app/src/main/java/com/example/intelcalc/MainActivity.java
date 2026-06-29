package com.example.intelcalc; // ← change this to YOUR package name

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends AppCompatActivity {

    private TextView tvDisplay, tvResult;

    private String currentInput = "";
    private double firstNumber = 0;
    private String operator = "";
    private boolean justCalculated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvDisplay = findViewById(R.id.tvDisplay);
        tvResult  = findViewById(R.id.tvResult);

        // Number buttons
        setNumBtn(R.id.btn0, "0");
        setNumBtn(R.id.btn1, "1");
        setNumBtn(R.id.btn2, "2");
        setNumBtn(R.id.btn3, "3");
        setNumBtn(R.id.btn4, "4");
        setNumBtn(R.id.btn5, "5");
        setNumBtn(R.id.btn6, "6");
        setNumBtn(R.id.btn7, "7");
        setNumBtn(R.id.btn8, "8");
        setNumBtn(R.id.btn9, "9");
        setNumBtn(R.id.btnDot, ".");

        // Operator buttons
        setOpBtn(R.id.btnAdd, "+");
        setOpBtn(R.id.btnSub, "−");
        setOpBtn(R.id.btnMul, "×");
        setOpBtn(R.id.btnDiv, "÷");
        setOpBtn(R.id.btnPow, "xʸ");
        setOpBtn(R.id.btnNPR, "nPr");
        setOpBtn(R.id.btnNCR, "nCr");

        // Control buttons
        findViewById(R.id.btnEq).setOnClickListener(v -> calculate());
        findViewById(R.id.btnClear).setOnClickListener(v -> clear());
        findViewById(R.id.btnNegate).setOnClickListener(v -> negate());
        findViewById(R.id.btnPercent).setOnClickListener(v -> percent());

        // Scientific buttons
        findViewById(R.id.btnSin).setOnClickListener(v  -> applyTrig("sin"));
        findViewById(R.id.btnCos).setOnClickListener(v  -> applyTrig("cos"));
        findViewById(R.id.btnTan).setOnClickListener(v  -> applyTrig("tan"));
        findViewById(R.id.btnSinh).setOnClickListener(v -> applyTrig("sinh"));
        findViewById(R.id.btnCosh).setOnClickListener(v -> applyTrig("cosh"));
        findViewById(R.id.btnTanh).setOnClickListener(v -> applyTrig("tanh"));
        findViewById(R.id.btnSqrt).setOnClickListener(v -> applyUnary("√"));
        findViewById(R.id.btnSq).setOnClickListener(v   -> applyUnary("x²"));
        findViewById(R.id.btnLog).setOnClickListener(v  -> applyUnary("log"));
        findViewById(R.id.btnLn).setOnClickListener(v   -> applyUnary("ln"));
        findViewById(R.id.btnFact).setOnClickListener(v -> applyUnary("n!"));
        findViewById(R.id.btnInv).setOnClickListener(v  -> applyUnary("1/x"));
        findViewById(R.id.btnAbs).setOnClickListener(v  -> applyUnary("|x|"));
        findViewById(R.id.btnPi).setOnClickListener(v   -> insertConstant(Math.PI));
        findViewById(R.id.btnE).setOnClickListener(v    -> insertConstant(Math.E));

        // Scientific panel toggle
        LinearLayout sciPanel = findViewById(R.id.sciPanel);
        Button btnToggleSci   = findViewById(R.id.btnToggleSci);

        btnToggleSci.setOnClickListener(v -> {
            if (sciPanel.getVisibility() == View.GONE) {
                sciPanel.setVisibility(View.VISIBLE);
                btnToggleSci.setText("▼  Scientific");
            } else {
                sciPanel.setVisibility(View.GONE);
                btnToggleSci.setText("▲  Scientific");
            }
        });
    }

    // ── Button setup helpers ───────────────────────────────────────────────

    private void setNumBtn(int id, String digit) {
        findViewById(id).setOnClickListener(v -> appendDigit(digit));
    }

    private void setOpBtn(int id, String op) {
        findViewById(id).setOnClickListener(v -> setOperator(op));
    }

    // ── Input logic ────────────────────────────────────────────────────────

    private void appendDigit(String digit) {
        if (justCalculated) {
            currentInput = "";
            justCalculated = false;
        }
        if (digit.equals(".") && currentInput.contains(".")) return;
        currentInput += digit;
        tvDisplay.setText(currentInput);
        tvResult.setText("");
    }

    private void setOperator(String op) {
        if (currentInput.isEmpty() && operator.isEmpty()) return;

        if (!currentInput.isEmpty() && !operator.isEmpty()) {
            calculate();
        }

        if (!currentInput.isEmpty()) {
            firstNumber = Double.parseDouble(currentInput);
        }

        operator     = op;
        currentInput = "";
        tvResult.setText(formatNum(firstNumber) + " " + op);
    }

    // ── Equals ────────────────────────────────────────────────────────────

    private void calculate() {
        if (operator.isEmpty() || currentInput.isEmpty()) return;

        double second = Double.parseDouble(currentInput);
        double result;

        switch (operator) {
            case "+":   result = firstNumber + second; break;
            case "−":   result = firstNumber - second; break;
            case "×":   result = firstNumber * second; break;
            case "÷":
                if (second == 0) { showError("Cannot divide by 0"); return; }
                result = firstNumber / second;
                break;
            case "xʸ":  result = Math.pow(firstNumber, second); break;
            case "nPr": result = permutation((long) firstNumber, (long) second); break;
            case "nCr": result = combination((long) firstNumber, (long) second); break;
            default: return;
        }

        tvResult.setText(formatNum(firstNumber) + " " + operator + " " + formatNum(second) + " =");
        tvDisplay.setText(formatNum(result));
        currentInput   = String.valueOf(result);
        operator       = "";
        justCalculated = true;
    }

    // ── Unary operations ──────────────────────────────────────────────────

    private void applyUnary(String func) {
        if (currentInput.isEmpty()) return;
        double x = Double.parseDouble(currentInput);
        double result;

        switch (func) {
            case "√":
                if (x < 0) { showError("Invalid input"); return; }
                result = Math.sqrt(x); break;
            case "x²":  result = x * x; break;
            case "log":
                if (x <= 0) { showError("Invalid input"); return; }
                result = Math.log10(x); break;
            case "ln":
                if (x <= 0) { showError("Invalid input"); return; }
                result = Math.log(x); break;
            case "n!":
                if (x < 0 || x != Math.floor(x)) { showError("Integer only"); return; }
                result = factorial((long) x); break;
            case "1/x":
                if (x == 0) { showError("Cannot divide by 0"); return; }
                result = 1.0 / x; break;
            case "|x|": result = Math.abs(x); break;
            default: return;
        }

        tvResult.setText(func + "(" + formatNum(x) + ") =");
        tvDisplay.setText(formatNum(result));
        currentInput   = String.valueOf(result);
        justCalculated = true;
    }

    private void applyTrig(String func) {
        if (currentInput.isEmpty()) return;
        double x = Double.parseDouble(currentInput);
        double result;

        switch (func) {
            case "sin":  result = Math.sin(Math.toRadians(x)); break;
            case "cos":  result = Math.cos(Math.toRadians(x)); break;
            case "tan":
                if (x % 180 == 90) { showError("Undefined"); return; }
                result = Math.tan(Math.toRadians(x)); break;
            case "sinh": result = Math.sinh(x); break;
            case "cosh": result = Math.cosh(x); break;
            case "tanh": result = Math.tanh(x); break;
            default: return;
        }

        tvResult.setText(func + "(" + formatNum(x) + "°) =");
        tvDisplay.setText(formatNum(result));
        currentInput   = String.valueOf(result);
        justCalculated = true;
    }

    // ── Utility operations ────────────────────────────────────────────────

    private void negate() {
        if (currentInput.isEmpty()) return;
        double val = Double.parseDouble(currentInput) * -1;
        currentInput = String.valueOf(val);
        tvDisplay.setText(formatNum(val));
    }

    private void percent() {
        if (currentInput.isEmpty()) return;
        double val = Double.parseDouble(currentInput) / 100.0;
        currentInput = String.valueOf(val);
        tvDisplay.setText(formatNum(val));
    }

    private void insertConstant(double value) {
        currentInput = String.valueOf(value);
        tvDisplay.setText(formatNum(value));
        justCalculated = false;
    }

    private void clear() {
        currentInput   = "";
        firstNumber    = 0;
        operator       = "";
        justCalculated = false;
        tvDisplay.setText("0");
        tvResult.setText("");
    }

    // ── Math helpers ──────────────────────────────────────────────────────

    private double factorial(long n) {
        if (n == 0 || n == 1) return 1;
        double result = 1;
        for (long i = 2; i <= n; i++) result *= i;
        return result;
    }

    private double permutation(long n, long r) {
        if (r > n) { showError("r cannot exceed n"); return Double.NaN; }
        return factorial(n) / factorial(n - r);
    }

    private double combination(long n, long r) {
        if (r > n) { showError("r cannot exceed n"); return Double.NaN; }
        return factorial(n) / (factorial(r) * factorial(n - r));
    }

    private String formatNum(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) return "Error";
        if (value == Math.floor(value) && !Double.isInfinite(value) && Math.abs(value) < 1e15) {
            return String.valueOf((long) value);
        }
        return String.format("%.10g", value).replaceAll("0+$", "").replaceAll("\\.$", "");
    }

    private void showError(String msg) {
        tvDisplay.setText(msg);
        tvResult.setText("");
        currentInput = "";
    }
}