package com.ati.lms.data;

import com.ati.lms.model.Question;
import com.ati.lms.model.Quiz;
import com.ati.lms.model.QuizAttempt;
import com.ati.lms.util.Constants;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

/** Reads quizzes + questions and records quiz attempts. */
public class QuizRepository {

    public interface QuizzesCallback { void onLoaded(List<Quiz> quizzes); void onError(String msg); }
    public interface QuizCallback { void onLoaded(Quiz quiz); void onError(String msg); }
    public interface AttemptsCallback { void onLoaded(List<QuizAttempt> attempts); void onError(String msg); }
    public interface SaveCallback { void onSaved(); void onError(String msg); }

    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public void getQuizzesForModule(String moduleId, final QuizzesCallback cb) {
        db.collection(Constants.COL_QUIZZES).whereEqualTo("moduleId", moduleId).get()
                .addOnSuccessListener(snap -> {
                    List<Quiz> list = new ArrayList<>();
                    for (DocumentSnapshot d : snap.getDocuments()) {
                        Quiz q = d.toObject(Quiz.class);
                        if (q != null) { q.setId(d.getId()); list.add(q); }
                    }
                    cb.onLoaded(list);
                })
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    /** Load a quiz plus its questions subcollection. */
    public void getQuizWithQuestions(final String quizId, final QuizCallback cb) {
        db.collection(Constants.COL_QUIZZES).document(quizId).get()
                .addOnSuccessListener(doc -> {
                    final Quiz quiz = doc.toObject(Quiz.class);
                    if (quiz == null) { cb.onError("Quiz not found"); return; }
                    quiz.setId(doc.getId());
                    db.collection(Constants.COL_QUIZZES).document(quizId)
                            .collection(Constants.COL_QUESTIONS).get()
                            .addOnSuccessListener(qs -> {
                                List<Question> questions = new ArrayList<>();
                                for (DocumentSnapshot d : qs.getDocuments()) {
                                    Question question = d.toObject(Question.class);
                                    if (question != null) { question.setId(d.getId()); questions.add(question); }
                                }
                                quiz.setQuestions(questions);
                                cb.onLoaded(quiz);
                            })
                            .addOnFailureListener(e -> cb.onError(e.getMessage()));
                })
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    public void saveAttempt(QuizAttempt attempt, final SaveCallback cb) {
        db.collection(Constants.COL_QUIZ_ATTEMPTS).add(attempt)
                .addOnSuccessListener(ref -> cb.onSaved())
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    /** All attempts by a user - used to compute home progress from quiz marks. */
    public void getAttemptsForUser(String uid, final AttemptsCallback cb) {
        db.collection(Constants.COL_QUIZ_ATTEMPTS).whereEqualTo("uid", uid).get()
                .addOnSuccessListener(snap -> {
                    List<QuizAttempt> list = new ArrayList<>();
                    for (DocumentSnapshot d : snap.getDocuments()) {
                        QuizAttempt a = d.toObject(QuizAttempt.class);
                        if (a != null) { a.setId(d.getId()); list.add(a); }
                    }
                    cb.onLoaded(list);
                })
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }
}
