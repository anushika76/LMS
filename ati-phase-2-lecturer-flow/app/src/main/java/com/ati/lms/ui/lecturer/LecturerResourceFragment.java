package com.ati.lms.ui.lecturer;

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
import com.ati.lms.adapter.SimpleListAdapter;
import com.ati.lms.data.LecturerRepository;
import com.ati.lms.data.QuizRepository;
import com.ati.lms.data.ResourceRepository;
import com.ati.lms.model.Note;
import com.ati.lms.model.PastPaper;
import com.ati.lms.model.Question;
import com.ati.lms.model.Quiz;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Lecturer resource management for one module. Lets a lecturer add notes / past papers
 * (as URL links) and create simple MCQ quizzes. Existing notes/papers can be viewed and deleted.
 */
public class LecturerResourceFragment extends Fragment {

    private static final String ARG_MODULE_ID = "moduleId";
    private static final String ARG_TITLE = "title";
    private String moduleId, title;

    private final ResourceRepository resourceRepo = new ResourceRepository();
    private final QuizRepository quizRepo = new QuizRepository();
    private final LecturerRepository repo = new LecturerRepository();
    private RecyclerView rv;
    private int currentTab = 0; // 0 notes, 1 papers, 2 quizzes

    public static LecturerResourceFragment newInstance(String moduleId, String title) {
        LecturerResourceFragment f = new LecturerResourceFragment();
        Bundle b = new Bundle();
        b.putString(ARG_MODULE_ID, moduleId);
        b.putString(ARG_TITLE, title);
        f.setArguments(b);
        return f;
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup c, @Nullable Bundle s) {
        return inflater.inflate(R.layout.fragment_lecturer_resources, c, false);
    }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle s) {
        Bundle a = getArguments();
        if (a != null) { moduleId = a.getString(ARG_MODULE_ID); title = a.getString(ARG_TITLE); }
        ((android.widget.TextView) view.findViewById(R.id.tvHeader)).setText(title);
        rv = view.findViewById(R.id.rvList);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));

        com.google.android.material.tabs.TabLayout tabs = view.findViewById(R.id.tabs);
        tabs.addOnTabSelectedListener(new com.google.android.material.tabs.TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(com.google.android.material.tabs.TabLayout.Tab tab) { currentTab = tab.getPosition(); refresh(); }
            @Override public void onTabUnselected(com.google.android.material.tabs.TabLayout.Tab tab) {}
            @Override public void onTabReselected(com.google.android.material.tabs.TabLayout.Tab tab) {}
        });

        ((MaterialButton) view.findViewById(R.id.btnAdd)).setOnClickListener(v -> onAdd());
        refresh();
    }

    private void refresh() {
        switch (currentTab) {
            case 0: loadNotes(); break;
            case 1: loadPapers(); break;
            default: loadQuizzes(); break;
        }
    }

    private void loadNotes() {
        resourceRepo.getNotes(moduleId, new ResourceRepository.NotesCallback() {
            @Override public void onLoaded(List<Note> notes) {
                final List<Note> list = notes;
                List<String> titles = new ArrayList<>();
                for (Note n : list) titles.add(n.getTitle());
                rv.setAdapter(new SimpleListAdapter(titles, (pos, value) -> confirmDelete("note", list.get(pos).getId())));
            }
            @Override public void onError(String msg) { toast(msg); }
        });
    }

    private void loadPapers() {
        resourceRepo.getPastPapers(moduleId, new ResourceRepository.PastPapersCallback() {
            @Override public void onLoaded(List<PastPaper> papers) {
                final List<PastPaper> list = papers;
                List<String> titles = new ArrayList<>();
                for (PastPaper p : list) titles.add(p.getTitle());
                rv.setAdapter(new SimpleListAdapter(titles, (pos, value) -> confirmDelete("paper", list.get(pos).getId())));
            }
            @Override public void onError(String msg) { toast(msg); }
        });
    }

    private void loadQuizzes() {
        quizRepo.getQuizzesForModule(moduleId, new QuizRepository.QuizzesCallback() {
            @Override public void onLoaded(List<Quiz> quizzes) {
                final List<Quiz> list = quizzes;
                List<String> titles = new ArrayList<>();
                for (Quiz q : list) titles.add(q.getTitle());
                rv.setAdapter(new SimpleListAdapter(titles, (pos, value) -> confirmDelete("quiz", list.get(pos).getId())));
            }
            @Override public void onError(String msg) { toast(msg); }
        });
    }

    private void onAdd() {
        if (currentTab == 0) addFileDialog(true);
        else if (currentTab == 1) addFileDialog(false);
        else addQuizDialog();
    }

    /** Add a note (isNote) or past paper via title + URL link. */
    private void addFileDialog(final boolean isNote) {
        View v = LayoutInflater.from(getContext()).inflate(R.layout.dialog_resource, null);
        TextInputEditText etTitle = v.findViewById(R.id.etTitle);
        TextInputEditText etLink = v.findViewById(R.id.etLink);
        TextInputEditText etType = v.findViewById(R.id.etType);
        new android.app.AlertDialog.Builder(requireContext())
                .setTitle(isNote ? R.string.add_note : R.string.add_past_paper)
                .setView(v)
                .setPositiveButton(R.string.save, (d, w) -> {
                    if (isNote) {
                        Note n = new Note();
                        n.setModuleId(moduleId); n.setTitle(str(etTitle)); n.setFileUrl(str(etLink)); n.setFileType(str(etType));
                        repo.addNote(n, cb("Note added"));
                    } else {
                        PastPaper p = new PastPaper();
                        p.setModuleId(moduleId); p.setTitle(str(etTitle)); p.setFileUrl(str(etLink)); p.setFileType(str(etType));
                        repo.addPastPaper(p, cb("Past paper added"));
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /** Minimal MCQ builder: title + one question with 4 options and the correct index. */
    private void addQuizDialog() {
        View v = LayoutInflater.from(getContext()).inflate(R.layout.dialog_quiz, null);
        TextInputEditText etTitle = v.findViewById(R.id.etTitle);
        TextInputEditText etQuestion = v.findViewById(R.id.etQuestion);
        TextInputEditText etO1 = v.findViewById(R.id.etOption1);
        TextInputEditText etO2 = v.findViewById(R.id.etOption2);
        TextInputEditText etO3 = v.findViewById(R.id.etOption3);
        TextInputEditText etO4 = v.findViewById(R.id.etOption4);
        TextInputEditText etCorrect = v.findViewById(R.id.etCorrect);
        new android.app.AlertDialog.Builder(requireContext())
                .setTitle(R.string.add_quiz)
                .setView(v)
                .setPositiveButton(R.string.save, (d, w) -> {
                    Quiz quiz = new Quiz();
                    quiz.setModuleId(moduleId);
                    quiz.setTitle(str(etTitle));
                    Question q = new Question();
                    q.setText(str(etQuestion));
                    q.setOptions(new ArrayList<>(Arrays.asList(str(etO1), str(etO2), str(etO3), str(etO4))));
                    int correct = 0;
                    try { correct = Integer.parseInt(str(etCorrect)) - 1; } catch (Exception ignored) {}
                    if (correct < 0 || correct > 3) correct = 0;
                    q.setCorrectIndex(correct);
                    quiz.getQuestions().add(q);
                    repo.createQuiz(quiz, cb("Quiz created"));
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void confirmDelete(final String kind, final String id) {
        if (id == null) return;
        new android.app.AlertDialog.Builder(requireContext())
                .setTitle("Delete this " + kind + "?")
                .setPositiveButton(R.string.delete, (d, w) -> {
                    LecturerRepository.WriteCallback cb = cb("Deleted");
                    if ("note".equals(kind)) repo.deleteNote(id, cb);
                    else if ("paper".equals(kind)) repo.deletePastPaper(id, cb);
                    else repo.deleteQuiz(id, cb);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private LecturerRepository.WriteCallback cb(final String okMsg) {
        return new LecturerRepository.WriteCallback() {
            @Override public void onSuccess() { toast(okMsg); refresh(); }
            @Override public void onError(String msg) { toast(msg); }
        };
    }

    private String str(TextInputEditText e) { return e.getText() == null ? "" : e.getText().toString().trim(); }
    private void toast(String m) { if (getContext() != null) Toast.makeText(getContext(), m, Toast.LENGTH_SHORT).show(); }
}
