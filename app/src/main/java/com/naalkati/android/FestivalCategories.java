package com.naalkati.android;

/** Maps engine festival types to the user's selectable calendar/notification categories. */
public final class FestivalCategories {
    private FestivalCategories() { }

    public static boolean isEnabled(LocationStore store, String type) {
        if (type == null) return true;
        switch (type) {
            case "major":
            case "eclipse":
                return store.isFestivalCategoryEnabled("major");
            case "ekadashi":
            case "smarta_ekadashi":
            case "vaishnava_ekadashi":
            case "pradosha":
                return store.isFestivalCategoryEnabled("lunar");
            case "minor":
                return store.isFestivalCategoryEnabled("monthly");
            case "sankranti":
                return store.isFestivalCategoryEnabled("sankranti");
            default:
                return true;
        }
    }
}
