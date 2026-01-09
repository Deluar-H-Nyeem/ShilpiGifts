package com.example.shilpigifts;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class SignIn extends AppCompatActivity {

    TextView go_sign_up;
    private EditText phoneNo, password;
    private ProgressDialog progressDialog;

    private static final String LOGIN_URL = "https://greentechexim.com/app/api-v1/login.php"; // 🔥 change domain

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_in);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        SharedPreferences prefs = getSharedPreferences("USER", MODE_PRIVATE);

        if (prefs.getBoolean("isLogin", false)) {
            int userId = prefs.getInt("id", 0);
            String username = prefs.getString("username", "");

            startActivity(new Intent(this, MainActivity.class));
            finish();
            // user is logged in
            Log.d("USER_DATA", "ID: " + userId + " Username: " + username);

        }


        initViews();
        clickListeners();
    }

    private void initViews() {
        go_sign_up = findViewById(R.id.go_sign_up);
        phoneNo = findViewById(R.id.phoneNo);
        password = findViewById(R.id.password);
    }

    private void clickListeners() {

        go_sign_up.setOnClickListener(v -> startActivity(new Intent(SignIn.this, SignUp.class)));

        findViewById(R.id.btn_login).setOnClickListener(v -> validateLogin());
    }

    // ================= VALIDATION =================
    private void validateLogin() {

        String login = phoneNo.getText().toString().trim();
        String pass = password.getText().toString().trim();

        if (TextUtils.isEmpty(login)) {
            phoneNo.setError("Enter phone or username");
            phoneNo.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(pass)) {
            password.setError("Enter password");
            password.requestFocus();
            return;
        }

        loginUser(login, pass);
    }


    private void loginUser(String login, String pass) {

        progressDialog = new ProgressDialog(SignIn.this);
        progressDialog.setMessage("Signing in...");
        progressDialog.setCancelable(false);
        progressDialog.show();

        OkHttpClient client = new OkHttpClient();
        String deviceId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        RequestBody body = new FormBody.Builder()
                .add("login", login)
                .add("password", pass)
                .add("deviceId", deviceId)
                .build();

        Request request = new Request.Builder()
                .url(LOGIN_URL)
                .post(body)
                .build();

        client.newCall(request).enqueue(new Callback() {

            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    progressDialog.dismiss();
                    Toast.makeText(SignIn.this,
                            "Network error",
                            Toast.LENGTH_LONG).show();
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {

                String res = response.body().string();

                runOnUiThread(() -> {
                    progressDialog.dismiss();
                    try {
                        JSONObject json = new JSONObject(res);

                        if (json.getBoolean("status")) {

                            int userId = json.getInt("id");
                            String username = json.getString("username");

                            // 🔥 Save login (optional)
                            getSharedPreferences("USER", MODE_PRIVATE)
                                    .edit()
                                    .putInt("id", userId)
                                    .putString("username", username)
                                    .putBoolean("isLogin", true)
                                    .apply();

                            Toast.makeText(SignIn.this,
                                    "Login successful",
                                    Toast.LENGTH_SHORT).show();

                            startActivity(new Intent(SignIn.this, MainActivity.class));
                            finish();

                        } else {
                            showAlertDialog("Login Failed", json.getString("message"));

                        }

                    } catch (Exception e) {
                        progressDialog.dismiss();
                        Toast.makeText(SignIn.this,
                                "Invalid response",
                                Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }

    private void showAlertDialog(String title, String message) {

        AlertDialog.Builder builder = new AlertDialog.Builder(SignIn.this);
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

}
