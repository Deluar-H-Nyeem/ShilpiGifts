package com.example.shilpigifts.mainfragments;

import android.content.Intent;
import android.os.Bundle;

import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.shilpigifts.ProductDetails;
import com.example.shilpigifts.R;

public class HomeFragment extends Fragment {

    CardView go_product_details;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view =  inflater.inflate(R.layout.fragment_home, container, false);
        go_product_details=view.findViewById(R.id.go_product_details);
        go_product_details.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(getActivity(), ProductDetails.class));
            }
        });


        return view;
    }
}