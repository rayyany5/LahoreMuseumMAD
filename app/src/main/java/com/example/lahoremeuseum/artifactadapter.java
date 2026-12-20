package com.example.lahoremeuseum;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

// The ADAPTER connects a list of artifacts to the RecyclerView:
// it builds one card per artifact and fills it with data.
public class artifactadapter extends RecyclerView.Adapter<artifactadapter.ViewHolder> {

    // A "callback": the adapter tells the fragment when a card is tapped,
    // and the fragment decides what to do
    public interface OnItemClick {
        void onClick(artifacts artifact);
    }

    private List<artifacts> items;            // the data to show
    private final OnItemClick listener;      // who to tell about taps

    public artifactadapter(List<artifacts> items, OnItemClick listener) {
        this.items = items;
        this.listener = listener;
    }

    // Replaces the list and redraws the screen
    public void setItems(List<artifacts> newItems) {
        items = newItems;
        notifyDataSetChanged();   // without this line the screen never updates
    }

    // Called a few times: builds one EMPTY card from item_artifact.xml
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_artifact, parent, false);

        return new ViewHolder(view);
    }

    // Called on every scroll: fills a card with the artifact at this position
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        artifacts artifact = items.get(position);

        holder.tvTitle.setText(artifact.getTitle());
        holder.tvEra.setText(artifact.getEra());

        // When the card is tapped, tell the fragment which artifact it was
        holder.itemView.setOnClickListener(v -> listener.onClick(artifact));
    }

    // How many cards in total?
    @Override
    public int getItemCount() {
        return items.size();
    }

    // The ViewHolder remembers the views of ONE card,
    // so findViewById runs once per card and not on every scroll
    static class ViewHolder extends RecyclerView.ViewHolder {

        final TextView tvTitle;
        final TextView tvEra;

        ViewHolder(View itemView) {
            super(itemView);

            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvEra = itemView.findViewById(R.id.tvEra);
        }
    }
}