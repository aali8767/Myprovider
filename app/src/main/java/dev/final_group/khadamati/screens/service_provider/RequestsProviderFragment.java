package dev.final_group.khadamati.screens.service_provider;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import dev.final_group.khadamati.AppDatabase;
import dev.final_group.khadamati.adapters.ServiceRequestAdapter;
import dev.final_group.khadamati.controllers.UserController;
import dev.final_group.khadamati.databinding.FragmentRequestsProviderBinding;
import dev.final_group.khadamati.Entityes.ServiceRequest;
import dev.final_group.khadamati.firestore.UserRepository;


import java.util.ArrayList;
import java.util.List;

public class RequestsProviderFragment extends Fragment implements ServiceRequestAdapter.OnRequestActionListener {

    private FragmentRequestsProviderBinding binding;
    private ServiceRequestAdapter adapter;
    private List<ServiceRequest> requestList = new ArrayList<>();
    private UserController userController;

    @Nullable
    @Override
    public View onCreateView(@NonNull android.view.LayoutInflater inflater,
                             @Nullable android.view.ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentRequestsProviderBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // تهيئة UserController لجلب بيانات العميل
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

        setupRecyclerView();
        loadRequests();
    }

    private void setupRecyclerView() {
        adapter = new ServiceRequestAdapter(
                requireContext(),
                requestList,
                "pending",
                this,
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

        binding.recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerView.setAdapter(adapter);
    }

    private void loadRequests() {
        // بيانات وهمية للاختبار
        for (int i = 1; i <= 5; i++) {
            ServiceRequest request = new ServiceRequest();
            request.id = "req_" + i;
            request.service_id = "srv_" + i;
            request.client_id = "client_" + i;
            request.provider_id = "provider_123";
            request.request_date = "2025-07-12T15:00:00";
            request.status = "pending";
            request.notes = "هذا طلب رقم " + i + " لتجربة العرض في الريسايكلر";
            request.price = 50.0 * i;
            request.location_address = "غزة - شارع الوحدة";
            request.latitude = 31.5;
            request.longitude = 34.47;

            requestList.add(request);
        }
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onAccept(ServiceRequest request) {
        new AlertDialog.Builder(requireContext())
                .setTitle("تأكيد")
                .setMessage("هل تريد قبول هذا الطلب؟")
                .setPositiveButton("نعم", (dialog, which) -> {
                    request.status = "accepted";
                    adapter.notifyDataSetChanged();
                    Toast.makeText(requireContext(), "تم قبول الطلب", Toast.LENGTH_SHORT).show();
                    // تحديث Firestore أو Room هنا
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    @Override
    public void onReject(ServiceRequest request) {
        new AlertDialog.Builder(requireContext())
                .setTitle("تأكيد")
                .setMessage("هل تريد رفض هذا الطلب؟")
                .setPositiveButton("نعم", (dialog, which) -> {
                    request.status = "rejected";
                    adapter.notifyDataSetChanged();
                    Toast.makeText(requireContext(), "تم رفض الطلب", Toast.LENGTH_SHORT).show();
                    // تحديث Firestore أو Room هنا
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    @Override
    public void onComplete(ServiceRequest request) {
        new AlertDialog.Builder(requireContext())
                .setTitle("تأكيد")
                .setMessage("هل تريد تحديد هذا الطلب كمكتمل؟")
                .setPositiveButton("نعم", (dialog, which) -> {
                    request.status = "completed";
                    adapter.notifyDataSetChanged();
                    Toast.makeText(requireContext(), "تم تحديد الطلب كمكتمل", Toast.LENGTH_SHORT).show();
                    // تحديث Firestore أو Room هنا
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }
}
