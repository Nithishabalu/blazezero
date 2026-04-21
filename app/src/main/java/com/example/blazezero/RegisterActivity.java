package com.example.blazezero;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.blazezero.models.User;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class RegisterActivity extends AppCompatActivity {

    private static final String TAG = "RegisterActivity";

    EditText etRegFullName;
    EditText etRegEmail;
    EditText etRegPassword;
    Button btnRegister;
    TextView tvLoginHere;
    TextView userRole, adminRole;

    FirebaseAuth mAuth;

    private String role = "rescue";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etRegFullName = findViewById(R.id.etRegFullName);
        etRegEmail = findViewById(R.id.etRegEmail);
        etRegPassword = findViewById(R.id.etRegPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvLoginHere = findViewById(R.id.loginTab);
        userRole = findViewById(R.id.userRole);
        adminRole = findViewById(R.id.adminRole);

        mAuth = FirebaseAuth.getInstance();

        btnRegister.setOnClickListener(view -> {
            createUser();
        });

        tvLoginHere.setOnClickListener(view -> {
            startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
        });

        userRole.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                role = "rescue";
                userRole.setBackgroundResource(R.drawable.login_tab_bg_selected);
                adminRole.setBackgroundResource(R.drawable.login_tab_bg_unselected);
            }
        });

        adminRole.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                role = "admin";
                adminRole.setBackgroundResource(R.drawable.login_tab_bg_selected);
                userRole.setBackgroundResource(R.drawable.login_tab_bg_unselected);
            }
        });
    }

    private void createUser() {
        String fullName = etRegFullName.getText().toString().trim();
        String email = etRegEmail.getText().toString().trim();
        String password = etRegPassword.getText().toString().trim();

        if (TextUtils.isEmpty(fullName)) {
            etRegFullName.setError("Full name cannot be empty");
            etRegFullName.requestFocus();
        } else if (TextUtils.isEmpty(email)) {
            etRegEmail.setError("Email cannot be empty");
            etRegEmail.requestFocus();
        } else if (TextUtils.isEmpty(password)) {
            etRegPassword.setError("Password cannot be empty");
            etRegPassword.requestFocus();
        } else if (password.length() < 6) {
            etRegPassword.setError("Password must be at least 6 characters");
            etRegPassword.requestFocus();
        } else {
            Log.d(TAG, "Attempting to create user: " + email);
            mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                @Override
                public void onComplete(@NonNull Task<AuthResult> task) {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = mAuth.getCurrentUser();
                        if (firebaseUser != null) {
                            String userId = firebaseUser.getUid();
                            User user = new User(fullName, role);

                            DatabaseReference dbRef;
                            if ("admin".equals(role)) {
                                dbRef = FirebaseDatabase.getInstance().getReference("Admins");
                            } else {
                                dbRef = FirebaseDatabase.getInstance().getReference("Users");
                            }

                            dbRef.child(userId).setValue(user).addOnCompleteListener(new OnCompleteListener<Void>() {
                                @Override
                                public void onComplete(@NonNull Task<Void> task) {
                                    if (task.isSuccessful()) {
                                        Toast.makeText(RegisterActivity.this, "User registered successfully", Toast.LENGTH_SHORT).show();
                                        startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                                        finish();
                                    } else {
                                        String error = task.getException() != null ? task.getException().getMessage() : "Database Write Failed";
                                        Log.e(TAG, "Database Error: " + error);
                                        Toast.makeText(RegisterActivity.this, "Database Error: " + error, Toast.LENGTH_LONG).show();
                                    }
                                }
                            });
                        }
                    } else {
                        String error = task.getException() != null ? task.getException().getMessage() : "Authentication Failed";
                        Log.e(TAG, "Auth Error: " + error);
                        Toast.makeText(RegisterActivity.this, "Registration Failed: " + error, Toast.LENGTH_LONG).show();
                    }
                }
            });
        }
    }
}
