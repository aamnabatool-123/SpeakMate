package com.example.speakmate.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.speakmate.R;

import java.util.List;

/**
 * Adapter for displaying feature highlight cards in the auto-sliding welcome screen.
 */
public class WelcomeCardAdapter extends RecyclerView.Adapter<WelcomeCardAdapter.CardViewHolder> {

    public static class WelcomeCardItem {
        final String badge;
        final String title;
        final String desc;
        final String col1;
        final String col2;
        final String col3;

        public WelcomeCardItem(String badge, String title, String desc, String col1, String col2, String col3) {
            this.badge = badge;
            this.title = title;
            this.desc = desc;
            this.col1 = col1;
            this.col2 = col2;
            this.col3 = col3;
        }
    }

    private final List<WelcomeCardItem> items;

    public WelcomeCardAdapter(List<WelcomeCardItem> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public CardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_welcome_card, parent, false);
        return new CardViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CardViewHolder holder, int position) {
        WelcomeCardItem item = items.get(position);
        holder.tvBadge.setText(item.badge);
        holder.tvTitle.setText(item.title);
        holder.tvDesc.setText(item.desc);
        holder.tvCol1.setText(item.col1);
        holder.tvCol2.setText(item.col2);
        holder.tvCol3.setText(item.col3);
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    static class CardViewHolder extends RecyclerView.ViewHolder {
        final TextView tvBadge;
        final TextView tvTitle;
        final TextView tvDesc;
        final TextView tvCol1;
        final TextView tvCol2;
        final TextView tvCol3;

        CardViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBadge = itemView.findViewById(R.id.tvCardBadge);
            tvTitle = itemView.findViewById(R.id.tvCardTitle);
            tvDesc = itemView.findViewById(R.id.tvCardDesc);
            tvCol1 = itemView.findViewById(R.id.tvGridCol1);
            tvCol2 = itemView.findViewById(R.id.tvGridCol2);
            tvCol3 = itemView.findViewById(R.id.tvGridCol3);
        }
    }
}
