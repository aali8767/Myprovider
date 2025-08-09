package dev.final_group.khadamati.screens.auth;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import dev.final_group.khadamati.AppDatabase;
import dev.final_group.khadamati.Entityes.User;
import dev.final_group.khadamati.R;
import dev.final_group.khadamati.controllers.UserController;
import dev.final_group.khadamati.databinding.FragmentClientRegisterBinding;

import dev.final_group.khadamati.firestore.UserRepository;
import dev.final_group.khadamati.screens.client.home.HomeClientActivity;
import dev.final_group.khadamati.utils.SharedPreferencesUtils;

import java.util.Objects;

public class ClientRegisterFragment extends Fragment {
    private FragmentClientRegisterBinding binding;

    private Uri idImageUri = null;
    private Uri prfileImageUri = null;

    String fullName, phoneNumber, password, confirmPassword;

    private ActivityResultLauncher<String> pickProfileImageLauncher;
    private ActivityResultLauncher<Intent> pickIdImageLauncher;

    private UserController userController;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentClientRegisterBinding.inflate(inflater, container, false);

        // تهيئة ViewModel مع UserController و UserRepository
            userController = new ViewModelProvider(
                    this,
                    new ViewModelProvider.Factory() {
                        @NonNull
                        @Override
                        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                            AppDatabase db = AppDatabase.getInstance(requireContext());
                            return (T) new UserController(new UserRepository(db));
                        }
                    }
            ).get(UserController.class);

        binding.btnAddIdImage.setOnClickListener(v -> pickIdImage());
        binding.signUpBt.setOnClickListener(v -> registerClient());

        requireActivity().findViewById(R.id.cardAddImage)
                .setOnClickListener(view -> pickProfileImageLauncher.launch("image/*"));

        pickProfileImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(), uri -> {
                    if (uri != null) {
                        ((ImageView) requireActivity().findViewById(R.id.ivUserImage)).setImageURI(uri);
                        prfileImageUri = uri;
                    }
                });

        pickIdImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        idImageUri = result.getData().getData();
                        binding.btnAddIdImage.setText("تم اختيار صورة الهوية");
                    }
                }
        );

        return binding.getRoot();
    }

    private void pickIdImage() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        pickIdImageLauncher.launch(intent);
    }

    private void registerClient() {
        fullName = Objects.requireNonNull(binding.NameET.getText()).toString().trim();
        phoneNumber = Objects.requireNonNull(binding.PhoneET.getText()).toString().trim();
        password = Objects.requireNonNull(binding.PasswordET.getText()).toString().trim();
        confirmPassword = Objects.requireNonNull(binding.ConfirmePasswordET.getText()).toString().trim();

        if (!validateInputs(fullName, phoneNumber, password, confirmPassword)) return;

        int randomNumber = (int)(Math.random() * 900) + 100;
        String id = phoneNumber + "_" + randomNumber;


        SharedPreferencesUtils.clearLoginCredentials(requireContext());

        SharedPreferencesUtils.saveUserId(requireContext(), id);

        SharedPreferencesUtils.saveLoginCredentials(requireContext(), phoneNumber, password);

        User user = new User(
                id,
                fullName,
                phoneNumber,
                prfileImageUri!= null ? prfileImageUri.toString() : null,
                password,
                prfileImageUri != null ? prfileImageUri.toString() : null,
                idImageUri != null ? idImageUri.toString() : null
                ,"client"
        );



        userController.insert(user);
        Log.d("TAG", "inserted ");

        navigateToHome();
    }

    private boolean validateInputs(String fullName, String phone, String password, String confirmPassword) {

        if (fullName.isEmpty()) {
            binding.NameET.setError("الرجاء إدخال الاسم الكامل");
            return false;
        }
        if (!fullName.matches("^[\\p{L} .'-]{2,}$")) {
            binding.NameET.setError("الاسم غير صالح، يرجى إدخال اسم صحيح بدون أرقام");
            return false;
        }

        if (phone.isEmpty()) {
            binding.PhoneET.setError("الرجاء إدخال رقم الهاتف");
            return false;
        }
        if (!phone.matches("^05\\d{8}$")) {
            binding.PhoneET.setError("رقم الهاتف غير صالح، يجب أن يبدأ بـ 05 وطوله 10 أرقام");
            return false;
        }

        if (password.isEmpty()) {
            binding.PasswordET.setError("الرجاء إدخال كلمة المرور");
            return false;
        }
        if (password.length() < 6 || !password.matches(".*[A-Z].*") ||
                !password.matches(".*[a-z].*") || !password.matches(".*\\d.*")) {
            binding.PasswordET.setError("كلمة المرور يجب أن تكون 6 أحرف على الأقل وتحتوي على حرف كبير وصغير ورقم");
            return false;
        }

        if (!password.equals(confirmPassword)) {
            binding.ConfirmePasswordET.setError("كلمة المرور غير متطابقة");
            return false;
        }
        return true;
    }


    private void showToast(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }

    private void navigateToHome() {
        Intent intent = new Intent(requireContext(), HomeClientActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }
}
