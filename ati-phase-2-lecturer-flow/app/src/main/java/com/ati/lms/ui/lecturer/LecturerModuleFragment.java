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
import com.ati.lms.adapter.SimpleListAdapter;
import com.ati.lms.data.CourseRepository;
import com.ati.lms.data.LecturerRepository;
import com.ati.lms.model.Module;
import com.ati.lms.util.Constants;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

/** Lecturer module management for a course: add modules and open one to manage resources. */
public class LecturerModuleFragment extends Fragment {

    private static final String ARG_COURSE = "course";
    private String course;

    private final CourseRepository courseRepo = new CourseRepository();
    private final LecturerRepository repo = new LecturerRepository();
    private RecyclerView rv;
    private String selectedYear = Constants.YEARS[0];
    private String selectedSemester = Constants.SEMESTERS[0];

    public static LecturerModuleFragment newInstance(String course) {
        LecturerModuleFragment f = new LecturerModuleFragment();
        Bundle b = new Bundle();
        b.putString(ARG_COURSE, course);
        f.setArguments(b);
        return f;
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup c, @Nullable Bundle s) {
        return inflater.inflate(R.layout.fragment_lecturer_modules, c, false);
    }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle s) {
        if (getArguments() != null) course = getArguments().getString(ARG_COURSE);
        ((android.widget.TextView) view.findViewById(R.id.tvHeader)).setText(course + " - Modules");

        MaterialAutoCompleteTextView acYear = view.findViewById(R.id.acYear);
        MaterialAutoCompleteTextView acSemester = view.findViewById(R.id.acSemester);
        acYear.setSimpleItems(Constants.YEARS);
        acSemester.setSimpleItems(Constants.SEMESTERS);
        acYear.setText(selectedYear, false);
        acSemester.setText(selectedSemester, false);
        acYear.setOnItemClickListener((p, v, pos, id) -> { selectedYear = Constants.YEARS[pos]; loadModules(); });
        acSemester.setOnItemClickListener((p, v, pos, id) -> { selectedSemester = Constants.SEMESTERS[pos]; loadModules(); });

        rv = view.findViewById(R.id.rvList);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        ((MaterialButton) view.findViewById(R.id.btnAddModule)).setOnClickListener(v -> showAddModuleDialog());
        loadModules();
    }

    private void loadModules() {
        courseRepo.getModules(course, selectedYear, selectedSemester, new CourseRepository.ModulesCallback() {
            @Override public void onLoaded(List<Module> modules) {
                final List<Module> list = modules;
                List<String> titles = new ArrayList<>();
                for (Module m : list) titles.add(m.getTitle());
                rv.setAdapter(new SimpleListAdapter(titles, (pos, value) -> openResources(list.get(pos))));
            }
            @Override public void onError(String msg) { toast(msg); }
        });
    }

    private void showAddModuleDialog() {
        final TextInputEditText input = new TextInputEditText(requireContext());
        input.setHint("Module title");
        new android.app.AlertDialog.Builder(requireContext())
                .setTitle(R.string.add_module)
                .setMessage(course + " | " + selectedYear + " | " + selectedSemester)
                .setView(input)
                .setPositiveButton(R.string.save, (d, w) -> {
                    String title = input.getText() == null ? "" : input.getText().toString().trim();
                    if (title.isEmpty()) { toast("Enter a title"); return; }
                    Module m = new Module(null, course, selectedYear, selectedSemester, title);
                    repo.addModule(m, new LecturerRepository.WriteCallback() {
                        @Override public void onSuccess() { toast("Module added"); loadModules(); }
                        @Override public void onError(String msg) { toast(msg); }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void openResources(Module module) {
        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, LecturerResourceFragment.newInstance(module.getId(), module.getTitle()))
                .addToBackStack(null).commit();
    }

    private void toast(String m) { if (getContext() != null) Toast.makeText(getContext(), m, Toast.LENGTH_SHORT).show(); }
}
