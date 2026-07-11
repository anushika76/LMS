package com.ati.lms.data;

import com.ati.lms.model.Assignment;
import com.ati.lms.util.Constants;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

/** Reads assignments. (Write operations arrive with the lecturer flow in Phase 2.) */
public class AssignmentRepository {

    public interface AssignmentsCallback { void onLoaded(List<Assignment> items); void onError(String msg); }

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    /** All assignments, newest uploaded first. Filtering/sorting is done client-side
     *  so the student can freely search/filter/sort without extra Firestore indexes. */
    public void getAllAssignments(final AssignmentsCallback cb) {
        db.collection(Constants.COL_ASSIGNMENTS)
                .orderBy("uploadedDate", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snap -> {
                    List<Assignment> list = new ArrayList<>();
                    for (com.google.firebase.firestore.DocumentSnapshot d : snap.getDocuments()) {
                        Assignment a = d.toObject(Assignment.class);
                        if (a != null) { a.setId(d.getId()); list.add(a); }
                    }
                    cb.onLoaded(list);
                })
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }
}
