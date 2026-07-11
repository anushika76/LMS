package com.ati.lms.ui.student;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ati.lms.R;
import com.ati.lms.adapter.NoticeAdapter;
import com.ati.lms.data.NoticeRepository;
import com.ati.lms.data.QuizRepository;
import com.ati.lms.model.Notice;
import com.ati.lms.model.QuizAttempt;

import java.util.List;

/** Student home: greeting, quiz-based progress, notices and recent modules. */
public class StudentHomeFragment extends Fragment {

    private static final String ARG_NAME = "name";
    private static final String ARG_UID = "uid";

    private String name, uid;
    private ProgressBar progressBar;
    private TextView tvProgress, tvGreeting, tvNoNotices;
    private RecyclerView rvNotices;

    public static StudentHomeFragment newInstance(String name, String uid) {
        StudentHomeFragment f = new StudentHomeFragment();
        Bundle b = new Bundle();
        b.putString(ARG_NAME, name);
        b.putString(ARG_UID, uid);
        f.setArguments(b);
        return f;
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_student_home, container, false);
    }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        if (getArguments() != null) { name = getArguments().getString(ARG_NAME); uid = getArguments().getString(ARG_UID); }

        tvGreeting = view.findViewById(R.id.tvGreeting);
        progressBar = view.findViewById(R.id.progressBar);
        tvProgress = view.findViewById(R.id.tvProgressValue);
        tvNoNotices = view.findViewById(R.id.tvNoNotices);
        rvNotices = view.findViewById(R.id.rvNotices);
        rvNotices.setLayoutManager(new LinearLayoutManager(getContext()));

        tvGreeting.setText(getString(R.string.greeting, name == null ? "Student" : name));

        loadProgress();
        loadNotices();
    }

    /** Progress = average percentage across all quiz attempts. */
    private void loadProgress() {
        if (uid == null) return;
        new QuizRepository().getAttemptsForUser(uid, new QuizRepository.AttemptsCallback() {
            @Override public void onLoaded(List<QuizAttempt> attempts) {
                int pct = computePercent(attempts);
                progressBar.setProgress(pct);
                tvProgress.setText(pct + "%");
            }
            @Override public void onError(String msg) { tvProgress.setText("0%"); }
        });
    }

    private int computePercent(List<QuizAttempt> attempts) {
        if (attempts == null || attempts.isEmpty()) return 0;
        double sum = 0; int count = 0;
        for (QuizAttempt a : attempts) {
            if (a.getTotal() > 0) { sum += (a.getScore() * 100.0) / a.getTotal(); count++; }
        }
        return count == 0 ? 0 : (int) Math.round(sum / count);
    }

    private void loadNotices() {
        new NoticeRepository().getNotices(new NoticeRepository.NoticesCallback() {
            @Override public void onLoaded(List<Notice> notices) {
                if (notices.isEmpty()) { tvNoNotices.setVisibility(View.VISIBLE); return; }
                tvNoNotices.setVisibility(View.GONE);
                rvNotices.setAdapter(new NoticeAdapter(notices));
            }
            @Override public void onError(String msg) { tvNoNotices.setVisibility(View.VISIBLE); }
        });
    }
}
