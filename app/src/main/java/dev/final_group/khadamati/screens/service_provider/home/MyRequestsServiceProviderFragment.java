package dev.final_group.khadamati.screens.service_provider.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import dev.final_group.khadamati.adapters.CompletedRequestsFragment;
import dev.final_group.khadamati.adapters.OngoingRequestsFragment;
import dev.final_group.khadamati.adapters.PendingRequestsFragment;
import dev.final_group.khadamati.databinding.FragmentMyRequestsServiceProviderBinding;
import com.google.android.material.tabs.TabLayoutMediator;

public class MyRequestsServiceProviderFragment extends Fragment {
    private FragmentMyRequestsServiceProviderBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentMyRequestsServiceProviderBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupViewPagerAndTabs();
    }

    private void setupViewPagerAndTabs() {
        FragmentStateAdapter adapter = new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                switch (position) {
                    case 0:
                        return new PendingRequestsFragment();
                    case 1:
                        return new OngoingRequestsFragment();
                    case 2:
                        return new CompletedRequestsFragment();
                    default:
                        return new PendingRequestsFragment();
                }
            }

            @Override
            public int getItemCount() {
                return 3;
            }
        };

        binding.viewPager.setAdapter(adapter);

        new TabLayoutMediator(binding.tabLayout, binding.viewPager,
                (tab, position) -> {
                    switch (position) {
                        case 0:
                            tab.setText("قيد الانتظار");
                            break;
                        case 1:
                            tab.setText("قيد التنفيذ");
                            break;
                        case 2:
                            tab.setText("مكتملة");
                            break;
                    }
                }).attach();
    }
}
