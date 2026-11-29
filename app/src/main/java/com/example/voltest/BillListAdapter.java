package com.example.voltest;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.ArrayList;

public class BillListAdapter extends ArrayAdapter<String> {

    private final Activity context;
    private final ArrayList<String> months;
    private final ArrayList<String> finalCosts;

    public BillListAdapter(Activity context, ArrayList<String> months, ArrayList<String> finalCosts) {
        super(context, R.layout.bill_list_item, months);
        this.context = context;
        this.months = months;
        this.finalCosts = finalCosts;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        LayoutInflater inflater = context.getLayoutInflater();
        View rowView = inflater.inflate(R.layout.bill_list_item, null, true);

        TextView tvMonth = rowView.findViewById(R.id.tvRowMonth);
        TextView tvCost = rowView.findViewById(R.id.tvRowFinalCost);

        tvMonth.setText(months.get(position));
        tvCost.setText(finalCosts.get(position));

        return rowView;
    }
}