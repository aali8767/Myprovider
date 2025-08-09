package dev.final_group.khadamati.screens.client;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import dev.final_group.khadamati.databinding.ActivityServiceDetailsBinding;
import dev.final_group.khadamati.Entityes.Service;
import dev.final_group.khadamati.R;

public class ServiceDetailsActivity extends AppCompatActivity {
    private ActivityServiceDetailsBinding binding;
    private boolean isServiceBookmarked = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityServiceDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.ratingRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // ✅ استقبال كائن الخدمة المرسل
        Service service = (Service) getIntent().getSerializableExtra("service");
        if (service != null) {
            displayServiceDetails(service);
        }

        binding.requestServiceBt.setOnClickListener(view -> {

             Intent intent = new Intent(this, RequestServiceActivity.class);
             intent.putExtra("service", service);
             startActivity(intent);
        });

        binding.btnBookmarks.setOnClickListener(view -> {
            isServiceBookmarked = !isServiceBookmarked;
            binding.btnBookmarks.setImageResource(
                    isServiceBookmarked ? R.drawable.bookmark_24 : R.drawable.ic_bookmark_border
            );
        });
    }

    private void displayServiceDetails(Service service) {
        // العنوان
        binding.Title.setText(service.name != null ? service.name : "بدون عنوان");

        // الوصف
        binding.serviceDescriptionTv.setText(
                service.description != null ? service.description : "لا يوجد وصف متاح"
        );

        // السعر
        binding.priceTv.setText("💰 السعر المبدئي: " + service.price + " شيكل");

        // العنوان أو الفئة كعنصر عرض
        binding.locationTv.setText(
                "📍 الفئة: " + (service.category_id != null ? service.category_id : "غير محددة")
        );

        // عدد المشاهدات
        binding.viewsCountTv.setText("👁️‍🗨️ عدد المشاهدات: " + service.views_count);

        // صورة الخدمة باستخدام Glide
        if (service.image != null && !service.image.isEmpty()) {
            Glide.with(this)
                    .load(service.image)
                    .placeholder(R.drawable.image3) // صورة افتراضية عند التحميل
                    .into(binding.userIcon);
        } else {
            binding.userIcon.setImageResource(R.drawable.fake_image);
        }
    }
}
