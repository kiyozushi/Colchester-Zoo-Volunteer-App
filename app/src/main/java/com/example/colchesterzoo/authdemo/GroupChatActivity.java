package com.example.colchesterzoo.authdemo;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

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

public class GroupChatActivity extends AppCompatActivity {

    private static final String CHANNEL_ID = "channel_groupchat";

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private RecyclerView recyclerMessages;
    private EditText etMessage;
    private Button btnSendMessage;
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

        messageList = new ArrayList<>();
        adapter = new MessageAdapter(messageList, currentUserEmail);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        recyclerMessages.setLayoutManager(layoutManager);
        recyclerMessages.setAdapter(adapter);

        loadMessages();

        btnSendMessage.setOnClickListener(v -> sendMessage());
    }

    private void loadMessages() {
        db.collection("channels")
                .document(CHANNEL_ID)
                .collection("messages")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) {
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
                .document(CHANNEL_ID)
                .collection("messages")
                .add(message)
                .addOnSuccessListener(ref -> etMessage.setText(""))
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error sending: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show());
    }
}