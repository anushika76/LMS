package com.ati.lms.ui.lecturer;

import android.os.Bundle;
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
import com.ati.lms.adapter.ManageAssignmentAdapter;
import com.ati.lms.data.AssignmentQueryRepository;
import com.ati.lms.data.LecturerRepository;
import com.ati.lms.model.Assignment;
import com.ati.lms.model.Notice;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

/** Lecturer Management: add notices + create/edit/delete assignments. */
public class ManagementFragment extends Fragment implements ManageAssignmentAdapter.Actions {

    private static final String ARG_NAME = "name";
    private String lecturerName;

    private final LecturerRepository repo = new LecturerRepository();
    private final AssignmentQueryRepository queryRepo = new AssignmentQueryRepository();
    private RecyclerView rv;

    public static ManagementFragment newInstance(String name) {
        ManagementFragment f = new ManagementFragment();
        Bundle b = new Bundle();
        b.putString(ARG_NAME, name);
        f.setArguments(b);
        return f;
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup c, @Nullable Bundle s) {
        return inflater.inflate(R.layout.fragment_management, c, false);
    }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle s) {
        if (getArguments() != null) lecturerName = getArguments().getString(ARG_NAME);
        rv = view.findViewById(R.id.rvAssignments);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        ((MaterialButton) view.findViewById(R.id.btnAddNotice)).setOnClickListener(v -> showNoticeDialog());
        ((MaterialButton) view.findViewById(R.id.btnCreateAssignment)).setOnClickListener(v -> showAssignmentDialog(null));
        loadAssignments();
    }

    private void loadAssignments() {
        queryRepo.getByLecturer(lecturerName, new AssignmentQueryRepository.AssignmentsCallback() {
            @Override public void onLoaded(List<Assignment> items) {
                rv.setAdapter(new ManageAssignmentAdapter(items, ManagementFragment.this));
            }
            @Override public void onError(String msg) { toast(msg); }
        });
    }

    private void showNoticeDialog() {
        View v = LayoutInflater.from(getContext()).inflate(R.layout.dialog_notice, null);
        TextInputEditText etTitle = v.findViewById(R.id.etTitle);
        TextInputEditText etBody = v.findViewById(R.id.etBody);
        new android.app.AlertDialog.Builder(requireContext())
                .setTitle(R.string.add_notice)
                .setView(v)
                .setPositiveButton(R.string.save, (d, w) -> {
                    Notice n = new Notice();
                    n.setTitle(str(etTitle));
                    n.setBody(str(etBody));
                    n.setPostedBy(lecturerName);
                    n.setTimestamp(System.currentTimeMillis());
                    repo.addNotice(n, cb("Notice added"));
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /** Create (assignment == null) or edit an assignment. Attachment is a URL link. */
    private void showAssignmentDialog(@Nullable final Assignment existing) {
        View v = LayoutInflater.from(getContext()).inflate(R.layout.dialog_assignment, null);
        TextInputEditText etTitle = v.findViewById(R.id.etTitle);
        TextInputEditText etDesc = v.findViewById(R.id.etDescription);
        com.google.android.material.textfield.MaterialAutoCompleteTextView acCourse = v.findViewById(R.id.acCourse);
        com.google.android.material.textfield.MaterialAutoCompleteTextView acYear = v.findViewById(R.id.acYear);
        com.google.android.material.textfield.MaterialAutoCompleteTextView acSemester = v.findViewById(R.id.acSemester);
        TextInputEditText etModule = v.findViewById(R.id.etModule);
        TextInputEditText etDue = v.findViewById(R.id.etDueDate);
        TextInputEditText etLink = v.findViewById(R.id.etAttachmentUrl);

        acCourse.setSimpleItems(com.ati.lms.util.Constants.COURSES);
        acYear.setSimpleItems(com.ati.lms.util.Constants.YEARS);
        acSemester.setSimpleItems(com.ati.lms.util.Constants.SEMESTERS);

        if (existing != null) {
            etTitle.setText(existing.getTitle());
            etDesc.setText(existing.getDescription());
            acCourse.setText(existing.getCourse(), false);
            acYear.setText(existing.getYear(), false);
            acSemester.setText(existing.getSemester(), false);
            etModule.setText(existing.getModule());
            etDue.setText(com.ati.lms.util.DateUtils.format(existing.getDueDate()));
            etLink.setText(existing.getAttachmentUrl());
        }

        new android.app.AlertDialog.Builder(requireContext())
                .setTitle(existing == null ? R.string.create_assignment : R.string.manage_assignments)
                .setView(v)
                .setPositiveButton(R.string.save, (d, w) -> {
                    Assignment a = existing != null ? existing : new Assignment();
                    a.setTitle(str(etTitle));
                    a.setDescription(str(etDesc));
                    a.setCourse(acCourse.getText().toString());
                    a.setYear(acYear.getText().toString());
                    a.setSemester(acSemester.getText().toString());
                    a.setModule(str(etModule));
                    a.setDueDate(parseDate(str(etDue)));
                    a.setLecturerName(lecturerName);
                    String link = str(etLink);
                    a.setAttachmentUrl(link.isEmpty() ? null : link);
                    a.setAttachmentName(link.isEmpty() ? null : str(etTitle) + "_attachment");
                    if (existing == null) {
                        a.setUploadedDate(System.currentTimeMillis());
                        repo.createAssignment(a, cb("Assignment created"));
                    } else {
                        repo.updateAssignment(a, cb("Assignment updated"));
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override public void onEdit(Assignment a) { showAssignmentDialog(a); }

    @Override public void onDelete(final Assignment a) {
        new android.app.AlertDialog.Builder(requireContext())
                .setTitle("Delete assignment?")
                .setMessage(a.getTitle())
                .setPositiveButton(R.string.delete, (d, w) -> repo.deleteAssignment(a.getId(), cb("Deleted")))
                .setNegativeButton("Cancel", null)
                .show();
    }

    /** Accepts dd MMM yyyy; falls back to now if it can't be parsed. */
    private long parseDate(String s) {
        try {
            return new java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()).parse(s).getTime();
        } catch (Exception e) {
            return System.currentTimeMillis();
        }
    }

    private LecturerRepository.WriteCallback cb(final String okMsg) {
        return new LecturerRepository.WriteCallback() {
            @Override public void onSuccess() { toast(okMsg); loadAssignments(); }
            @Override public void onError(String msg) { toast(msg); }
        };
    }

    private String str(TextInputEditText e) { return e.getText() == null ? "" : e.getText().toString().trim(); }
    private void toast(String m) { if (getContext() != null) Toast.makeText(getContext(), m, Toast.LENGTH_SHORT).show(); }
}
