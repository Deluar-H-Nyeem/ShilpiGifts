package com.example.shilpigifts.mainfragments;

import static android.content.Context.MODE_PRIVATE;

import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.shilpigifts.Contact;
import com.example.shilpigifts.ContactAdapter;
import com.example.shilpigifts.R;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;


public class ContactUsFragment extends Fragment {

    private RecyclerView cantack;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment

        View view=inflater.inflate(R.layout.fragment_contact_us, container, false);
        cantack=view.findViewById(R.id.cantack);
        cantack.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));

        parseDara();


        return view;
    }

    private void parseDara() {
    try {
        SharedPreferences preferences=getActivity().getSharedPreferences("USER_DATA", MODE_PRIVATE);

        String contackData= preferences.getString("contacts", "{}");

        List<Contact>list=new ArrayList<>();
        JSONArray contackObj=new JSONArray(contackData);
        for (int i=0;i<contackObj.length();i++) {
            JSONObject contact = contackObj.getJSONObject(i);
            Contact contactmodel=new Contact(contact.getString("id"),
                    contact.getString("name"),
                    contact.getString("number"),
                    contact.getString("image_url"),
                    contact.getString("podobi")
                    );
            list.add(contactmodel);


        }

        ContactAdapter adapter=new ContactAdapter(getActivity(),list);
        cantack.setAdapter(adapter);



    }catch (Exception e){

    }

    }
}