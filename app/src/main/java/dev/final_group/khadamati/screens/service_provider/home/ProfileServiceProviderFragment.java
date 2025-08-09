package dev.final_group.khadamati.screens.service_provider.home;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import dev.final_group.khadamati.AppDatabase;
import dev.final_group.khadamati.MainActivity;
import dev.final_group.khadamati.R;
import dev.final_group.khadamati.adapters.ServiceAdapter_PR;
import dev.final_group.khadamati.controllers.ProviderDetailsController;
import dev.final_group.khadamati.controllers.ServiceController;
import dev.final_group.khadamati.controllers.UserController;
import dev.final_group.khadamati.databinding.FragmentProfileServiceProviderBinding;
import dev.final_group.khadamati.firestore.ProviderDetailsRepository;
import dev.final_group.khadamati.firestore.ServiceRepository;
import dev.final_group.khadamati.firestore.UserRepository;
import dev.final_group.khadamati.screens.service_provider.EditProviderProfileActivity;
import dev.final_group.khadamati.utils.SharedPreferencesUtils;

public class ProfileServiceProviderFragment extends Fragment {

    private FragmentProfileServiceProviderBinding binding;
    private UserController userController;
    private ProviderDetailsController providerDetailsController;
    private ServiceController serviceController;
    private ServiceAdapter_PR serviceAdapter;
    private String providerId;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentProfileServiceProviderBinding.inflate(inflater, container, false);

        AppDatabase db = AppDatabase.getInstance(requireContext());

        // إنشاء Controllers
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

        serviceController = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @NonNull
            @Override
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                return (T) new ServiceController(new ServiceRepository(db));
            }
        }).get(ServiceController.class);

        providerId = SharedPreferencesUtils.getUserId(requireContext());
        if (providerId != null) {
            observeProviderData(providerId);
            observeProviderServices(providerId);
        } else {
            Toast.makeText(requireContext(), "User ID not found", Toast.LENGTH_SHORT).show();
        }

        setupClickListeners();


        serviceAdapter = new ServiceAdapter_PR();
        binding.servicesRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.servicesRecyclerView.setAdapter(serviceAdapter);

        return binding.getRoot();
    }

    private void observeProviderData(String providerId) {
        userController.getById(providerId).observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                binding.providerNameTv.setText(user.name);
                binding.phoneTv.setText(user.phone);
                if (user.profileImageUri != null) {
                    Glide.with(requireContext())
                            .load(user.profileImageUri)
                            .placeholder(R.drawable.fake_image)
                            .into(binding.profileImage);
                } else {
                    binding.profileImage.setImageResource(R.drawable.fake_image);
                }
            } else {
                Toast.makeText(requireContext(), "User data not found", Toast.LENGTH_SHORT).show();
            }
        });

        providerDetailsController.getById(providerId).observe(getViewLifecycleOwner(), details -> {
            if (details != null) {
                binding.professionDescTv.setText(
                        details.address != null ? details.address : "لا يوجد عنوان متاح"
                );
            } else {
                binding.professionDescTv.setText("لا يوجد عنوان متاح");
            }
        });
    }

    private void observeProviderServices(String providerId) {
        serviceController.getAllByProviderId(providerId).observe(getViewLifecycleOwner(), services -> {
            if (services != null && !services.isEmpty()) {
                serviceAdapter.setServices(services);
                binding.servicesRecyclerView.setVisibility(View.VISIBLE);
                binding.emptyServicesTv.setVisibility(View.GONE);
            } else {
                binding.servicesRecyclerView.setVisibility(View.GONE);
                binding.emptyServicesTv.setVisibility(View.VISIBLE);
            }
        });
    }

    private void setupClickListeners() {
        binding.backButton.setOnClickListener(view -> {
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

        binding.bookmarkButton.setOnClickListener(view ->
                Toast.makeText(requireContext(), "فتح المحفوظات لاحقًا", Toast.LENGTH_SHORT).show()
        );

        binding.btnEditProfile.setOnClickListener(view -> {
            Intent intent = new Intent(requireContext(), EditProviderProfileActivity.class);
            intent.putExtra("providerId", providerId); // تمرير ID إذا احتجته في صفحة التعديل
            startActivity(intent);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
