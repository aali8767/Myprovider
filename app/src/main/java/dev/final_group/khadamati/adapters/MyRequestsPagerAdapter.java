package dev.final_group.khadamati.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class MyRequestsPagerAdapter extends FragmentStateAdapter {

    public MyRequestsPagerAdapter(@NonNull Fragment fragment) {
        super(fragment);
    }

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
}

