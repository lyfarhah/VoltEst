package com.example.voltest;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    EditText etKwh;
    LinearLayout layoutRebateIndicator, btnHistory, btnAbout;
    TextView tvSelectedMonthLabel, tvAutoRebateBadge, tvTotalCharges, tvRateBreakdown, tvFinalCost;
    Button btnCalculate, btnSave;
    Button[] monthButtons = new Button[12];

    String[] fullMonths = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};
    int selectedMonthIndex;

    DataHelper dbHelper;
    double lastKwh = 0, lastTotal = 0, lastRebate = 0, lastFinal = 0;
    String lastMonth = "";
    boolean hasCalculated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DataHelper(this);

        etKwh = findViewById(R.id.etKwh);
        layoutRebateIndicator = findViewById(R.id.layoutRebateIndicator);
        tvSelectedMonthLabel = findViewById(R.id.tvSelectedMonthLabel);
        tvAutoRebateBadge = findViewById(R.id.tvAutoRebateBadge);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvRateBreakdown = findViewById(R.id.tvRateBreakdown);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        btnHistory = findViewById(R.id.btnHistory);
        btnAbout = findViewById(R.id.btnAbout);

        int[] monthIds = {R.id.btnJan, R.id.btnFeb, R.id.btnMar, R.id.btnApr,
                R.id.btnMay, R.id.btnJun, R.id.btnJul, R.id.btnAug,
                R.id.btnSep, R.id.btnOct, R.id.btnNov, R.id.btnDec};

        for (int i = 0; i < 12; i++) {
            final int index = i;
            monthButtons[i] = findViewById(monthIds[i]);
            monthButtons[i].setOnClickListener(v -> {
                selectMonth(index, false);
                hasCalculated = false;
                updateLiveRebateIndicator(etKwh.getText().toString().trim());
            });
        }

        int currentMonth = Calendar.getInstance().get(Calendar.MONTH);
        selectMonth(currentMonth, true);

        setupPresetButton(R.id.btnPreset100, "100");
        setupPresetButton(R.id.btnPreset150, "150");
        setupPresetButton(R.id.btnPreset200, "200");
        setupPresetButton(R.id.btnPreset250, "250");
        setupPresetButton(R.id.btnPreset300, "300");

        etKwh.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                hasCalculated = false;
                updateLiveRebateIndicator(s.toString().trim());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        btnCalculate.setOnClickListener(v -> calculateBill());

        btnSave.setOnClickListener(v -> {
            if (!hasCalculated) {
                Toast.makeText(this, "Tap Calculate first before saving.", Toast.LENGTH_SHORT).show();
                return;
            }
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            db.execSQL("INSERT INTO bills (month, kwh, total_charges, rebate, final_cost) VALUES ('" +
                    lastMonth + "', " + lastKwh + ", " + lastTotal + ", " + lastRebate + ", " + lastFinal + ")");
            Toast.makeText(getApplicationContext(), "Saved " + lastMonth + " bill to history", Toast.LENGTH_SHORT).show();
            hasCalculated = false;
        });

        btnHistory.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, HistoryActivity.class)));
        btnAbout.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AboutActivity.class)));
    }

    private void setupPresetButton(int buttonId, String value) {
        Button btn = findViewById(buttonId);
        btn.setOnClickListener(v -> {
            etKwh.setText(value);
            etKwh.setSelection(value.length());
            etKwh.setError(null);
            hasCalculated = false;
            tvTotalCharges.setText("RM 0.00");
            tvFinalCost.setText("RM 0.00");
            tvRateBreakdown.setText("Tap Calculate to view bill for " + value + " kWh.");
        });
    }

    private void selectMonth(int index, boolean isDefault) {
        selectedMonthIndex = index;
        int activeBg = ContextCompat.getColor(this, R.color.primary_indigo);
        int activeText = ContextCompat.getColor(this, android.R.color.white);
        int inactiveBg = ContextCompat.getColor(this, R.color.tint_bg);
        int inactiveText = ContextCompat.getColor(this, R.color.text_dark);

        for (int i = 0; i < 12; i++) {
            if (i == index) {
                monthButtons[i].setBackgroundTintList(ColorStateList.valueOf(activeBg));
                monthButtons[i].setTextColor(activeText);
            } else {
                monthButtons[i].setBackgroundTintList(ColorStateList.valueOf(inactiveBg));
                monthButtons[i].setTextColor(inactiveText);
            }
        }
        tvSelectedMonthLabel.setText(fullMonths[index] + (isDefault ? " (Current)" : ""));
    }

    public static double getAutoRebate(double kwh, String month) {
        double baseRebate;
        if (kwh <= 200) baseRebate = 4.0;
        else if (kwh <= 300) baseRebate = 2.5;
        else if (kwh <= 600) baseRebate = 1.0;
        else baseRebate = 0.0;

        boolean isOffPeakMonth = month.equals("February") || month.equals("April")
                || month.equals("September") || month.equals("November");
        if (isOffPeakMonth && baseRebate > 0.0) {
            baseRebate = Math.min(5.0, baseRebate + 1.0);
        }
        return baseRebate;
    }

    private void updateLiveRebateIndicator(String input) {
        if (input.isEmpty()) {
            layoutRebateIndicator.setBackgroundColor(ContextCompat.getColor(this, R.color.tint_bg));
            tvAutoRebateBadge.setTextColor(ContextCompat.getColor(this, R.color.primary_indigo));
            tvAutoRebateBadge.setText("Enter kWh to see tier");
            return;
        }
        try {
            double kwh = Double.parseDouble(input);
            if (kwh < 1 || kwh > 1000) {
                layoutRebateIndicator.setBackgroundColor(ContextCompat.getColor(this, R.color.status_red_bg));
                tvAutoRebateBadge.setTextColor(ContextCompat.getColor(this, R.color.status_red_text));
                tvAutoRebateBadge.setText("Out of range (1–1000 kWh)");
                return;
            }
            String currentMonthName = fullMonths[selectedMonthIndex];
            double rebate = getAutoRebate(kwh, currentMonthName);
            if (rebate >= 4.0) {
                layoutRebateIndicator.setBackgroundColor(ContextCompat.getColor(this, R.color.status_green_bg));
                tvAutoRebateBadge.setTextColor(ContextCompat.getColor(this, R.color.status_green_text));
                tvAutoRebateBadge.setText(String.format("%.1f%% (High Rebate · Low Usage)", rebate));
            } else if (rebate > 0.0) {
                layoutRebateIndicator.setBackgroundColor(ContextCompat.getColor(this, R.color.status_amber_bg));
                tvAutoRebateBadge.setTextColor(ContextCompat.getColor(this, R.color.status_amber_text));
                tvAutoRebateBadge.setText(String.format("%.1f%% (Moderate Usage)", rebate));
            } else {
                layoutRebateIndicator.setBackgroundColor(ContextCompat.getColor(this, R.color.status_red_bg));
                tvAutoRebateBadge.setTextColor(ContextCompat.getColor(this, R.color.status_red_text));
                tvAutoRebateBadge.setText("0.0% (No Rebate · High Usage)");
            }
        } catch (NumberFormatException e) {
            tvAutoRebateBadge.setText("Invalid number");
        }
    }

    private void calculateBill() {
        String input = etKwh.getText().toString().trim();
        if (input.isEmpty()) {
            etKwh.setError("Enter a value between 1 and 1000");
            etKwh.requestFocus();
            return;
        }

        double kwh = Double.parseDouble(input);
        if (kwh < 1 || kwh > 1000) {
            etKwh.setError("Enter a value between 1 and 1000");
            etKwh.requestFocus();
            return;
        }

        double total;
        String breakdown;
        if (kwh <= 200) {
            total = kwh * 0.218;
            breakdown = String.format("%.0f kWh × 21.8 sen", kwh);
        } else if (kwh <= 300) {
            double b2 = kwh - 200;
            total = (200 * 0.218) + (b2 * 0.334);
            breakdown = String.format("200 kWh × 21.8 sen + %.0f kWh × 33.4 sen", b2);
        } else if (kwh <= 600) {
            double b3 = kwh - 300;
            total = (200 * 0.218) + (100 * 0.334) + (b3 * 0.516);
            breakdown = String.format("200 kWh × 21.8 sen + 100 kWh × 33.4 sen + %.0f kWh × 51.6 sen", b3);
        } else {
            double b4 = kwh - 600;
            total = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + (b4 * 0.546);
            breakdown = String.format("200 × 21.8 + 100 × 33.4 + 300 × 51.6 + %.0f × 54.6 sen", b4);
        }

        String monthName = fullMonths[selectedMonthIndex];
        double rebate = getAutoRebate(kwh, monthName);
        double finalCost = total - (total * (rebate / 100.0));

        tvTotalCharges.setText(String.format("RM %.2f", total));
        tvRateBreakdown.setText(breakdown);
        tvFinalCost.setText(String.format("RM %.2f", finalCost));

        lastMonth = monthName;
        lastKwh = kwh;
        lastTotal = total;
        lastRebate = rebate;
        lastFinal = finalCost;
        hasCalculated = true;

        Toast.makeText(this, "Calculated for " + lastMonth, Toast.LENGTH_SHORT).show();
    }
}