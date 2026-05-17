package com.example.nammakelsa;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.widget.RadioGroup;
import android.widget.Toast;
import java.util.Locale;

public class LanguageActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_language);

        findViewById(R.id.btn_back_lang).setOnClickListener(v -> finish());

        RadioGroup rg = findViewById(R.id.rg_languages);
        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        String currentLang = prefs.getString("app_lang", "en");

        if ("kn".equals(currentLang)) rg.check(R.id.rb_kannada);
        else if ("hi".equals(currentLang)) rg.check(R.id.rb_hindi);
        else if ("te".equals(currentLang)) rg.check(R.id.rb_telugu);
        else if ("ta".equals(currentLang)) rg.check(R.id.rb_tamil);
        else rg.check(R.id.rb_english);

        findViewById(R.id.btn_apply_lang).setOnClickListener(v -> {
            String selectedLang = "en";
            int checkedId = rg.getCheckedRadioButtonId();
            
            if (checkedId == R.id.rb_kannada) selectedLang = "kn";
            else if (checkedId == R.id.rb_hindi) selectedLang = "hi";
            else if (checkedId == R.id.rb_telugu) selectedLang = "te";
            else if (checkedId == R.id.rb_tamil) selectedLang = "ta";

            getSharedPreferences("AppPrefs", MODE_PRIVATE).edit()
                    .putString("app_lang", selectedLang)
                    .apply();

            Toast.makeText(this, getString(R.string.lang_updated), Toast.LENGTH_SHORT).show();
            
            // Restart the app from the splash screen to ensure global update
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    // Removed the inline setLocale to rely on BaseActivity's context wrapping
}
