package com.example.tura;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.SearchView;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.example.tura.data.CatalogItem;
import com.example.tura.data.CatalogRepository;
import com.example.tura.data.PreferencesManager;
import com.example.tura.ui.CatalogHost;
import com.example.tura.ui.CategoryFragment;
import com.example.tura.ui.CategoryPagerAdapter;
import com.example.tura.ui.DetailFragment;
import com.example.tura.ui.HomeFragment;
import com.example.tura.util.ItemActionHelper;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayDeque;
import java.util.Deque;

public class MainActivity extends BaseActivity implements
        NavigationView.OnNavigationItemSelectedListener,
        CatalogHost,
        DetailFragment.DetailCallback,
        CatalogRepository.DataChangeListener {

    private static final int SECTION_HOME = 0;
    private static final int SECTION_CATEGORIES = 1;
    private static final int SECTION_FAVORITES = 2;

    private static final String STATE_SECTION = "state_section";
    private static final String STATE_TAB = "state_tab";
    private static final String STATE_GRID = "state_grid";
    private static final String STATE_SORT = "state_sort";
    private static final String STATE_FAV_ONLY = "state_fav_only";
    private static final String STATE_CAT_FILTER = "state_cat_filter";
    private static final String STATE_EXP_FILTER = "state_exp_filter";
    private static final String STATE_QUERY = "state_query";

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private MaterialToolbar toolbar;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private View mainFragmentContainer;
    private View coordinatorMain;
    private TextView tvNavStats;

    private PreferencesManager prefs;
    private CatalogRepository repository;
    private boolean isTwoPane = false;
    private int currentSection = SECTION_HOME;
    private final Deque<Integer> sectionHistory = new ArrayDeque<>();

    private boolean isGridMode = false;
    private String sortOrder = CatalogRepository.SORT_TITLE_ASC;
    private String searchQuery = "";
    private boolean favoritesOnlyFilter = false;
    private String favoritesCategoryFilter = "ALL";
    private String experienceTypeFilter = "ALL";

    private String lastDefaultViewPref;
    private String lastDefaultSortPref;

    private MenuItem searchMenuItem;
    private MenuItem viewToggleMenuItem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.Theme_Tura);
        super.onCreate(savedInstanceState);
        prefs = new PreferencesManager(this);
        prefs.applySavedTheme();
        repository = CatalogRepository.getInstance(this);

        setContentView(R.layout.activity_main);

        drawerLayout = findViewById(R.id.drawer_layout);
        drawerLayout.setStatusBarBackgroundColor(ContextCompat.getColor(this, R.color.toolbar_bg_color));
        navigationView = findViewById(R.id.nav_view);
        toolbar = findViewById(R.id.toolbar);
        tabLayout = findViewById(R.id.tab_layout);
        viewPager = findViewById(R.id.view_pager);
        mainFragmentContainer = findViewById(R.id.main_fragment_container);
        coordinatorMain = findViewById(R.id.coordinator_main);
        isTwoPane = findViewById(R.id.detail_pane_container) != null;

        View headerView = navigationView.getHeaderView(0);
        if (headerView != null) {
            tvNavStats = headerView.findViewById(R.id.tv_nav_stats);
        }

        setSupportActionBar(toolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.nav_drawer_open, R.string.nav_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);

        // Setup ViewPager2 + FragmentStateAdapter + TabLayoutMediator with icons + labels (Lateral Navigation)
        CategoryPagerAdapter pagerAdapter = new CategoryPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);
        viewPager.setOffscreenPageLimit(2);

        final int[] tabTitles = new int[]{
                R.string.tab_nature,
                R.string.tab_cities,
                R.string.tab_culinary
        };
        final int[] tabIcons = new int[]{
                R.drawable.ic_nature,
                R.drawable.ic_city,
                R.drawable.ic_culinary
        };
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            tab.setText(tabTitles[position]);
            tab.setIcon(tabIcons[position]);
        }).attach();

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                if (currentSection == SECTION_CATEGORIES) {
                    syncDrawerCategorySelection(position);
                }
            }
        });

        FloatingActionButton fab = findViewById(R.id.fab_add);
        fab.setOnClickListener(v -> startActivity(new Intent(this, ItemFormActivity.class)));

        lastDefaultViewPref = prefs.getDefaultViewMode();
        lastDefaultSortPref = prefs.getDefaultSortOrder();

        if (savedInstanceState != null) {
            currentSection = savedInstanceState.getInt(STATE_SECTION, SECTION_HOME);
            isGridMode = savedInstanceState.getBoolean(STATE_GRID, prefs.isDefaultGridMode());
            sortOrder = savedInstanceState.getString(STATE_SORT, prefs.getDefaultSortOrder());
            favoritesOnlyFilter = savedInstanceState.getBoolean(STATE_FAV_ONLY, false);
            favoritesCategoryFilter = savedInstanceState.getString(STATE_CAT_FILTER, "ALL");
            experienceTypeFilter = savedInstanceState.getString(STATE_EXP_FILTER, "ALL");
            searchQuery = savedInstanceState.getString(STATE_QUERY, "");
            int tab = savedInstanceState.getInt(STATE_TAB, 0);
            showSection(currentSection, tab, false);
        } else {
            isGridMode = prefs.isDefaultGridMode();
            sortOrder = prefs.getDefaultSortOrder();
            showSection(SECTION_HOME, 0, false);
        }

        updateDrawerStats();
        setupBackNavigation();
    }

    @Override
    protected void onStart() {
        super.onStart();
        repository.addListener(this);
        updateDrawerStats();
    }

    @Override
    protected void onStop() {
        super.onStop();
        repository.removeListener(this);
    }

    @Override
    public void onCatalogDataChanged() {
        updateDrawerStats();
    }

    private void updateDrawerStats() {
        if (tvNavStats != null && repository != null) {
            tvNavStats.setText(getString(R.string.nav_header_stats_format,
                    repository.getTotalCount(), repository.getFavoriteCount()));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        String currentDefaultView = prefs.getDefaultViewMode();
        if (!currentDefaultView.equals(lastDefaultViewPref)) {
            lastDefaultViewPref = currentDefaultView;
            isGridMode = prefs.isDefaultGridMode();
            updateViewToggleIcon();
        }
        String currentDefaultSort = prefs.getDefaultSortOrder();
        if (!currentDefaultSort.equals(lastDefaultSortPref)) {
            lastDefaultSortPref = currentDefaultSort;
            sortOrder = currentDefaultSort;
        }
        updateDrawerStats();
        refreshAllVisibleFragments();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_SECTION, currentSection);
        outState.putInt(STATE_TAB, viewPager.getCurrentItem());
        outState.putBoolean(STATE_GRID, isGridMode);
        outState.putString(STATE_SORT, sortOrder);
        outState.putBoolean(STATE_FAV_ONLY, favoritesOnlyFilter);
        outState.putString(STATE_CAT_FILTER, favoritesCategoryFilter);
        outState.putString(STATE_EXP_FILTER, experienceTypeFilter);
        outState.putString(STATE_QUERY, searchQuery);
    }

    private void setupBackNavigation() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                    return;
                }
                if (searchMenuItem != null && searchMenuItem.isActionViewExpanded()) {
                    searchMenuItem.collapseActionView();
                    return;
                }
                if (!sectionHistory.isEmpty()) {
                    int previous = sectionHistory.pop();
                    showSection(previous, viewPager.getCurrentItem(), false);
                    return;
                }
                if (currentSection != SECTION_HOME) {
                    showSection(SECTION_HOME, 0, false);
                    return;
                }
                setEnabled(false);
                getOnBackPressedDispatcher().onBackPressed();
            }
        });
    }

    private void showSection(int section, int tabIndex, boolean recordHistory) {
        if (recordHistory && currentSection != section) {
            sectionHistory.push(currentSection);
        }
        currentSection = section;

        if (section == SECTION_HOME) {
            tabLayout.setVisibility(View.GONE);
            viewPager.setVisibility(View.GONE);
            mainFragmentContainer.setVisibility(View.VISIBLE);
            toolbar.setTitle(R.string.app_name);
            navigationView.setCheckedItem(R.id.nav_home);

            Fragment current = getSupportFragmentManager().findFragmentById(R.id.main_fragment_container);
            if (!(current instanceof HomeFragment)) {
                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.main_fragment_container, new HomeFragment())
                        .commit();
            }
        } else if (section == SECTION_CATEGORIES) {
            mainFragmentContainer.setVisibility(View.GONE);
            tabLayout.setVisibility(View.VISIBLE);
            viewPager.setVisibility(View.VISIBLE);
            toolbar.setTitle(R.string.title_categories);
            viewPager.setCurrentItem(tabIndex, false);
            syncDrawerCategorySelection(tabIndex);
        } else if (section == SECTION_FAVORITES) {
            tabLayout.setVisibility(View.GONE);
            viewPager.setVisibility(View.GONE);
            mainFragmentContainer.setVisibility(View.VISIBLE);
            toolbar.setTitle(R.string.title_favorites);
            navigationView.setCheckedItem(R.id.nav_favorites);

            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.main_fragment_container,
                            CategoryFragment.newInstance(CategoryFragment.MODE_FAVORITES))
                    .commit();
        }
        refreshAllVisibleFragments();
    }

    private void syncDrawerCategorySelection(int position) {
        if (position == 0) {
            navigationView.setCheckedItem(R.id.nav_cat_nature);
        } else if (position == 1) {
            navigationView.setCheckedItem(R.id.nav_cat_cities);
        } else if (position == 2) {
            navigationView.setCheckedItem(R.id.nav_cat_culinary);
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_home) {
            showSection(SECTION_HOME, 0, true);
        } else if (id == R.id.nav_cat_nature) {
            showSection(SECTION_CATEGORIES, 0, true);
        } else if (id == R.id.nav_cat_cities) {
            showSection(SECTION_CATEGORIES, 1, true);
        } else if (id == R.id.nav_cat_culinary) {
            showSection(SECTION_CATEGORIES, 2, true);
        } else if (id == R.id.nav_favorites) {
            showSection(SECTION_FAVORITES, 0, true);
        } else if (id == R.id.nav_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
        } else if (id == R.id.nav_share_app) {
            ItemActionHelper.shareApp(this);
        } else if (id == R.id.nav_about) {
            showAboutDialog();
        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_menu, menu);
        searchMenuItem = menu.findItem(R.id.action_search);
        viewToggleMenuItem = menu.findItem(R.id.action_toggle_view);
        updateViewToggleIcon();

        if (searchMenuItem != null) {
            SearchView searchView = (SearchView) searchMenuItem.getActionView();
            if (searchView != null) {
                searchView.setQueryHint(getString(R.string.menu_search_hint));
                if (!searchQuery.isEmpty()) {
                    searchView.setQuery(searchQuery, false);
                }
                searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
                    @Override
                    public boolean onQueryTextSubmit(String query) {
                        searchQuery = query != null ? query : "";
                        refreshAllVisibleFragments();
                        return true;
                    }

                    @Override
                    public boolean onQueryTextChange(String newText) {
                        searchQuery = newText != null ? newText : "";
                        refreshAllVisibleFragments();
                        return true;
                    }
                });
            }
            searchMenuItem.setOnActionExpandListener(new MenuItem.OnActionExpandListener() {
                @Override
                public boolean onMenuItemActionExpand(@NonNull MenuItem item) {
                    return true;
                }

                @Override
                public boolean onMenuItemActionCollapse(@NonNull MenuItem item) {
                    searchQuery = "";
                    refreshAllVisibleFragments();
                    return true;
                }
            });
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_toggle_view) {
            isGridMode = !isGridMode;
            updateViewToggleIcon();
            refreshAllVisibleFragments();
            showFeedback(getString(isGridMode ? R.string.msg_view_switched_grid : R.string.msg_view_switched_list));
            return true;
        } else if (id == R.id.action_sort) {
            openSortSheet();
            return true;
        } else if (id == R.id.action_filter) {
            showFilterBottomSheet();
            return true;
        } else if (id == R.id.action_add) {
            startActivity(new Intent(this, ItemFormActivity.class));
            return true;
        } else if (id == R.id.action_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        } else if (id == R.id.action_about) {
            showAboutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void updateViewToggleIcon() {
        if (viewToggleMenuItem != null) {
            viewToggleMenuItem.setIcon(isGridMode ? R.drawable.ic_view_list : R.drawable.ic_view_grid);
            viewToggleMenuItem.setTitle(isGridMode ? R.string.menu_view_list : R.string.menu_view_grid);
        }
    }

    @Override
    public void openSortSheet() {
        BottomSheetDialog sheet = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_sort, null);
        RadioGroup rg = view.findViewById(R.id.rg_sort_sheet);

        if (CatalogRepository.SORT_TITLE_DESC.equals(sortOrder)) {
            rg.check(R.id.rb_sort_title_desc);
        } else if (CatalogRepository.SORT_RATING_DESC.equals(sortOrder)) {
            rg.check(R.id.rb_sort_rating_desc);
        } else if (CatalogRepository.SORT_RATING_ASC.equals(sortOrder)) {
            rg.check(R.id.rb_sort_rating_asc);
        } else {
            rg.check(R.id.rb_sort_title_asc);
        }

        rg.setOnCheckedChangeListener((group, checkedId) -> {
            String label;
            if (checkedId == R.id.rb_sort_title_desc) {
                sortOrder = CatalogRepository.SORT_TITLE_DESC;
                label = getString(R.string.sort_title_desc);
            } else if (checkedId == R.id.rb_sort_rating_desc) {
                sortOrder = CatalogRepository.SORT_RATING_DESC;
                label = getString(R.string.sort_rating_desc);
            } else if (checkedId == R.id.rb_sort_rating_asc) {
                sortOrder = CatalogRepository.SORT_RATING_ASC;
                label = getString(R.string.sort_rating_asc);
            } else {
                sortOrder = CatalogRepository.SORT_TITLE_ASC;
                label = getString(R.string.sort_title_asc);
            }
            refreshAllVisibleFragments();
            showFeedback(getString(R.string.msg_sort_applied, label));
            sheet.dismiss();
        });

        sheet.setContentView(view);
        sheet.show();
    }

    private void showFilterBottomSheet() {
        BottomSheetDialog sheet = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_filter, null);
        ChipGroup cgCat = view.findViewById(R.id.cg_filter_category);
        ChipGroup cgType = view.findViewById(R.id.cg_filter_type);
        MaterialSwitch switchFav = view.findViewById(R.id.switch_filter_favorites);

        // Pre-select category chip
        if (currentSection == SECTION_CATEGORIES) {
            int tab = viewPager.getCurrentItem();
            cgCat.check(tab == 0 ? R.id.chip_fcat_nature
                    : (tab == 1 ? R.id.chip_fcat_cities : R.id.chip_fcat_culinary));
        } else if (CatalogItem.CAT_NATURE.equals(favoritesCategoryFilter)) {
            cgCat.check(R.id.chip_fcat_nature);
        } else if (CatalogItem.CAT_CITIES.equals(favoritesCategoryFilter)) {
            cgCat.check(R.id.chip_fcat_cities);
        } else if (CatalogItem.CAT_CULINARY.equals(favoritesCategoryFilter)) {
            cgCat.check(R.id.chip_fcat_culinary);
        } else {
            cgCat.check(R.id.chip_fcat_all);
        }

        // Pre-select experience type chip
        if (getString(R.string.type_family).equalsIgnoreCase(experienceTypeFilter)) {
            cgType.check(R.id.chip_ftype_family);
        } else if (getString(R.string.type_active).equalsIgnoreCase(experienceTypeFilter)) {
            cgType.check(R.id.chip_ftype_active);
        } else if (getString(R.string.type_cultural).equalsIgnoreCase(experienceTypeFilter)) {
            cgType.check(R.id.chip_ftype_cultural);
        } else {
            cgType.check(R.id.chip_ftype_all);
        }

        switchFav.setChecked(favoritesOnlyFilter);

        view.findViewById(R.id.btn_sheet_filter_reset).setOnClickListener(v -> {
            resetAllFilters();
            sheet.dismiss();
        });

        view.findViewById(R.id.btn_sheet_filter_apply).setOnClickListener(v -> {
            favoritesOnlyFilter = switchFav.isChecked();

            int typeId = cgType.getCheckedChipId();
            if (typeId == R.id.chip_ftype_family) {
                experienceTypeFilter = getString(R.string.type_family);
            } else if (typeId == R.id.chip_ftype_active) {
                experienceTypeFilter = getString(R.string.type_active);
            } else if (typeId == R.id.chip_ftype_cultural) {
                experienceTypeFilter = getString(R.string.type_cultural);
            } else {
                experienceTypeFilter = "ALL";
            }

            int catId = cgCat.getCheckedChipId();
            int targetTab = -1;
            if (catId == R.id.chip_fcat_nature) {
                favoritesCategoryFilter = CatalogItem.CAT_NATURE;
                targetTab = 0;
            } else if (catId == R.id.chip_fcat_cities) {
                favoritesCategoryFilter = CatalogItem.CAT_CITIES;
                targetTab = 1;
            } else if (catId == R.id.chip_fcat_culinary) {
                favoritesCategoryFilter = CatalogItem.CAT_CULINARY;
                targetTab = 2;
            } else {
                favoritesCategoryFilter = "ALL";
            }

            if (targetTab >= 0 && currentSection != SECTION_FAVORITES) {
                showSection(SECTION_CATEGORIES, targetTab, true);
            } else {
                refreshAllVisibleFragments();
            }
            sheet.dismiss();
        });

        sheet.setContentView(view);
        sheet.show();
    }

    private void showAboutDialog() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_about, null);
        new MaterialAlertDialogBuilder(this)
                .setView(dialogView)
                .setPositiveButton(R.string.btn_close, null)
                .show();
    }

    private void refreshAllVisibleFragments() {
        for (Fragment f : getSupportFragmentManager().getFragments()) {
            if (f instanceof CategoryFragment && f.isAdded()) {
                ((CategoryFragment) f).refreshList();
            } else if (f instanceof HomeFragment && f.isAdded()) {
                ((HomeFragment) f).refreshContent();
            }
        }
    }

    // --- CatalogHost implementation ---

    @Override
    public String getSearchQuery() {
        return searchQuery;
    }

    @Override
    public String getSortOrder() {
        return sortOrder;
    }

    @Override
    public boolean isFavoritesOnlyFilter() {
        return favoritesOnlyFilter;
    }

    @Override
    public String getFavoritesCategoryFilter() {
        return favoritesCategoryFilter;
    }

    @Override
    public String getExperienceTypeFilter() {
        return experienceTypeFilter;
    }

    @Override
    public boolean isGridMode() {
        return isGridMode;
    }

    @Override
    public void setFavoritesOnlyFilter(boolean favoritesOnly) {
        this.favoritesOnlyFilter = favoritesOnly;
        refreshAllVisibleFragments();
    }

    @Override
    public void setExperienceTypeFilter(String experienceType) {
        this.experienceTypeFilter = experienceType == null ? "ALL" : experienceType;
        refreshAllVisibleFragments();
    }

    @Override
    public void resetAllFilters() {
        favoritesOnlyFilter = false;
        favoritesCategoryFilter = "ALL";
        experienceTypeFilter = "ALL";
        searchQuery = "";
        if (searchMenuItem != null && searchMenuItem.isActionViewExpanded()) {
            searchMenuItem.collapseActionView();
        }
        refreshAllVisibleFragments();
    }

    @Override
    public void openItemDetail(CatalogItem item) {
        if (isTwoPane) {
            View placeholder = findViewById(R.id.tv_detail_placeholder);
            if (placeholder != null) {
                placeholder.setVisibility(View.GONE);
            }
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.detail_pane_container, DetailFragment.newInstance(item.getId()))
                    .commit();
        } else {
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra(DetailActivity.EXTRA_ITEM_ID, item.getId());
            startActivity(intent);
        }
    }

    @Override
    public void openCategoryTab(int tabIndex) {
        showSection(SECTION_CATEGORIES, tabIndex, true);
    }

    @Override
    public void openEditItemForm(CatalogItem item) {
        Intent intent = new Intent(this, ItemFormActivity.class);
        intent.putExtra(ItemFormActivity.EXTRA_ITEM_ID, item.getId());
        startActivity(intent);
    }

    @Override
    public void showFeedback(String message) {
        if (coordinatorMain != null) {
            Snackbar.make(coordinatorMain, message, Snackbar.LENGTH_SHORT).show();
        }
    }

    @Override
    public void showUndoDeleteFeedback(CatalogItem deletedItem) {
        if (coordinatorMain != null && deletedItem != null) {
            Snackbar.make(coordinatorMain,
                            getString(R.string.msg_item_deleted, deletedItem.getTitle()),
                            Snackbar.LENGTH_LONG)
                    .setAction(R.string.btn_undo, v -> {
                        repository.restoreItem(deletedItem);
                        showFeedback(getString(R.string.msg_item_restored, deletedItem.getTitle()));
                    })
                    .show();
        }
    }

    @Override
    public void onItemDeletedFromPane(long deletedId) {
        if (isTwoPane) {
            Fragment detail = getSupportFragmentManager().findFragmentById(R.id.detail_pane_container);
            if (detail instanceof DetailFragment && ((DetailFragment) detail).getItemId() == deletedId) {
                getSupportFragmentManager().beginTransaction().remove(detail).commit();
                View placeholder = findViewById(R.id.tv_detail_placeholder);
                if (placeholder != null) {
                    placeholder.setVisibility(View.VISIBLE);
                }
            }
        }
    }

    // --- DetailFragment.DetailCallback (used in Tablet Two-Pane mode) ---

    @Override
    public void onDetailItemLoaded(CatalogItem item) {
        // Toolbar remains focused on master navigation in two-pane mode
    }

    @Override
    public void onDetailItemDeleted(long deletedItemId) {
        onItemDeletedFromPane(deletedItemId);
    }

    @Override
    public void onOpenRelatedItem(CatalogItem item) {
        openItemDetail(item);
    }
}
