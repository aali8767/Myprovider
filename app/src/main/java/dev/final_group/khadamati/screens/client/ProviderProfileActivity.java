package dev.final_group.khadamati.screens.client;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;

import dev.final_group.khadamati.AppDatabase;
import dev.final_group.khadamati.controllers.ProviderDetailsController;
import dev.final_group.khadamati.controllers.UserController;
import dev.final_group.khadamati.databinding.ActivityProviderProfileBinding;
import dev.final_group.khadamati.firestore.ProviderDetailsRepository;
import dev.final_group.khadamati.firestore.UserRepository;

public class ProviderProfileActivity extends AppCompatActivity {

    private ActivityProviderProfileBinding binding;
    private UserController userController;
    private ProviderDetailsController providerDetailsController;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProviderProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String providerId = getIntent().getStringExtra("provider_id");
        if (providerId == null) {
            Toast.makeText(this, "Provider ID not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        userController = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @NonNull
            @Override
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                AppDatabase db = AppDatabase.getInstance(getApplicationContext());
                return (T) new UserController(new UserRepository(db));
            }
        }).get(UserController.class);

        providerDetailsController = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @NonNull
            @Override
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                AppDatabase db = AppDatabase.getInstance(getApplicationContext());
                return (T) new ProviderDetailsController(new ProviderDetailsRepository(db));
            }
        }).get(ProviderDetailsController.class);

        observeProviderData(providerId);
    }

    private void observeProviderData(String providerId) {

        userController.getById(providerId).observe(this, user -> {
            if (user != null) {
                binding.providerNameTv.setText(user.name);
                binding.phoneTv.setText(user.phone);
                if (user.profileImageUri != null) {
                    Glide.with(this)
                            .load(user.profileImageUri)
                            .into(binding.profileImage);
                } else {
                    binding.profileImage.setImageResource(dev.final_group.khadamati.R.drawable.fake_image);
                }
            } else {
                Toast.makeText(this, "User data not found", Toast.LENGTH_SHORT).show();
            }
        });

        providerDetailsController.getById(providerId).observe(this, details -> {
            if (details != null) {
                binding.professionDescTv.setText(details.address);
            } else {
                binding.professionDescTv.setText("No address available");
            }
        });
    }
}
