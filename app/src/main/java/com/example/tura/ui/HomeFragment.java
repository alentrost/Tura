package com.example.tura.ui;

import android.content.Context;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tura.R;
import com.example.tura.data.CatalogItem;
import com.example.tura.data.CatalogRepository;
import com.example.tura.util.ItemActionHelper;

import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment implements CatalogRepository.DataChangeListener,
        CatalogAdapter.OnItemInteractionListener {

    private CatalogHost host;
    private CatalogRepository repository;

    private TextView tvHomeStatsLine;

    private TextView tvCountNature;
    private TextView tvCountCities;
    private TextView tvCountCulinary;
    private CarouselAdapter carouselAdapter;

    private View defaultSection;
    private View searchSection;
    private RecyclerView rvSearchResults;
    private TextView tvSearchEmpty;
    private CatalogAdapter searchAdapter;
    private CatalogItem contextMenuItem;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof CatalogHost) {
            host = (CatalogHost) context;
        }
        repository = CatalogRepository.getInstance(context);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        tvHomeStatsLine = view.findViewById(R.id.tv_home_stats_line);

        tvCountNature = view.findViewById(R.id.tv_count_nature);
        tvCountCities = view.findViewById(R.id.tv_count_cities);
        tvCountCulinary = view.findViewById(R.id.tv_count_culinary);

        view.findViewById(R.id.btn_home_random).setOnClickListener(v -> {
            CatalogItem randomItem = repository.getRandomItem();
            if (randomItem != null && host != null) {
                host.openItemDetail(randomItem);
            }
        });

        view.findViewById(R.id.card_cat_nature).setOnClickListener(v -> {
            if (host != null) host.openCategoryTab(0);
        });
        view.findViewById(R.id.card_cat_cities).setOnClickListener(v -> {
            if (host != null) host.openCategoryTab(1);
        });
        view.findViewById(R.id.card_cat_culinary).setOnClickListener(v -> {
            if (host != null) host.openCategoryTab(2);
        });
        view.findViewById(R.id.tv_featured_see_all).setOnClickListener(v -> {
            if (host != null) host.openCategoryTab(0);
        });

        RecyclerView rvCarousel = view.findViewById(R.id.rv_carousel);
        rvCarousel.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        carouselAdapter = new CarouselAdapter(item -> {
            if (host != null) {
                host.openItemDetail(item);
            }
        });
        rvCarousel.setAdapter(carouselAdapter);
        new LinearSnapHelper().attachToRecyclerView(rvCarousel);

        defaultSection = view.findViewById(R.id.home_default_section);
        searchSection = view.findViewById(R.id.home_search_section);
        rvSearchResults = view.findViewById(R.id.rv_home_search_results);
        tvSearchEmpty = view.findViewById(R.id.tv_home_search_empty);

        boolean grid = host != null && host.isGridMode();
        searchAdapter = new CatalogAdapter(grid, this);
        applySearchLayoutManager(grid);
        rvSearchResults.setAdapter(searchAdapter);

        refreshContent();
        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        repository.addListener(this);
        refreshContent();
    }

    @Override
    public void onStop() {
        super.onStop();
        repository.removeListener(this);
    }

    @Override
    public void onCatalogDataChanged() {
        if (isAdded()) {
            refreshContent();
        }
    }

    public void refreshContent() {
        if (getView() == null || repository == null) return;

        if (tvHomeStatsLine != null) {
            tvHomeStatsLine.setText(getString(R.string.home_stats_line_format,
                    repository.getTotalCount(),
                    repository.getFavoriteCount(),
                    repository.getAverageRating()));
        }

        tvCountNature.setText(getString(R.string.home_items_count_format,
                repository.countByCategory(CatalogItem.CAT_NATURE)));
        tvCountCities.setText(getString(R.string.home_items_count_format,
                repository.countByCategory(CatalogItem.CAT_CITIES)));
        tvCountCulinary.setText(getString(R.string.home_items_count_format,
                repository.countByCategory(CatalogItem.CAT_CULINARY)));

        carouselAdapter.submitList(repository.getFeaturedItems());

        String query = host != null ? host.getSearchQuery() : "";
        boolean favOnly = host != null && host.isFavoritesOnlyFilter();
        String catFilter = host != null ? host.getFavoritesCategoryFilter() : "ALL";
        String expFilter = host != null ? host.getExperienceTypeFilter() : "ALL";
        boolean hasActiveFilter = (query != null && !query.trim().isEmpty())
                || favOnly
                || (catFilter != null && !"ALL".equals(catFilter))
                || (expFilter != null && !"ALL".equals(expFilter));

        if (hasActiveFilter) {
            defaultSection.setVisibility(View.GONE);
            searchSection.setVisibility(View.VISIBLE);
            boolean grid = host != null && host.isGridMode();
            applySearchLayoutManager(grid);
            searchAdapter.setGridMode(grid);

            String sortOrder = host != null ? host.getSortOrder() : CatalogRepository.SORT_TITLE_ASC;
            List<CatalogItem> filtered = repository.filterAndSort(
                    repository.getAllItems(), query, catFilter, favOnly, expFilter, sortOrder);
            searchAdapter.submitList(filtered);
            tvSearchEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        } else {
            defaultSection.setVisibility(View.VISIBLE);
            searchSection.setVisibility(View.GONE);
        }
    }

    private void applySearchLayoutManager(boolean grid) {
        if (rvSearchResults == null) return;
        RecyclerView.LayoutManager current = rvSearchResults.getLayoutManager();
        if (grid && !(current instanceof GridLayoutManager)) {
            rvSearchResults.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        } else if (!grid && (current == null || current instanceof GridLayoutManager)) {
            rvSearchResults.setLayoutManager(new LinearLayoutManager(requireContext()));
        }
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
        if (!isResumed() || !isVisible() || contextMenuItem == null) {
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
