package com.ati.lms.ui.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.ati.lms.R;
import com.ati.lms.data.AuthRepository;
import com.ati.lms.model.User;
import com.ati.lms.util.Constants;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;

/** Register a student or lecturer. Students also pick course/year/semester. */
public class RegisterActivity extends AppCompatActivity {

    private final AuthRepository authRepo = new AuthRepository();
    private TextInputEditText etName, etEmail, etPassword;
    private MaterialAutoCompleteTextView acRole, acCourse, acYear, acSemester;
    private MaterialButton btnRegister;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        acRole = findViewById(R.id.acRole);
        acCourse = findViewById(R.id.acCourse);
        acYear = findViewById(R.id.acYear);
        acSemester = findViewById(R.id.acSemester);
        btnRegister = findViewById(R.id.btnRegister);

        acRole.setSimpleItems(new String[]{ Constants.ROLE_STUDENT, Constants.ROLE_LECTURER });
        acCourse.setSimpleItems(Constants.COURSES);
        acYear.setSimpleItems(Constants.YEARS);
        acSemester.setSimpleItems(Constants.SEMESTERS);

        btnRegister.setOnClickListener(v -> doRegister());
        findViewById(R.id.tvLogin).setOnClickListener(v -> finish());
    }

    private void doRegister() {
        String name = text(etName), email = text(etEmail), pass = text(etPassword), role = acRole.getText().toString();
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(pass) || TextUtils.isEmpty(role)) {
            toast("Fill all required fields");
            return;
        }
        User u = new User(null, name, email, role);
        if (Constants.ROLE_STUDENT.equals(role)) {
            u.setEnrolledCourse(acCourse.getText().toString());
            u.setEnrolledYear(acYear.getText().toString());
            u.setEnrolledSemester(acSemester.getText().toString());
        }
        btnRegister.setEnabled(false);
        authRepo.register(u, pass, new AuthRepository.AuthCallback() {
            @Override public void onSuccess(User user) {
                toast("Account created. Please login.");
                finish();
            }
            @Override public void onError(String message) { btnRegister.setEnabled(true); toast(message); }
        });
    }

    private String text(TextInputEditText e) { return e.getText() == null ? "" : e.getText().toString().trim(); }
    private void toast(String m) { Toast.makeText(this, m, Toast.LENGTH_SHORT).show(); }
}
