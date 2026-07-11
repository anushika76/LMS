package com.ati.lms.ui.lecturer;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.ati.lms.R;
import com.ati.lms.data.AuthRepository;
import com.ati.lms.data.LecturerRepository;
import com.ati.lms.model.User;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

/** Lecturer home: profile picture, name, position, email + inline edit. */
public class LecturerHomeFragment extends Fragment {

    private static final String ARG_UID = "uid";
    private String uid;

    private final AuthRepository authRepo = new AuthRepository();
    private final LecturerRepository lecturerRepo = new LecturerRepository();
    private User user;

    private ImageView ivPhoto;
    private TextView tvName, tvEmail, tvPosition;

    public static LecturerHomeFragment newInstance(String uid) {
        LecturerHomeFragment f = new LecturerHomeFragment();
        Bundle b = new Bundle();
        b.putString(ARG_UID, uid);
        f.setArguments(b);
        return f;
    }

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup c, @Nullable Bundle s) {
        return inflater.inflate(R.layout.fragment_lecturer_home, c, false);
    }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle s) {
        if (getArguments() != null) uid = getArguments().getString(ARG_UID);
        ivPhoto = view.findViewById(R.id.ivPhoto);
        tvName = view.findViewById(R.id.tvName);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvPosition = view.findViewById(R.id.tvPosition);
        view.findViewById(R.id.btnEdit).setOnClickListener(v -> showEditDialog());
        load();
    }

    private void load() {
        if (uid == null) return;
        authRepo.loadProfile(uid, new AuthRepository.AuthCallback() {
            @Override public void onSuccess(User u) { user = u; bind(); }
            @Override public void onError(String message) { toast(message); }
        });
    }

    private void bind() {
        tvName.setText(user.getName());
        tvEmail.setText(user.getEmail());
        tvPosition.setText(user.getPosition() == null ? "Lecturer" : user.getPosition());
        if (!TextUtils.isEmpty(user.getPhotoUrl()) && getContext() != null) {
            Glide.with(this).load(user.getPhotoUrl()).circleCrop().placeholder(R.drawable.ic_person).into(ivPhoto);
        }
    }

    /** Edit name, position and profile image (image via URL link - no Storage). */
    private void showEditDialog() {
        if (user == null) return;
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_edit_profile, null);
        TextInputEditText etName = dialogView.findViewById(R.id.etName);
        TextInputEditText etPosition = dialogView.findViewById(R.id.etPosition);
        TextInputEditText etPhoto = dialogView.findViewById(R.id.etPhotoUrl);
        etName.setText(user.getName());
        etPosition.setText(user.getPosition());
        etPhoto.setText(user.getPhotoUrl());

        new android.app.AlertDialog.Builder(requireContext())
                .setTitle(R.string.edit_profile)
                .setView(dialogView)
                .setPositiveButton(R.string.save, (d, w) -> {
                    String name = str(etName), pos = str(etPosition), photo = str(etPhoto);
                    lecturerRepo.updateProfile(uid, name, pos, photo, new LecturerRepository.WriteCallback() {
                        @Override public void onSuccess() { toast("Profile updated"); load(); }
                        @Override public void onError(String msg) { toast(msg); }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private String str(TextInputEditText e) { return e.getText() == null ? "" : e.getText().toString().trim(); }
    private void toast(String m) { if (getContext() != null) Toast.makeText(getContext(), m, Toast.LENGTH_SHORT).show(); }
}
