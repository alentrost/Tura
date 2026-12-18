package com.example.tura.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class CatalogRepository {

    public static final String SORT_TITLE_ASC = "title_asc";
    public static final String SORT_TITLE_DESC = "title_desc";
    public static final String SORT_RATING_DESC = "rating_desc";
    public static final String SORT_RATING_ASC = "rating_asc";

    public interface DataChangeListener {
        void onCatalogDataChanged();
    }

    private static CatalogRepository instance;
    private final CatalogDbHelper dbHelper;
    private final List<DataChangeListener> listeners = new ArrayList<>();
    private final Random random = new Random();

    private CatalogRepository(Context context) {
        dbHelper = new CatalogDbHelper(context.getApplicationContext());
    }

    public static synchronized CatalogRepository getInstance(Context context) {
        if (instance == null) {
            instance = new CatalogRepository(context);
        }
        return instance;
    }

    public void addListener(DataChangeListener listener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(DataChangeListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        for (DataChangeListener listener : new ArrayList<>(listeners)) {
            listener.onCatalogDataChanged();
        }
    }

    public List<CatalogItem> getAllItems() {
        return queryItems(null, null);
    }

    public List<CatalogItem> getItemsByCategory(String category) {
        return queryItems(CatalogDbHelper.COL_CATEGORY + "=?", new String[]{category});
    }

    public List<CatalogItem> getFavoriteItems() {
        return queryItems(CatalogDbHelper.COL_FAVORITE + "=1", null);
    }

    public List<CatalogItem> getFeaturedItems() {
        List<CatalogItem> featured = queryItems(CatalogDbHelper.COL_FEATURED + "=1", null);
        if (featured.size() < 5) {
            List<CatalogItem> all = getAllItems();
            for (CatalogItem item : all) {
                if (featured.size() >= 5) break;
                boolean exists = false;
                for (CatalogItem f : featured) {
                    if (f.getId() == item.getId()) {
                        exists = true;
                        break;
                    }
                }
                if (!exists) {
                    featured.add(item);
                }
            }
        }
        return featured;
    }

    public List<CatalogItem> getRelatedItems(CatalogItem current, int maxCount) {
        if (current == null) return Collections.emptyList();
        List<CatalogItem> sameCategory = getItemsByCategory(current.getCategory());
        List<CatalogItem> result = new ArrayList<>();
        for (CatalogItem candidate : sameCategory) {
            if (candidate.getId() != current.getId()) {
                result.add(candidate);
                if (result.size() >= maxCount) break;
            }
        }
        return result;
    }

    public CatalogItem getRandomItem() {
        List<CatalogItem> all = getAllItems();
        if (all.isEmpty()) return null;
        return all.get(random.nextInt(all.size()));
    }

    public CatalogItem getItemById(long id) {
        List<CatalogItem> list = queryItems(CatalogDbHelper.COL_ID + "=?", new String[]{String.valueOf(id)});
        return list.isEmpty() ? null : list.get(0);
    }

    public int countByCategory(String category) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT COUNT(*) FROM " + CatalogDbHelper.TABLE_ITEMS + " WHERE " + CatalogDbHelper.COL_CATEGORY + "=?",
                new String[]{category})) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    public int getTotalCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + CatalogDbHelper.TABLE_ITEMS, null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    public int getFavoriteCount() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT COUNT(*) FROM " + CatalogDbHelper.TABLE_ITEMS + " WHERE " + CatalogDbHelper.COL_FAVORITE + "=1",
                null)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    public float getAverageRating() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT AVG(" + CatalogDbHelper.COL_RATING + ") FROM " + CatalogDbHelper.TABLE_ITEMS, null)) {
            return c.moveToFirst() ? c.getFloat(0) : 0f;
        }
    }

    public long insertItem(CatalogItem item) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long id = db.insert(CatalogDbHelper.TABLE_ITEMS, null, toContentValues(item));
        item.setId(id);
        notifyListeners();
        return id;
    }

    public long restoreItem(CatalogItem item) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = toContentValues(item);
        if (item.getId() > 0) {
            cv.put(CatalogDbHelper.COL_ID, item.getId());
        }
        long id = db.insertWithOnConflict(CatalogDbHelper.TABLE_ITEMS, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
        item.setId(id);
        notifyListeners();
        return id;
    }

    public int updateItem(CatalogItem item) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.update(CatalogDbHelper.TABLE_ITEMS, toContentValues(item),
                CatalogDbHelper.COL_ID + "=?", new String[]{String.valueOf(item.getId())});
        notifyListeners();
        return rows;
    }

    public int deleteItem(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete(CatalogDbHelper.TABLE_ITEMS,
                CatalogDbHelper.COL_ID + "=?", new String[]{String.valueOf(id)});
        notifyListeners();
        return rows;
    }

    public boolean toggleFavorite(long id) {
        CatalogItem item = getItemById(id);
        if (item == null) return false;
        boolean newState = !item.isFavorite();
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(CatalogDbHelper.COL_FAVORITE, newState ? 1 : 0);
        db.update(CatalogDbHelper.TABLE_ITEMS, cv,
                CatalogDbHelper.COL_ID + "=?", new String[]{String.valueOf(id)});
        notifyListeners();
        return newState;
    }

    public List<CatalogItem> filterAndSort(List<CatalogItem> source, String query,
                                           String categoryFilter, boolean favoritesOnly,
                                           String experienceTypeFilter, String sortOrder) {
        List<CatalogItem> result = new ArrayList<>();
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.getDefault());

        for (CatalogItem item : source) {
            if (favoritesOnly && !item.isFavorite()) {
                continue;
            }
            if (categoryFilter != null && !categoryFilter.isEmpty() && !"ALL".equals(categoryFilter)) {
                if (!categoryFilter.equals(item.getCategory())) {
                    continue;
                }
            }
            if (experienceTypeFilter != null && !experienceTypeFilter.isEmpty() && !"ALL".equals(experienceTypeFilter)) {
                if (!experienceTypeFilter.equalsIgnoreCase(item.getExperienceType())) {
                    continue;
                }
            }
            if (!normalizedQuery.isEmpty()) {
                boolean matchesTitle = item.getTitle().toLowerCase(Locale.getDefault()).contains(normalizedQuery);
                boolean matchesSubtitle = item.getSubtitle().toLowerCase(Locale.getDefault()).contains(normalizedQuery);
                boolean matchesShort = item.getShortDescription().toLowerCase(Locale.getDefault()).contains(normalizedQuery);
                boolean matchesLong = item.getLongDescription().toLowerCase(Locale.getDefault()).contains(normalizedQuery);
                boolean matchesLoc = item.getLocation().toLowerCase(Locale.getDefault()).contains(normalizedQuery);
                boolean matchesType = item.getExperienceType().toLowerCase(Locale.getDefault()).contains(normalizedQuery);
                if (!matchesTitle && !matchesSubtitle && !matchesShort && !matchesLong && !matchesLoc && !matchesType) {
                    continue;
                }
            }
            result.add(item);
        }

        Collator slCollator = Collator.getInstance(Locale.forLanguageTag("sl-SI"));
        slCollator.setStrength(Collator.PRIMARY);

        String effectiveSort = sortOrder == null ? SORT_TITLE_ASC : sortOrder;
        Collections.sort(result, (a, b) -> {
            switch (effectiveSort) {
                case SORT_TITLE_DESC:
                    return slCollator.compare(b.getTitle(), a.getTitle());
                case SORT_RATING_DESC:
                    int cmpDesc = Float.compare(b.getRating(), a.getRating());
                    return cmpDesc != 0 ? cmpDesc : slCollator.compare(a.getTitle(), b.getTitle());
                case SORT_RATING_ASC:
                    int cmpAsc = Float.compare(a.getRating(), b.getRating());
                    return cmpAsc != 0 ? cmpAsc : slCollator.compare(a.getTitle(), b.getTitle());
                case SORT_TITLE_ASC:
                default:
                    return slCollator.compare(a.getTitle(), b.getTitle());
            }
        });
        return result;
    }

    private List<CatalogItem> queryItems(String selection, String[] selectionArgs) {
        List<CatalogItem> items = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor c = db.query(CatalogDbHelper.TABLE_ITEMS, null, selection, selectionArgs,
                null, null, CatalogDbHelper.COL_ID + " ASC")) {
            while (c.moveToNext()) {
                items.add(fromCursor(c));
            }
        }
        return items;
    }

    private CatalogItem fromCursor(Cursor c) {
        return new CatalogItem(
                c.getLong(c.getColumnIndexOrThrow(CatalogDbHelper.COL_ID)),
                c.getString(c.getColumnIndexOrThrow(CatalogDbHelper.COL_TITLE)),
                c.getString(c.getColumnIndexOrThrow(CatalogDbHelper.COL_SUBTITLE)),
                c.getString(c.getColumnIndexOrThrow(CatalogDbHelper.COL_CATEGORY)),
                c.getString(c.getColumnIndexOrThrow(CatalogDbHelper.COL_SHORT_DESC)),
                c.getString(c.getColumnIndexOrThrow(CatalogDbHelper.COL_LONG_DESC)),
                c.getString(c.getColumnIndexOrThrow(CatalogDbHelper.COL_LOCATION)),
                c.getString(c.getColumnIndexOrThrow(CatalogDbHelper.COL_EXPERIENCE_TYPE)),
                c.getFloat(c.getColumnIndexOrThrow(CatalogDbHelper.COL_RATING)),
                c.getString(c.getColumnIndexOrThrow(CatalogDbHelper.COL_IMAGE_NAME)),
                c.getInt(c.getColumnIndexOrThrow(CatalogDbHelper.COL_FAVORITE)) == 1,
                c.getInt(c.getColumnIndexOrThrow(CatalogDbHelper.COL_FEATURED)) == 1
        );
    }

    private ContentValues toContentValues(CatalogItem item) {
        ContentValues cv = new ContentValues();
        cv.put(CatalogDbHelper.COL_TITLE, item.getTitle());
        cv.put(CatalogDbHelper.COL_SUBTITLE, item.getSubtitle());
        cv.put(CatalogDbHelper.COL_CATEGORY, item.getCategory());
        cv.put(CatalogDbHelper.COL_SHORT_DESC, item.getShortDescription());
        cv.put(CatalogDbHelper.COL_LONG_DESC, item.getLongDescription());
        cv.put(CatalogDbHelper.COL_LOCATION, item.getLocation());
        cv.put(CatalogDbHelper.COL_EXPERIENCE_TYPE, item.getExperienceType());
        cv.put(CatalogDbHelper.COL_RATING, item.getRating());
        cv.put(CatalogDbHelper.COL_IMAGE_NAME, item.getImageName());
        cv.put(CatalogDbHelper.COL_FAVORITE, item.isFavorite() ? 1 : 0);
        cv.put(CatalogDbHelper.COL_FEATURED, item.isFeatured() ? 1 : 0);
        return cv;
    }
}
