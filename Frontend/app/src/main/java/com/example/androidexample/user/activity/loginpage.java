package com.example.androidexample.user.activity;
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
        setContentView(R.layout.loginpage); //
        //  views
        editTextEmail = findViewById(R.id.editTextTextEmailAddress);
        editTextPassword = findViewById(R.id.editTextTextPassword);
        buttonLogin = findViewById(R.id.button);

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
                    if (email.equals("admin@example.com") && password.equals("password123")) {
                        // Login successful
                        Toast.makeText(loginpage.this, "Login successful", Toast.LENGTH_SHORT).show();

                    } else {
                        // Invalid credentials
                        Toast.makeText(loginpage.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        // Sign Up button onClick listener
        //make the sign up page...?
        //buttonSignUp.setOnClickListener(new View.OnClickListener() {
           // @Override
           // public void onClick(View v) {
                //for SignUp page
               // Intent intent = new Intent(loginpage.this, SignUpActivity.class);
                //startActivity(intent);
          //  }
       // });
    }
}