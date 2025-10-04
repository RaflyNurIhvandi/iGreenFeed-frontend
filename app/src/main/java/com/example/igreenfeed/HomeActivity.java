package com.example.igreenfeed;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import com.example.igreenfeed.model.UserProfile;
import com.example.igreenfeed.network.ApiService;
import com.example.igreenfeed.network.RetrofitClient;
import com.example.igreenfeed.util.PrefManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.google.android.material.button.MaterialButton;
import android.content.Intent;

public class HomeActivity extends AppCompatActivity {

    TextView textProfile;
    MaterialButton btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        textProfile = findViewById(R.id.textProfile);

        String token = PrefManager.getToken(this);
        if(token.isEmpty()){
            Toast.makeText(this, "Token tidak ditemukan, login ulang", Toast.LENGTH_SHORT).show();
            // bisa redirect ke login
            finish();
            return;
        }

        ApiService api = RetrofitClient.getClient().create(ApiService.class);

        api.getProfile("Bearer " + token).enqueue(new Callback<UserProfile>() {
            @Override
            public void onResponse(Call<UserProfile> call, Response<UserProfile> response) {
                if(response.isSuccessful() && response.body()!=null){
                    UserProfile p = response.body();
                    textProfile.setText("Name: "+p.getName()+"\nEmail: "+p.getEmail()+"\nRole: "+p.getRole());
                } else {
                    Toast.makeText(HomeActivity.this, "Gagal load profile", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<UserProfile> call, Throwable t) {
                Toast.makeText(HomeActivity.this, "Error: "+t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> {
            PrefManager.clearToken(HomeActivity.this); // hapus token
            Toast.makeText(HomeActivity.this, "Logout berhasil", Toast.LENGTH_SHORT).show();

            // kembali ke halaman login
            startActivity(new Intent(HomeActivity.this, MainActivity.class));
            finish();
        });
    }
}
