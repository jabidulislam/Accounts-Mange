package com.example.ui;

import android.graphics.Color;
import java.util.ArrayList;
import java.util.List;

public class CategoryHelper {

    public static class CategoryInfo {
        private final String name;
        private final int iconRes;
        private final int color;

        public CategoryInfo(String name, int iconRes, int color) {
            this.name = name;
            this.iconRes = iconRes;
            this.color = color;
        }

        public String getName() {
            return name;
        }

        public int getIconRes() {
            return iconRes;
        }

        public int getColor() {
            return color;
        }
    }

    private static List<CategoryInfo> categories;

    static {
        categories = new ArrayList<>();
        categories.add(new CategoryInfo("খাবার ও বাজার", android.R.drawable.ic_menu_gallery, Color.parseColor("#EF5350")));
        categories.add(new CategoryInfo("বেতন ও আয়", android.R.drawable.ic_menu_save, Color.parseColor("#66BB6A")));
        categories.add(new CategoryInfo("বাসা ভাড়া", android.R.drawable.ic_menu_myplaces, Color.parseColor("#42A5F5")));
        categories.add(new CategoryInfo("যাতায়াত", android.R.drawable.ic_menu_directions, Color.parseColor("#26C6DA")));
        categories.add(new CategoryInfo("চিকিৎসা", android.R.drawable.ic_menu_agenda, Color.parseColor("#AB47BC")));
        categories.add(new CategoryInfo("শিক্ষা", android.R.drawable.ic_menu_slideshow, Color.parseColor("#FFCA28")));
        categories.add(new CategoryInfo("শপিং ও বিনোদন", android.R.drawable.ic_menu_view, Color.parseColor("#EC407A")));
        categories.add(new CategoryInfo("বিল ও ইউটিলিটি", android.R.drawable.ic_menu_info_details, Color.parseColor("#FFA726")));
        categories.add(new CategoryInfo("অন্যান্য", android.R.drawable.ic_menu_manage, Color.parseColor("#8D6E63")));
    }

    public static List<CategoryInfo> getCategories() {
        return categories;
    }

    public static CategoryInfo getCategoryInfo(String name) {
        for (CategoryInfo info : categories) {
            if (info.getName().equals(name)) {
                return info;
            }
        }
        return new CategoryInfo("অন্যান্য", android.R.drawable.ic_menu_manage, Color.parseColor("#78909C"));
    }
}
