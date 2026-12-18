package com.example.tura.data;

public class CatalogItem {

    public static final String CAT_NATURE = "NATURE";
    public static final String CAT_CITIES = "CITIES";
    public static final String CAT_CULINARY = "CULINARY";

    private long id;
    private String title;
    private String subtitle;
    private String category;
    private String shortDescription;
    private String longDescription;
    private String location;
    private String experienceType;
    private float rating;
    private String imageName;
    private boolean favorite;
    private boolean featured;

    public CatalogItem() {
    }

    public CatalogItem(long id, String title, String subtitle, String category,
                       String shortDescription, String longDescription, String location,
                       String experienceType, float rating, String imageName,
                       boolean favorite, boolean featured) {
        this.id = id;
        this.title = title;
        this.subtitle = subtitle;
        this.category = category;
        this.shortDescription = shortDescription;
        this.longDescription = longDescription;
        this.location = location;
        this.experienceType = experienceType;
        this.rating = rating;
        this.imageName = imageName;
        this.favorite = favorite;
        this.featured = featured;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getShortDescription() {
        return shortDescription;
    }

    public void setShortDescription(String shortDescription) {
        this.shortDescription = shortDescription;
    }

    public String getLongDescription() {
        return longDescription;
    }

    public void setLongDescription(String longDescription) {
        this.longDescription = longDescription;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getExperienceType() {
        return experienceType;
    }

    public void setExperienceType(String experienceType) {
        this.experienceType = experienceType;
    }

    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    public String getImageName() {
        return imageName;
    }

    public void setImageName(String imageName) {
        this.imageName = imageName;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    public boolean isFeatured() {
        return featured;
    }

    public void setFeatured(boolean featured) {
        this.featured = featured;
    }
}
