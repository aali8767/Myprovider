package dev.final_group.khadamati.adapters;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import dev.final_group.khadamati.AppDatabase;
import dev.final_group.khadamati.controllers.NotificationController;
import dev.final_group.khadamati.controllers.ServiceRequestController;

import dev.final_group.khadamati.controllers.UserController;
import dev.final_group.khadamati.databinding.FragmentOngoingRequestsBinding;
import dev.final_group.khadamati.Entityes.ServiceRequest;
import dev.final_group.khadamati.firestore.NotificationRepository;
import dev.final_group.khadamati.firestore.ServiceRequestRepository;

import dev.final_group.khadamati.firestore.UserRepository;
import dev.final_group.khadamati.utils.SharedPreferencesUtils;

import java.util.ArrayList;
import java.util.List;
public class OngoingRequestsFragment extends Fragment {
    private FragmentOngoingRequestsBinding binding;
    private ServiceRequestAdapter adapter;
    private List<ServiceRequest> ongoingRequestsList = new ArrayList<>();
    private ServiceRequestController controller;
    private UserController usersController;
    private NotificationController notificationController; // إضافة

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentOngoingRequestsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        AppDatabase db = AppDatabase.getInstance(requireContext());

        controller = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @NonNull
            @Override
            @SuppressWarnings("unchecked")
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                return (T) new ServiceRequestController(new ServiceRequestRepository(db));
            }
        }).get(ServiceRequestController.class);

        usersController = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @NonNull
            @Override
            @SuppressWarnings("unchecked")
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                return (T) new UserController(new UserRepository(db));
            }
        }).get(UserController.class);

        notificationController = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @NonNull
            @Override
            @SuppressWarnings("unchecked")
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                return (T) new NotificationController(new NotificationRepository(db), SharedPreferencesUtils.getUserId(requireContext()));
            }
        }).get(NotificationController.class);

        adapter = new ServiceRequestAdapter(
                requireContext(),
                ongoingRequestsList,
                "ongoing",
                actionListener,
                (userId, callback) -> {
                    usersController.getById(userId).observe(getViewLifecycleOwner(), user -> {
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

//            Notification notification = new Notification(
//                    java.util.UUID.randomUUID().toString(),
//                    request.client_id,
//                    "request_accepted",
//                    "تم قبول طلبك للخدمة.",
//                    false,
//                    new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Calendar.getInstance().getTime()),
//                    "service_request",
//                    request.id,
//                    0
//            );
//            notificationController.insert(notification);
        }

        @Override
        public void onReject(ServiceRequest request) {
            request.status = "rejected";
            controller.update(request);

//            Notification notification = new Notification(
//                    java.util.UUID.randomUUID().toString(),
//                    request.client_id,
//                    "request_rejected",
//                    "تم رفض طلبك للخدمة.",
//                    false,
//                    new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Calendar.getInstance().getTime()),
//                    "service_request",
//                    request.id,
//                    0
//            );
//            notificationController.insert(notification);
        }

        @Override
        public void onComplete(ServiceRequest request) {
            request.status = "completed";
            controller.update(request);
        }
    };

    private void observeRequests() {
        controller.getAllByUserId(SharedPreferencesUtils.getUserId(getActivity())).observe(getViewLifecycleOwner(), requests -> {
            ongoingRequestsList.clear();
            for (ServiceRequest r : requests) {
                if ("ongoing".equals(r.status)) {
                    ongoingRequestsList.add(r);
                }
            }
            if (ongoingRequestsList.isEmpty()) {
                binding.tvNoServices.setVisibility(View.VISIBLE);
            } else {
                binding.tvNoServices.setVisibility(View.GONE);
            }
            adapter.notifyDataSetChanged();
        });
    }
}
