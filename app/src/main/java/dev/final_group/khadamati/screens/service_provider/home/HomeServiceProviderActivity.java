package dev.final_group.khadamati.screens.service_provider.home;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import dev.final_group.khadamati.R;
import dev.final_group.khadamati.databinding.ActivityHomeSeriveProviderBinding;

public class HomeServiceProviderActivity extends AppCompatActivity {
    ActivityHomeSeriveProviderBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeSeriveProviderBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.bottomNavigation.setSelectedItemId(R.id.nav_home);
        loadFragment(new HomeServiceFragment());

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                loadFragment(new HomeServiceFragment());
            } else if (id == R.id.nav_assignment) {
                loadFragment(new MyRequestsServiceProviderFragment());
            } else if (id == R.id.nav_my_service) {
                loadFragment(new MyServicesFragment());
            } else if (id == R.id.nav_notifications) {
                loadFragment(new NotificationServiceProviderFragment());
            } else if (id == R.id.nav_person) {
                loadFragment(new ProfileServiceProviderFragment());
            }
            return true;
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.frame_layout, fragment)
                .commit();
    }
}
