package com.ati.lms.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ati.lms.R;
import com.ati.lms.model.Assignment;
import com.ati.lms.util.DateUtils;

import java.util.List;

/** Assignment rows for the lecturer management list, with Edit + Delete actions. */
public class ManageAssignmentAdapter extends RecyclerView.Adapter<ManageAssignmentAdapter.VH> {

    public interface Actions { void onEdit(Assignment a); void onDelete(Assignment a); }

    private final List<Assignment> items;
    private final Actions actions;

    public ManageAssignmentAdapter(List<Assignment> items, Actions actions) {
        this.items = items; this.actions = actions;
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_manage_assignment, parent, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int position) {
        Assignment a = items.get(position);
        h.title.setText(a.getTitle());
        h.meta.setText(a.getCourse() + " | " + a.getModule() + " | Due " + DateUtils.format(a.getDueDate()));
        h.edit.setOnClickListener(v -> actions.onEdit(a));
        h.delete.setOnClickListener(v -> actions.onDelete(a));
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final TextView title, meta, edit, delete;
        VH(@NonNull View v) {
            super(v);
            title = v.findViewById(R.id.tvTitle);
            meta = v.findViewById(R.id.tvMeta);
            edit = v.findViewById(R.id.tvEdit);
            delete = v.findViewById(R.id.tvDelete);
        }
    }
}
