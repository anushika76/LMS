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
import com.ati.lms.adapter.CourseAdapter;
import com.ati.lms.data.CourseRepository;
import com.ati.lms.model.Course;

import java.util.List;

/** Lists the 5 courses. Tapping a course opens the year/semester/module drill-down. */
public class CoursesFragment extends Fragment {

    private RecyclerView rv;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup c, @Nullable Bundle s) {
        return inflater.inflate(R.layout.fragment_list, c, false);
    }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle s) {
        ((android.widget.TextView) view.findViewById(R.id.tvHeader)).setText(R.string.nav_courses);
        rv = view.findViewById(R.id.rvList);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        new CourseRepository().getCourses(new CourseRepository.CoursesCallback() {
            @Override public void onLoaded(List<Course> courses) {
                rv.setAdapter(new CourseAdapter(courses, CoursesFragment.this::openCourse));
            }
            @Override public void onError(String msg) { toast(msg); }
        });
    }

    private void openCourse(Course course) {
        ModuleBrowserFragment f = ModuleBrowserFragment.newInstance(course.getCode());
        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, f)
                .addToBackStack(null)
                .commit();
    }

    private void toast(String m) { if (getContext() != null) Toast.makeText(getContext(), m, Toast.LENGTH_SHORT).show(); }
}
