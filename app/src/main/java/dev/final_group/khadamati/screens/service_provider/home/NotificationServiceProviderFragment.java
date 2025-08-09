package dev.final_group.khadamati.screens.service_provider.home;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import dev.final_group.khadamati.AppDatabase;
import dev.final_group.khadamati.adapters.NotificationAdapter_PR;
import dev.final_group.khadamati.controllers.NotificationController;
import dev.final_group.khadamati.databinding.FragmentNotificationServiceProviderBinding;
import dev.final_group.khadamati.firestore.NotificationRepository;
import dev.final_group.khadamati.utils.SharedPreferencesUtils;

import java.util.ArrayList;

public class NotificationServiceProviderFragment extends Fragment {

    private FragmentNotificationServiceProviderBinding binding;
    private NotificationAdapter_PR adapter;
    private NotificationController notificationController;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentNotificationServiceProviderBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Log.d("TAG", "onViewCreated: created ");

        AppDatabase db = AppDatabase.getInstance(requireContext());
        NotificationRepository repository = new NotificationRepository(db);

        String userId = SharedPreferencesUtils.getUserId(requireContext());

        notificationController = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @NonNull
            @Override
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                return (T) new NotificationController(repository, userId);
            }
        }).get(NotificationController.class);

        adapter = new NotificationAdapter_PR(new ArrayList<>());

        binding.rvNotifications.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvNotifications.setAdapter(adapter);

        notificationController.getAllByUserId(userId).observe(getViewLifecycleOwner(), notifications -> {
            if (notifications != null && !notifications.isEmpty()) {
                binding.rvNotifications.setVisibility(View.VISIBLE);
                binding.tvNoNotifications.setVisibility(View.GONE);
                adapter.setNotifications(notifications);
            } else {
                binding.rvNotifications.setVisibility(View.GONE);
                binding.tvNoNotifications.setVisibility(View.VISIBLE);
                adapter.setNotifications(new ArrayList<>());
            }
        });


        adapter.setOnNotificationDeleteListener((notification, position) -> {
            notificationController.delete(notification);
                    Toast.makeText(requireContext(), "تم حذف الإشعار", Toast.LENGTH_SHORT).show();
                    adapter.notifyItemRemoved(position);


        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
