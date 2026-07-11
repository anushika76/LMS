package com.ati.lms.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ati.lms.R;

import java.util.List;

/** Reusable adapter for simple clickable text rows (years, semesters, modules). */
public class SimpleListAdapter extends RecyclerView.Adapter<SimpleListAdapter.VH> {

    public interface OnItemClick { void onClick(int position, String value); }

    private final List<String> items;
    private final OnItemClick listener;

    public SimpleListAdapter(List<String> items, OnItemClick listener) {
        this.items = items; this.listener = listener;
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_simple_row, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        String value = items.get(position);
        h.text.setText(value);
        h.itemView.setOnClickListener(v -> listener.onClick(position, value));
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final TextView text;
        VH(@NonNull View v) { super(v); text = v.findViewById(R.id.tvRow); }
    }
}
