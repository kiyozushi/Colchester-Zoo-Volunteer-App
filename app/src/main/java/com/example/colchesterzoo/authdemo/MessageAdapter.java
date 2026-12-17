package com.example.colchesterzoo.authdemo;

import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {
    private final List<Message> messages;
    private final String currentUserEmail;
    private final SimpleDateFormat clock = new SimpleDateFormat("HH:mm", Locale.getDefault());

    public MessageAdapter(List<Message> messages, String currentUserEmail) {
        this.messages = messages;
        this.currentUserEmail = currentUserEmail;
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        Message msg = messages.get(position);
        boolean mine = msg.sender != null && msg.sender.equals(currentUserEmail);
        String name = msg.sender == null ? "" : msg.sender;
        int at = name.indexOf('@');
        if (at >= 0) name = name.substring(0, at);
        holder.tvSender.setText(name.isEmpty() ? "Unknown" : name);
        holder.tvMessage.setText(msg.text);
        holder.tvTime.setText(clock.format(new Date(msg.timestamp)));

        // Reapply both colour and position when the list reuses a row.
        View row = holder.itemView;
        float density = row.getResources().getDisplayMetrics().density;
        GradientDrawable bubble = new GradientDrawable();
        bubble.setCornerRadius(20f * density);
        bubble.setColor(ContextCompat.getColor(row.getContext(),
                mine ? R.color.zoo_purple : R.color.zoo_surface));
        holder.bubbleContainer.setBackground(bubble);
        holder.tvSender.setTextColor(ContextCompat.getColor(row.getContext(),
                mine ? R.color.zoo_white : R.color.zoo_heading));
        holder.tvMessage.setTextColor(ContextCompat.getColor(row.getContext(),
                mine ? R.color.zoo_white : R.color.zoo_text));
        holder.tvTime.setTextColor(ContextCompat.getColor(row.getContext(),
                mine ? R.color.zoo_white : R.color.zoo_secondary_text));

        // Keep a gap opposite the sender, even for long messages.
        LinearLayout.LayoutParams params =
                (LinearLayout.LayoutParams) holder.bubbleContainer.getLayoutParams();
        params.gravity = mine ? Gravity.END : Gravity.START;
        int gap = Math.round(40f * density);
        params.setMarginStart(mine ? gap : 0);
        params.setMarginEnd(mine ? 0 : gap);
        holder.bubbleContainer.setLayoutParams(params);
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class MessageViewHolder extends RecyclerView.ViewHolder {
        final LinearLayout bubbleContainer;
        final TextView tvSender, tvMessage, tvTime;

        MessageViewHolder(View itemView) {
            super(itemView);
            bubbleContainer = itemView.findViewById(R.id.bubbleContainer);
            tvSender = itemView.findViewById(R.id.tvSender);
            tvMessage = itemView.findViewById(R.id.tvMessage);
            tvTime = itemView.findViewById(R.id.tvTime);
        }
    }
}
