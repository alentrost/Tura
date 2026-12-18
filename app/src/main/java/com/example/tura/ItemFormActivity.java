package com.example.tura;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.NavUtils;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tura.data.CatalogItem;
import com.example.tura.data.CatalogRepository;
import com.example.tura.ui.ArtworkPickerAdapter;
import com.example.tura.util.ItemActionHelper;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

public class ItemFormActivity extends BaseActivity {

    public static final String EXTRA_ITEM_ID = "extra_edit_item_id";

    private CatalogRepository repository;
    private CatalogItem editingItem;

    private ScrollView scrollForm;
    private TextInputLayout tilTitle;
    private TextInputLayout tilSubtitle;
    private TextInputLayout tilLocation;
    private TextInputLayout tilShortDesc;
    private TextInputLayout tilLongDesc;

    private TextInputEditText etTitle;
    private TextInputEditText etSubtitle;
    private TextInputEditText etLocation;
    private TextInputEditText etShortDesc;
    private TextInputEditText etLongDesc;
    private Spinner spinnerCategory;
    private RadioGroup rgExperienceType;
    private RatingBar ratingBar;
    private TextView tvRatingValue;
    private CheckBox cbFavorite;
    private CheckBox cbFeatured;
    private View coordinatorForm;

    private ArtworkPickerAdapter artworkAdapter;
    private String selectedImageName = "img_bled";
    private boolean userManuallyPickedArtwork = false;

    private final String[] categoryValues = new String[]{
            CatalogItem.CAT_NATURE,
            CatalogItem.CAT_CITIES,
            CatalogItem.CAT_CULINARY
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_item_form);

        repository = CatalogRepository.getInstance(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar_form);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        applyChildScreenInsets(findViewById(R.id.app_bar_form), findViewById(R.id.coordinator_form));

        coordinatorForm = findViewById(R.id.coordinator_form);
        scrollForm = findViewById(R.id.scroll_form);
        tilTitle = findViewById(R.id.til_title);
        tilSubtitle = findViewById(R.id.til_subtitle);
        tilLocation = findViewById(R.id.til_location);
        tilShortDesc = findViewById(R.id.til_short_desc);
        tilLongDesc = findViewById(R.id.til_long_desc);

        etTitle = findViewById(R.id.et_title);
        etSubtitle = findViewById(R.id.et_subtitle);
        etLocation = findViewById(R.id.et_location);
        etShortDesc = findViewById(R.id.et_short_desc);
        etLongDesc = findViewById(R.id.et_long_desc);
        spinnerCategory = findViewById(R.id.spinner_category);
        rgExperienceType = findViewById(R.id.rg_experience_type);
        ratingBar = findViewById(R.id.rating_bar_form);
        tvRatingValue = findViewById(R.id.tv_form_rating_value);
        cbFavorite = findViewById(R.id.cb_favorite);
        cbFeatured = findViewById(R.id.cb_featured);

        // Clear validation errors as soon as user starts typing
        attachClearErrorWatcher(etTitle, tilTitle);
        attachClearErrorWatcher(etSubtitle, tilSubtitle);
        attachClearErrorWatcher(etLocation, tilLocation);
        attachClearErrorWatcher(etShortDesc, tilShortDesc);
        attachClearErrorWatcher(etLongDesc, tilLongDesc);

        String[] categoryLabels = new String[]{
                getString(R.string.cat_nature),
                getString(R.string.cat_cities),
                getString(R.string.cat_culinary)
        };
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, categoryLabels);
        spinnerCategory.setAdapter(catAdapter);

        RecyclerView rvArtwork = findViewById(R.id.rv_artwork_picker);
        rvArtwork.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        artworkAdapter = new ArtworkPickerAdapter(ItemActionHelper.ALL_ARTWORK_NAMES, selectedImageName, name -> {
            selectedImageName = name;
            userManuallyPickedArtwork = true;
        });
        rvArtwork.setAdapter(artworkAdapter);

        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (editingItem == null && !userManuallyPickedArtwork) {
                    selectedImageName = ItemActionHelper.defaultImageForCategory(categoryValues[position]);
                    artworkAdapter.setSelectedArtwork(selectedImageName);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        updateRatingLabel(ratingBar.getRating());
        ratingBar.setOnRatingBarChangeListener((bar, rating, fromUser) -> updateRatingLabel(Math.max(1.0f, rating)));

        long editId = getIntent().getLongExtra(EXTRA_ITEM_ID, -1L);
        if (editId > 0) {
            editingItem = repository.getItemById(editId);
            if (editingItem != null) {
                toolbar.setTitle(R.string.title_edit_item);
                populateForm(editingItem);
            }
        }

        findViewById(R.id.btn_form_cancel).setOnClickListener(v -> finish());
        findViewById(R.id.btn_form_save).setOnClickListener(v -> validateAndSave());
    }

    private void updateRatingLabel(float rating) {
        if (tvRatingValue != null) {
            tvRatingValue.setText(String.format(Locale.getDefault(), "★ %.1f / 5.0", rating));
        }
    }

    private void attachClearErrorWatcher(TextInputEditText et, TextInputLayout til) {
        et.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (til.getError() != null) {
                    til.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void populateForm(CatalogItem item) {
        etTitle.setText(item.getTitle());
        etSubtitle.setText(item.getSubtitle());
        etLocation.setText(item.getLocation());
        etShortDesc.setText(item.getShortDescription());
        etLongDesc.setText(item.getLongDescription());

        for (int i = 0; i < categoryValues.length; i++) {
            if (categoryValues[i].equals(item.getCategory())) {
                spinnerCategory.setSelection(i);
                break;
            }
        }

        selectedImageName = item.getImageName();
        userManuallyPickedArtwork = true;
        artworkAdapter.setSelectedArtwork(selectedImageName);

        String type = item.getExperienceType();
        if (getString(R.string.type_active).equalsIgnoreCase(type)) {
            rgExperienceType.check(R.id.rb_type_active);
        } else if (getString(R.string.type_cultural).equalsIgnoreCase(type)) {
            rgExperienceType.check(R.id.rb_type_cultural);
        } else {
            rgExperienceType.check(R.id.rb_type_family);
        }

        ratingBar.setRating(item.getRating());
        updateRatingLabel(item.getRating());
        cbFavorite.setChecked(item.isFavorite());
        cbFeatured.setChecked(item.isFeatured());
    }

    private void validateAndSave() {
        tilTitle.setError(null);
        tilSubtitle.setError(null);
        tilLocation.setError(null);
        tilShortDesc.setError(null);
        tilLongDesc.setError(null);

        String title = getTrimmedText(etTitle);
        String subtitle = getTrimmedText(etSubtitle);
        String location = getTrimmedText(etLocation);
        String shortDesc = getTrimmedText(etShortDesc);
        String longDesc = getTrimmedText(etLongDesc);

        View firstErrorView = null;
        if (TextUtils.isEmpty(title)) {
            tilTitle.setError(getString(R.string.err_required_field));
            firstErrorView = tilTitle;
        }
        if (TextUtils.isEmpty(subtitle)) {
            tilSubtitle.setError(getString(R.string.err_required_field));
            if (firstErrorView == null) firstErrorView = tilSubtitle;
        }
        if (TextUtils.isEmpty(location)) {
            tilLocation.setError(getString(R.string.err_required_field));
            if (firstErrorView == null) firstErrorView = tilLocation;
        }
        if (TextUtils.isEmpty(shortDesc)) {
            tilShortDesc.setError(getString(R.string.err_required_field));
            if (firstErrorView == null) firstErrorView = tilShortDesc;
        }
        if (TextUtils.isEmpty(longDesc)) {
            tilLongDesc.setError(getString(R.string.err_required_field));
            if (firstErrorView == null) firstErrorView = tilLongDesc;
        }

        if (firstErrorView != null) {
            final View target = firstErrorView;
            scrollForm.post(() -> scrollForm.smoothScrollTo(0, Math.max(0, target.getTop() - 32)));
            Snackbar.make(coordinatorForm, R.string.msg_validation_error, Snackbar.LENGTH_SHORT).show();
            return;
        }

        String category = categoryValues[spinnerCategory.getSelectedItemPosition()];
        int checkedRadioId = rgExperienceType.getCheckedRadioButtonId();
        RadioButton selectedRadio = findViewById(checkedRadioId);
        String experienceType = selectedRadio != null
                ? selectedRadio.getText().toString()
                : getString(R.string.type_family);
        float rating = Math.max(1.0f, ratingBar.getRating());
        boolean favorite = cbFavorite.isChecked();
        boolean featured = cbFeatured.isChecked();

        if (editingItem != null) {
            editingItem.setTitle(title);
            editingItem.setSubtitle(subtitle);
            editingItem.setCategory(category);
            editingItem.setLocation(location);
            editingItem.setShortDescription(shortDesc);
            editingItem.setLongDescription(longDesc);
            editingItem.setExperienceType(experienceType);
            editingItem.setRating(rating);
            editingItem.setImageName(selectedImageName);
            editingItem.setFavorite(favorite);
            editingItem.setFeatured(featured);
            repository.updateItem(editingItem);
            Toast.makeText(this, getString(R.string.msg_item_updated, title), Toast.LENGTH_SHORT).show();
        } else {
            CatalogItem newItem = new CatalogItem(
                    0,
                    title,
                    subtitle,
                    category,
                    shortDesc,
                    longDesc,
                    location,
                    experienceType,
                    rating,
                    selectedImageName,
                    favorite,
                    featured
            );
            repository.insertItem(newItem);
            Toast.makeText(this, getString(R.string.msg_item_added, title), Toast.LENGTH_SHORT).show();
        }
        finish();
    }

    private String getTrimmedText(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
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
