package com.ati.lms.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ati.lms.R;
import com.ati.lms.model.Assignment;
import com.ati.lms.util.DateUtils;

import java.util.List;

/** Renders assignment cards for the student assignments page. */
public class AssignmentAdapter extends RecyclerView.Adapter<AssignmentAdapter.VH> {

    public interface OnAssignmentAction {
        void onView(Assignment a);
        void onDownload(Assignment a);
    }

    private final List<Assignment> items;
    private final OnAssignmentAction listener;

    public AssignmentAdapter(List<Assignment> items, OnAssignmentAction listener) {
        this.items = items; this.listener = listener;
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_assignment, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        Assignment a = items.get(position);
        h.title.setText(a.getTitle());
        h.meta.setText(a.getCourse() + " | " + a.getYear() + " | " + a.getSemester() + " | " + a.getModule());
        h.desc.setText(a.getDescription());
        h.due.setText("Due: " + DateUtils.format(a.getDueDate()));
        h.uploaded.setText("Uploaded: " + DateUtils.format(a.getUploadedDate()));
        h.lecturer.setText("By: " + (a.getLecturerName() == null ? "-" : a.getLecturerName()));

        boolean overdue = a.isOverdue();
        h.status.setText(overdue ? R.string.status_overdue : R.string.status_open);
        h.status.setTextColor(h.itemView.getResources().getColor(overdue ? R.color.ati_blue_dark : R.color.ati_blue));

        boolean hasFile = a.getAttachmentUrl() != null && !a.getAttachmentUrl().isEmpty();
        h.attachIcon.setVisibility(hasFile ? View.VISIBLE : View.GONE);
        h.download.setVisibility(hasFile ? View.VISIBLE : View.GONE);

        h.itemView.setOnClickListener(v -> listener.onView(a));
        h.download.setOnClickListener(v -> listener.onDownload(a));
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final TextView title, meta, desc, due, uploaded, lecturer, status, download;
        final ImageView attachIcon;
        VH(@NonNull View v) {
            super(v);
            title = v.findViewById(R.id.tvTitle);
            meta = v.findViewById(R.id.tvMeta);
            desc = v.findViewById(R.id.tvDesc);
            due = v.findViewById(R.id.tvDue);
            uploaded = v.findViewById(R.id.tvUploaded);
            lecturer = v.findViewById(R.id.tvLecturer);
            status = v.findViewById(R.id.tvStatus);
            download = v.findViewById(R.id.tvDownload);
            attachIcon = v.findViewById(R.id.ivAttach);
        }
    }
}
