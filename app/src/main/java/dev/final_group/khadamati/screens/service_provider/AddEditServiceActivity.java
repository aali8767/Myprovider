package dev.final_group.khadamati.screens.service_provider;

import android.app.AlertDialog;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import dev.final_group.khadamati.AppDatabase;
import dev.final_group.khadamati.Entityes.Service;
import dev.final_group.khadamati.controllers.ServiceController;
import dev.final_group.khadamati.databinding.ActivityAddServiceBinding;
import dev.final_group.khadamati.firestore.ServiceRepository;
import dev.final_group.khadamati.utils.SharedPreferencesUtils;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.UUID;

public class AddEditServiceActivity extends AppCompatActivity {
    // Define the callback interface
    interface ImageUploadCallback {
        void onSuccess(String imageUrl);

        void onFailure(String errorMessage);
    }

    private ActivityAddServiceBinding binding;
    private ActivityResultLauncher<String> pickServiceImageLauncher;
    private Uri serviceImageUri;

    private ServiceController serviceController;
    private boolean isEdit = false;
    private Service currentService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddServiceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        AppDatabase db = AppDatabase.getInstance(this);

        serviceController = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @NonNull
            @Override
            public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
                return (T) new ServiceController(new ServiceRepository(db));
            }
        }).get(ServiceController.class);


        isEdit = getIntent().getBooleanExtra("isEdit", false);
        if (isEdit) {
            currentService = (Service) getIntent().getSerializableExtra("service");
            if (currentService != null) {
                binding.etServiceTitle.setText(currentService.name);
                binding.etServiceDescription.setText(currentService.description);
                binding.etServicePrice.setText(String.valueOf(currentService.price));

                if (currentService.image != null) {
                    Glide.with(this)
                            .load(currentService.image)
                            .into(binding.ivServiceImage);
                    serviceImageUri = Uri.parse(currentService.image);
                }

                binding.btnAddService.setText("تعديل الخدمة");
                binding.btnAddService.setCompoundDrawablesWithIntrinsicBounds(0, 0, dev.final_group.khadamati.R.drawable.ic_edit, 0);

                binding.btnDeleteService.setVisibility(android.view.View.VISIBLE);
                binding.btnDeleteService.setOnClickListener(v -> showDeleteConfirmationDialog());
            }
        } else {
            binding.btnDeleteService.setVisibility(android.view.View.GONE);
        }

        // اختيار صورة الخدمة
        pickServiceImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        binding.ivServiceImage.setImageURI(uri);
                        serviceImageUri = uri;
                    }
                });

        binding.containerAddServiceImage.setOnClickListener(v -> pickServiceImageLauncher.launch("image/*"));


        binding.btnAddService.setOnClickListener(v -> saveOrUpdateService());
    }

    private void saveOrUpdateService() {
        String title = binding.etServiceTitle.getText().toString().trim();
        String description = binding.etServiceDescription.getText().toString().trim();
        String priceStr = binding.etServicePrice.getText().toString().trim();

        if (title.isEmpty()) {
            binding.etServiceTitle.setError("يرجى إدخال عنوان الخدمة");
            return;
        }
        if (description.isEmpty()) {
            binding.etServiceDescription.setError("يرجى إدخال وصف الخدمة");
            return;
        }
        if (priceStr.isEmpty()) {
            binding.etServicePrice.setError("يرجى إدخال السعر");
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceStr);
            if (price <= 0) {
                binding.etServicePrice.setError("أدخل سعر صالح أكبر من 0");
                return;
            }
        } catch (NumberFormatException e) {
            binding.etServicePrice.setError("يرجى إدخال سعر صالح");
            return;
        }

        String providerId = SharedPreferencesUtils.getUserId(this);
        if (providerId == null) {
            Toast.makeText(this, "تعذر تحديد معرف المزود.", Toast.LENGTH_SHORT).show();
            return;
        }

        // رفع الصورة أولاً إذا تم اختيار صورة جديدة أو إذا كانت إضافة خدمة جديدة
        if (serviceImageUri != null && (!isEdit || (isEdit && currentService != null && !serviceImageUri.toString().equals(currentService.image)))) {
            uploadServiceImage(serviceImageUri, new ImageUploadCallback() {
                @Override
                public void onSuccess(String imageUrl) {
                    // بعد نجاح رفع الصورة، يتم حفظ بيانات الخدمة مع رابط الصورة
                    saveServiceData(title, description, price, providerId, imageUrl);
                }

                @Override
                public void onFailure(String errorMessage) {
                    Toast.makeText(AddEditServiceActivity.this, "فشل رفع الصورة: " + errorMessage, Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            // إذا لم يتم تغيير الصورة (في حالة التعديل) أو لم يتم اختيار صورة (لا يجب أن يحدث هذا إذا كان التحقق أعلاه صحيحًا)
            String imageUrl = isEdit && currentService != null ? currentService.image : null;
            saveServiceData(title, description, price, providerId, imageUrl);
        }
    }

    private void uploadServiceImage(Uri imageUri, ImageUploadCallback callback) {
        if (imageUri == null) {
            callback.onFailure("لم يتم اختيار صورة.");
            return;
        }

        StorageReference storageRef = FirebaseStorage.getInstance().getReference();
        StorageReference imageRef = storageRef.child("service_images/" + UUID.randomUUID().toString() + "_" + imageUri.getLastPathSegment());

        imageRef.putFile(imageUri)
                .addOnSuccessListener(taskSnapshot -> imageRef.getDownloadUrl()
                        .addOnSuccessListener(uri -> callback.onSuccess(uri.toString()))
                        .addOnFailureListener(e -> callback.onFailure("فشل الحصول على رابط الصورة: " + e.getMessage())))
                .addOnFailureListener(e -> callback.onFailure("فشل رفع الصورة: " + e.getMessage()));
    }


    private void saveServiceData(String title, String description, double price, String providerId, String imageUrl) {
        String id = isEdit ? currentService.id : UUID.randomUUID().toString();

        Service service = new Service();
        service.id = id;
        service.name = title;
        service.description = description;
        service.price = price;
        service.image = imageUrl; // استخدام رابط الصورة الذي تم رفعه أو الصورة القديمة
        service.provider_id = providerId;
        service.category_id = "default_category";
        service.is_active = true;
        service.views_count = 0;

        if (isEdit) {
            serviceController.update(service);
            Toast.makeText(this, "تم تعديل الخدمة بنجاح", Toast.LENGTH_SHORT).show();
        } else {
            serviceController.insert(service);
            Toast.makeText(this, "تم إضافة الخدمة بنجاح", Toast.LENGTH_SHORT).show();
        }

        finish(); // العودة إلى الشاشة السابقة بعد الحفظ
    }

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("تأكيد الحذف")
                .setMessage("هل أنت متأكد أنك تريد حذف هذه الخدمة؟")
                .setPositiveButton("نعم", (dialog, which) -> deleteService())
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void deleteService() {
        if (currentService != null) {
            serviceController.delete(currentService);
            Toast.makeText(this, "تم حذف الخدمة بنجاح", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
