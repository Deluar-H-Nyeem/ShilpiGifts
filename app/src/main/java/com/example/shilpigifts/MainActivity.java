package com.example.shilpigifts;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.shilpigifts.mainfragments.ContactUsFragment;
import com.example.shilpigifts.mainfragments.HomeFragment;
import com.example.shilpigifts.mainfragments.PrivacyPolicyFragment;
import com.example.shilpigifts.mainfragments.ShareAppFragment;
import com.google.android.material.navigation.NavigationView;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    DrawerLayout drawerLayout;
    NavigationView navigationView;
    ImageView menu;
    TextView userName,userPhone;
    ImageView profileImage;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        menu = findViewById(R.id.menu);

        // Default fragment (Home)
//        if (savedInstanceState == null) {
//            loadFragment(new HomeFragment());
//            navigationView.setCheckedItem(R.id.nav_home);
//        }

        // Menu click opens drawer
        menu.setOnClickListener(v -> {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START);
            } else {
                drawerLayout.openDrawer(GravityCompat.START);
            }
        });
        View headerView = navigationView.getHeaderView(0);


         userName = headerView.findViewById(R.id.user_name);
         userPhone = headerView.findViewById(R.id.user_email);
         profileImage = headerView.findViewById(R.id.profile_image);



        navigationView.setNavigationItemSelectedListener(this);

        SharedPreferences prefs = getSharedPreferences("USER", MODE_PRIVATE);

        if (prefs.getBoolean("isLogin", false)) {
            int userId = prefs.getInt("id", 0);
            String username = prefs.getString("username", "");
            progressDialog = new ProgressDialog(this);
            progressDialog.setMessage("Loading user data...");
            progressDialog.setCancelable(false);
            get_user_data(userId);

        }


    }
    private ProgressDialog progressDialog;

    private void get_user_data(int userId) {

        // 🔥 SHOW progress dialog
        runOnUiThread(() -> {
            if (!progressDialog.isShowing()) {
                progressDialog.show();
            }
        });

        OkHttpClient client = new OkHttpClient();

        RequestBody body = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("id", String.valueOf(userId))
                .build();

        Request request = new Request.Builder()
                .url("https://greentechexim.com/app/api-v1/userdata.php")
                .post(body)
                .build();

        client.newCall(request).enqueue(new Callback() {

            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {

                    // 🔥 HIDE progress dialog
                    if (progressDialog.isShowing()) {
                        progressDialog.dismiss();
                    }

                    Toast.makeText(MainActivity.this,
                            "Network Error: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {

                String res = response.body().string();

                runOnUiThread(() -> {

                    // 🔥 HIDE progress dialog
                    if (progressDialog.isShowing()) {
                        progressDialog.dismiss();
                    }

                    try {
                        JSONObject json = new JSONObject(res);

                        if (json.getBoolean("status")) {

                            JSONObject user = json.getJSONObject("user");

                            SharedPreferences prefs = getSharedPreferences("USER_DATA", MODE_PRIVATE);
                            SharedPreferences.Editor editor = prefs.edit();

                            editor.putInt("id", user.getInt("id"));
                            editor.putString("name", user.getString("name"));
                            editor.putString("username", user.getString("username"));
                            editor.putString("number", user.getString("number"));
                            editor.putString("location", user.getString("location"));
                            editor.putString("status", user.getString("status"));
                            editor.putString("meta", user.getJSONObject("meta").toString());

                            editor.putString("products", json.getJSONArray("products").toString());
                            editor.putString("settings", json.getJSONObject("settings").toString());
                            editor.putString("contacts", json.getJSONArray("contacts").toString());

                            editor.apply();

                            try {
                                JSONObject meta = user.getJSONObject("meta");

                                String name = meta.optString("name", "");
                                String phone = meta.optString("number", "");
                                String imageUrl = meta.optString("image_url", "");

                                userName.setText(name);
                                userPhone.setText(phone);

                                if (!imageUrl.isEmpty()) {
                                    Glide.with(MainActivity.this)
                                            .load(imageUrl)
                                            .placeholder(R.drawable.splash_logo)
                                            .into(profileImage);
                                }

                            } catch (Exception e) {
                                e.printStackTrace();
                            }

                            loadFragment(new HomeFragment());
                            navigationView.setCheckedItem(R.id.nav_home);

                            Toast.makeText(MainActivity.this,
                                    "User data fetched",
                                    Toast.LENGTH_SHORT).show();

                        } else {
                            showAlertDialog("Error", json.getString("message"));
                        }

                    } catch (Exception e) {
                        showAlertDialog("Error", "Invalid server response");
                    }
                });
            }
        });
    }


    private void showAlertDialog(String title, String message) {

        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        View view = getLayoutInflater().inflate(R.layout.dialog_alert, null);
        builder.setView(view);

        TextView txtTitle = view.findViewById(R.id.txtTitle);
        TextView txtMessage = view.findViewById(R.id.txtMessage);
        Button btnOk = view.findViewById(R.id.btnOk);

        txtTitle.setText(title);
        txtMessage.setText(message);

        AlertDialog dialog = builder.create();
        dialog.setCancelable(false);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        btnOk.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }
    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.container, fragment)
                .commit();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.nav_home) {
            loadFragment(new HomeFragment());
        }
        else if (id == R.id.nav_contact_us) {

            loadFragment(new ContactUsFragment());
        }else if (id == R.id.nav_share_app) {
            String appLink = "https://play.google.com/store/apps/details?id=" + MainActivity.this.getPackageName();

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Download this app");
            shareIntent.putExtra(Intent.EXTRA_TEXT,
                    "Check out this amazing app:\n" + appLink);

            startActivity(
                    Intent.createChooser(shareIntent, "Share app via")
            );
        }
        else if (id == R.id.nav_privacy) {

            loadFragment(new PrivacyPolicyFragment());
        } else if (id == R.id.nav_logout) {

            SharedPreferences prefs = getSharedPreferences("USER", MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("isLogin", false);
            editor.apply();
            Intent intent = new Intent(MainActivity.this, SignIn.class);
            startActivity(intent);
            finish();
            Toast.makeText(this, "Logout Successfully", Toast.LENGTH_SHORT).show();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
