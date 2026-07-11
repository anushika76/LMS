package com.ati.lms.ui.student;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ati.lms.R;
import com.ati.lms.adapter.NoteAdapter;
import com.ati.lms.adapter.PastPaperAdapter;
import com.ati.lms.adapter.QuizAdapter;
import com.ati.lms.data.QuizRepository;
import com.ati.lms.data.ResourceRepository;
import com.ati.lms.model.Note;
import com.ati.lms.model.PastPaper;
import com.ati.lms.model.Quiz;
import com.ati.lms.util.FileDownloader;

import com.google.android.material.tabs.TabLayout;

import java.util.List;

/** Module detail with Notes / Past Papers / Quizzes tabs. */
public class ModuleDetailFragment extends Fragment {

    private static final String ARG_MODULE_ID = "moduleId";
    private static final String ARG_TITLE = "title";

    private String moduleId, title;
    private RecyclerView rv;

    private final ResourceRepository resourceRepo = new ResourceRepository();
    private final QuizRepository quizRepo = new QuizRepository();

    public static ModuleDetailFragment newInstance(String moduleId, String title) {
        ModuleDetailFragment f = new ModuleDetailFragment();
        Bundle b = new Bundle();
        b.putString(ARG_MODULE_ID, moduleId);
        b.putString(ARG_TITLE, title);
        f.setArguments(b);
        return f;
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup c, @Nullable Bundle s) {
        return inflater.inflate(R.layout.fragment_module_detail, c, false);
    }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle s) {
        Bundle a = getArguments();
        if (a != null) { moduleId = a.getString(ARG_MODULE_ID); title = a.getString(ARG_TITLE); }
        ((android.widget.TextView) view.findViewById(R.id.tvHeader)).setText(title);
        rv = view.findViewById(R.id.rvList);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));

        TabLayout tabs = view.findViewById(R.id.tabs);
        tabs.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(TabLayout.Tab tab) { loadTab(tab.getPosition()); }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
        loadTab(0); // Notes by default
    }

    private void loadTab(int position) {
        switch (position) {
            case 0: loadNotes(); break;
            case 1: loadPastPapers(); break;
            default: loadQuizzes(); break;
        }
    }

    private void loadNotes() {
        resourceRepo.getNotes(moduleId, new ResourceRepository.NotesCallback() {
            @Override public void onLoaded(List<Note> notes) {
                rv.setAdapter(new NoteAdapter(notes, note ->
                        FileDownloader.download(requireContext(), note.getFileUrl(), safeName(note.getTitle(), note.getFileType()))));
            }
            @Override public void onError(String msg) { toast(msg); }
        });
    }

    private void loadPastPapers() {
        resourceRepo.getPastPapers(moduleId, new ResourceRepository.PastPapersCallback() {
            @Override public void onLoaded(List<PastPaper> papers) {
                rv.setAdapter(new PastPaperAdapter(papers, paper ->
                        FileDownloader.download(requireContext(), paper.getFileUrl(), safeName(paper.getTitle(), paper.getFileType()))));
            }
            @Override public void onError(String msg) { toast(msg); }
        });
    }

    private void loadQuizzes() {
        quizRepo.getQuizzesForModule(moduleId, new QuizRepository.QuizzesCallback() {
            @Override public void onLoaded(List<Quiz> quizzes) {
                rv.setAdapter(new QuizAdapter(quizzes, ModuleDetailFragment.this::openQuiz));
            }
            @Override public void onError(String msg) { toast(msg); }
        });
    }

    private void openQuiz(Quiz quiz) {
        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, QuizFragment.newInstance(quiz.getId(), moduleId))
                .addToBackStack(null).commit();
    }

    private String safeName(String title, String type) {
        String base = title == null ? "file" : title.replaceAll("[^a-zA-Z0-9-_ ]", "_");
        return base + "." + (type == null ? "pdf" : type);
    }

    private void toast(String m) { if (getContext() != null) Toast.makeText(getContext(), m, Toast.LENGTH_SHORT).show(); }
}
