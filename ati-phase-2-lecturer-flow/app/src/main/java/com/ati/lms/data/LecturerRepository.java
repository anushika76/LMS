package com.ati.lms.data;

import com.ati.lms.model.Assignment;
import com.ati.lms.model.Module;
import com.ati.lms.model.Note;
import com.ati.lms.model.Notice;
import com.ati.lms.model.PastPaper;
import com.ati.lms.model.Quiz;
import com.ati.lms.model.Question;
import com.ati.lms.util.Constants;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

/**
 * Write operations used by the lecturer flow (create / update / delete) against Firestore.
 * All file references are plain URL links (no Firebase Storage).
 */
public class LecturerRepository {

    public interface WriteCallback { void onSuccess(); void onError(String msg); }

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    // ---- Notices ----
    public void addNotice(Notice notice, final WriteCallback cb) {
        db.collection(Constants.COL_NOTICES).add(notice)
                .addOnSuccessListener(r -> cb.onSuccess())
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    // ---- Assignments (full CRUD) ----
    public void createAssignment(Assignment a, final WriteCallback cb) {
        db.collection(Constants.COL_ASSIGNMENTS).add(a)
                .addOnSuccessListener(r -> cb.onSuccess())
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    public void updateAssignment(Assignment a, final WriteCallback cb) {
        if (a.getId() == null) { cb.onError("Missing assignment id"); return; }
        db.collection(Constants.COL_ASSIGNMENTS).document(a.getId()).set(a)
                .addOnSuccessListener(r -> cb.onSuccess())
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    public void deleteAssignment(String id, final WriteCallback cb) {
        db.collection(Constants.COL_ASSIGNMENTS).document(id).delete()
                .addOnSuccessListener(r -> cb.onSuccess())
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    // ---- Courses / Modules ----
    public void addModule(Module m, final WriteCallback cb) {
        db.collection(Constants.COL_MODULES).add(m)
                .addOnSuccessListener(r -> cb.onSuccess())
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    public void deleteModule(String id, final WriteCallback cb) {
        db.collection(Constants.COL_MODULES).document(id).delete()
                .addOnSuccessListener(r -> cb.onSuccess())
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    // ---- Resources: notes / past papers (URL links) ----
    public void addNote(Note n, final WriteCallback cb) {
        db.collection(Constants.COL_NOTES).add(n)
                .addOnSuccessListener(r -> cb.onSuccess())
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    public void deleteNote(String id, final WriteCallback cb) {
        db.collection(Constants.COL_NOTES).document(id).delete()
                .addOnSuccessListener(r -> cb.onSuccess())
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    public void addPastPaper(PastPaper p, final WriteCallback cb) {
        db.collection(Constants.COL_PAST_PAPERS).add(p)
                .addOnSuccessListener(r -> cb.onSuccess())
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    public void deletePastPaper(String id, final WriteCallback cb) {
        db.collection(Constants.COL_PAST_PAPERS).document(id).delete()
                .addOnSuccessListener(r -> cb.onSuccess())
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    // ---- Quizzes (MCQ) ----
    /** Creates a quiz document then writes each question into its subcollection. */
    public void createQuiz(final Quiz quiz, final WriteCallback cb) {
        db.collection(Constants.COL_QUIZZES).add(quiz)
                .addOnSuccessListener(ref -> {
                    final List<Question> questions = quiz.getQuestions();
                    if (questions == null || questions.isEmpty()) { cb.onSuccess(); return; }
                    com.google.firebase.firestore.WriteBatch batch = db.batch();
                    for (Question q : questions) {
                        batch.set(ref.collection(Constants.COL_QUESTIONS).document(), q);
                    }
                    batch.commit()
                            .addOnSuccessListener(x -> cb.onSuccess())
                            .addOnFailureListener(e -> cb.onError(e.getMessage()));
                })
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    public void deleteQuiz(String id, final WriteCallback cb) {
        db.collection(Constants.COL_QUIZZES).document(id).delete()
                .addOnSuccessListener(r -> cb.onSuccess())
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    // ---- Profile ----
    public void updateProfile(String uid, String name, String position, String photoUrl, final WriteCallback cb) {
        java.util.Map<String, Object> updates = new java.util.HashMap<>();
        updates.put("name", name);
        updates.put("position", position);
        if (photoUrl != null) updates.put("photoUrl", photoUrl);
        db.collection(Constants.COL_USERS).document(uid).update(updates)
                .addOnSuccessListener(r -> cb.onSuccess())
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }
}
