package com.ati.lms.ui.student;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.ati.lms.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/** Hosts the three student tabs via a BottomNavigationView. */
public class StudentMainActivity extends AppCompatActivity {

    public static final String EXTRA_NAME = "name";
    public static final String EXTRA_UID = "uid";

    private String studentName;
    private String uid;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_main);

        studentName = getIntent().getStringExtra(EXTRA_NAME);
        uid = getIntent().getStringExtra(EXTRA_UID);

        BottomNavigationView nav = findViewById(R.id.bottomNav);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) return show(StudentHomeFragment.newInstance(studentName, uid));
            if (id == R.id.nav_courses) return show(new CoursesFragment());
            if (id == R.id.nav_assignments) return show(new AssignmentsFragment());
            return false;
        });

        if (savedInstanceState == null) nav.setSelectedItemId(R.id.nav_home);
    }

    private boolean show(@NonNull Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
        return true;
    }
}
