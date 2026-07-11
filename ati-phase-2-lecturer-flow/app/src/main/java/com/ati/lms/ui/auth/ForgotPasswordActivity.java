package com.ati.lms.ui.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ati.lms.R;
import com.ati.lms.data.AuthRepository;
import com.ati.lms.model.User;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

/** Sends a Firebase password reset email. */
public class ForgotPasswordActivity extends AppCompatActivity {

    private final AuthRepository authRepo = new AuthRepository();
    private TextInputEditText etEmail;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);
        etEmail = findViewById(R.id.etEmail);
        MaterialButton btn = findViewById(R.id.btnReset);
        btn.setOnClickListener(v -> {
            String email = etEmail.getText() == null ? "" : etEmail.getText().toString().trim();
            if (TextUtils.isEmpty(email)) { toast("Enter your email"); return; }
            authRepo.sendPasswordReset(email, new AuthRepository.AuthCallback() {
                @Override public void onSuccess(User user) { toast("Reset email sent"); finish(); }
                @Override public void onError(String message) { toast(message); }
            });
        });
        findViewById(R.id.tvBack).setOnClickListener(v -> finish());
    }

    private void toast(String m) { Toast.makeText(this, m, Toast.LENGTH_SHORT).show(); }
}
