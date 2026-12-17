package com.example.colchesterzoo.authdemo;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin;

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Connect to Firebase Authentication
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Link Java variables to XML controls
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        // Login button
        btnLogin.setOnClickListener(v -> login());
    }

    private void login() {

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Enter email and password",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    Toast.makeText(this, "Login successful",
                            Toast.LENGTH_SHORT).show();
                    checkUserRole();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Login failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void checkUserRole() {
        String uid = mAuth.getCurrentUser().getUid();

        db.collection("users").document(uid).get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult().exists()) {
                        String role = task.getResult().getString("role");

                        if ("staff".equals(role)) {
                            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                            String name = user != null ? user.getDisplayName() : null;

                            if (name == null || name.trim().isEmpty()) {
                                String email = user != null ? user.getEmail() : null;
                                name = (email != null && email.contains("@"))
                                        ? email.substring(0, email.indexOf("@"))
                                        : "there";
                            }

                            Toast.makeText(this, "Welcome " + name + " (Staff)!", Toast.LENGTH_LONG).show();

                            Intent intent = new Intent(MainActivity.this, StaffDashboardActivity.class);
                            startActivity(intent);
                            finish();
                        } else if ("volunteer".equals(role)) {
                            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                            String name = user != null ? user.getDisplayName() : null;

                            if (name == null || name.trim().isEmpty()) {
                                String email = user != null ? user.getEmail() : null;
                                name = (email != null && email.contains("@"))
                                        ? email.substring(0, email.indexOf("@"))
                                        : "there";
                            }

                            Intent intent = new Intent(MainActivity.this, VolunteerDashboardActivity.class);
                            startActivity(intent);
                            finish();
                        }
                    } else {
                        Toast.makeText(this, "Error: User role not found", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
