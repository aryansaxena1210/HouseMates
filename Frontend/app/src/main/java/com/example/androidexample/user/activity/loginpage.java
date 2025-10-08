package com.example.androidexample.user.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.androidexample.events.EventsActivity;

import com.example.androidexample.R;
import com.example.androidexample.retrofit.RetrofitInstance;
import com.example.androidexample.user.UserLoginRequest;
import com.example.androidexample.user.model.User;
import com.example.androidexample.user.repository.UserRepository;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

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

                    // Convert id (int or long) to Long
                    Long idAsLong = Long.valueOf(user.getId());

                    // Save to global session
                    com.example.androidexample.user.UserSession.userId = idAsLong;
                    com.example.androidexample.user.UserSession.userName = user.getName();
                    com.example.androidexample.user.UserSession.userEmail = user.getEmail();

                    Toast.makeText(loginpage.this, "Login Successful", Toast.LENGTH_SHORT).show();

                    // Navigate to Events screen and pass username
                    Intent intent = new Intent(loginpage.this, EventsActivity.class);
                    String displayName = user.getName() != null ? user.getName() : user.getEmail();
                    intent.putExtra("user_name", displayName);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                }

                @Override
                public void onFailure(Call<User> c, Throwable t) {
                    Log.e("Login", "Error: " + t.getMessage());
                    Toast.makeText(loginpage.this, "Request failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        // Sign Up button logic
        buttonSignUp.setOnClickListener(v -> {
            Intent intent = new Intent(loginpage.this, SignUp.class);
            startActivity(intent);
        });


        // Sign Up button onClick listener
        //make the sign up page...?
        buttonSignUp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(loginpage.this, SignUp.class);
                startActivity(intent);
            }
        });
    }

    private void loginUser(String email, String password) {
        // Show a loading message while waiting for the login API response
        Toast.makeText(loginpage.this, "Logging in...", Toast.LENGTH_SHORT).show();

        // Create the Retrofit instance and the UserRepository
        Retrofit retrofit = RetrofitInstance.getInstance();
        UserRepository userRepository = retrofit.create(UserRepository.class);

        // Create the login request object
        UserLoginRequest userLoginRequest = new UserLoginRequest(email, password);

        // Make the login request (POST request to the mock server)
        Call<User> userCall = userRepository.login(userLoginRequest);

        // Handle the API response
        userCall.enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful()) {
                    // If login is successful
                    User user = response.body();
                    if (user != null) {
                        // Show the successful login message
                        Toast.makeText(getApplicationContext(), "Login Successful: " + user.getEmail(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // If login failed (e.g., invalid credentials)
                    Toast.makeText(getApplicationContext(), "Login Failed: " + response.message(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                // If there is an error with the network or server
                Toast.makeText(getApplicationContext(), "Request Failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}