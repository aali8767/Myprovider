package dev.final_group.khadamati.screens.client;

import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import dev.final_group.khadamati.AppDatabase;
import dev.final_group.khadamati.controllers.UserController;
import dev.final_group.khadamati.databinding.ActivityEditeProfileBinding;
import dev.final_group.khadamati.firestore.UserRepository;
import dev.final_group.khadamati.utils.SharedPreferencesUtils;

public class EditeProfileActivity extends AppCompatActivity {
    private ActivityEditeProfileBinding binding;
    private ActivityResultLauncher<String> pickProfileImageLauncher;
    private Uri profileImageUri;
    private UserController userController;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEditeProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        AppDatabase db = AppDatabase.getInstance(this);
        userController = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @Override
            public <T extends ViewModel> T create(Class<T> modelClass) {
                return (T) new UserController(new UserRepository(db));
            }
        }).get(UserController.class);

        userId = SharedPreferencesUtils.getUserId(this);

        loadUserData();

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

        binding.btnEdit.setOnClickListener(v -> handleSave());
    }

    private void loadUserData() {
        if (userId != null) {
            userController.getById(userId).observe(this, user -> {
                if (user != null) {
                    binding.edFullName.setText(user.name);
                    binding.edPhone.setText(user.phone);
                    if (user.profileImageUri != null) {
                        Glide.with(this)
                                .load(user.profileImageUri)
                                .into(binding.ivUserImage);
                        profileImageUri = Uri.parse(user.profileImageUri);
                    }
                }
            });
        } else {
            Toast.makeText(this, "لم يتم العثور على معرف المستخدم", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleSave() {
        String name = binding.edFullName.getText().toString().trim();
        String phone = binding.edPhone.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            binding.edFullName.setError("الاسم مطلوب");
            return;
        }

        if (TextUtils.isEmpty(phone)) {
            binding.edPhone.setError("رقم الهاتف مطلوب");
            return;
        }

        if (userId != null) {
            userController.getById(userId).observe(this, user -> {
                if (user != null) {
                    user.name = name;
                    user.phone = phone;
                    if (profileImageUri != null) {
                        user.profileImageUri = profileImageUri.toString();
                    }

                    userController.update(user);
                    Toast.makeText(this, "تم تحديث البيانات بنجاح", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        }
    }
}
