package com.example.shilpigifts.Productdata;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import java.util.List;
import java.util.Map;

public class ViewPagerAdapter extends FragmentStateAdapter {

    private Map<String, List<Product>> categoryMap;
    private List<String> categories;

    public ViewPagerAdapter(@NonNull FragmentActivity fragmentActivity,
                            Map<String, List<Product>> categoryMap,
                            List<String> categories) {
        super(fragmentActivity);
        this.categoryMap = categoryMap;
        this.categories = categories;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        // Get the category name for this position
        String categoryName = categories.get(position);
        // Return a CategoryFragment with products of this category
        return new CategoryFragment(categoryMap.get(categoryName));
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }
}
