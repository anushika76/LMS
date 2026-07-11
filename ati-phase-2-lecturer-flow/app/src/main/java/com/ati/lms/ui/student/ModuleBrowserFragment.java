package com.ati.lms.ui.student;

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
import com.ati.lms.model.Module;
import com.ati.lms.util.Constants;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Handles the Course -> Year -> Semester -> Module drill-down in a single reusable
 * fragment driven by a 'step' argument. Keeps the navigation lightweight for low-end devices.
 */
public class ModuleBrowserFragment extends Fragment {

    private static final String ARG_COURSE = "course";
    private static final String ARG_YEAR = "year";
    private static final String ARG_SEMESTER = "semester";

    private String course, year, semester;
    private RecyclerView rv;

    public static ModuleBrowserFragment newInstance(String course) {
        return build(course, null, null);
    }

    private static ModuleBrowserFragment build(String course, String year, String semester) {
        ModuleBrowserFragment f = new ModuleBrowserFragment();
        Bundle b = new Bundle();
        b.putString(ARG_COURSE, course);
        b.putString(ARG_YEAR, year);
        b.putString(ARG_SEMESTER, semester);
        f.setArguments(b);
        return f;
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup c, @Nullable Bundle s) {
        return inflater.inflate(R.layout.fragment_list, c, false);
    }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle s) {
        Bundle a = getArguments();
        if (a != null) { course = a.getString(ARG_COURSE); year = a.getString(ARG_YEAR); semester = a.getString(ARG_SEMESTER); }
        rv = view.findViewById(R.id.rvList);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        android.widget.TextView header = view.findViewById(R.id.tvHeader);

        if (year == null) {                 // step 1: choose year
            header.setText(course + " - Select Year");
            showList(Arrays.asList(Constants.YEARS), (pos, value) ->
                    replace(build(course, value, null)));
        } else if (semester == null) {      // step 2: choose semester
            header.setText(course + " - " + year);
            showList(Arrays.asList(Constants.SEMESTERS), (pos, value) ->
                    replace(build(course, year, value)));
        } else {                            // step 3: list modules
            header.setText(course + " - " + year + " - " + semester);
            loadModules(header);
        }
    }

    private void loadModules(android.widget.TextView header) {
        new CourseRepository().getModules(course, year, semester, new CourseRepository.ModulesCallback() {
            @Override public void onLoaded(List<Module> modules) {
                final List<Module> list = modules;
                List<String> titles = new ArrayList<>();
                for (Module m : list) titles.add(m.getTitle());
                if (titles.isEmpty()) { header.append("\n(No modules yet)"); }
                showList(titles, (pos, value) -> openModule(list.get(pos)));
            }
            @Override public void onError(String msg) { toast(msg); }
        });
    }

    private void openModule(Module module) {
        replace(ModuleDetailFragment.newInstance(module.getId(), module.getTitle()));
    }

    private void showList(List<String> items, SimpleListAdapter.OnItemClick click) {
        rv.setAdapter(new SimpleListAdapter(items, click));
    }

    private void replace(Fragment f) {
        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, f).addToBackStack(null).commit();
    }

    private void toast(String m) { if (getContext() != null) Toast.makeText(getContext(), m, Toast.LENGTH_SHORT).show(); }
}
