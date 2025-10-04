package com.example.androidexample.user.activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.androidexample.events.EventsActivity;

import com.example.androidexample.R;

public class loginpage extends AppCompatActivity {

    private EditText editTextEmail, editTextPassword;
    private Button buttonLogin, buttonSignUp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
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
                    //  login
                    if (email.equals("ed") && password.equals("12")) {
                        // Login successful
                        Intent intent = new Intent(loginpage.this, EventsActivity.class);
                        // Optional: prevent going back to login with the back button
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);

                    } else {
                        // Invalid credentials
                        Toast.makeText(loginpage.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                    }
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
}