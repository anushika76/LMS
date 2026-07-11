package com.ati.lms.ui.student;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ati.lms.R;
import com.ati.lms.adapter.AssignmentAdapter;
import com.ati.lms.data.AssignmentRepository;
import com.ati.lms.model.Assignment;
import com.ati.lms.util.DateUtils;
import com.ati.lms.util.FileDownloader;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Student assignments page: lists ALL lecturer assignments with client-side
 * search, filter (course/year/semester/module) and sort (newest / due date).
 * Students can only view + download - never create/edit/delete.
 */
public class AssignmentsFragment extends Fragment implements AssignmentAdapter.OnAssignmentAction {

    private RecyclerView rv;
    private TextInputEditText etSearch;
    private final List<Assignment> all = new ArrayList<>();
    private String filterCourse, filterYear, filterSemester, filterModule;
    private boolean sortByDue = false; // false = newest

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup c, @Nullable Bundle s) {
        return inflater.inflate(R.layout.fragment_assignments, c, false);
    }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle s) {
        rv = view.findViewById(R.id.rvList);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        etSearch = view.findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence c, int a, int b, int d) {}
            @Override public void onTextChanged(CharSequence c, int a, int b, int d) { apply(); }
            @Override public void afterTextChanged(Editable e) {}
        });
        view.findViewById(R.id.btnFilter).setOnClickListener(v -> showFilterDialog());
        view.findViewById(R.id.btnSort).setOnClickListener(v -> showSortDialog());
        load();
    }

    private void load() {
        new AssignmentRepository().getAllAssignments(new AssignmentRepository.AssignmentsCallback() {
            @Override public void onLoaded(List<Assignment> items) { all.clear(); all.addAll(items); apply(); }
            @Override public void onError(String msg) { toast(msg); }
        });
    }

    /** Rebuilds the visible list from the current search text, filters and sort order. */
    private void apply() {
        String query = etSearch.getText() == null ? "" : etSearch.getText().toString().trim().toLowerCase();
        List<Assignment> filtered = new ArrayList<>();
        for (Assignment a : all) {
            if (!query.isEmpty()) {
                String hay = (safe(a.getTitle()) + " " + safe(a.getDescription()) + " " + safe(a.getModule())).toLowerCase();
                if (!hay.contains(query)) continue;
            }
            if (filterCourse != null && !filterCourse.equals(a.getCourse())) continue;
            if (filterYear != null && !filterYear.equals(a.getYear())) continue;
            if (filterSemester != null && !filterSemester.equals(a.getSemester())) continue;
            if (filterModule != null && !filterModule.equalsIgnoreCase(a.getModule())) continue;
            filtered.add(a);
        }
        Collections.sort(filtered, new Comparator<Assignment>() {
            @Override public int compare(Assignment x, Assignment y) {
                if (sortByDue) return Long.compare(x.getDueDate(), y.getDueDate());
                return Long.compare(y.getUploadedDate(), x.getUploadedDate()); // newest first
            }
        });
        rv.setAdapter(new AssignmentAdapter(filtered, this));
    }

    private void showFilterDialog() {
        final String[] courses = concat("All", com.ati.lms.util.Constants.COURSES);
        new AlertDialog.Builder(requireContext())
                .setTitle("Filter by course")
                .setItems(courses, (d, which) -> {
                    filterCourse = which == 0 ? null : courses[which];
                    apply();
                })
                .setNeutralButton("Clear all filters", (d, w) -> {
                    filterCourse = filterYear = filterSemester = filterModule = null; apply();
                })
                .show();
    }

    private void showSortDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.sort)
                .setItems(new String[]{ getString(R.string.sort_newest), getString(R.string.sort_due) }, (d, which) -> {
                    sortByDue = which == 1; apply();
                })
                .show();
    }

    @Override public void onView(Assignment a) {
        String msg = "Course: " + a.getCourse() + "\nYear: " + a.getYear() + "\nSemester: " + a.getSemester()
                + "\nModule: " + a.getModule() + "\n\n" + safe(a.getDescription())
                + "\n\nDue: " + DateUtils.format(a.getDueDate())
                + "\nUploaded: " + DateUtils.format(a.getUploadedDate())
                + "\nLecturer: " + safe(a.getLecturerName());
        new AlertDialog.Builder(requireContext())
                .setTitle(a.getTitle())
                .setMessage(msg)
                .setPositiveButton("Close", null)
                .show();
    }

    @Override public void onDownload(Assignment a) {
        String name = safe(a.getAttachmentName());
        if (name.isEmpty()) name = safe(a.getTitle()) + "_attachment";
        FileDownloader.download(requireContext(), a.getAttachmentUrl(), name);
    }

    private String[] concat(String first, String[] rest) {
        String[] out = new String[rest.length + 1];
        out[0] = first;
        System.arraycopy(rest, 0, out, 1, rest.length);
        return out;
    }

    private String safe(String s) { return s == null ? "" : s; }
    private void toast(String m) { if (getContext() != null) Toast.makeText(getContext(), m, Toast.LENGTH_SHORT).show(); }
}
