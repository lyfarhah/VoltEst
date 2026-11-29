package com.example.voltest;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    ListView listViewBills;
    Button btnBackCalc;
    DataHelper dbHelper;

    ArrayList<Integer> billIds = new ArrayList<>();
    ArrayList<String> months = new ArrayList<>();
    ArrayList<String> finalCosts = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        dbHelper = new DataHelper(this);
        listViewBills = findViewById(R.id.listViewBills);
        btnBackCalc = findViewById(R.id.btnBackCalc);

        btnBackCalc.setOnClickListener(v -> finish());

        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);
            intent.putExtra("bill_id", billIds.get(position));
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    private void refreshList() {
        billIds.clear();
        months.clear();
        finalCosts.clear();

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, month, final_cost FROM bills ORDER BY id DESC", null);

        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No saved bills yet.", Toast.LENGTH_SHORT).show();
        } else {
            while (cursor.moveToNext()) {
                billIds.add(cursor.getInt(0));
                months.add(cursor.getString(1));
                finalCosts.add(String.format("RM %.2f", cursor.getDouble(2)));
            }
        }
        cursor.close();

        BillListAdapter adapter = new BillListAdapter(this, months, finalCosts);
        listViewBills.setAdapter(adapter);
    }
}