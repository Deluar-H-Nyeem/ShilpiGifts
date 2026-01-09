package com.example.shilpigifts.mainfragments;

import static android.content.Context.MODE_PRIVATE;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;


import com.example.shilpigifts.Productdata.Product;
import com.example.shilpigifts.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HomeFragment extends Fragment {

    private RecyclerView recyclerViewCategories;

    private Map<String, List<Product>> categoryMap = new LinkedHashMap<>();
    private Map<String, String> categoryImageMap = new LinkedHashMap<>();
    private List<String> categories = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        recyclerViewCategories = view.findViewById(R.id.recyclerViewCategories);
        recyclerViewCategories.setLayoutManager(new GridLayoutManager(getContext(), 1));

        fetchProducts();

        return view;
    }

    private void fetchProducts() {
        categoryMap.clear();
        categoryImageMap.clear();
        categories.clear();

        String productsJson = getActivity()
                .getSharedPreferences("USER_DATA", MODE_PRIVATE)
                .getString("products", "[]");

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
                        obj.getString("image_url"),
                        obj.optString("category_image")  // Important
                );

                String catName = p.category_name;

                if (!categoryMap.containsKey(catName)) {
                    categoryMap.put(catName, new ArrayList<>());
                    categories.add(catName);
                    categoryImageMap.put(catName, p.category_image);
                }

                categoryMap.get(catName).add(p);
            }

            setupCategoryRecyclerView();

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void setupCategoryRecyclerView() {
        // Create list of CategoryModel
        List<CategoryModel> categoryModels = new ArrayList<>();
        for (String catName : categories) {
            CategoryModel model = new CategoryModel(catName,categoryImageMap.get(catName),categoryMap.get(catName));
            categoryModels.add(model);
        }

        CategoryAdapter adapter = new CategoryAdapter(getContext(), categoryModels, category -> {
            // Open CategoryProductsFragment with products of this category
            CategoryProductsFragment fragment = CategoryProductsFragment.newInstance(category.getProducts());
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.container, fragment)
                    .addToBackStack(null)
                    .commit();
        });

        recyclerViewCategories.setAdapter(adapter);
    }
}
