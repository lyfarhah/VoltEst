package com.example.voltest;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    Spinner spinnerDetailMonth;
    EditText etDetailKwh;
    TextView tvDetailSummary;
    Button btnUpdateBill, btnDeleteBill, btnDetailBack;

    DataHelper dbHelper;
    int billId;
    String[] months = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        dbHelper = new DataHelper(this);
        billId = getIntent().getIntExtra("bill_id", -1);

        spinnerDetailMonth = findViewById(R.id.spinnerDetailMonth);
        etDetailKwh = findViewById(R.id.etDetailKwh);
        tvDetailSummary = findViewById(R.id.tvDetailSummary);
        btnUpdateBill = findViewById(R.id.btnUpdateBill);
        btnDeleteBill = findViewById(R.id.btnDeleteBill);
        btnDetailBack = findViewById(R.id.btnDetailBack);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, months);
        spinnerDetailMonth.setAdapter(adapter);

        loadBillDetails();

        // Stays on Detail screen after updating so user sees recalculated summary
        btnUpdateBill.setOnClickListener(v -> updateBill());

        btnDeleteBill.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete record")
                    .setMessage("Delete this record? This cannot be undone.")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        SQLiteDatabase db = dbHelper.getWritableDatabase();
                        db.execSQL("DELETE FROM bills WHERE id = " + billId);
                        Toast.makeText(getApplicationContext(), "Record deleted", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        btnDetailBack.setOnClickListener(v -> finish());
    }

    private void loadBillDetails() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM bills WHERE id = " + billId, null);
        if (cursor.moveToFirst()) {
            String month = cursor.getString(1);
            double kwh = cursor.getDouble(2);
            double total = cursor.getDouble(3);
            double rebate = cursor.getDouble(4);
            double finalCost = cursor.getDouble(5);

            for (int i = 0; i < months.length; i++) {
                if (months[i].equals(month)) {
                    spinnerDetailMonth.setSelection(i);
                    break;
                }
            }
            etDetailKwh.setText(String.valueOf(kwh));
            tvDetailSummary.setText(String.format(
                    "Month: %s\nUnits Used: %.1f kWh\nTotal Charges: RM %.2f\nRebate (Auto): %.1f%%\nFinal Cost: RM %.2f",
                    month, kwh, total, rebate, finalCost));
        }
        cursor.close();
    }

    private void updateBill() {
        String kwhStr = etDetailKwh.getText().toString().trim();

        if (kwhStr.isEmpty()) {
            etDetailKwh.setError("Enter a value between 1 and 1000");
            return;
        }

        double kwh = Double.parseDouble(kwhStr);

        if (kwh < 1 || kwh > 1000) {
            etDetailKwh.setError("Enter a value between 1 and 1000");
            return;
        }

        double total;
        if (kwh <= 200) total = kwh * 0.218;
        else if (kwh <= 300) total = (200 * 0.218) + ((kwh - 200) * 0.334);
        else if (kwh <= 600) total = (200 * 0.218) + (100 * 0.334) + ((kwh - 300) * 0.516);
        else total = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((kwh - 600) * 0.546);

        String month = spinnerDetailMonth.getSelectedItem().toString();
        double rebate = MainActivity.getAutoRebate(kwh, month);
        double finalCost = total - (total * (rebate / 100.0));

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL("UPDATE bills SET month='" + month + "', kwh=" + kwh +
                ", total_charges=" + total + ", rebate=" + rebate +
                ", final_cost=" + finalCost + " WHERE id=" + billId);

        // Refresh the top summary card immediately so user sees what changed
        loadBillDetails();
        Toast.makeText(getApplicationContext(), "Updated " + month + " (RM " + String.format("%.2f", finalCost) + ")", Toast.LENGTH_LONG).show();
    }
}