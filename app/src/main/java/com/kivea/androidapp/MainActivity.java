package com.kivea.androidapp;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private EditText editTextBatteryDrop, editTextHours;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textBatteryUsagePerHourResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextBatteryDrop = findViewById(R.id.editTextBatteryDrop);
        editTextHours = findViewById(R.id.editTextHours);
        btnCalculate = findViewById(R.id.btnCalculateBatteryUsagePerHour);
        btnCopy = findViewById(R.id.btnCopyBatteryUsagePerHour);
        btnShare = findViewById(R.id.btnShareBatteryUsagePerHour);
        btnReset = findViewById(R.id.btnResetBatteryUsagePerHour);
        resultCard = findViewById(R.id.resultCardBatteryUsagePerHour);
        textBatteryUsagePerHourResult = findViewById(R.id.textBatteryUsagePerHourResult);

        resultCard.setVisibility(View.VISIBLE);
        textBatteryUsagePerHourResult.setText("% per hour will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateBatteryUsagePerHour();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateBatteryUsagePerHour() {
        String dropStr = editTextBatteryDrop.getText().toString().trim();
        String hoursStr = editTextHours.getText().toString().trim();

        if (dropStr.isEmpty() || hoursStr.isEmpty()) {
            Toast.makeText(this, "Enter battery drop and hours.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double drop = Double.parseDouble(dropStr);
            double hours = Double.parseDouble(hoursStr);

            if (drop < 0 || hours <= 0) {
                resultText = "Drop must be ≥ 0 and hours > 0.";
                btnCopy.setVisibility(View.GONE);
                btnShare.setVisibility(View.GONE);
            } else {
                double perHour = drop / hours;
                resultText = "Battery Usage: " + String.format("%.2f", perHour) + "% per hour";
                btnCopy.setVisibility(View.VISIBLE);
                btnShare.setVisibility(View.VISIBLE);
            }

            textBatteryUsagePerHourResult.setText(resultText);

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input! Use numbers only.", Toast.LENGTH_SHORT).show();
            textBatteryUsagePerHourResult.setText("% per hour will appear here.");
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("BatteryUsagePerHour Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextBatteryDrop.setText("");
        editTextHours.setText("");
        resultText = "";
        textBatteryUsagePerHourResult.setText("% per hour will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}