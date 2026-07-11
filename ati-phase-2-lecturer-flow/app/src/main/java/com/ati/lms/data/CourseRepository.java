package com.ati.lms.data;

import com.ati.lms.model.Course;
import com.ati.lms.model.Module;
import com.ati.lms.util.Constants;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

/** Reads courses and their modules from Firestore. */
public class CourseRepository {

    public interface CoursesCallback { void onLoaded(List<Course> courses); void onError(String msg); }
    public interface ModulesCallback { void onLoaded(List<Module> modules); void onError(String msg); }

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    /** Returns the 5 fixed courses. Falls back to Constants if Firestore is empty. */
    public void getCourses(final CoursesCallback cb) {
        db.collection(Constants.COL_COURSES).get()
                .addOnSuccessListener(snap -> {
                    List<Course> list = new ArrayList<>();
                    for (com.google.firebase.firestore.DocumentSnapshot d : snap.getDocuments()) {
                        Course c = d.toObject(Course.class);
                        if (c != null) { c.setId(d.getId()); list.add(c); }
                    }
                    if (list.isEmpty()) {
                        for (String code : Constants.COURSES) list.add(new Course(code, code, code));
                    }
                    cb.onLoaded(list);
                })
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    /** Modules for a given course/year/semester. */
    public void getModules(String courseCode, String year, String semester, final ModulesCallback cb) {
        db.collection(Constants.COL_MODULES)
                .whereEqualTo("courseCode", courseCode)
                .whereEqualTo("year", year)
                .whereEqualTo("semester", semester)
                .get()
                .addOnSuccessListener(snap -> {
                    List<Module> list = new ArrayList<>();
                    for (com.google.firebase.firestore.DocumentSnapshot d : snap.getDocuments()) {
                        Module m = d.toObject(Module.class);
                        if (m != null) { m.setId(d.getId()); list.add(m); }
                    }
                    cb.onLoaded(list);
                })
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }
}
