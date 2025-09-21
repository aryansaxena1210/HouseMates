package com.example.androidexample.model;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.androidexample.R;

public class loginpage extends AppCompatActivity {

    private EditText editTextEmail, editTextPassword;
    private Button buttonLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.loginpage); // Make sure the layout name is correct

        // Initialize views
        editTextEmail = findViewById(R.id.editTextTextEmailAddress);
        editTextPassword = findViewById(R.id.editTextTextPassword);
        buttonLogin = findViewById(R.id.button);

        // Set login button onClick listener
        buttonLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = editTextEmail.getText().toString();
                String password = editTextPassword.getText().toString();

                // Simple validation
                if (email.isEmpty() || password.isEmpty()) {
                    Toast.makeText(loginpage.this, "Please fill in both fields", Toast.LENGTH_SHORT).show();
                } else {
                    // Simple login logic
                    if (email.equals("admin@example.com") && password.equals("password123")) {
                        // Login successful
                        Toast.makeText(loginpage.this, "Login successful", Toast.LENGTH_SHORT).show();
                        // You can navigate to another activity here
                    } else {
                        // Invalid credentials
                        Toast.makeText(loginpage.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });
    }
}