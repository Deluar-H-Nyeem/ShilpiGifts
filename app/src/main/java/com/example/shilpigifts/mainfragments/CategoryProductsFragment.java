package com.example.shilpigifts.mainfragments;



import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.shilpigifts.Productdata.Product;
import com.example.shilpigifts.Productdata.ProductAdapter;
import com.example.shilpigifts.R;

import java.util.ArrayList;
import java.util.List;

public class CategoryProductsFragment extends Fragment {

    private static final String ARG_PRODUCTS = "products";
    private static final String ARG_CATEGORY = "category";
    private ArrayList<Product> products;
    private String categoryName;


    public static CategoryProductsFragment newInstance(List<Product> products) {
        CategoryProductsFragment fragment = new CategoryProductsFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_PRODUCTS, (ArrayList<Product>) products);
        fragment.setArguments(args);
        return fragment;
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            products = (ArrayList<Product>) getArguments().getSerializable(ARG_PRODUCTS);
            categoryName = getArguments().getString(ARG_CATEGORY);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_category_products, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerViewProducts);
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 2));
        recyclerView.setAdapter(new ProductAdapter(getContext(), products));

        getActivity().setTitle(categoryName); // optional: set toolbar title

        return view;
    }
}
