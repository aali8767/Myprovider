package dev.final_group.khadamati.screens.client.home;

import android.content.Intent;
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
import dev.final_group.khadamati.Entityes.Service;
import dev.final_group.khadamati.adapters.CategoryAdapter;
import dev.final_group.khadamati.adapters.ServiceAdapter_PR;
import dev.final_group.khadamati.controllers.CategoryController;
import dev.final_group.khadamati.controllers.ServiceController;
import dev.final_group.khadamati.databinding.FragmentHomeBinding;
import dev.final_group.khadamati.firestore.CategoryRepository;
import dev.final_group.khadamati.firestore.ServiceRepository;


import java.util.ArrayList;
import java.util.List;

import dev.final_group.khadamati.screens.client.ServiceDetailsActivity;


public class HomeFragment extends Fragment {
    private FragmentHomeBinding binding;
    private CategoryAdapter categoryAdapter;
    private ServiceAdapter_PR serviceCategoryAdapter;
    private ServiceAdapter_PR serviceMostPopularAdapter;
    private ServiceAdapter_PR serviceAdapter;

    private CategoryController categoryController;
    private ServiceController serviceController;

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // تهيئة الكونترولرز
        AppDatabase db = AppDatabase.getInstance(requireContext());
        categoryController = new ViewModelProvider(
                this,
                new ViewModelProvider.Factory() {
                    @NonNull
                    @Override
                    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                        return (T) new CategoryController(new CategoryRepository(db));
                    }
                }
        ).get(CategoryController.class);

        serviceController = new ViewModelProvider(
                this,
                new ViewModelProvider.Factory() {
                    @NonNull
                    @Override
                    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                        return (T) new ServiceController(new ServiceRepository(db));
                    }
                }
        ).get(ServiceController.class);

        // تهيئة الأدابتر وربطها بالـ RecyclerView
        setupCategoriesAdapter();
        setupServicesCategoryAdapter();
        setupMostPopularAdapter();
        setupAllServicesAdapter();

        binding.searchBar.setOnClickListener(v -> binding.searchView.show());
    }

    private void setupCategoriesAdapter() {
        categoryAdapter = new CategoryAdapter();
        binding.categoriesRecyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        );
        binding.categoriesRecyclerView.setAdapter(categoryAdapter);
        categoryAdapter.setOnCategoryClickListener(category -> {
            serviceController.getAll().observe(getViewLifecycleOwner(), services -> {
                List<Service> filtered = new ArrayList<>();
                for (Service s : services) {
                    if (s.category_id != null && s.category_id.equals(String.valueOf(category.id))) {
                        filtered.add(s);
                    }
                }
                if (filtered.isEmpty()) {
                    binding.servicesCategoryRecyclerView.setVisibility(View.GONE);
                    binding.emptyServicesCategoryTextView.setVisibility(View.VISIBLE);
                } else {
                    binding.servicesCategoryRecyclerView.setVisibility(View.VISIBLE);
                    binding.emptyServicesCategoryTextView.setVisibility(View.GONE);
                    serviceCategoryAdapter.setServices(filtered);
                }
            });
        });
        categoryController.getAll().observe(getViewLifecycleOwner(), categories -> {
            if (categories.isEmpty()) {
                binding.categoriesRecyclerView.setVisibility(View.GONE);
                binding.emptyCategoriesTextView.setVisibility(View.VISIBLE);
            } else {
                binding.categoriesRecyclerView.setVisibility(View.VISIBLE);
                binding.emptyCategoriesTextView.setVisibility(View.GONE);
                categoryAdapter.setCategories(categories);
            }
        });
    }

    private void setupServicesCategoryAdapter() {
        serviceCategoryAdapter = new ServiceAdapter_PR();
        binding.servicesCategoryRecyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        );
        binding.servicesCategoryRecyclerView.setAdapter(serviceCategoryAdapter);
        // جلب كل الخدمات افتراضيًا
        serviceController.getAll().observe(getViewLifecycleOwner(), services -> {
            if (services.isEmpty()) {
                binding.servicesCategoryRecyclerView.setVisibility(View.GONE);
                binding.emptyServicesCategoryTextView.setVisibility(View.VISIBLE);
            } else {
                binding.servicesCategoryRecyclerView.setVisibility(View.VISIBLE);
                binding.emptyServicesCategoryTextView.setVisibility(View.GONE);
                serviceCategoryAdapter.setServices(services);
            }
        });
        serviceCategoryAdapter.setOnItemClickListener(service -> openServiceDetails(service));
    }

    private void setupMostPopularAdapter() {
        serviceMostPopularAdapter = new ServiceAdapter_PR();
        binding.recyclerMostPopular.setLayoutManager(
                new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        );
        binding.recyclerMostPopular.setAdapter(serviceMostPopularAdapter);
        // مؤقتًا: عرض كل الخدمات (يمكن لاحقًا فلترة الأكثر شيوعًا)
        serviceController.getAll().observe(getViewLifecycleOwner(), services -> {
            if (services.isEmpty()) {
                binding.recyclerMostPopular.setVisibility(View.GONE);
                binding.emptyMostPopularTextView.setVisibility(View.VISIBLE);
            } else {
                binding.recyclerMostPopular.setVisibility(View.VISIBLE);
                binding.emptyMostPopularTextView.setVisibility(View.GONE);
                serviceMostPopularAdapter.setServices(services);
            }
        });
        serviceMostPopularAdapter.setOnItemClickListener(service -> openServiceDetails(service));
    }

    private void setupAllServicesAdapter() {
        serviceAdapter = new ServiceAdapter_PR();
        binding.servicesRecyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );
        binding.servicesRecyclerView.setAdapter(serviceAdapter);
        serviceController.getAll().observe(getViewLifecycleOwner(), services -> {
            categoryController.getAll().observe(getViewLifecycleOwner(), categories -> {
                if (categories.isEmpty() && services.isEmpty()) {
                    binding.emptyServicesTextView.setVisibility(View.VISIBLE);
                } else {
                    binding.emptyServicesTextView.setVisibility(View.GONE);
                }
                serviceAdapter.setServices(services);
            });
        });
        serviceAdapter.setOnItemClickListener(service -> openServiceDetails(service));
    }

    private void openServiceDetails(Service service) {
        Intent intent = new Intent(requireContext(), ServiceDetailsActivity.class);
        intent.putExtra("service", service);
        startActivity(intent);
    }
}

