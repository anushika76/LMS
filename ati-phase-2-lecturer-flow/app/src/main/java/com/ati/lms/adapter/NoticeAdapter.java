package com.ati.lms.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ati.lms.R;
import com.ati.lms.model.Notice;
import com.ati.lms.util.DateUtils;

import java.util.List;

public class NoticeAdapter extends RecyclerView.Adapter<NoticeAdapter.VH> {

    private final List<Notice> items;

    public NoticeAdapter(List<Notice> items) { this.items = items; }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notice, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        Notice n = items.get(position);
        h.title.setText(n.getTitle());
        h.body.setText(n.getBody());
        h.date.setText(DateUtils.format(n.getTimestamp()));
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final TextView title, body, date;
        VH(@NonNull View v) {
            super(v);
            title = v.findViewById(R.id.tvTitle);
            body = v.findViewById(R.id.tvBody);
            date = v.findViewById(R.id.tvDate);
        }
    }
}
