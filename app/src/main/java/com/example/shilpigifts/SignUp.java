package com.example.shilpigifts;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONObject;

import java.io.File;
import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class SignUp extends AppCompatActivity {

    private static final int IMAGE_PICK_CODE = 1001;
    private static final int PERMISSION_CODE = 1002;

    TextView go_sign_in;
    AppCompatButton go_home;

    private EditText edName, edPhone, edShopeName, edAria,
            choseImage, edPasword, edconfrimPassword;

    private Uri selectedImageUri = null;
    private String selectedImagePath = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_up);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        clickListeners();
    }

    private void initViews() {
        go_sign_in = findViewById(R.id.go_sign_in);
        go_home = findViewById(R.id.go_home);

        edName = findViewById(R.id.edName);
        edPhone = findViewById(R.id.edPhone);
        edShopeName = findViewById(R.id.edShopeName);
        edAria = findViewById(R.id.edAria);
        choseImage = findViewById(R.id.choseImage);
        edPasword = findViewById(R.id.edPasword);
        edconfrimPassword = findViewById(R.id.edconfrimPassword);

        choseImage.setFocusable(false); // prevent keyboard
    }

    private void clickListeners() {

        go_sign_in.setOnClickListener(v ->
                startActivity(new Intent(SignUp.this, SignIn.class)));

        choseImage.setOnClickListener(v -> checkImagePermission());

        go_home.setOnClickListener(v -> validateAndSubmit());
    }

    // ================= VALIDATION =================
    private void validateAndSubmit() {

        String name = edName.getText().toString().trim();
        String phone = edPhone.getText().toString().trim();
        String shop = edShopeName.getText().toString().trim();
        String area = edAria.getText().toString().trim();
        String pass = edPasword.getText().toString().trim();
        String confirm = edconfrimPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            edName.setError("Enter name");
            return;
        }
        if (TextUtils.isEmpty(phone)) {
            edPhone.setError("Enter phone");
            return;
        }
        if (TextUtils.isEmpty(shop)) {
            edShopeName.setError("Enter shop name");
            return;
        }
        if (TextUtils.isEmpty(area)) {
            edAria.setError("Enter area");
            return;
        }
        if (TextUtils.isEmpty(selectedImagePath)) {
            Toast.makeText(this, "Select shop image", Toast.LENGTH_SHORT).show();
            return;
        }
        if (TextUtils.isEmpty(pass)) {
            edPasword.setError("Enter password");
            return;
        }
        if (!pass.equals(confirm)) {
            edconfrimPassword.setError("Password not match");
            return;
        }

        // ✅ All data valid → Send to server
        sendDataToServer(name, phone, shop, area, pass, selectedImagePath);
    }

    // ================= IMAGE PERMISSION =================
    private void checkImagePermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES},
                        PERMISSION_CODE);
            } else {
                openGallery();
            }
        } else {
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                        PERMISSION_CODE);
            } else {
                openGallery();
            }
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK,
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, IMAGE_PICK_CODE);
    }

    // ================= IMAGE RESULT =================
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == IMAGE_PICK_CODE && resultCode == RESULT_OK && data != null) {

            selectedImageUri = data.getData();
            selectedImagePath = getRealPathFromUri(selectedImageUri);

            File file = new File(selectedImagePath);
            choseImage.setText(file.getName());

            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), selectedImageUri);
                BitmapDrawable drawable = new BitmapDrawable(getResources(), bitmap);
                drawable.setBounds(0, 0, 80, 80);
                choseImage.setCompoundDrawables(drawable, null, null, null);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // ================= GET REAL PATH =================
    private String getRealPathFromUri(Uri uri) {
        String[] proj = {MediaStore.Images.Media.DATA};
        Cursor cursor = getContentResolver().query(uri, proj, null, null, null);
        if (cursor != null) {
            int col = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
            cursor.moveToFirst();
            String path = cursor.getString(col);
            cursor.close();
            return path;
        }
        return "";
    }

    // ================= SERVER UPLOAD (READY) =================
    private ProgressDialog progressDialog;

    private void sendDataToServer(String name, String phone, String shop,
                                  String area, String pass, String imagePath) {

        // Server URL
        String URL = "https://greentechexim.com/app/api-v1/regstation.php";

        // Check if image file exists
        File imageFile = new File(imagePath);
        if (!imageFile.exists()) {
            Toast.makeText(this, "Image file not found!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show ProgressDialog
        ProgressDialog progressDialog = new ProgressDialog(SignUp.this);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progressDialog.setTitle("Uploading");
        progressDialog.setMessage("Please wait...");
        progressDialog.setCancelable(false);
        progressDialog.setMax(100);
        progressDialog.show();

        // OkHttpClient with timeout and retry
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();

        // Custom ProgressRequestBody for image
        ProgressRequestBody imageBody = new ProgressRequestBody(imageFile, percentage ->
                runOnUiThread(() -> progressDialog.setProgress(percentage))
        );
        String deviceId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);

        // Multipart request
        MultipartBody requestBody = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("name", name)
                .addFormDataPart("username", shop)
                .addFormDataPart("number", phone)
                .addFormDataPart("password", pass)
                .addFormDataPart("location", area)
                .addFormDataPart("status", "pending")
                .addFormDataPart("device_id", deviceId)
                .addFormDataPart("image", imageFile.getName(), imageBody)
                .build();

        // Build request
        Request request = new Request.Builder()
                .url(URL)
                .post(requestBody)
                .build();

        // Async call
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> {
                    progressDialog.dismiss();
                    Toast.makeText(SignUp.this,
                            "Upload failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                    Log.e("SignupError", "onFailure: " + e.getMessage(), e);
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                String res = response.body().string();
                Log.d("SignupResponse", res); // Log the response for debugging

                runOnUiThread(() -> {
                    progressDialog.dismiss();

                    try {
                        if (!response.isSuccessful()) {
                            Toast.makeText(SignUp.this,
                                    "Server Error: " + response.code(),
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        JSONObject json = new JSONObject(res);

                        if (json.has("status") && json.getBoolean("status")) {
                            Toast.makeText(SignUp.this,
                                    "Signup Successful",
                                    Toast.LENGTH_LONG).show();

                            startActivity(new Intent(SignUp.this, SignIn.class));
                            finish();
                        } else {
                            String message = json.has("message") ? json.getString("message") : "Unknown error";
                            Toast.makeText(SignUp.this, message, Toast.LENGTH_LONG).show();
                        }

                    } catch (Exception e) {
                        Toast.makeText(SignUp.this,
                                "Invalid server response",
                                Toast.LENGTH_LONG).show();
                        Log.e("SignupError", "JSON parsing error", e);
                    }
                });
            }
        });
    }



}
