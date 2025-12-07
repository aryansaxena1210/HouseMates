package com.example.androidexample.features.user.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.androidexample.R;
import com.example.androidexample.core.network.RetrofitInstance;
import com.example.androidexample.features.house.api.HouseApi;
import com.example.androidexample.features.house.api.HouseApiJava;
import com.example.androidexample.features.house.dto.HouseCreateRequest;
import com.example.androidexample.features.house.dto.HouseDto;
import com.example.androidexample.features.user.model.UserRegisterRequest;
import com.example.androidexample.features.user.repository.UserRepository;
import java.util.*;
import retrofit2.*;

public class SignUp extends AppCompatActivity {

    private EditText editTextName, editTextEmail, editTextPassword;
    private Button buttonRegister, btnCreateHouse;
    private Spinner spinnerHouse;

    private UserRepository userRepository;
    private HouseApiJava houseApi;
    private List<HouseDto> houses = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.signup);

        editTextName = findViewById(R.id.editTextName);
        editTextEmail = findViewById(R.id.editTextEmail);
        editTextPassword = findViewById(R.id.editTextPassword);
        buttonRegister = findViewById(R.id.buttonRegister);
        spinnerHouse = findViewById(R.id.spinnerHouse);
        btnCreateHouse = findViewById(R.id.btnCreateHouse);

        Retrofit retrofit = RetrofitInstance.getInstance();
        userRepository = retrofit.create(UserRepository.class);
        houseApi = retrofit.create(HouseApiJava.class);

        loadHouses();

        btnCreateHouse.setOnClickListener(v -> showCreateHouseDialog());

        buttonRegister.setOnClickListener(v -> doRegister());
    }

    private void loadHouses() {
        houseApi.getAll().enqueue(new Callback<List<HouseDto>>() {
            @Override
            public void onResponse(Call<List<HouseDto>> call, Response<List<HouseDto>> resp) {
                if (!resp.isSuccessful() || resp.body() == null) {
                    Toast.makeText(SignUp.this, "Failed to load houses", Toast.LENGTH_SHORT).show();
                    return;
                }
                houses = resp.body();

                List<String> labels = new ArrayList<>();
                for (HouseDto h : houses) {
                    labels.add(h.getName() + " • " + h.getAddress());
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        SignUp.this,
                        R.layout.item_spinner_house,
                        labels
                );
                adapter.setDropDownViewResource(
                        R.layout.item_spinner_house_dropdown
                );

                spinnerHouse.setAdapter(adapter);
            }

            @Override
            public void onFailure(Call<List<HouseDto>> call, Throwable t) {
                Toast.makeText(SignUp.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showCreateHouseDialog() {
        android.view.LayoutInflater inflater = android.view.LayoutInflater.from(this);
        View view = inflater.inflate(R.layout.sheet_create_house, null);
        EditText name = view.findViewById(R.id.inputHouseName);
        EditText addr = view.findViewById(R.id.inputHouseAddress);
        CheckBox greek = view.findViewById(R.id.checkGreek);

        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(this)
                .setView(view)
                .create();

        view.findViewById(R.id.btnCreate).setOnClickListener(v -> {
            String n = name.getText().toString().trim();
            String a = addr.getText().toString().trim();
            boolean g = greek.isChecked();
            if (n.isEmpty() || a.isEmpty()) {
                Toast.makeText(SignUp.this, "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }
            houseApi.create(new HouseCreateRequest(n, a, g)).enqueue(new Callback<HouseDto>() {
                @Override public void onResponse(Call<HouseDto> call, Response<HouseDto> resp) {
                    if (resp.isSuccessful() && resp.body() != null) {
                        Toast.makeText(SignUp.this, "House created", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        loadHouses();
                    } else {
                        Toast.makeText(SignUp.this, "Create failed: " + resp.code(), Toast.LENGTH_SHORT).show();
                    }
                }
                @Override public void onFailure(Call<HouseDto> call, Throwable t) {
                    Toast.makeText(SignUp.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });
        view.findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void doRegister() {
        String name = editTextName.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();
        String password = editTextPassword.getText().toString();
        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }
        if (houses == null || houses.isEmpty() || spinnerHouse.getSelectedItemPosition() == AdapterView.INVALID_POSITION) {
            Toast.makeText(this, "Select a house", Toast.LENGTH_SHORT).show();
            return;
        }
        // after Toast "Sign Up Successful!"
        long houseId = houses.get(spinnerHouse.getSelectedItemPosition()).getId();

        UserRegisterRequest req = new UserRegisterRequest(email, password, name, houseId);
        userRepository.register(req).enqueue(new Callback<Boolean>() {
            @Override public void onResponse(Call<Boolean> call, Response<Boolean> response) {
                if (response.isSuccessful() && Boolean.TRUE.equals(response.body())) {
                    // save only after a real success
                    getSharedPreferences("hm_session", MODE_PRIVATE)
                            .edit()
                            .putLong("house_id", houseId)
                            .apply();

                    com.example.androidexample.features.user.UserSession.houseId = houseId;

                    Toast.makeText(SignUp.this, "Sign Up Successful!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(SignUp.this, "Sign Up failed: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }
            @Override public void onFailure(Call<Boolean> call, Throwable t) {
                Toast.makeText(SignUp.this, "Request failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
