package com.example.colchesterzoo.authdemo;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class BroadcastActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private EditText etMessage;
    private Button btnSend;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_broadcast);

        db = FirebaseFirestore.getInstance();
        etMessage = findViewById(R.id.etBroadcastMessage);
        btnSend = findViewById(R.id.btnSendBroadcastMessage);

        btnSend.setOnClickListener(v -> sendBroadcast());
    }

    private void sendBroadcast() {
        String messageText = etMessage.getText().toString().trim();

        if (messageText.isEmpty()) {
            Toast.makeText(this, "Please type a message", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> message = new HashMap<>();
        message.put("text", messageText);
        message.put("sender", "Staff (Lee)");
        message.put("timestamp", System.currentTimeMillis());

        db.collection("channels")
                .document("channel_broadcast")
                .collection("messages")
                .add(message)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(BroadcastActivity.this, "Announcement Sent!", Toast.LENGTH_SHORT).show();
                    etMessage.setText("");
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(BroadcastActivity.this, "Error sending: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}