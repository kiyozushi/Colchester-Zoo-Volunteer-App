package com.example.colchesterzoo.authdemo;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.view.View;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.auth.FirebaseUser;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class VolunteerDashboardActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_volunteer_dashboard);
        TextView tvWelcome = findViewById(R.id.tvWelcomeMessage);
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        String role = "Volunteer"; // Use "Staff" in StaffDashboardActivity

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
        Button btnLogout = findViewById(R.id.btnLogoutVolunteer);

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mAuth.signOut();
                Intent intent = new Intent(VolunteerDashboardActivity.this, MainActivity.class);
                startActivity(intent);
                finish();
            }
        });
// --- 1-2-1 CHAT BUTTON SETUP ---
        Button btnOpenChat = findViewById(R.id.btnOpenChat);
        btnOpenChat.setOnClickListener(v -> {
            Intent intent = new Intent(VolunteerDashboardActivity.this, ContactListActivity.class); intent.putExtra("role", "volunteer");
            startActivity(intent);
        });

        Button btnOpenGroupChat = findViewById(R.id.btnOpenGroupChat);
        btnOpenGroupChat.setOnClickListener(v -> {
            Intent intent = new Intent(this, GroupChatActivity.class);
            startActivity(intent);
        });

        // 1. Find the views
        TextView tvBroadcast = findViewById(R.id.tvLatestBroadcast);
        ScrollView scrollView = findViewById(R.id.scrollViewBroadcast);

        // 2. Firestore + midnight cutoff so only today's messages show
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        long startOfToday = calendar.getTimeInMillis();

        // 3. Listen live to the broadcast channel
        db.collection("channels")
                .document("channel_broadcast")
                .collection("messages")
                .whereGreaterThanOrEqualTo("timestamp", startOfToday)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null || value.isEmpty()) {
                        tvBroadcast.setText("No announcements yet.");
                        return;
                    }

                    SpannableStringBuilder announcements = new SpannableStringBuilder();
                    for (DocumentSnapshot document : value.getDocuments()) {
                        String message = document.getString("text");
                        String sender = document.getString("sender");
                        Long timestamp = document.getLong("timestamp");

                        announcements.append(sender + " says:\n");

                        if (timestamp != null) {
                            String dateText = new SimpleDateFormat("EEE d MMM, HH:mm", Locale.getDefault())
                                    .format(new Date(timestamp)) + "\n";
                            int start = announcements.length();
                            announcements.append(dateText);
                            int end = announcements.length();
                            announcements.setSpan(new ForegroundColorSpan(Color.parseColor("#7A7A99")),
                                    start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                            announcements.setSpan(new RelativeSizeSpan(0.8f),
                                    start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                        }

                        announcements.append(message).append("\n\n");
                        announcements.append("-------------------------\n\n");
                    }

                    tvBroadcast.setText(announcements);
                    tvBroadcast.setText(announcements);
                    scrollView.post(() -> scrollView.fullScroll(View.FOCUS_UP));
                });
    }
}