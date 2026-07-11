package com.ati.lms.ui.student;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ati.lms.R;
import com.ati.lms.data.AuthRepository;
import com.ati.lms.data.QuizRepository;
import com.ati.lms.model.Question;
import com.ati.lms.model.Quiz;
import com.ati.lms.model.QuizAttempt;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

/** Renders an MCQ quiz, auto-calculates the score on submit and saves the attempt. */
public class QuizFragment extends Fragment {

    private static final String ARG_QUIZ_ID = "quizId";
    private static final String ARG_MODULE_ID = "moduleId";

    private String quizId, moduleId;
    private LinearLayout questionsContainer;
    private TextView tvTitle, tvResult;
    private MaterialButton btnSubmit;

    private final QuizRepository quizRepo = new QuizRepository();
    private final AuthRepository authRepo = new AuthRepository();
    private final List<RadioGroup> answerGroups = new ArrayList<>();
    private Quiz quiz;

    public static QuizFragment newInstance(String quizId, String moduleId) {
        QuizFragment f = new QuizFragment();
        Bundle b = new Bundle();
        b.putString(ARG_QUIZ_ID, quizId);
        b.putString(ARG_MODULE_ID, moduleId);
        f.setArguments(b);
        return f;
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup c, @Nullable Bundle s) {
        return inflater.inflate(R.layout.fragment_quiz, c, false);
    }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle s) {
        Bundle a = getArguments();
        if (a != null) { quizId = a.getString(ARG_QUIZ_ID); moduleId = a.getString(ARG_MODULE_ID); }
        tvTitle = view.findViewById(R.id.tvTitle);
        tvResult = view.findViewById(R.id.tvResult);
        questionsContainer = view.findViewById(R.id.questionsContainer);
        btnSubmit = view.findViewById(R.id.btnSubmit);
        btnSubmit.setOnClickListener(v -> submit());
        loadQuiz();
    }

    private void loadQuiz() {
        quizRepo.getQuizWithQuestions(quizId, new QuizRepository.QuizCallback() {
            @Override public void onLoaded(Quiz q) { quiz = q; render(); }
            @Override public void onError(String msg) { toast(msg); }
        });
    }

    private void render() {
        tvTitle.setText(quiz.getTitle());
        LayoutInflater inflater = LayoutInflater.from(getContext());
        for (Question question : quiz.getQuestions()) {
            View card = inflater.inflate(R.layout.item_question, questionsContainer, false);
            ((TextView) card.findViewById(R.id.tvQuestion)).setText(question.getText());
            RadioGroup group = card.findViewById(R.id.rgOptions);
            for (int i = 0; i < question.getOptions().size(); i++) {
                RadioButton rb = new RadioButton(getContext());
                rb.setId(i);
                rb.setText(question.getOptions().get(i));
                group.addView(rb);
            }
            answerGroups.add(group);
            questionsContainer.addView(card);
        }
    }

    /** Auto score: +1 for each question whose selected option index == correctIndex. */
    private void submit() {
        if (quiz == null) return;
        int score = 0;
        int total = quiz.getQuestions().size();
        for (int i = 0; i < total; i++) {
            int selected = answerGroups.get(i).getCheckedRadioButtonId();
            if (selected == quiz.getQuestions().get(i).getCorrectIndex()) score++;
        }
        tvResult.setVisibility(View.VISIBLE);
        tvResult.setText("Your score: " + score + " / " + total);
        btnSubmit.setEnabled(false);

        String uid = authRepo.currentUser() != null ? authRepo.currentUser().getUid() : null;
        if (uid == null) return;
        QuizAttempt attempt = new QuizAttempt(uid, quizId, moduleId, score, total, System.currentTimeMillis());
        quizRepo.saveAttempt(attempt, new QuizRepository.SaveCallback() {
            @Override public void onSaved() { toast("Attempt saved"); }
            @Override public void onError(String msg) { toast(msg); }
        });
    }

    private void toast(String m) { if (getContext() != null) Toast.makeText(getContext(), m, Toast.LENGTH_SHORT).show(); }
}
