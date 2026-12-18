package com.example.tura.ui;

import com.example.tura.data.CatalogItem;

public interface CatalogHost {
    String getSearchQuery();
    String getSortOrder();
    boolean isFavoritesOnlyFilter();
    String getFavoritesCategoryFilter();
    String getExperienceTypeFilter();
    boolean isGridMode();

    void setFavoritesOnlyFilter(boolean favoritesOnly);
    void setExperienceTypeFilter(String experienceType);
    void resetAllFilters();
    void openSortSheet();

    void openItemDetail(CatalogItem item);
    void openCategoryTab(int tabIndex);
    void openEditItemForm(CatalogItem item);
    void showFeedback(String message);
    void showUndoDeleteFeedback(CatalogItem deletedItem);
    void onItemDeletedFromPane(long deletedId);
}
