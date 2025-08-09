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
import dev.final_group.khadamati.Entityes.ServiceRequest;
import dev.final_group.khadamati.controllers.ServiceRequestController;
import dev.final_group.khadamati.controllers.UserController;
import dev.final_group.khadamati.databinding.FragmentCompletedRequestsBinding;
import dev.final_group.khadamati.firestore.ServiceRequestRepository;
import dev.final_group.khadamati.firestore.UserRepository;
import dev.final_group.khadamati.utils.SharedPreferencesUtils;

import java.util.ArrayList;
import java.util.List;

public class CompletedRequestsFragment extends Fragment {

    private FragmentCompletedRequestsBinding binding;
    private ServiceRequestAdapter adapter;
    private List<ServiceRequest> completedRequestsList = new ArrayList<>();
    private ServiceRequestController controller;
    private UserController usersController;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCompletedRequestsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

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

        usersController = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @NonNull
            @Override
            @SuppressWarnings("unchecked")
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                AppDatabase db = AppDatabase.getInstance(requireContext());
                UserRepository repo = new UserRepository(db);
                return (T) new UserController(repo);
            }
        }).get(UserController.class);

        adapter = new ServiceRequestAdapter(
                requireContext(),
                completedRequestsList,
                "completed",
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
            // لا إجراء مطلوب
        }

        @Override
        public void onReject(ServiceRequest request) {
            // لا إجراء مطلوب
        }

        @Override
        public void onComplete(ServiceRequest request) {
            // لا إجراء مطلوب
        }
    };

    private void observeRequests() {
        controller.getAllByUserId(SharedPreferencesUtils.getUserId(getActivity())).observe(getViewLifecycleOwner(), requests -> {
            boolean hasCompletedRequests = false;
            completedRequestsList.clear();
            for (ServiceRequest r : requests) {
                if ("completed".equals(r.status)) {
                    completedRequestsList.add(r);
                    hasCompletedRequests = true;
                }
            }
            if (!hasCompletedRequests) {
                binding.noCompletedRequestsText.setVisibility(View.VISIBLE);
            } else {
                binding.noCompletedRequestsText.setVisibility(View.GONE);
            }
            adapter.notifyDataSetChanged();
        });
    }
}
