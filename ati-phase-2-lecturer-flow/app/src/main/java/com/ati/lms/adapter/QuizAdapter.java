package com.ati.lms.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ati.lms.R;
import com.ati.lms.model.Quiz;

import java.util.List;

public class QuizAdapter extends RecyclerView.Adapter<QuizAdapter.VH> {

    public interface OnQuizClick { void onClick(Quiz quiz); }

    private final List<Quiz> items;
    private final OnQuizClick listener;

    public QuizAdapter(List<Quiz> items, OnQuizClick listener) { this.items = items; this.listener = listener; }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_simple_row, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        Quiz q = items.get(position);
        h.text.setText(q.getTitle());
        h.itemView.setOnClickListener(v -> listener.onClick(q));
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final TextView text;
        VH(@NonNull View v) { super(v); text = v.findViewById(R.id.tvRow); }
    }
}
