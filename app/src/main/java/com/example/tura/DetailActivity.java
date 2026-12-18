package com.example.tura;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.core.app.NavUtils;
import androidx.fragment.app.Fragment;

import com.example.tura.data.CatalogItem;
import com.example.tura.ui.DetailFragment;
import com.google.android.material.appbar.MaterialToolbar;

public class DetailActivity extends BaseActivity implements DetailFragment.DetailCallback {

    public static final String EXTRA_ITEM_ID = "extra_item_id";

    private MaterialToolbar toolbar;
    private MenuItem favMenuItem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        toolbar = findViewById(R.id.toolbar_detail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        applyChildScreenInsets(findViewById(R.id.app_bar_detail), findViewById(R.id.detail_fragment_container));

        long itemId = getIntent().getLongExtra(EXTRA_ITEM_ID, -1L);
        if (itemId < 0) {
            finish();
            return;
        }

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.detail_fragment_container, DetailFragment.newInstance(itemId))
                    .commit();
        }
    }

    private DetailFragment getDetailFragment() {
        Fragment f = getSupportFragmentManager().findFragmentById(R.id.detail_fragment_container);
        return (f instanceof DetailFragment) ? (DetailFragment) f : null;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.detail_options_menu, menu);
        favMenuItem = menu.findItem(R.id.detail_action_favorite);
        DetailFragment df = getDetailFragment();
        if (df != null && df.getCurrentItem() != null) {
            updateFavoriteMenuIcon(df.getCurrentItem().isFavorite());
        }
        return true;
    }

    private void updateFavoriteMenuIcon(boolean isFavorite) {
        if (favMenuItem != null) {
            favMenuItem.setIcon(isFavorite ? R.drawable.ic_star_filled : R.drawable.ic_star_border);
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            // Ancestral Navigation (Up) jumps directly to parentActivityName (.MainActivity)
            NavUtils.navigateUpFromSameTask(this);
            return true;
        }
        DetailFragment df = getDetailFragment();
        if (df == null) return super.onOptionsItemSelected(item);

        if (id == R.id.detail_action_favorite) {
            df.toggleFavorite();
            return true;
        } else if (id == R.id.detail_action_share) {
            df.shareCurrent();
            return true;
        } else if (id == R.id.detail_action_edit) {
            df.openEdit();
            return true;
        } else if (id == R.id.detail_action_copy) {
            df.copyCurrent();
            return true;
        } else if (id == R.id.detail_action_delete) {
            df.deleteCurrent();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onDetailItemLoaded(CatalogItem item) {
        if (toolbar != null && item != null) {
            toolbar.setTitle(item.getTitle());
        }
        if (item != null) {
            updateFavoriteMenuIcon(item.isFavorite());
        }
    }

    @Override
    public void onDetailItemDeleted(long deletedItemId) {
        finish();
    }

    @Override
    public void onOpenRelatedItem(CatalogItem item) {
        // Pushes sibling detail onto the Back Stack so Back returns here while Up goes straight to MainActivity!
        Intent intent = new Intent(this, DetailActivity.class);
        intent.putExtra(EXTRA_ITEM_ID, item.getId());
        startActivity(intent);
    }
}
