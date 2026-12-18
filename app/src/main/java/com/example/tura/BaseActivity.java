package com.example.tura;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.example.tura.data.PreferencesManager;

public abstract class BaseActivity extends AppCompatActivity {

    private float appliedFontScale = 1.0f;

    @Override
    protected void attachBaseContext(Context newBase) {
        PreferencesManager prefs = new PreferencesManager(newBase);
        float scale = prefs.getFontScale();
        Configuration config = new Configuration(newBase.getResources().getConfiguration());
        config.fontScale = scale;
        Context scaledContext = newBase.createConfigurationContext(config);
        super.attachBaseContext(scaledContext);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        appliedFontScale = new PreferencesManager(this).getFontScale();
        super.onCreate(savedInstanceState);
        configureSystemBarIcons();
    }

    protected void configureSystemBarIcons() {
        int nightModeFlags = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        boolean isDark = nightModeFlags == Configuration.UI_MODE_NIGHT_YES;
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(!isDark);
        controller.setAppearanceLightNavigationBars(!isDark);
    }

    @Override
    protected void onResume() {
        super.onResume();
        float currentScale = new PreferencesManager(this).getFontScale();
        if (Math.abs(currentScale - appliedFontScale) > 0.01f) {
            recreate();
        }
    }

    protected void applyChildScreenInsets(View appBar, View contentRoot) {
        if (appBar != null) {
            final int origTop = appBar.getPaddingTop();
            ViewCompat.setOnApplyWindowInsetsListener(appBar, (v, insets) -> {
                Insets bars = insets.getInsets(WindowInsetsCompat.Type.statusBars());
                v.setPadding(v.getPaddingLeft(), origTop + bars.top, v.getPaddingRight(), v.getPaddingBottom());
                return insets;
            });
        }
        if (contentRoot != null) {
            final int origBottom = contentRoot.getPaddingBottom();
            ViewCompat.setOnApplyWindowInsetsListener(contentRoot, (v, insets) -> {
                Insets bars = insets.getInsets(WindowInsetsCompat.Type.navigationBars() | WindowInsetsCompat.Type.ime());
                v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), origBottom + bars.bottom);
                return insets;
            });
        }
    }
}
