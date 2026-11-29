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

        // Implicit Intent to open GitHub URL in browser (Lab 2 Slide 4 & Lab 7 Slide 43)
        btnGithubUrl.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/qistina"));
            startActivity(intent);
        });

        btnAboutBack.setOnClickListener(v -> finish());
    }
}