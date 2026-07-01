package com.example.notifyme;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class LoginActivity extends AppCompatActivity {
    EditText emailInput, passwordInput;
    Spinner languageSpinner;
    Button loginBtn;
    DatabaseHelper db;

    private boolean isFirstTime = true; // To prevent initial spinner triggering recreate

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Load saved language preference before setting content view
        applySavedLocale();

        setContentView(R.layout.activity_login);

        emailInput = findViewById(R.id.login_email_input);
        passwordInput = findViewById(R.id.login_password_input);
        loginBtn = findViewById(R.id.login_button);
        Button registerBtn = findViewById(R.id.registerBtn);
        languageSpinner = findViewById(R.id.login_language_spinner);

        db = new DatabaseHelper(this);

        String[] languages = {"English", "Hindi", "Gujarati"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, languages);
        languageSpinner.setAdapter(adapter);

        registerBtn.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        // Set spinner to current language
        String currentLang = getSharedPreferences("settings", MODE_PRIVATE)
                .getString("app_lang", "en");

        switch (currentLang) {
            case "hi":
                languageSpinner.setSelection(1);
                break;
            case "gu":
                languageSpinner.setSelection(2);
                break;
            default:
                languageSpinner.setSelection(0);
        }

        // Spinner language change listener
        languageSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (isFirstTime) {
                    isFirstTime = false;
                    return; // skip first automatic call
                }

                String selectedLang = "en"; // default

                switch (position) {
                    case 1:
                        selectedLang = "hi";
                        break;
                    case 2:
                        selectedLang = "gu";
                        break;
                }

                // Only change locale if it's different
                SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
                String savedLang = prefs.getString("app_lang", "en");

                if (!selectedLang.equals(savedLang)) {
                    setLocale(selectedLang); // changes language + recreates activity
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        loginBtn.setOnClickListener(v -> {
            String email = emailInput.getText().toString();
            String pass = passwordInput.getText().toString();

            if (db.checkUser(email, pass)) {
                Intent intent = new Intent(this, DashboardActivity.class);
                intent.putExtra("email", email);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, getString(R.string.invalid_credentials), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setLocale(String langCode) {
        // Save selected language in SharedPreferences
        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("app_lang", langCode);
        editor.apply();

        // Set locale
        Locale locale = new Locale(langCode);
        Locale.setDefault(locale);

        Configuration config = new Configuration();
        config.setLocale(locale);
        getResources().updateConfiguration(config, getResources().getDisplayMetrics());

        // Recreate activity to apply language change
        recreate();
    }

    private void applySavedLocale() {
        SharedPreferences prefs = getSharedPreferences("settings", MODE_PRIVATE);
        String lang = prefs.getString("app_lang", "en");

        Locale locale = new Locale(lang);
        Locale.setDefault(locale);
        Configuration config = new Configuration();
        config.setLocale(locale);
        getResources().updateConfiguration(config, getResources().getDisplayMetrics());
    }
}