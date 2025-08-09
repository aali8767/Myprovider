package dev.final_group.khadamati.screens.service_provider.home;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import dev.final_group.khadamati.AppDatabase;

import dev.final_group.khadamati.adapters.ServiceAdapter_PR;
import dev.final_group.khadamati.controllers.ServiceController;
import dev.final_group.khadamati.databinding.FragmentMyServicesBinding;
import dev.final_group.khadamati.firestore.ServiceRepository;
import dev.final_group.khadamati.screens.service_provider.AddEditServiceActivity;
import dev.final_group.khadamati.utils.SharedPreferencesUtils;

public class MyServicesFragment extends Fragment {
    private FragmentMyServicesBinding binding;
    private ServiceAdapter_PR adapter;
    private ServiceController serviceController;
    private ActivityResultLauncher<Intent> addServiceLauncher;

    public MyServicesFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentMyServicesBinding.inflate(inflater, container, false);
        Log.d("MyServicesFragment", "onCreateView called");
        return binding.getRoot();

    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);


        String providerId1 = SharedPreferencesUtils.getUserId(requireContext());
        Log.d("MyServicesFragment", "ProviderId: " + providerId1);
        if (providerId1 == null) {
            Toast.makeText(requireContext(), "ProviderId is null", Toast.LENGTH_LONG).show();
            return;
        }
        // إعداد RecyclerView
        adapter = new ServiceAdapter_PR();
        binding.rvMyServices.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvMyServices.setAdapter(adapter);

        // إنشاء ServiceController
        AppDatabase db = AppDatabase.getInstance(requireContext());
        ServiceRepository repository = new ServiceRepository(db);
        serviceController = new ViewModelProvider(
                this,
                new ViewModelProvider.Factory() {
                    @NonNull
                    @Override
                    public <T extends androidx.lifecycle.ViewModel> T create(@NonNull Class<T> modelClass) {
                        return (T) new ServiceController(repository);
                    }
                }
        ).get(ServiceController.class);


        String providerId = SharedPreferencesUtils.getUserId(requireContext());
        Log.d("MyServicesFragment", "ProviderId: " + providerId);
        serviceController.getAllByProviderId(providerId).observe(getViewLifecycleOwner(), services -> {
            if (services == null || services.isEmpty()) {
                binding.rvMyServices.setVisibility(View.GONE);
                binding.tvNoServices.setVisibility(View.VISIBLE);
            } else {
                binding.rvMyServices.setVisibility(View.VISIBLE);
                binding.tvNoServices.setVisibility(View.GONE);
                adapter.setServices(services);
            }
        });


        addServiceLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {

                    }
                }
        );

        adapter.setOnItemClickListener(service -> {
            Intent intent = new Intent(requireContext(), AddEditServiceActivity.class);
            intent.putExtra("isEdit", true);
            intent.putExtra("service", service);
            addServiceLauncher.launch(intent);
        });

        binding.fabAddService.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AddEditServiceActivity.class);
            addServiceLauncher.launch(intent);
        });
    }
}
