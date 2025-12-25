package com.example.shilpigifts.mainfragments;

import static android.content.Context.MODE_PRIVATE;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.example.shilpigifts.ProductDetails;
import com.example.shilpigifts.Productdata.Product;
import com.example.shilpigifts.Productdata.ProductAdapter;
import com.example.shilpigifts.Productdata.ViewPagerAdapter;
import com.example.shilpigifts.R;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HomeFragment extends Fragment {



    private TabLayout tabLayout;

    private RecyclerView recyclerView;
    private ProductAdapter productAdapter;

    private Map<String, List<Product>> categoryMap = new LinkedHashMap<>();
    private List<String> categories = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view =  inflater.inflate(R.layout.fragment_home, container, false);


        tabLayout = view.findViewById(R.id.tabLayout);

        recyclerView = view.findViewById(R.id.recyclerView);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new GridLayoutManager(getActivity(), 2));

        fetchProducts();

        return view;
    }

    private void fetchProducts() {
        SharedPreferences prefs = getActivity().getSharedPreferences("USER_DATA", MODE_PRIVATE);
        String productsJson = prefs.getString("products", "[]");

        try {
            JSONArray productsArray = new JSONArray(productsJson);
            for (int i = 0; i < productsArray.length(); i++) {
                JSONObject obj = productsArray.getJSONObject(i);
                Product p = new Product(
                        obj.getString("id"),
                        obj.optString("name"),
                        obj.optString("model"),
                        obj.optString("price"),
                        obj.optString("stock"),
                        obj.getString("category_name"),
                        obj.getString("image_url")
                );

                if (!categoryMap.containsKey(p.category_name)) {
                    categoryMap.put(p.category_name, new ArrayList<>());
                    categories.add(p.category_name);
                }
                categoryMap.get(p.category_name).add(p);
            }

            setupTabs();

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void setupTabs() {
        // Setup TabLayout with custom tabs
        for (String category : categories) {
            TabLayout.Tab tab = tabLayout.newTab();
            View customTab = LayoutInflater.from(getContext()).inflate(R.layout.tab_custom_text, null);
            TextView tabText = customTab.findViewById(R.id.tabText);
            tabText.setText(category);
            tab.setCustomView(tabText);
            tabLayout.addTab(tab);
        }

        // Set first category data in RecyclerView by default
        if (categories.size() > 0) {
            updateRecyclerView(0);
        }

        // Handle tab selection
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int position = tab.getPosition();
                updateRecyclerView(position);

                TextView tv = tab.getCustomView().findViewById(R.id.tabText);
                tv.setBackgroundResource(R.drawable.tab_bg_selected);
                tv.setTextColor(getResources().getColor(android.R.color.white));
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
                TextView tv = tab.getCustomView().findViewById(R.id.tabText);
                tv.setBackgroundResource(R.drawable.tab_bg_unselected);
                tv.setTextColor(getResources().getColor(android.R.color.black));
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        // Style first tab as selected
        TabLayout.Tab firstTab = tabLayout.getTabAt(0);
        if (firstTab != null && firstTab.getCustomView() != null) {
            TextView tv = firstTab.getCustomView().findViewById(R.id.tabText);
            tv.setBackgroundResource(R.drawable.tab_bg_selected);
            tv.setTextColor(getResources().getColor(android.R.color.white));
        }
    }

    private void updateRecyclerView(int position) {
        String categoryName = categories.get(position);
        List<Product> products = categoryMap.get(categoryName);

        productAdapter = new ProductAdapter(getContext(), products);
        recyclerView.setAdapter(productAdapter);
    }

}