package com.example.tura;

import android.os.Bundle;
import android.util.TypedValue;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.NavUtils;

import com.example.tura.data.CatalogRepository;
import com.example.tura.data.PreferencesManager;
import com.google.android.material.appbar.MaterialToolbar;

public class SettingsActivity extends BaseActivity {

    private PreferencesManager prefs;
    private RadioGroup rgTheme;
    private RadioGroup rgFontSize;
    private RadioGroup rgViewMode;
    private Spinner spinnerDefaultSort;
    private TextView tvPreviewTitle;
    private TextView tvPreviewDesc;

    private final String[] sortValues = new String[]{
            CatalogRepository.SORT_TITLE_ASC,
            CatalogRepository.SORT_TITLE_DESC,
            CatalogRepository.SORT_RATING_DESC,
            CatalogRepository.SORT_RATING_ASC
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefs = new PreferencesManager(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_settings);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        applyChildScreenInsets(findViewById(R.id.app_bar_settings), findViewById(R.id.coordinator_settings));

        rgTheme = findViewById(R.id.rg_theme);
        rgFontSize = findViewById(R.id.rg_font_size);
        rgViewMode = findViewById(R.id.rg_view_mode);
        spinnerDefaultSort = findViewById(R.id.spinner_default_sort);
        tvPreviewTitle = findViewById(R.id.tv_preview_title);
        tvPreviewDesc = findViewById(R.id.tv_preview_desc);

        String[] sortLabels = new String[]{
                getString(R.string.sort_title_asc),
                getString(R.string.sort_title_desc),
                getString(R.string.sort_rating_desc),
                getString(R.string.sort_rating_asc)
        };
        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, sortLabels);
        spinnerDefaultSort.setAdapter(sortAdapter);

        loadSavedSettings();

        // Live font-size preview as user selects Small / Normal / Large
        rgFontSize.setOnCheckedChangeListener((group, checkedId) -> updateFontPreview(checkedId));

        findViewById(R.id.btn_save_settings).setOnClickListener(v -> saveSettings());
        findViewById(R.id.btn_reset_settings).setOnClickListener(v -> resetSettings());
    }

    private void updateFontPreview(int checkedId) {
        float multiplier = 1.0f;
        if (checkedId == R.id.rb_font_small) {
            multiplier = 0.88f;
        } else if (checkedId == R.id.rb_font_large) {
            multiplier = 1.16f;
        }
        float currentScale = prefs.getFontScale();
        float relative = multiplier / currentScale;
        if (tvPreviewTitle != null) {
            tvPreviewTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f * relative);
        }
        if (tvPreviewDesc != null) {
            tvPreviewDesc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f * relative);
        }
    }

    private void loadSavedSettings() {
        String theme = prefs.getThemeMode();
        if (PreferencesManager.THEME_LIGHT.equals(theme)) {
            rgTheme.check(R.id.rb_theme_light);
        } else if (PreferencesManager.THEME_DARK.equals(theme)) {
            rgTheme.check(R.id.rb_theme_dark);
        } else {
            rgTheme.check(R.id.rb_theme_system);
        }

        String fontSize = prefs.getFontSize();
        if (PreferencesManager.FONT_SMALL.equals(fontSize)) {
            rgFontSize.check(R.id.rb_font_small);
        } else if (PreferencesManager.FONT_LARGE.equals(fontSize)) {
            rgFontSize.check(R.id.rb_font_large);
        } else {
            rgFontSize.check(R.id.rb_font_normal);
        }
        updateFontPreview(rgFontSize.getCheckedRadioButtonId());

        if (prefs.isDefaultGridMode()) {
            rgViewMode.check(R.id.rb_view_grid);
        } else {
            rgViewMode.check(R.id.rb_view_list);
        }

        String savedSort = prefs.getDefaultSortOrder();
        for (int i = 0; i < sortValues.length; i++) {
            if (sortValues[i].equals(savedSort)) {
                spinnerDefaultSort.setSelection(i);
                break;
            }
        }
    }

    private void saveSettings() {
        String theme = PreferencesManager.THEME_SYSTEM;
        int checkedTheme = rgTheme.getCheckedRadioButtonId();
        if (checkedTheme == R.id.rb_theme_light) {
            theme = PreferencesManager.THEME_LIGHT;
        } else if (checkedTheme == R.id.rb_theme_dark) {
            theme = PreferencesManager.THEME_DARK;
        }

        String fontSize = PreferencesManager.FONT_NORMAL;
        int checkedFont = rgFontSize.getCheckedRadioButtonId();
        if (checkedFont == R.id.rb_font_small) {
            fontSize = PreferencesManager.FONT_SMALL;
        } else if (checkedFont == R.id.rb_font_large) {
            fontSize = PreferencesManager.FONT_LARGE;
        }

        String viewMode = rgViewMode.getCheckedRadioButtonId() == R.id.rb_view_grid
                ? PreferencesManager.VIEW_GRID
                : PreferencesManager.VIEW_LIST;

        String sortOrder = sortValues[spinnerDefaultSort.getSelectedItemPosition()];

        boolean fontChanged = !fontSize.equals(prefs.getFontSize());
        prefs.setFontSize(fontSize);
        prefs.setDefaultViewMode(viewMode);
        prefs.setDefaultSortOrder(sortOrder);
        prefs.setThemeMode(theme);

        Toast.makeText(this, R.string.settings_saved_msg, Toast.LENGTH_SHORT).show();
        if (fontChanged) {
            recreate();
        }
    }

    private void resetSettings() {
        boolean fontChanged = !PreferencesManager.FONT_NORMAL.equals(prefs.getFontSize());
        prefs.setFontSize(PreferencesManager.FONT_NORMAL);
        prefs.setDefaultViewMode(PreferencesManager.VIEW_LIST);
        prefs.setDefaultSortOrder(CatalogRepository.SORT_TITLE_ASC);
        prefs.setThemeMode(PreferencesManager.THEME_SYSTEM);
        loadSavedSettings();
        Toast.makeText(this, R.string.settings_reset_msg, Toast.LENGTH_SHORT).show();
        if (fontChanged) {
            recreate();
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            NavUtils.navigateUpFromSameTask(this);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
