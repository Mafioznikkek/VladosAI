package com.ggmk.practice.kalenikov.view;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.ggmk.practice.kalenikov.R;

public class ProfileActivity extends AppCompatActivity {

    private EditText etName, etEmail;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        prefs = getSharedPreferences("user_profile", Context.MODE_PRIVATE);
        initViews();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar_profile);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        etName = findViewById(R.id.et_profile_name);
        etEmail = findViewById(R.id.et_profile_email);
        Button btnSave = findViewById(R.id.btn_profile_save);
        Button btnLogout = findViewById(R.id.btn_profile_logout);

        etName.setText(prefs.getString("name", ""));
        etEmail.setText(prefs.getString("email", ""));

        btnSave.setOnClickListener(v -> {
            prefs.edit()
                    .putString("name", etName.getText().toString())
                    .putString("email", etEmail.getText().toString())
                    .apply();
            Toast.makeText(this, R.string.btn_save, Toast.LENGTH_SHORT).show();
            finish();
        });

        btnLogout.setOnClickListener(v -> {
            prefs.edit().clear().apply();
            finish();
        });
    }
}
