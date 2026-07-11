package com.ati.lms.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ati.lms.R;
import com.ati.lms.model.PastPaper;

import java.util.List;

public class PastPaperAdapter extends RecyclerView.Adapter<PastPaperAdapter.VH> {

    public interface OnDownload { void onDownload(PastPaper paper); }

    private final List<PastPaper> items;
    private final OnDownload listener;

    public PastPaperAdapter(List<PastPaper> items, OnDownload listener) { this.items = items; this.listener = listener; }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_resource, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        PastPaper p = items.get(position);
        h.title.setText(p.getTitle());
        h.subtitle.setText(p.getYear() == null ? "" : p.getYear());
        h.download.setOnClickListener(v -> listener.onDownload(p));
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
