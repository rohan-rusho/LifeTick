package com.probaymedya.usbabaklava;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.DatePicker;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;

import java.util.Calendar;

public class MainActivity extends AppCompatActivity {

    private EditText inputBirthdate;
    private AppCompatButton btnCalculateLifeTick, btnCopyLifeTick, btnShareLifeTick, btnResetLifeTick;
    private CardView resultCardLifeTick;
    private TextView textLifeTickResult;
    private String lifeTickResultText = "";
    private Calendar selectedBirthdate = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputBirthdate = findViewById(R.id.inputBirthdate);
        btnCalculateLifeTick = findViewById(R.id.btnCalculateLifeTick);
        btnCopyLifeTick = findViewById(R.id.btnCopyLifeTick);
        btnShareLifeTick = findViewById(R.id.btnShareLifeTick);
        btnResetLifeTick = findViewById(R.id.btnResetLifeTick);
        resultCardLifeTick = findViewById(R.id.resultCardLifeTick);
        textLifeTickResult = findViewById(R.id.textLifeTickResult);

        inputBirthdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });

        btnCalculateLifeTick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateLifeTick();
            }
        });

        btnCopyLifeTick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyLifeTickResult();
            }
        });

        btnShareLifeTick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareLifeTickResult();
            }
        });

        btnResetLifeTick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetAll();
            }
        });

        btnCopyLifeTick.setVisibility(View.GONE);
        btnShareLifeTick.setVisibility(View.GONE);
    }

    private void showDatePicker() {
        final Calendar now = Calendar.getInstance();
        int year = now.get(Calendar.YEAR);
        int month = now.get(Calendar.MONTH);
        int day = now.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, y, m, d) -> {
            selectedBirthdate = Calendar.getInstance();
            selectedBirthdate.set(y, m, d, 0, 0, 0);
            selectedBirthdate.set(Calendar.MILLISECOND, 0);

            // Display nicely formatted date
            String formatted = String.format("%04d-%02d-%02d", y, m + 1, d);
            inputBirthdate.setText(formatted);
        }, year, month, day);

        datePickerDialog.getDatePicker().setMaxDate(now.getTimeInMillis());
        datePickerDialog.show();
    }

    private void calculateLifeTick() {
        if (selectedBirthdate == null) {
            lifeTickResultText = "Please select your birthdate first.";
            textLifeTickResult.setText(lifeTickResultText);
            resultCardLifeTick.setVisibility(View.VISIBLE);
            btnCopyLifeTick.setVisibility(View.GONE);
            btnShareLifeTick.setVisibility(View.GONE);
            return;
        }

        Calendar nowCal = Calendar.getInstance();

        if (selectedBirthdate.after(nowCal)) {
            lifeTickResultText = "Birthdate cannot be in the future!";
            textLifeTickResult.setText(lifeTickResultText);
            resultCardLifeTick.setVisibility(View.VISIBLE);
            btnCopyLifeTick.setVisibility(View.GONE);
            btnShareLifeTick.setVisibility(View.GONE);
            return;
        }

        long diffMillis = nowCal.getTimeInMillis() - selectedBirthdate.getTimeInMillis();
        long seconds = diffMillis / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;

        // For years, months, days: field-wise calculation
        int years = nowCal.get(Calendar.YEAR) - selectedBirthdate.get(Calendar.YEAR);
        int months = nowCal.get(Calendar.MONTH) - selectedBirthdate.get(Calendar.MONTH);
        int daysPart = nowCal.get(Calendar.DAY_OF_MONTH) - selectedBirthdate.get(Calendar.DAY_OF_MONTH);

        if (daysPart < 0) {
            months -= 1;
            Calendar tempCal = (Calendar) nowCal.clone();
            tempCal.add(Calendar.MONTH, -1);
            daysPart += tempCal.getActualMaximum(Calendar.DAY_OF_MONTH);
        }
        if (months < 0) {
            years -= 1;
            months += 12;
        }

        int hourOfDay = nowCal.get(Calendar.HOUR_OF_DAY);
        int minute = nowCal.get(Calendar.MINUTE);
        int second = nowCal.get(Calendar.SECOND);

        lifeTickResultText = String.format(
                "You are:\n%d years, %d months, %d days\n%d hours, %d minutes, %d seconds old\n\nTotal seconds: %,d",
                years, months, daysPart, hourOfDay, minute, second, seconds
        );

        textLifeTickResult.setText(lifeTickResultText);
        resultCardLifeTick.setVisibility(View.VISIBLE);
        btnCopyLifeTick.setVisibility(View.VISIBLE);
        btnShareLifeTick.setVisibility(View.VISIBLE);
    }

    private void copyLifeTickResult() {
        if (!TextUtils.isEmpty(lifeTickResultText)) {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("LifeTick Result", lifeTickResultText);
            clipboard.setPrimaryClip(clip);
            showToast("Result copied to clipboard");
        }
    }

    private void shareLifeTickResult() {
        if (!TextUtils.isEmpty(lifeTickResultText)) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, lifeTickResultText);
            startActivity(Intent.createChooser(shareIntent, "Share Age"));
        }
    }

    private void resetAll() {
        inputBirthdate.setText("");
        selectedBirthdate = null;
        resultCardLifeTick.setVisibility(View.GONE);
        btnCopyLifeTick.setVisibility(View.GONE);
        btnShareLifeTick.setVisibility(View.GONE);
        lifeTickResultText = "";
    }

    private void showToast(String msg) {
        android.widget.Toast.makeText(this, msg, android.widget.Toast.LENGTH_SHORT).show();
    }
}