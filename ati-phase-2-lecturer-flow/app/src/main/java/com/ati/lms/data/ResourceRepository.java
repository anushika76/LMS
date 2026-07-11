package com.ati.lms.data;

import com.ati.lms.model.Note;
import com.ati.lms.model.PastPaper;
import com.ati.lms.util.Constants;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

/** Reads notes and past papers for a module. */
public class ResourceRepository {

    public interface NotesCallback { void onLoaded(List<Note> notes); void onError(String msg); }
    public interface PastPapersCallback { void onLoaded(List<PastPaper> papers); void onError(String msg); }

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public void getNotes(String moduleId, final NotesCallback cb) {
        db.collection(Constants.COL_NOTES).whereEqualTo("moduleId", moduleId).get()
                .addOnSuccessListener(snap -> {
                    List<Note> list = new ArrayList<>();
                    for (DocumentSnapshot d : snap.getDocuments()) {
                        Note n = d.toObject(Note.class);
                        if (n != null) { n.setId(d.getId()); list.add(n); }
                    }
                    cb.onLoaded(list);
                })
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    public void getPastPapers(String moduleId, final PastPapersCallback cb) {
        db.collection(Constants.COL_PAST_PAPERS).whereEqualTo("moduleId", moduleId).get()
                .addOnSuccessListener(snap -> {
                    List<PastPaper> list = new ArrayList<>();
                    for (DocumentSnapshot d : snap.getDocuments()) {
                        PastPaper p = d.toObject(PastPaper.class);
                        if (p != null) { p.setId(d.getId()); list.add(p); }
                    }
                    cb.onLoaded(list);
                })
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }
}
