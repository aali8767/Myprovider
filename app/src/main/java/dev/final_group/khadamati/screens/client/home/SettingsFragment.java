package dev.final_group.khadamati.screens.client.home;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import dev.final_group.khadamati.AppDatabase;
import dev.final_group.khadamati.MainActivity;
import dev.final_group.khadamati.R;
import dev.final_group.khadamati.controllers.UserController;
import dev.final_group.khadamati.databinding.FragmentSettingsBinding;
import dev.final_group.khadamati.firestore.UserRepository;
import dev.final_group.khadamati.screens.client.BookMarksActivity;
import dev.final_group.khadamati.screens.client.EditeProfileActivity;
import dev.final_group.khadamati.utils.SharedPreferencesUtils;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private UserController userController;

    public SettingsFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // إعداد UserController
        AppDatabase db = AppDatabase.getInstance(requireContext());
        userController = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @NonNull
            @Override
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                return (T) new UserController(new UserRepository(db));
            }
        }).get(UserController.class);

        String userId = SharedPreferencesUtils.getUserId(requireContext());
        if (userId != null) {
            fetchUserData(userId);
        } else {
            Toast.makeText(requireContext(), "لم يتم العثور على معرف المستخدم المحفوظ.", Toast.LENGTH_SHORT).show();
        }


        setupClickListeners();
    }

    private void fetchUserData(String phone) {
        userController.getById(phone).observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                binding.tvName.setText(user.name != null ? user.name : "اسم غير متاح");
                binding.tvPhone.setText(user.phone != null ? user.phone : "هاتف غير متاح");
                if (user.profileImageUri != null) {
                    Glide.with(requireContext())
                            .load(user.profileImageUri)
                            .placeholder(R.drawable.image3)
                            .into(binding.profileImage);
                } else {
                    binding.profileImage.setImageResource(R.drawable.image3);
                }
            } else {
                Toast.makeText(requireContext(), "لم يتم العثور على بيانات المستخدم.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupClickListeners() {
        binding.btnLogout.setOnClickListener(view1 -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle("تأكيد تسجيل الخروج")
                    .setMessage("هل أنت متأكد أنك تريد تسجيل الخروج؟")
                    .setPositiveButton("نعم", (dialog, which) -> {

                        SharedPreferencesUtils.clearLoginCredentials(requireContext());


                        Intent intent = new Intent(requireContext(), MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                    })
                    .setNegativeButton("إلغاء", (dialog, which) -> dialog.dismiss())
                    .show();
        });


        binding.btnBookmarks.setOnClickListener(view1 -> {
            Intent intent = new Intent(requireContext(), BookMarksActivity.class);
            startActivity(intent);
        });

        binding.btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), EditeProfileActivity.class);
            startActivity(intent);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
