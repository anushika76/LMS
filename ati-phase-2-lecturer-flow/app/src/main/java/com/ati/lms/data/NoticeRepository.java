package com.ati.lms.data;

import com.ati.lms.model.Notice;
import com.ati.lms.util.Constants;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

/** Reads notices for the student home page. */
public class NoticeRepository {

    public interface NoticesCallback { void onLoaded(List<Notice> notices); void onError(String msg); }

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public void getNotices(final NoticesCallback cb) {
        db.collection(Constants.COL_NOTICES)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snap -> {
                    List<Notice> list = new ArrayList<>();
                    for (com.google.firebase.firestore.DocumentSnapshot d : snap.getDocuments()) {
                        Notice n = d.toObject(Notice.class);
                        if (n != null) { n.setId(d.getId()); list.add(n); }
                    }
                    cb.onLoaded(list);
                })
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }
}
