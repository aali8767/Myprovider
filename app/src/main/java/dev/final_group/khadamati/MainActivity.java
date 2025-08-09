package dev.final_group.khadamati;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import dev.final_group.khadamati.databinding.ActivityMainBinding;
import dev.final_group.khadamati.Entityes.User;
import dev.final_group.khadamati.screens.auth.RegisterActivity;
import dev.final_group.khadamati.screens.client.home.HomeClientActivity;
import dev.final_group.khadamati.screens.service_provider.home.HomeServiceProviderActivity;
import dev.final_group.khadamati.utils.SharedPreferencesUtils;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Objects;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private AppDatabase db;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getInstance(this);
        checkRememberedLogin();
        binding.signUpTv.setOnClickListener(v ->
                startActivity(new Intent(getBaseContext(), RegisterActivity.class))
        );

        binding.signInBt.setOnClickListener(v -> loginUser());
    }

    private void loginUser() {
        String phone = Objects.requireNonNull(binding.etEmail.getText()).toString().trim();
        String password = Objects.requireNonNull(binding.passwordEt.getText()).toString().trim();

        if (!validateInputs(phone, password)) return;

        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        firestore.collection("users")
                .whereEqualTo("phone", phone)
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        User user = queryDocumentSnapshots.getDocuments().get(0).toObject(User.class);

                        if (user != null && user.password.equals(password)) {
                            boolean isServiceProvider = "provider".equals(user.userType);


                            SharedPreferencesUtils.saveUserId(this, user.id);

                            if (binding.rememberMeCheckBox.isChecked()) {

                                SharedPreferencesUtils.saveLoginCredentials(this, phone, password);
                            } else {

                                SharedPreferencesUtils.clearLoginCredentials(this); // حذف كلمة السر القديمة
                                SharedPreferencesUtils.savePhoneOnly(this, phone);
                            }


                            new Thread(() -> db.userDao().insert(user)).start();

                            Toast.makeText(MainActivity.this, "Login successful", Toast.LENGTH_SHORT).show();
                            navigateToHome(isServiceProvider);
                        } else {
                            Toast.makeText(MainActivity.this, "Incorrect password", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(MainActivity.this, "User not found", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(MainActivity.this, "Login failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }




    private boolean validateInputs(String phone, String password) {
        if (phone.isEmpty()) {
            binding.etEmail.setError("Please enter your phone number");
            return false;
        }
        if (password.isEmpty()) {
            binding.passwordEt.setError("Please enter your password");
            return false;
        }
        return true;
    }

    private void navigateToHome(boolean isServiceProvider) {
        Intent intent = new Intent(
                this,
                isServiceProvider ? HomeServiceProviderActivity.class : HomeClientActivity.class
        );
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
    private void checkRememberedLogin() {
        String savedPhone = SharedPreferencesUtils.getSavedPhone(this);
        String savedPassword = SharedPreferencesUtils.getSavedPassword(this);

        if (savedPhone != null && savedPassword != null) {
            new Thread(() -> {
                User user = db.userDao().getUserByPhone(savedPhone);

                if (user != null && user.password.equals(savedPassword)) {
                    boolean isServiceProvider = "provider".equals(user.userType);
                    runOnUiThread(() -> navigateToHome(isServiceProvider));
                }
            }).start();
        }
    }

}
