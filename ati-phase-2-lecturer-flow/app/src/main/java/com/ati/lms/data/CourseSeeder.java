package com.ati.lms.data;

import com.ati.lms.model.Course;
import com.ati.lms.util.Constants;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

/**
 * One-time seeder that writes the 5 fixed courses into Firestore.
 * Call CourseSeeder.seedIfEmpty() once (e.g. from a debug button) so the
 * Courses page has data. Safe to run multiple times (uses fixed doc ids).
 */
public class CourseSeeder {

    public static void seedIfEmpty() {
        final FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection(Constants.COL_COURSES).get().addOnSuccessListener(snap -> {
            if (!snap.isEmpty()) return; // already seeded
            WriteBatch batch = db.batch();
            for (String code : Constants.COURSES) {
                Course c = new Course(code, code, code);
                batch.set(db.collection(Constants.COL_COURSES).document(code), c);
            }
            batch.commit();
        });
    }
}
