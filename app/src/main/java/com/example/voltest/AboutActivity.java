package com.example.voltest;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        Button btnGithubUrl = findViewById(R.id.btnGithubUrl);
        Button btnAboutBack = findViewById(R.id.btnAboutBack);

        btnGithubUrl.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/lyfarhah/VoltEst"));
            startActivity(intent);
        });

        btnAboutBack.setOnClickListener(v -> finish());
    }
}