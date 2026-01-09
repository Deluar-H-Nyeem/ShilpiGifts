package com.example.shilpigifts;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;

import org.json.JSONObject;

public class ProductDetails extends AppCompatActivity {

    ImageView productImage;
    private TextView prize, stock;
    private AppCompatButton contackWithUs, sendDeails;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_product_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        productImage = findViewById(R.id.productImage);
        prize = findViewById(R.id.prize);
        stock = findViewById(R.id.stock);
        contackWithUs = findViewById(R.id.contackWithUs);
        sendDeails = findViewById(R.id.sendDeails);

        // 🔥 Get data from Intent
        Intent intent = getIntent();
        String id = intent.getStringExtra("id");
        String name = intent.getStringExtra("name");
        String model = intent.getStringExtra("model");
        String price = intent.getStringExtra("price");
        String stockText = intent.getStringExtra("stock");
        String category = intent.getStringExtra("category_name");
        String imageUrl = intent.getStringExtra("image_url");

        // 🔥 Set data to views
        prize.setText(price != null ? price : "N/A");
        stock.setText(stockText != null ? stockText : "N/A");

        Glide.with(ProductDetails.this)
                .load(imageUrl)
                .placeholder(android.R.drawable.sym_def_app_icon)
                .error(android.R.drawable.stat_notify_error)
                .into(productImage);

        // 🔥 Button click listeners

        contackWithUs.setOnClickListener(v -> {

            SharedPreferences prefs = getSharedPreferences("USER_DATA", MODE_PRIVATE);
            String settings = prefs.getString("settings", "{}");

            try {
                JSONObject settingsObj = new JSONObject(settings);
                String phoneNumber = settingsObj.getString("whatsapp_number");
                Intent chatIntent = new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://wa.me/" + phoneNumber));
                startActivity(chatIntent);


            }catch (Exception e){

            }




        });

        sendDeails.setOnClickListener(v -> {
            String url = "https://greentechexim.com/product.php?id=" + id;
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_TEXT, url);
            startActivity(Intent.createChooser(shareIntent, "Share Product"));


        });




    }
}
