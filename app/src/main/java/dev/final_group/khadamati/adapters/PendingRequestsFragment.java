package dev.final_group.khadamati.adapters;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import dev.final_group.khadamati.AppDatabase;
import dev.final_group.khadamati.Entityes.Notification;
import dev.final_group.khadamati.Entityes.ServiceRequest;
import dev.final_group.khadamati.controllers.NotificationController;
import dev.final_group.khadamati.controllers.ServiceRequestController;
import dev.final_group.khadamati.controllers.UserController;
import dev.final_group.khadamati.databinding.FragmentPendingRequestsBinding;
import dev.final_group.khadamati.firestore.NotificationRepository;
import dev.final_group.khadamati.firestore.ServiceRequestRepository;
import dev.final_group.khadamati.firestore.UserRepository;
import dev.final_group.khadamati.utils.SharedPreferencesUtils;

import java.util.ArrayList;
import java.util.List;

public class PendingRequestsFragment extends Fragment {

    private FragmentPendingRequestsBinding binding;
    private ServiceRequestAdapter adapter;
    private List<ServiceRequest> pendingRequestsList = new ArrayList<>();
    private ServiceRequestController controller;
    private UserController userController; // باستخدام UserController كما طلبت
    private NotificationController notificationController;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPendingRequestsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // تهيئة ServiceRequestController
        controller = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @NonNull
            @Override
            @SuppressWarnings("unchecked")
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                AppDatabase db = AppDatabase.getInstance(requireContext());
                ServiceRequestRepository repo = new ServiceRequestRepository(db);
                return (T) new ServiceRequestController(repo);
            }
        }).get(ServiceRequestController.class);

        // تهيئة UserController
        userController = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @NonNull
            @Override
            @SuppressWarnings("unchecked")
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                AppDatabase db = AppDatabase.getInstance(requireContext());
                UserRepository repo = new UserRepository(db);
                return (T) new UserController(repo);
            }
        }).get(UserController.class);
        notificationController = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            AppDatabase db = AppDatabase.getInstance(requireContext());

            @NonNull
            @Override
            @SuppressWarnings("unchecked")
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                return (T) new NotificationController(new NotificationRepository(db), SharedPreferencesUtils.getUserId(requireContext()));
            }
        }).get(NotificationController.class);

        adapter = new ServiceRequestAdapter(
                requireContext(),
                pendingRequestsList,
                "pending",
                actionListener,
                (userId, callback) -> {
                    userController.getById(userId).observe(getViewLifecycleOwner(), user -> {
                        if (user != null) {
                            callback.onClientDataLoaded(
                                    user.name,
                                    user.phone,
                                    user.profileImageUri,
                                    true,
                                    3
                            );
                        } else {
                            callback.onClientDataLoaded("غير معروف", "غير متوفر", null, false, 0f);
                        }
                    });
                }
        );

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerView.setAdapter(adapter);

        observeRequests();
    }

    private final ServiceRequestAdapter.OnRequestActionListener actionListener = new ServiceRequestAdapter.OnRequestActionListener() {
        @Override
        public void onAccept(ServiceRequest request) {
            request.status = "ongoing";
            controller.update(request);

            Notification notification = new Notification(
                    java.util.UUID.randomUUID().toString(),
                    request.client_id,
                    "request_accepted",
                    "تم قبول طلبك للخدمة.",
                    false,
                    new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Calendar.getInstance().getTime()),
                    "service_request",
                    request.id,
                    0
            );
            notificationController.insert(notification);
        }

        @Override
        public void onReject(ServiceRequest request) {
            request.status = "rejected";
            controller.update(request);

            Notification notification = new Notification(
                    java.util.UUID.randomUUID().toString(),
                    request.client_id,
                    "request_rejected",
                    "تم رفض طلبك للخدمة.",
                    false,
                    new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Calendar.getInstance().getTime()),
                    "service_request",
                    request.id,
                    0
            );
            notificationController.insert(notification);
        }

        @Override
        public void onComplete(ServiceRequest request) {
            request.status = "completed";
            controller.update(request);
        }
    };

    private void observeRequests() {
        controller.getAllByUserId(SharedPreferencesUtils.getUserId(getActivity())).observe(getViewLifecycleOwner(), new Observer<List<ServiceRequest>>() {
            @Override
            public void onChanged(List<ServiceRequest> requests) {
                pendingRequestsList.clear();
                if (requests != null) {
                    for (ServiceRequest r : requests) {
                        if ("pending".equals(r.status)) {
                            pendingRequestsList.add(r);
                        }
                    }
                }
                binding.noRequestsTextview.setVisibility(
                        pendingRequestsList.isEmpty()
                                ? View.VISIBLE
                                : View.GONE
                );
                adapter.notifyDataSetChanged();
            }
        });
    }
}
