package com.example.androidexample.features.user.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.androidexample.R;
import com.example.androidexample.core.network.RetrofitInstance;
import com.example.androidexample.features.events.EventsActivity;
import com.example.androidexample.features.house.api.HouseApiJava;
import com.example.androidexample.features.house.dto.HouseDto;
import com.example.androidexample.features.user.UserLoginRequest;
import com.example.androidexample.features.user.UserSession;
import com.example.androidexample.features.user.model.User;
import com.example.androidexample.features.user.repository.UserRepository;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import java.util.Locale;

public class loginpage extends AppCompatActivity {

    private EditText editTextEmail, editTextPassword;
    private Button buttonLogin, buttonSignUp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.loginpage);

        // Retrofit
        Retrofit retrofit = RetrofitInstance.getInstance();
        UserRepository userRepository = retrofit.create(UserRepository.class);

        // Views
        editTextEmail = findViewById(R.id.editTextTextEmailAddress);
        editTextPassword = findViewById(R.id.editTextTextPassword);
        buttonLogin = findViewById(R.id.button);
        buttonSignUp = findViewById(R.id.buttonSignUp);

        // Login button logic
        buttonLogin.setOnClickListener(v -> {
            String email = editTextEmail.getText().toString().trim();
            String password = editTextPassword.getText().toString();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(loginpage.this, "Please fill in both fields", Toast.LENGTH_SHORT).show();
                return;
            }

            Toast.makeText(loginpage.this, "Logging in...", Toast.LENGTH_SHORT).show();

            Call<User> call = userRepository.login(new UserLoginRequest(email, password));
            call.enqueue(new Callback<User>() {
                @Override
                public void onResponse(Call<User> c, Response<User> response) {
                    if (!response.isSuccessful() || response.body() == null) {
                        Toast.makeText(loginpage.this, "Login failed: " + response.code(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    User user = response.body();

                    // Save to session
                    Long idAsLong = Long.valueOf(user.getId());
                    UserSession.userId = idAsLong;
                    UserSession.userName = user.getName();
                    UserSession.userEmail = user.getEmail();

                    String rawRole = user.role;
                    UserSession.setRoleString(rawRole != null ? rawRole.toUpperCase(Locale.US).trim() : null);

                    // Always reset houseId for this new login
                    UserSession.houseId = null;

                    // SharedPrefs handle
                    final var prefs = getSharedPreferences("hm_session", MODE_PRIVATE);

                    // 1) If backend ever sends house, trust it
                    if (user.house != null) {
                        UserSession.houseId = user.house.id;

                        // cache for this specific user
                        prefs.edit()
                                .putLong("house_id", user.house.id)
                                .putLong("user_id", user.id)   // store the owner of this house_id
                                .apply();

                        goToEvents(user);
                        return;
                    }

                    // 2) Reuse cached house only if it's for THIS user
                    long savedUserId  = prefs.getLong("user_id", -1L);
                    long savedHouseId = prefs.getLong("house_id", -1L);

                    if (savedUserId == user.id && savedHouseId > 0) {
                        // cache belongs to this account → safe reuse
                        UserSession.houseId = savedHouseId;
                        goToEvents(user);
                        return;
                    }

                    // 3) Fallback: /house → find where this user belongs
                    HouseApiJava houseApi = RetrofitInstance.getInstance().create(HouseApiJava.class);
                    houseApi.getAll().enqueue(new Callback<List<HouseDto>>() {
                        @Override
                        public void onResponse(Call<List<HouseDto>> call, Response<List<HouseDto>> resp) {
                            if (resp.isSuccessful() && resp.body() != null) {
                                Long uid = UserSession.userId;
                                for (HouseDto h : resp.body()) {
                                    if (h.getUsers() != null) {
                                        for (HouseDto.UserRef u : h.getUsers()) {
                                            if (u.getId() != null && uid != null && u.getId().longValue() == uid.longValue()) {
                                                UserSession.houseId = h.getId();

                                                // cache *for this user*
                                                prefs.edit()
                                                        .putLong("house_id", h.getId())
                                                        .putLong("user_id", user.id)
                                                        .apply();
                                                break;
                                            }
                                        }
                                    }
                                    if (UserSession.houseId != null) break;
                                }
                            }
                            goToEvents(user);
                        }

                        @Override
                        public void onFailure(Call<List<HouseDto>> call, Throwable t) {
                            goToEvents(user);
                        }
                    });
                }

                @Override
                public void onFailure(Call<User> c, Throwable t) {
                    Log.e("Login", "Error: " + t.getMessage());
                    Toast.makeText(loginpage.this, "Request failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        // Sign Up
        buttonSignUp.setOnClickListener(v ->
                startActivity(new Intent(loginpage.this, SignUp.class))
        );
    }

    private void goToEvents(User user) {
        Toast.makeText(loginpage.this, "Login Successful", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(loginpage.this, EventsActivity.class);
        String displayName = user.getName() != null ? user.getName() : user.getEmail();
        intent.putExtra("user_name", displayName);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }
}