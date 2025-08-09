package dev.final_group.khadamati.screens.auth;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import dev.final_group.khadamati.AppDatabase;
import dev.final_group.khadamati.Entityes.ProviderDetails;
import dev.final_group.khadamati.Entityes.User;
import dev.final_group.khadamati.controllers.ProviderDetailsController;
import dev.final_group.khadamati.controllers.UserController;
import dev.final_group.khadamati.databinding.FragmentProviderRegisterBinding;
import dev.final_group.khadamati.utils.SharedPreferencesUtils;

import java.util.Objects;

import dev.final_group.khadamati.firestore.ProviderDetailsRepository;
import dev.final_group.khadamati.firestore.UserRepository;
import dev.final_group.khadamati.screens.service_provider.home.HomeServiceProviderActivity;

public class ProviderRegisterFragment extends Fragment {

    private FragmentProviderRegisterBinding binding;
    private Uri idCardImageUri = null;

    private UserController userController;
    private ProviderDetailsController providerDetailsController;

    private ActivityResultLauncher<Intent> pickIdImageLauncher;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProviderRegisterBinding.inflate(inflater, container, false);

        AppDatabase db = AppDatabase.getInstance(requireContext());

        userController = new ViewModelProvider(
                this,
                new ViewModelProvider.Factory() {
                    @NonNull
                    @Override
                    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                        return (T) new UserController(new UserRepository(db));
                    }
                }
        ).get(UserController.class);

        providerDetailsController = new ViewModelProvider(
                this,
                new ViewModelProvider.Factory() {
                    @NonNull
                    @Override
                    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                        return (T) new ProviderDetailsController(new ProviderDetailsRepository(db));
                    }
                }
        ).get(ProviderDetailsController.class);

        binding.btnAddIdImage.setOnClickListener(v -> pickIdImage());
        binding.signUpBt.setOnClickListener(v -> registerProvider());

        pickIdImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        idCardImageUri = result.getData().getData();
                        binding.btnAddIdImage.setText("ID Card Image Selected");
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

    private void registerProvider() {
        String name = Objects.requireNonNull(binding.NameET.getText()).toString().trim();
        String phone = Objects.requireNonNull(binding.PhoneET.getText()).toString().trim();
        String password = Objects.requireNonNull(binding.PasswordET.getText()).toString().trim();
        String confirmPassword = Objects.requireNonNull(binding.ConfirmPasswordET.getText()).toString().trim();
        String nationalId = Objects.requireNonNull(binding.NationalIDET.getText()).toString().trim();
        String address = Objects.requireNonNull(binding.AddressET.getText()).toString().trim();

        if (!validateInputs(name, phone, password, confirmPassword, nationalId, address)) return;

        int randomNumber = (int)(Math.random() * 900) + 100;
        String id = phone + "_" + randomNumber;
        SharedPreferencesUtils.clearLoginCredentials(requireContext());

            SharedPreferencesUtils.saveLoginCredentials(requireContext(), phone, password);

        SharedPreferencesUtils.saveUserId(requireContext(), id);


        User user = new User(
                id,
                name,
                phone,
                "null",
                password,
                null,
                idCardImageUri != null ? idCardImageUri.toString() : null
                        ,"provider"
        );

        ProviderDetails providerDetails = new ProviderDetails(
                id,
                nationalId,
                idCardImageUri != null ? idCardImageUri.toString() : null,
                address
        );

        userController.insert(user);
        providerDetailsController.insert(providerDetails);

        Toast.makeText(requireContext(), "Registration successful", Toast.LENGTH_SHORT).show();

        navigateToHome();
    }

    private boolean validateInputs(String name, String phone, String password, String confirmPassword,
                                   String nationalId, String address) {
        if (name.isEmpty()) {
            binding.NameET.setError("يرجى إدخال الاسم الكامل");
            return false;
        }
        if (!name.matches("^[\\p{L} .'-]{2,}$")) {
            binding.NameET.setError("الاسم غير صالح، يرجى إدخال اسم صحيح بدون أرقام");
            return false;
        }

        if (phone.isEmpty()) {
            binding.PhoneET.setError("يرجى إدخال رقم الهاتف");
            return false;
        }
        if (!phone.matches("^05\\d{8}$")) {
            binding.PhoneET.setError("رقم الهاتف غير صالح، يجب أن يبدأ بـ 05 وطوله 10 أرقام");
            return false;
        }

        if (password.isEmpty()) {
            binding.PasswordET.setError("يرجى إدخال كلمة المرور");
            return false;
        }
        if (password.length() < 6 || !password.matches(".*[A-Z].*") ||
                !password.matches(".*[a-z].*") || !password.matches(".*\\d.*")) {
            binding.PasswordET.setError("كلمة المرور يجب أن تكون 6 أحرف على الأقل وتحتوي على حرف كبير وصغير ورقم");
            return false;
        }

        if (!password.equals(confirmPassword)) {
            binding.ConfirmPasswordET.setError("كلمتا المرور غير متطابقتين");
            return false;
        }

        if (nationalId.isEmpty()) {
            binding.NationalIDET.setError("يرجى إدخال رقم الهوية");
            return false;
        }
        if (!nationalId.matches("^\\d{9,10}$")) {
            binding.NationalIDET.setError("رقم الهوية غير صالح، يجب أن يكون من 9 إلى 10 أرقام");
            return false;
        }

        if (address.isEmpty()) {
            binding.AddressET.setError("يرجى إدخال العنوان");
            return false;
        }

        return true;
    }


    private void navigateToHome() {
        Intent intent = new Intent(requireContext(), HomeServiceProviderActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }
}
