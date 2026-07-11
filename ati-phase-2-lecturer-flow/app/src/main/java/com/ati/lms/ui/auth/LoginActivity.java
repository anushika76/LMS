package com.ati.lms.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ati.lms.R;
import com.ati.lms.data.AuthRepository;
import com.ati.lms.model.User;
import com.ati.lms.ui.student.StudentMainActivity;
import com.ati.lms.util.Constants;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

/** Email/password login. Routes to the correct home based on the user's role. */
public class LoginActivity extends AppCompatActivity {

    private final AuthRepository authRepo = new AuthRepository();
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> doLogin());
        findViewById(R.id.tvRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
        findViewById(R.id.tvForgot).setOnClickListener(v ->
                startActivity(new Intent(this, ForgotPasswordActivity.class)));
    }

    @Override protected void onStart() {
        super.onStart();
        // Auto-login if a session already exists.
        if (authRepo.currentUser() != null) {
            authRepo.loadProfile(authRepo.currentUser().getUid(), new AuthRepository.AuthCallback() {
                @Override public void onSuccess(User user) { route(user); }
                @Override public void onError(String message) { /* stay on login */ }
            });
        }
    }

    private void doLogin() {
        String email = text(etEmail), pass = text(etPassword);
        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(pass)) {
            toast("Enter email and password");
            return;
        }
        btnLogin.setEnabled(false);
        authRepo.login(email, pass, new AuthRepository.AuthCallback() {
            @Override public void onSuccess(User user) { btnLogin.setEnabled(true); route(user); }
            @Override public void onError(String message) { btnLogin.setEnabled(true); toast(message); }
        });
    }

    private void route(User user) {
        Intent i;
        if (Constants.ROLE_LECTURER.equals(user.getRole())) {
            i = new Intent(this, com.ati.lms.ui.lecturer.LecturerMainActivity.class);
        } else {
            i = new Intent(this, StudentMainActivity.class);
        }
        i.putExtra("name", user.getName());
        i.putExtra("uid", user.getUid());
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(i);
        finish();
    }

    private String text(TextInputEditText e) { return e.getText() == null ? "" : e.getText().toString().trim(); }
    private void toast(String m) { Toast.makeText(this, m, Toast.LENGTH_SHORT).show(); }
}
