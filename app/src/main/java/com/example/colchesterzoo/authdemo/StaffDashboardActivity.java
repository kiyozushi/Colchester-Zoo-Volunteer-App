package com.example.colchesterzoo.authdemo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class StaffDashboardActivity extends AppCompatActivity {
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_staff_dashboard);
        TextView tvWelcome = findViewById(R.id.tvWelcomeMessage);
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        String role = "Staff"; // Use "Staff" in StaffDashboardActivity

        if (currentUser != null) {
            String name = currentUser.getDisplayName();

            // Fall back to the part of the email before @ if no display name is set.
            if (name == null || name.trim().isEmpty()) {
                String email = currentUser.getEmail();
                name = (email != null && email.contains("@"))
                        ? email.substring(0, email.indexOf("@"))
                        : "there";
            }

            tvWelcome.setText("Welcome, " + name + "!\n" + role);
        }

        mAuth = FirebaseAuth.getInstance();

        // 1-to-1 chat
        Button btnOpenChat = findViewById(R.id.btnOpenChat);
        btnOpenChat.setOnClickListener(v -> {
            Intent intent = new Intent(StaffDashboardActivity.this, ContactListActivity.class);
            intent.putExtra("role", "staff");
            startActivity(intent);
        });

        Button btnOpenGroupChat = findViewById(R.id.btnOpenGroupChat);
        btnOpenGroupChat.setOnClickListener(v -> {
            Intent intent = new Intent(this, GroupChatActivity.class);
            startActivity(intent);
        });

        Button btnLogout = findViewById(R.id.btnLogoutStaff);
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mAuth.signOut(); // Log out of Firebase
                Intent intent = new Intent(StaffDashboardActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });

        Button btnSendBroadcast = findViewById(R.id.btnSendBroadcast);
        btnSendBroadcast.setOnClickListener(v ->
                startActivity(new Intent(StaffDashboardActivity.this, BroadcastActivity.class)));
    }
}