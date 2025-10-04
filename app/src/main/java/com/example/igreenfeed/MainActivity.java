package com.example.igreenfeed;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import android.widget.Button;
import android.content.Intent;

import com.example.igreenfeed.model.LoginRequest;
import com.example.igreenfeed.model.LoginResponse;
import com.example.igreenfeed.model.UserProfile;          // 🔥 TAMBAHAN
import com.example.igreenfeed.network.ApiService;
import com.example.igreenfeed.network.RetrofitClient;
import com.example.igreenfeed.util.PrefManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    EditText emailField, passwordField;
    Button loginBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 🔥 TAMBAHAN — cek apakah token masih valid
        String savedToken = PrefManager.getToken(this);
        if (savedToken != null && !savedToken.isEmpty()) {
            ApiService api = RetrofitClient.getClient().create(ApiService.class);
            api.getProfile("Bearer " + savedToken).enqueue(new Callback<UserProfile>() {
                @Override
                public void onResponse(Call<UserProfile> call, Response<UserProfile> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        // Token valid → langsung ke HomeActivity
                        startActivity(new Intent(MainActivity.this, HomeActivity.class));
                        finish();
                    } else {
                        // Token tidak valid → tampilkan login
                        showLogin();
                    }
                }

                @Override
                public void onFailure(Call<UserProfile> call, Throwable t) {
                    // Gagal koneksi → tetap tampilkan login
                    showLogin();
                }
            });
            return; // hentikan eksekusi agar tidak langsung setContentView
        }

        // 🔥 TAMBAHAN — kalau token kosong langsung ke login
        showLogin();
    }

    private void showLogin() {
        setContentView(R.layout.activity_main); // pastikan ini nama xml-mu

        emailField = findViewById(R.id.editTextEmail);
        passwordField = findViewById(R.id.editTextPassword);
        loginBtn = findViewById(R.id.btnLogin);

        loginBtn.setOnClickListener(v -> {
            String email = emailField.getText().toString().trim();
            String pass = passwordField.getText().toString().trim();
            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Isi semua field", Toast.LENGTH_SHORT).show();
                return;
            }

            ApiService api = RetrofitClient.getClient().create(ApiService.class);
            LoginRequest req = new LoginRequest(email, pass);

            api.login(req).enqueue(new Callback<LoginResponse>() {
                @Override
                public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        String token = response.body().getToken();
                        PrefManager.saveToken(MainActivity.this, token);

                        // pindah ke HomeActivity
                        startActivity(new Intent(MainActivity.this, HomeActivity.class));
                        finish();
                    } else {
                        Toast.makeText(MainActivity.this, "Login gagal", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<LoginResponse> call, Throwable t) {
                    Toast.makeText(MainActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}
