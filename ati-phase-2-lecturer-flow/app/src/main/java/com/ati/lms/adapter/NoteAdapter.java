package com.ati.lms.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ati.lms.R;
import com.ati.lms.model.Note;

import java.util.List;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.VH> {

    public interface OnDownload { void onDownload(Note note); }

    private final List<Note> items;
    private final OnDownload listener;

    public NoteAdapter(List<Note> items, OnDownload listener) { this.items = items; this.listener = listener; }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_resource, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        Note n = items.get(position);
        h.title.setText(n.getTitle());
        h.subtitle.setText(n.getFileType() == null ? "" : n.getFileType().toUpperCase());
        h.download.setOnClickListener(v -> listener.onDownload(n));
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final TextView title, subtitle; final ImageButton download;
        VH(@NonNull View v) {
            super(v);
            title = v.findViewById(R.id.tvTitle);
            subtitle = v.findViewById(R.id.tvSubtitle);
            download = v.findViewById(R.id.btnDownload);
        }
    }
}
