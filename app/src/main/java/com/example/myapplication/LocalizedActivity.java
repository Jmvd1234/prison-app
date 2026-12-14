package com.example.myapplication;

import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

public class LocalizedActivity extends AppCompatActivity {

    public void switchLanguage(View v) {
        String currentLanguage = getResources()
                .getConfiguration()
                .getLocales()
                .get(0)
                .getLanguage();

        if (currentLanguage.equals("fil") || currentLanguage.equals("tl")) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en"));
        } else {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("fil"));
        }
    }
}
