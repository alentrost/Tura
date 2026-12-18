package com.example.tura.ui;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.tura.data.CatalogItem;

public class CategoryPagerAdapter extends FragmentStateAdapter {

    public static final String[] CATEGORIES = new String[]{
            CatalogItem.CAT_NATURE,
            CatalogItem.CAT_CITIES,
            CatalogItem.CAT_CULINARY
    };

    public CategoryPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return CategoryFragment.newInstance(CATEGORIES[position]);
    }

    @Override
    public int getItemCount() {
        return CATEGORIES.length;
    }
}
