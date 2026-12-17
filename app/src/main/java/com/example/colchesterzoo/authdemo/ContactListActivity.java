package com.example.colchesterzoo.authdemo;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ContactListActivity extends AppCompatActivity {

    private RecyclerView recyclerContacts;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private ContactAdapter contactAdapter;
    private List<ContactUser> contactList;
    private String currentUserRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_list);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // Get current user's role from Intent
        currentUserRole = getIntent().getStringExtra("role");

        recyclerContacts = findViewById(R.id.recyclerContacts);
        contactList = new ArrayList<>();
        contactAdapter = new ContactAdapter(contactList);
        recyclerContacts.setLayoutManager(new LinearLayoutManager(this));
        recyclerContacts.setAdapter(contactAdapter);

        loadContacts();
    }

    private void loadContacts() {
        db.collection("users").get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    contactList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        String userId = document.getId();
                        String userEmail = document.getString("name");
                        String role = document.getString("role");

                        // Skip current user
                        if (userId.equals(mAuth.getCurrentUser().getUid())) {
                            continue;
                        }

                        contactList.add(new ContactUser(userEmail, role, userId));
                    }
                    contactAdapter.notifyDataSetChanged();
                });
    }

    // Adapter for the RecyclerView
    class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ContactViewHolder> {
        private List<ContactUser> contacts;

        ContactAdapter(List<ContactUser> contacts) {
            this.contacts = contacts;
        }

        @NonNull
        @Override
        public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_contact, parent, false);
            return new ContactViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
            ContactUser contact = contacts.get(position);

            // Null-safe: show name from email, or a fallback
            String name = (contact.email != null) ? contact.email.split("@")[0] : "Unknown";
            String role = (contact.role != null) ? contact.role.toUpperCase() : "";

            holder.tvName.setText(name);
            holder.tvRole.setText(role);

            holder.itemView.setOnClickListener(v -> {

                // Open the private chat activity
                Intent intent = new Intent(
                        ContactListActivity.this,
                        PrivateChatActivity.class
                );

                // Send the selected user's Firebase ID
                intent.putExtra("partnerId", contact.userId);

                // Send the selected user's username
                intent.putExtra("partner", contact.email.split("@")[0]);

                // Open the private chat
                startActivity(intent);
            });
        }

        @Override
        public int getItemCount() {
            return contacts.size();
        }

        class ContactViewHolder extends RecyclerView.ViewHolder {
            TextView tvName;
            TextView tvRole;

            ContactViewHolder(View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvUserName);
                tvRole = itemView.findViewById(R.id.tvUserRole);
            }
        }
    }

    // Simple model class for a contact
    class ContactUser {
        String email;
        String role;
        String userId;

        ContactUser(String email, String role, String userId) {
            this.email = email;
            this.role = role;
            this.userId = userId;
        }
    }
}