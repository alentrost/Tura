package com.example.tura.ui;

import android.content.Context;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tura.R;
import com.example.tura.data.CatalogItem;
import com.example.tura.data.CatalogRepository;
import com.example.tura.util.ItemActionHelper;
import com.google.android.material.chip.Chip;

import java.util.List;

public class CategoryFragment extends Fragment implements CatalogRepository.DataChangeListener,
        CatalogAdapter.OnItemInteractionListener {

    private static final String ARG_CATEGORY = "arg_category";
    public static final String MODE_FAVORITES = "FAVORITES";

    private String categoryMode = CatalogItem.CAT_NATURE;
    private CatalogHost host;
    private CatalogRepository repository;

    private RecyclerView recyclerView;
    private View emptyStateContainer;
    private TextView tvEmptyTitle;
    private TextView tvEmpty;
    private View btnResetFilters;
    private TextView tvActiveFilterBanner;

    private Chip chipSortPill;
    private Chip chipFavoritesQuick;
    private Chip chipTypeFamily;
    private Chip chipTypeActive;
    private Chip chipTypeCultural;
    private boolean syncingChips = false;

    private CatalogAdapter adapter;
    private CatalogItem contextMenuItem;

    public static CategoryFragment newInstance(String categoryMode) {
        CategoryFragment fragment = new CategoryFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CATEGORY, categoryMode);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof CatalogHost) {
            host = (CatalogHost) context;
        }
        repository = CatalogRepository.getInstance(context);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            categoryMode = getArguments().getString(ARG_CATEGORY, CatalogItem.CAT_NATURE);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_category_list, container, false);
        recyclerView = view.findViewById(R.id.rv_catalog);
        emptyStateContainer = view.findViewById(R.id.empty_state_container);
        tvEmptyTitle = view.findViewById(R.id.tv_empty_title);
        tvEmpty = view.findViewById(R.id.tv_empty_state);
        btnResetFilters = view.findViewById(R.id.btn_empty_reset_filters);
        tvActiveFilterBanner = view.findViewById(R.id.tv_active_filter_banner);

        chipSortPill = view.findViewById(R.id.chip_sort_pill);
        chipFavoritesQuick = view.findViewById(R.id.chip_favorites_quick);
        chipTypeFamily = view.findViewById(R.id.chip_type_family);
        chipTypeActive = view.findViewById(R.id.chip_type_active);
        chipTypeCultural = view.findViewById(R.id.chip_type_cultural);

        if (MODE_FAVORITES.equals(categoryMode)) {
            chipFavoritesQuick.setVisibility(View.GONE);
        }

        chipSortPill.setOnClickListener(v -> {
            if (host != null) host.openSortSheet();
        });

        chipFavoritesQuick.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!syncingChips && host != null) {
                host.setFavoritesOnlyFilter(isChecked);
            }
        });

        View.OnClickListener typeChipListener = v -> {
            if (syncingChips || host == null) return;
            Chip clicked = (Chip) v;
            if (clicked.isChecked()) {
                host.setExperienceTypeFilter(clicked.getText().toString());
            } else {
                host.setExperienceTypeFilter("ALL");
            }
        };
        chipTypeFamily.setOnClickListener(typeChipListener);
        chipTypeActive.setOnClickListener(typeChipListener);
        chipTypeCultural.setOnClickListener(typeChipListener);

        btnResetFilters.setOnClickListener(v -> {
            if (host != null) host.resetAllFilters();
        });

        boolean grid = host != null && host.isGridMode();
        adapter = new CatalogAdapter(grid, this);
        applyLayoutManager(grid, false);
        recyclerView.setAdapter(adapter);

        refreshList();
        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        repository.addListener(this);
        refreshList();
    }

    @Override
    public void onStop() {
        super.onStop();
        repository.removeListener(this);
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshList();
    }

    @Override
    public void onCatalogDataChanged() {
        if (isAdded()) {
            refreshList();
        }
    }

    public void refreshList() {
        if (recyclerView == null || repository == null || !isAdded()) return;

        boolean grid = host != null && host.isGridMode();
        boolean layoutChanged = applyLayoutManager(grid, true);
        adapter.setGridMode(grid);

        String query = host != null ? host.getSearchQuery() : "";
        String sortOrder = host != null ? host.getSortOrder() : CatalogRepository.SORT_TITLE_ASC;
        boolean favOnly = host != null && host.isFavoritesOnlyFilter();
        String expFilter = host != null ? host.getExperienceTypeFilter() : "ALL";

        syncChipBarState(sortOrder, favOnly, expFilter);

        List<CatalogItem> baseItems;
        String extraCatFilter = null;
        if (MODE_FAVORITES.equals(categoryMode)) {
            baseItems = repository.getFavoriteItems();
            extraCatFilter = host != null ? host.getFavoritesCategoryFilter() : "ALL";
            favOnly = true;
        } else {
            baseItems = repository.getItemsByCategory(categoryMode);
        }

        List<CatalogItem> displayed = repository.filterAndSort(
                baseItems, query, extraCatFilter, favOnly, expFilter, sortOrder);
        adapter.submitList(displayed);

        if (layoutChanged) {
            recyclerView.setLayoutAnimation(
                    AnimationUtils.loadLayoutAnimation(requireContext(), R.anim.layout_anim_fall_down));
            recyclerView.scheduleLayoutAnimation();
        }

        boolean hasUserFilters = (query != null && !query.trim().isEmpty())
                || (host != null && host.isFavoritesOnlyFilter() && !MODE_FAVORITES.equals(categoryMode))
                || (expFilter != null && !"ALL".equals(expFilter))
                || (MODE_FAVORITES.equals(categoryMode) && extraCatFilter != null && !"ALL".equals(extraCatFilter));

        if (displayed.isEmpty()) {
            tvEmptyTitle.setText(MODE_FAVORITES.equals(categoryMode) && !hasUserFilters
                    ? R.string.empty_favorites_title
                    : R.string.empty_category_title);
            tvEmpty.setText(MODE_FAVORITES.equals(categoryMode) && !hasUserFilters
                    ? R.string.empty_favorites_list
                    : R.string.empty_category_list);
            btnResetFilters.setVisibility(hasUserFilters ? View.VISIBLE : View.GONE);
            emptyStateContainer.setVisibility(View.VISIBLE);
        } else {
            emptyStateContainer.setVisibility(View.GONE);
        }

        updateFilterBanner(query, extraCatFilter);
    }

    private void syncChipBarState(String sortOrder, boolean favOnly, String expFilter) {
        syncingChips = true;
        chipSortPill.setText(ItemActionHelper.getShortSortLabel(requireContext(), sortOrder));
        if (chipFavoritesQuick.getVisibility() == View.VISIBLE) {
            chipFavoritesQuick.setChecked(favOnly);
        }
        chipTypeFamily.setChecked(getString(R.string.type_family).equalsIgnoreCase(expFilter));
        chipTypeActive.setChecked(getString(R.string.type_active).equalsIgnoreCase(expFilter));
        chipTypeCultural.setChecked(getString(R.string.type_cultural).equalsIgnoreCase(expFilter));
        syncingChips = false;
    }

    private void updateFilterBanner(String query, String extraCatFilter) {
        if (tvActiveFilterBanner == null) return;
        StringBuilder sb = new StringBuilder();
        if (query != null && !query.trim().isEmpty()) {
            sb.append(getString(R.string.filter_active_search, query.trim()));
        }
        if (MODE_FAVORITES.equals(categoryMode) && extraCatFilter != null && !"ALL".equals(extraCatFilter)) {
            if (sb.length() > 0) sb.append("  •  ");
            sb.append(ItemActionHelper.getCategoryLabel(requireContext(), extraCatFilter));
        }
        if (sb.length() > 0) {
            tvActiveFilterBanner.setText(sb.toString());
            tvActiveFilterBanner.setVisibility(View.VISIBLE);
        } else {
            tvActiveFilterBanner.setVisibility(View.GONE);
        }
    }

    private boolean applyLayoutManager(boolean grid, boolean trackChange) {
        if (recyclerView == null) return false;
        int hPad = grid ? Math.round(12 * getResources().getDisplayMetrics().density) : 0;
        recyclerView.setPadding(hPad, recyclerView.getPaddingTop(), hPad, recyclerView.getPaddingBottom());
        RecyclerView.LayoutManager current = recyclerView.getLayoutManager();
        if (grid && !(current instanceof GridLayoutManager)) {
            recyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 2));
            return trackChange && current != null;
        } else if (!grid && (current == null || current instanceof GridLayoutManager)) {
            recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
            return trackChange && current != null;
        }
        return false;
    }

    @Override
    public void onItemClick(CatalogItem item) {
        if (host != null) {
            host.openItemDetail(item);
        }
    }

    @Override
    public void onItemFavoriteClick(CatalogItem item) {
        boolean isNowFav = repository.toggleFavorite(item.getId());
        if (host != null) {
            host.showFeedback(getString(isNowFav ? R.string.msg_favorite_added : R.string.msg_favorite_removed,
                    item.getTitle()));
        }
    }

    @Override
    public void onRegisterContextMenuView(View view) {
        registerForContextMenu(view);
    }

    @Override
    public void onItemLongPressed(CatalogItem item) {
        contextMenuItem = item;
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v,
                                    @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        if (v.getTag() instanceof CatalogItem) {
            contextMenuItem = (CatalogItem) v.getTag();
        }
        if (contextMenuItem == null) return;

        MenuInflater inflater = requireActivity().getMenuInflater();
        inflater.inflate(R.menu.context_menu, menu);
        menu.setHeaderTitle(contextMenuItem.getTitle());

        MenuItem favItem = menu.findItem(R.id.context_favorite);
        if (favItem != null) {
            favItem.setTitle(contextMenuItem.isFavorite()
                    ? R.string.context_favorite_remove
                    : R.string.context_favorite_add);
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (!isResumed() || !isMenuVisible() || contextMenuItem == null) {
            return false;
        }
        CatalogItem target = contextMenuItem;
        contextMenuItem = null;

        int id = item.getItemId();
        if (id == R.id.context_edit) {
            if (host != null) host.openEditItemForm(target);
            return true;
        } else if (id == R.id.context_share) {
            ItemActionHelper.shareItem(requireContext(), target);
            return true;
        } else if (id == R.id.context_favorite) {
            onItemFavoriteClick(target);
            return true;
        } else if (id == R.id.context_copy) {
            ItemActionHelper.copyItemToClipboard(requireContext(), target);
            if (host != null) {
                host.showFeedback(getString(R.string.msg_copied, target.getTitle()));
            }
            return true;
        } else if (id == R.id.context_delete) {
            ItemActionHelper.confirmDelete(requireContext(), target, () -> {
                repository.deleteItem(target.getId());
                if (host != null) {
                    host.onItemDeletedFromPane(target.getId());
                    host.showUndoDeleteFeedback(target);
                }
            });
            return true;
        }
        return super.onContextItemSelected(item);
    }
}
