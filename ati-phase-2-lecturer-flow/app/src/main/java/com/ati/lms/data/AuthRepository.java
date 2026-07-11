package com.ati.lms.data;

import androidx.annotation.NonNull;

import com.ati.lms.model.User;
import com.ati.lms.util.Constants;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

/** Wraps Firebase Authentication and the user profile document in Firestore. */
public class AuthRepository {

    public interface AuthCallback {
        void onSuccess(User user);
        void onError(String message);
    }

    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public FirebaseUser currentUser() {
        return auth.getCurrentUser();
    }

    public void logout() {
        auth.signOut();
    }

    /** Register a new account then store its profile document. */
    public void register(final User profile, String password, final AuthCallback cb) {
        auth.createUserWithEmailAndPassword(profile.getEmail(), password)
                .addOnCompleteListener(new com.google.android.gms.tasks.OnCompleteListener<AuthResult>() {
                    @Override public void onComplete(@NonNull Task<AuthResult> task) {
                        if (!task.isSuccessful() || task.getResult().getUser() == null) {
                            cb.onError(task.getException() != null ? task.getException().getMessage() : "Registration failed");
                            return;
                        }
                        String uid = task.getResult().getUser().getUid();
                        profile.setUid(uid);
                        db.collection(Constants.COL_USERS).document(uid).set(profile)
                                .addOnSuccessListener(unused -> cb.onSuccess(profile))
                                .addOnFailureListener(e -> cb.onError(e.getMessage()));
                    }
                });
    }

    /** Sign in then load the profile document to determine the role. */
    public void login(String email, String password, final AuthCallback cb) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(new com.google.android.gms.tasks.OnCompleteListener<AuthResult>() {
                    @Override public void onComplete(@NonNull Task<AuthResult> task) {
                        if (!task.isSuccessful() || task.getResult().getUser() == null) {
                            cb.onError(task.getException() != null ? task.getException().getMessage() : "Login failed");
                            return;
                        }
                        loadProfile(task.getResult().getUser().getUid(), cb);
                    }
                });
    }

    public void loadProfile(String uid, final AuthCallback cb) {
        db.collection(Constants.COL_USERS).document(uid).get()
                .addOnSuccessListener(snap -> {
                    User user = snap.toObject(User.class);
                    if (user == null) { cb.onError("Profile not found"); return; }
                    cb.onSuccess(user);
                })
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    public void sendPasswordReset(String email, final AuthCallback cb) {
        auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(unused -> cb.onSuccess(null))
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }
}
