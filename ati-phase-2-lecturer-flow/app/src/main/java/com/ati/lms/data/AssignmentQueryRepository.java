package com.ati.lms.data;

import com.ati.lms.model.Assignment;
import com.ati.lms.util.Constants;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

/** Reads a single lecturer's own assignments (for the management list). */
public class AssignmentQueryRepository {

    public interface AssignmentsCallback { void onLoaded(List<Assignment> items); void onError(String msg); }

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public void getByLecturer(String lecturerName, final AssignmentsCallback cb) {
        db.collection(Constants.COL_ASSIGNMENTS)
                .whereEqualTo("lecturerName", lecturerName)
                .get()
                .addOnSuccessListener(snap -> {
                    List<Assignment> list = new ArrayList<>();
                    for (DocumentSnapshot d : snap.getDocuments()) {
                        Assignment a = d.toObject(Assignment.class);
                        if (a != null) { a.setId(d.getId()); list.add(a); }
                    }
                    cb.onLoaded(list);
                })
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }
}
