package dev.final_group.khadamati.screens.service_provider;

import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import dev.final_group.khadamati.AppDatabase;
import dev.final_group.khadamati.Entityes.ProviderDetails;
import dev.final_group.khadamati.controllers.ProviderDetailsController;
import dev.final_group.khadamati.controllers.UserController;
import dev.final_group.khadamati.databinding.ActivityEditProviderProfileBinding;

import dev.final_group.khadamati.firestore.ProviderDetailsRepository;
import dev.final_group.khadamati.firestore.UserRepository;
import dev.final_group.khadamati.utils.SharedPreferencesUtils;

public class EditProviderProfileActivity extends AppCompatActivity {

    private ActivityEditProviderProfileBinding binding;
    private ActivityResultLauncher<String> pickProfileImageLauncher;
    private Uri profileImageUri;

    private UserController userController;
    private ProviderDetailsController providerDetailsController;

    private String providerId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditProviderProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        AppDatabase db = AppDatabase.getInstance(this);
        userController = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @NonNull
            @Override
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                return (T) new UserController(new UserRepository(db));
            }
        }).get(UserController.class);

        providerDetailsController = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @NonNull
            @Override
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                return (T) new ProviderDetailsController(new ProviderDetailsRepository(db));
            }
        }).get(ProviderDetailsController.class);


        providerId = SharedPreferencesUtils.getUserId(this);


        pickProfileImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(), uri -> {
                    if (uri != null) {
                        binding.ivUserImage.setImageURI(uri);
                        profileImageUri = uri;
                    }
                });

        binding.cardAddEditImage.setOnClickListener(v ->
                pickProfileImageLauncher.launch("image/*")
        );


        binding.btnEdit.setOnClickListener(v -> {
            if (validateInputs()) {
                updateData();
            }
        });


        loadCurrentData();
    }

    private void loadCurrentData() {
        if (providerId != null) {
            userController.getById(providerId).observe(this, user -> {
                if (user != null) {
                    binding.edFullName.setText(user.name);
                    binding.edPhone.setText(user.phone);
                }
            });

            providerDetailsController.getById(providerId).observe(this, details -> {
                if (details != null) {
                    binding.etLocation.setText(details.address);
                }
            });
        }
    }

    private boolean validateInputs() {
        String fullName = binding.edFullName.getText().toString().trim();
        String phone = binding.edPhone.getText().toString().trim();
        String location = binding.etLocation.getText().toString().trim();

        if (TextUtils.isEmpty(fullName)) {
            binding.edFullName.setError("الاسم مطلوب");
            return false;
        }
        if (TextUtils.isEmpty(phone)) {
            binding.edPhone.setError("رقم الهاتف مطلوب");
            return false;
        }
        if (TextUtils.isEmpty(location)) {
            binding.etLocation.setError("الموقع مطلوب");
            return false;
        }
        return true;
    }

    private void updateData() {
        String fullName = binding.edFullName.getText().toString().trim();
        String phone = binding.edPhone.getText().toString().trim();
        String location = binding.etLocation.getText().toString().trim();

        if (providerId != null) {
            userController.getById(providerId).observe(this, user -> {
                if (user != null) {
                    user.name = fullName;
                    user.phone = phone;
                    if (profileImageUri != null) {
                        user.profileImageUri = profileImageUri.toString();
                    }
                    userController.update(user);

                    Toast.makeText(this, "تم تحديث البيانات بنجاح!", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "تعذر العثور على بيانات المستخدم", Toast.LENGTH_SHORT).show();
                }
            });

            providerDetailsController.getById(providerId).observe(this, details -> {
                if (details != null) {
                    details.address = location;
                    providerDetailsController.update(details);
                } else {

                    ProviderDetails newDetails = new ProviderDetails();
                    newDetails.user_id = providerId;
                    newDetails.address = location;
                    providerDetailsController.insert(newDetails);
                }
            });
        }
    }

}
