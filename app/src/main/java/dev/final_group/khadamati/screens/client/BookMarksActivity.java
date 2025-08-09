package dev.final_group.khadamati.screens.client;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import dev.final_group.khadamati.databinding.ActivityBookMarksBinding;


public class BookMarksActivity extends AppCompatActivity /*implements ServiceAdapter.OnServiceClickListener*/ {
    private ActivityBookMarksBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBookMarksBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

//        setupBookmarksService();
    }
//
//    private void setupBookmarksService() {
//        ServiceAdapter serviceAdapter = new ServiceAdapter(true, this);
//        binding.rvBookmarksService.setLayoutManager(
//                new LinearLayoutManager(this)
//        );
//        binding.rvBookmarksService.setAdapter(serviceAdapter);
//        serviceAdapter.submitList(ServiceData.serviceList);
//    }
//
//    @Override
//    public void onServiceClick(Service service) {
//        Intent intent = new Intent(this, ServiceDetailsActivity.class);
//        intent.putExtra("service", service);
//        startActivity(intent);
//    }
}
