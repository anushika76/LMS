package com.ati.lms.ui.lecturer;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.ati.lms.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/** Hosts the three lecturer tabs: Home, Management, Course. */
public class LecturerMainActivity extends AppCompatActivity {

    public static final String EXTRA_NAME = "name";
    public static final String EXTRA_UID = "uid";

    private String name, uid;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lecturer_main);

        name = getIntent().getStringExtra(EXTRA_NAME);
        uid = getIntent().getStringExtra(EXTRA_UID);

        BottomNavigationView nav = findViewById(R.id.bottomNav);
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) return show(LecturerHomeFragment.newInstance(uid));
            if (id == R.id.nav_management) return show(ManagementFragment.newInstance(name));
            if (id == R.id.nav_course) return show(new LecturerCourseFragment());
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
