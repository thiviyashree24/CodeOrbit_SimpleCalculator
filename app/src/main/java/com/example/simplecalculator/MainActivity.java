package com.example.simplecalculator;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import android.view.SoundEffectConstants;
import android.view.View;
import android.media.MediaPlayer;
import android.app.AlertDialog;
import org.json.JSONArray;
public class MainActivity extends AppCompatActivity {
    TextView tvDisplay;
    private MediaPlayer clickSound;
    private void playCuteSound(View view) {
        if (clickSound != null) {
            clickSound.release();
            clickSound = null;
        }
        clickSound = MediaPlayer.create(
                MainActivity.this,
                 R.raw.click
        );
        if (clickSound != null) {
            clickSound.setVolume(1.0f, 1.0f);
            clickSound.setOnCompletionListener(mp -> {
                mp.release();
                if (clickSound == mp) {
                    clickSound = null;
                }
            });
            clickSound.start();
        }
    }
    double firstValue = 0;
    String operator = "";
    boolean startNewNumber = true;
    boolean hasError = false;
    String currentInput = "0";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());
                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );
                    return insets;
                });
        tvDisplay = findViewById(R.id.tvDisplay);
        setupNumberButtons();
        setupOperatorButtons();
        setupActionButtons();
        setupHistoryButton();
        updateDisplay();
        MediaPlayer testPlayer = MediaPlayer.create(
                MainActivity.this,
                R.raw.click
        );
        if (testPlayer != null) {
            testPlayer.setVolume(1.0f, 1.0f);
            testPlayer.start();
            android.util.Log.d("SOUND_TEST", "WAV sound started");
            testPlayer.setOnCompletionListener(mp -> {
                mp.release();
            });
        }
    }
    // NUMBER BUTTONS
    private void setupNumberButtons() {
        int[] numberIds = {
                R.id.btn0,
                R.id.btn1,
                R.id.btn2,
                R.id.btn3,
                R.id.btn4,
                R.id.btn5,
                R.id.btn6,
                R.id.btn7,
                R.id.btn8,
                R.id.btn9
        };
        for (int i = 0; i < numberIds.length; i++) {
            final String number = String.valueOf(i);
            Button button = findViewById(numberIds[i]);
            button.setOnClickListener(v -> {
                playCuteSound(v);
                if (hasError) clearAll();
                if (startNewNumber) {
                    currentInput = number;
                    startNewNumber = false;
                } else {
                    if (currentInput.equals("0")) {
                        currentInput = number;
                    } else if (currentInput.length() < 15) {
                        currentInput += number;
                    }
                }
                updateDisplay();
            });
        }
    }
    // OPERATOR BUTTONS
    private void setupOperatorButtons() {
        findViewById(R.id.btnPlus).setOnClickListener(v -> {
            playCuteSound(v);
            setOperator("+");
        });
        findViewById(R.id.btnMinus).setOnClickListener(v -> {
            playCuteSound(v);
            setOperator("-");
        });
        findViewById(R.id.btnMultiply).setOnClickListener(v -> {
            playCuteSound(v);
            setOperator("*");
        });
        findViewById(R.id.btnDivide).setOnClickListener(v -> {
            playCuteSound(v);
            setOperator("/");
        });
    }
    private void setOperator(String newOperator) {
        if (hasError) return;
        double value = Double.parseDouble(currentInput);
        if (!operator.isEmpty() && !startNewNumber) {
            if (!calculate()) return;
            value = firstValue;
        } else if (operator.isEmpty()) {
            firstValue = value;
        }
        firstValue = value;
        operator = newOperator;
        startNewNumber = true;
    }
    // ACTION BUTTONS
    private void setupActionButtons() {
        // ALL CLEAR
        findViewById(R.id.btnAC).setOnClickListener(v -> {
            playCuteSound(v);
            clearAll();
        });
        // DELETE
        findViewById(R.id.btnDelete).setOnClickListener(v -> {
            playCuteSound(v);
            if (hasError) {
                clearAll();
                return;
            }
            if (!startNewNumber) {
                if (currentInput.length() > 1) {
                    currentInput = currentInput.substring(
                            0, currentInput.length() - 1);
                } else {
                    currentInput = "0";
                }
                if (currentInput.equals("-")) {
                    currentInput = "0";
                }
                updateDisplay();
            }
        });
        // DECIMAL
        findViewById(R.id.btnDot).setOnClickListener(v -> {
            playCuteSound(v);
            if (hasError) clearAll();

            if (startNewNumber) {
                currentInput = "0.";
                startNewNumber = false;
            } else if (!currentInput.contains(".")) {
                currentInput += ".";
            }
            updateDisplay();
        });
        // PERCENTAGE
        findViewById(R.id.btnPercent).setOnClickListener(v -> {
            playCuteSound(v);
            if (hasError) return;
            double value = Double.parseDouble(currentInput);
            value = value / 100.0;
            currentInput = formatNumber(value);
            startNewNumber = true;
            updateDisplay();
        });
        // EQUAL
        findViewById(R.id.btnEqual).setOnClickListener(v -> {
            playCuteSound(v);
            if (!operator.isEmpty() && !startNewNumber) {
                calculate();
                operator = "";
                startNewNumber = true;
            }
        });
    }
    private void saveCalculation(String calculation) {
        android.content.SharedPreferences prefs =
                getSharedPreferences("CalculatorHistory", MODE_PRIVATE);
        String savedHistory = prefs.getString("history", "[]");
        try {
            JSONArray historyArray = new JSONArray(savedHistory);
            historyArray.put(calculation);
            prefs.edit()
                    .putString("history", historyArray.toString())
                    .apply();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    // CALCULATION
    private boolean calculate() {
        double secondValue = Double.parseDouble(currentInput);
        double result = 0;
        switch (operator) {
            case "+":
                result = firstValue + secondValue;
                break;
            case "-":
                result = firstValue - secondValue;
                break;
            case "*":
                result = firstValue * secondValue;
                break;
            case "/":
                if (secondValue == 0) {
                    showError();
                    return false;
                }
                result = firstValue / secondValue;
                break;
        }
        if (Double.isNaN(result) || Double.isInfinite(result)) {
            showError();
            return false;
        }
        saveCalculation(
                formatNumber(firstValue) + " " +
                        operator + " " +
                        formatNumber(secondValue) + " = " +
                        formatNumber(result)
        );
        firstValue = result;
        currentInput = formatNumber(result);
        updateDisplay();
        return true;
    }
    // CLEAR ALL
    private void clearAll() {
        firstValue = 0;
        operator = "";
        currentInput = "0";
        startNewNumber = true;
        hasError = false;
        updateDisplay();
    }
    // ERROR HANDLING
    private void showError() {
        currentInput = "Error";
        operator = "";
        firstValue = 0;
        startNewNumber = true;
        hasError = true;
        tvDisplay.setText("Error");
    }
    // FORMAT RESULT
    private String formatNumber(double value) {
        DecimalFormatSymbols symbols =
                new DecimalFormatSymbols(Locale.US);
        DecimalFormat decimalFormat =
                new DecimalFormat("0.##########", symbols);
        decimalFormat.setGroupingUsed(false);
        return decimalFormat.format(value);
    }
    private void setupHistoryButton() {
        findViewById(R.id.btnHistory).setOnClickListener(v -> {
            android.content.SharedPreferences prefs =
                    getSharedPreferences("CalculatorHistory", MODE_PRIVATE);
            String savedHistory = prefs.getString("history", "[]");
            StringBuilder historyText = new StringBuilder();
            try {
                JSONArray historyArray = new JSONArray(savedHistory);

                for (int i = historyArray.length() - 1; i >= 0; i--) {
                    historyText.append("✦  ");
                    historyText.append(historyArray.getString(i));
                    historyText.append("\n\n");
                }
            } catch (Exception e) {
                historyText.append("No history available");
            }
            if (historyText.length() == 0) {
                historyText.append("No history yet");
            }
            int padding = (int) (20 * getResources()
                    .getDisplayMetrics().density);
            android.widget.LinearLayout layout =
                    new android.widget.LinearLayout(this);
            layout.setOrientation(android.widget.LinearLayout.VERTICAL);
            layout.setPadding(padding, padding, padding, padding);
            android.graphics.drawable.GradientDrawable background =
                    new android.graphics.drawable.GradientDrawable();
            background.setColor(android.graphics.Color.rgb(255, 248, 242));
            background.setCornerRadius(padding * 1.4f);
            background.setStroke(padding / 20,
                    android.graphics.Color.rgb(245, 205, 185));
            layout.setBackground(background);
            android.widget.TextView title =
                    new android.widget.TextView(this);
            title.setText("Calculation History");
            title.setTextSize(23);
            title.setTypeface(null, android.graphics.Typeface.BOLD);
            title.setTextColor(android.graphics.Color.rgb(168, 95, 76));
            title.setPadding(0, 0, 0, padding);
            layout.addView(title);

            android.widget.ScrollView scrollView =
                    new android.widget.ScrollView(this);

            android.widget.TextView message =
                    new android.widget.TextView(this);
            message.setText(historyText.toString());
            message.setTextSize(17);
            message.setTextColor(android.graphics.Color.rgb(117, 70, 60));
            message.setLineSpacing(5, 1.0f);
            message.setPadding(0, padding / 2, 0, padding);
            scrollView.addView(message);
            layout.addView(scrollView,
                    new android.widget.LinearLayout.LayoutParams(
                            -1, (int) (260 * getResources()
                            .getDisplayMetrics().density)));
            AlertDialog dialog = new AlertDialog.Builder(MainActivity.this)
                    .setView(layout)
                    .setPositiveButton("CLOSE", null)
                    .create();
            dialog.setOnShowListener(d -> {

                dialog.getWindow().setBackgroundDrawable(
                        new android.graphics.drawable.ColorDrawable(
                                android.graphics.Color.TRANSPARENT));
                dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                        .setTextColor(
                                android.graphics.Color.rgb(168, 95, 76));
            });
            dialog.show();
        });
    }
    // UPDATE DISPLAY
    private void updateDisplay() {
        tvDisplay.setText(currentInput);
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (clickSound != null) {
            clickSound.release();
            clickSound = null;
        }
    }
}