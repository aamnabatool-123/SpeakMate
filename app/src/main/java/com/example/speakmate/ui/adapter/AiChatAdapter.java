package com.example.speakmate.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.speakmate.databinding.ItemAiChatMessageBinding;
import com.example.speakmate.model.AiChatMessage;

import java.util.List;

public class AiChatAdapter extends RecyclerView.Adapter<AiChatAdapter.ChatViewHolder> {

    public interface OnMessageClickListener {
        void onMessageClick(AiChatMessage message);
    }

    private final List<AiChatMessage> messages;
    private final OnMessageClickListener listener;

    public AiChatAdapter(List<AiChatMessage> messages) {
        this(messages, null);
    }

    public AiChatAdapter(List<AiChatMessage> messages, OnMessageClickListener listener) {
        this.messages = messages;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAiChatMessageBinding binding = ItemAiChatMessageBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ChatViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        AiChatMessage message = messages.get(position);
        if (message.isUser()) {
            holder.binding.layoutUserBubble.setVisibility(View.VISIBLE);
            holder.binding.layoutTutorBubble.setVisibility(View.GONE);
            holder.binding.tvUserMessage.setText(message.getMessage());
        } else {
            holder.binding.layoutUserBubble.setVisibility(View.GONE);
            holder.binding.layoutTutorBubble.setVisibility(View.VISIBLE);
            holder.binding.tvTutorMessage.setText(message.getMessage());

            holder.binding.layoutTutorBubble.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onMessageClick(message);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    public static class ChatViewHolder extends RecyclerView.ViewHolder {
        final ItemAiChatMessageBinding binding;

        public ChatViewHolder(ItemAiChatMessageBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}

// Updated for SpeakMate modular release
