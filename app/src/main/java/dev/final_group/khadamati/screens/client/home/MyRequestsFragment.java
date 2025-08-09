package dev.final_group.khadamati.screens.client.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import dev.final_group.khadamati.AppDatabase;

import dev.final_group.khadamati.adapters_client.MyRequestsAdapter;
import dev.final_group.khadamati.controllers.ServiceRequestController;
import dev.final_group.khadamati.databinding.FragmentMyRequestsBinding;
import dev.final_group.khadamati.Entityes.ServiceRequest;
import dev.final_group.khadamati.firestore.ServiceRequestRepository;
import dev.final_group.khadamati.utils.SharedPreferencesUtils;
import android.content.Intent;
import dev.final_group.khadamati.screens.client.RateServiceActivity;

import java.util.ArrayList;
import java.util.List;

public class MyRequestsFragment extends Fragment implements MyRequestsAdapter.OnRequestInteractionListener {

    private FragmentMyRequestsBinding binding;
    private MyRequestsAdapter adapter;
    private List<ServiceRequest> requestList = new ArrayList<>();
    private ServiceRequestController controller;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentMyRequestsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        AppDatabase db = AppDatabase.getInstance(requireContext());
        ServiceRequestRepository repo = new ServiceRequestRepository(db);
        controller = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @NonNull
            @Override
            @SuppressWarnings("unchecked")
            public <T extends androidx.lifecycle.ViewModel> T create(@NonNull Class<T> modelClass) {
                return (T) new ServiceRequestController(repo);
            }
        }).get(ServiceRequestController.class);

        adapter = new MyRequestsAdapter(requireContext(), requestList, this);
        binding.requestsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.requestsRecyclerView.setAdapter(adapter);

        loadRequests();
    }

    private void loadRequests() {
        String clientId = SharedPreferencesUtils.getUserId(requireContext()).trim();
        controller.getAll().observe(getViewLifecycleOwner(), requests -> {
            requestList.clear();
            for (ServiceRequest r : requests) {
                if (clientId.equals(r.client_id != null ? r.client_id.trim() : "")) {
                    requestList.add(r);
                }
            }
            if (requestList.isEmpty()) {
                binding.noRequestsTextView.setVisibility(View.VISIBLE);
            } else {
                binding.noRequestsTextView.setVisibility(View.GONE);
            }
            adapter.notifyDataSetChanged();
        });
    }

    @Override
    public void onCompleteRequest(ServiceRequest request) {
        request.status = "completed";
        controller.update(request);
    }

    @Override
    public void onRateRequest(ServiceRequest request) {
        Intent intent = new Intent(requireContext(), RateServiceActivity.class);
        intent.putExtra("SERVICE_REQUEST_ID", request.id);
        startActivity(intent);
    }
}
