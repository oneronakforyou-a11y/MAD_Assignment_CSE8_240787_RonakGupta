package com.example.convertmycurrency;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    // 1. Declare UI variables (The things we see on screen)
    private Spinner spinnerFrom, spinnerTo;
    private EditText etFrom;
    private TextView tvTo;
    private Button btnConvert;
    private FloatingActionButton fabTheme;
    private ImageView imgFlagFrom, imgFlagTo;

    // 2. Data maps (Rates and Flag image links)
    private Map<String, Double> rates = new HashMap<>();
    private Map<String, String> flags = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Step A: Load the saved theme before showing the layout
        applySavedTheme();

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Step B: Put data into our maps
        setupData();

        // Step C: Connect Java variables to the XML design IDs
        spinnerFrom = findViewById(R.id.spinnerFrom);
        spinnerTo = findViewById(R.id.spinnerTo);
        etFrom = findViewById(R.id.etFrom);
        tvTo = findViewById(R.id.tvTo);
        btnConvert = findViewById(R.id.btnConvert);
        fabTheme = findViewById(R.id.fabTheme);
        imgFlagFrom = findViewById(R.id.imgFlagFrom);
        imgFlagTo = findViewById(R.id.imgFlagTo);

        // Step D: Set up the dropdown list of currencies
        String[] currencies = {"INR", "USD", "JPY", "EUR"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
                android.R.layout.simple_spinner_dropdown_item, currencies);
        spinnerFrom.setAdapter(adapter);
        spinnerTo.setAdapter(adapter);

        // Step E: Logic to update flags when a user picks a currency
        spinnerFrom.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String code = currencies[position];
                Glide.with(MainActivity.this).load(flags.get(code)).into(imgFlagFrom);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinnerTo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String code = currencies[position];
                Glide.with(MainActivity.this).load(flags.get(code)).into(imgFlagTo);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Step F: What happens when the CONVERT button is clicked
        btnConvert.setOnClickListener(v -> doConversion());

        // Step G: What happens when the Floating Settings button is clicked
        fabTheme.setOnClickListener(v -> showThemeMenu());
    }

    private void setupData() {
        // Exchange rates relative to 1 USD
        rates.put("USD", 1.0);
        rates.put("INR", 83.0);
        rates.put("JPY", 148.0);
        rates.put("EUR", 0.92);

        // Flag URLs for each currency
        flags.put("USD", "https://flagcdn.com/w160/us.png");
        flags.put("INR", "https://flagcdn.com/w160/in.png");
        flags.put("JPY", "https://flagcdn.com/w160/jp.png");
        flags.put("EUR", "https://flagcdn.com/w160/eu.png");
    }

    private void doConversion() {
        String fromCode = spinnerFrom.getSelectedItem().toString();
        String toCode = spinnerTo.getSelectedItem().toString();
        String amountText = etFrom.getText().toString();

        if (amountText.isEmpty()) {
            Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double amount = Double.parseDouble(amountText);
            
            // MATH: Convert to USD first, then to target currency
            double inUSD = amount / rates.get(fromCode);
            double result = inUSD * rates.get(toCode);

            // Show result formatted to 2 decimals
            tvTo.setText(String.format("%.2f", result));
        } catch (Exception e) {
            Toast.makeText(this, "Error in math logic", Toast.LENGTH_SHORT).show();
        }
    }

    private void showThemeMenu() {
        String[] options = {"Light Mode", "Dark Mode"};
        new AlertDialog.Builder(this)
                .setTitle("Select Theme")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        saveTheme("light");
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                    } else {
                        saveTheme("dark");
                        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                    }
                }).show();
    }

    private void saveTheme(String theme) {
        getSharedPreferences("AppPrefs", MODE_PRIVATE).edit().putString("theme", theme).apply();
    }

    private void applySavedTheme() {
        String theme = getSharedPreferences("AppPrefs", MODE_PRIVATE).getString("theme", "light");
        if (theme.equals("dark")) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }
}