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

        //http request related objects
        Retrofit retrofit = RetrofitInstance.getInstance();
        UserRepository userRepository = retrofit.create(UserRepository.class);


        setContentView(R.layout.loginpage); //
        //  views
        editTextEmail = findViewById(R.id.editTextTextEmailAddress);
        editTextPassword = findViewById(R.id.editTextTextPassword);
        buttonLogin = findViewById(R.id.button);
        buttonSignUp = findViewById(R.id.buttonSignUp);

        //  login button onClick listener
        buttonLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = editTextEmail.getText().toString();
                String password = editTextPassword.getText().toString();

                // validation
                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(loginpage.this, "Please fill in both fields", Toast.LENGTH_SHORT).show();
                } else {

                    Call<User> loginCall = userRepository.login(
                            new UserLoginRequest(email, password)
                    );

                    loginCall.enqueue(new Callback<User>() {
                        @Override
                        public void onResponse(Call<User> call, Response<User> response) {
                            if (response.isSuccessful()) {
                                User user = response.body();
                                // ✅ Use the logged-in user data here
                                Toast.makeText(loginpage.this, "login Successful", Toast.LENGTH_SHORT).show();
                            } else {
                                // ❌ Handle login error (e.g. wrong credentials)
                                Toast.makeText(loginpage.this, "login NOT succ code: " + response.code(), Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<User> call, Throwable t) {
                            // ❌ Handle network or other errors
                            Log.e("Login", "Error: " + t.getMessage());
                        }
                    });


//                    //  login
//                    if (email.equals("ed") && password.equals("12")) {
//                        // Login successful
//                        Intent intent = new Intent(loginpage.this, EventsActivity.class);
//                        // Optional: prevent going back to login with the back button
//                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
//                        startActivity(intent);
//
//                    } else {
//                        // Send login request via Retrofit when the user clicks login
//                        loginUser(email, password);
//                    }
                }
            }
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