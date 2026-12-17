package com.example.colchesterzoo.authdemo;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PrivateChatActivity extends AppCompatActivity {

    private String channelName;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private RecyclerView recyclerMessages;
    private EditText etMessage;
    private Button btnSendMessage;
    private TextView tvChatTitle;
    private MessageAdapter adapter;
    private List<Message> messageList;
    private String currentUserEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_chat);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        if (mAuth.getCurrentUser() == null) {
            finish();
            return;
        }
        currentUserEmail = mAuth.getCurrentUser().getEmail();

        recyclerMessages = findViewById(R.id.recyclerMessages);
        etMessage = findViewById(R.id.etMessage);
        btnSendMessage = findViewById(R.id.btnSendMessage);
        tvChatTitle = findViewById(R.id.tvChatTitle);

        messageList = new ArrayList<>();
        adapter = new MessageAdapter(messageList, currentUserEmail);

        recyclerMessages.setLayoutManager(
                new LinearLayoutManager(this)
        );

        recyclerMessages.setAdapter(adapter);

// Get the currently logged-in user's ID
        String myUid = mAuth.getCurrentUser().getUid();

// Get the selected contact's information
        String partnerId = getIntent().getStringExtra("partnerId");

        String partnerName = getIntent().getStringExtra("partner");

// Check that the contact information exists
        if (partnerId == null || partnerName == null) {
            finish();
            return;
        }

// Create a unique channel for both users
        channelName = getUniqueChatId(myUid, partnerId);

// Update the chat heading
        tvChatTitle.setText("Chat with " + partnerName);

// Load messages from the private channel
        loadMessages();

// Allow the user to send messages
        btnSendMessage.setOnClickListener(v -> sendMessage());
    }

    private void loadMessages() {
        db.collection("channels")
                .document(channelName)
                .collection("messages")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(
                                this,
                                "Error loading messages: " + error.getMessage(),
                                Toast.LENGTH_LONG
                        ).show();
                        return;
                    }

                    if (value == null) {
                        return;
                    }
                    messageList.clear();
                    for (DocumentSnapshot doc : value.getDocuments()) {
                        String text = doc.getString("text");
                        String sender = doc.getString("sender");
                        Long ts = doc.getLong("timestamp");
                        messageList.add(new Message(text, sender, ts != null ? ts : 0L));
                    }
                    adapter.notifyDataSetChanged();
                    if (!messageList.isEmpty()) {
                        recyclerMessages.scrollToPosition(messageList.size() - 1);
                    }
                });
    }

    private void sendMessage() {
        String text = etMessage.getText().toString().trim();
        if (text.isEmpty()) {
            Toast.makeText(this, "Please type a message", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> message = new HashMap<>();
        message.put("text", text);
        message.put("sender", currentUserEmail);
        message.put("timestamp", System.currentTimeMillis());

        db.collection("channels")
                .document(channelName)
                .collection("messages")
                .add(message)
                .addOnSuccessListener(ref -> etMessage.setText(""))
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error sending: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show());
    }
    private String getUniqueChatId(String uid1, String uid2) {

        if (uid1.compareTo(uid2) > 0) {

            return "chat_" + uid1 + "_" + uid2;

        } else {

            return "chat_" + uid2 + "_" + uid1;

        }
    }
}