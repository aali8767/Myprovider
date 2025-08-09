package dev.final_group.khadamati.screens.client;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import dev.final_group.khadamati.AppDatabase;
import dev.final_group.khadamati.controllers.NotificationController;
import dev.final_group.khadamati.controllers.ServiceRequestController;
import dev.final_group.khadamati.databinding.ActivityRequestServiceBinding;
import dev.final_group.khadamati.Entityes.Notification;
import dev.final_group.khadamati.Entityes.Service;
import dev.final_group.khadamati.Entityes.ServiceRequest;
import dev.final_group.khadamati.firestore.NotificationRepository;
import dev.final_group.khadamati.firestore.ServiceRequestRepository;
import dev.final_group.khadamati.utils.SharedPreferencesUtils;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.UUID;

public class RequestServiceActivity extends AppCompatActivity {

    private ActivityRequestServiceBinding binding;
    private Calendar calendar;
    private ServiceRequestController serviceRequestController;
    private NotificationController notificationController;
    private Service service;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRequestServiceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // استقبال الخدمة المرسلة
        service = (Service) getIntent().getSerializableExtra("service");

        // تجهيز AppDatabase
        AppDatabase database = AppDatabase.getInstance(this);

        // جلب userId الحالي من SharedPreferencesUtils
        String currentUserId = SharedPreferencesUtils.getUserId(this);

        // إعداد الكونترولر الخاص بالطلبات
        serviceRequestController = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @Override
            public <T extends androidx.lifecycle.ViewModel> T create(Class<T> modelClass) {
                return (T) new ServiceRequestController(new ServiceRequestRepository(database));
            }
        }).get(ServiceRequestController.class);

        // إعداد الكونترولر الخاص بالإشعارات مع userId
        notificationController = new ViewModelProvider(this, new ViewModelProvider.Factory() {
            @Override
            public <T extends androidx.lifecycle.ViewModel> T create(Class<T> modelClass) {
                return (T) new NotificationController(new NotificationRepository(database), currentUserId);
            }
        }).get(NotificationController.class);

        // التاريخ
        binding.dateEt.setOnClickListener(view -> {
            calendar = Calendar.getInstance();
            new DatePickerDialog(this, (view1, year, month, dayOfMonth) -> {
                String selectedDate = dayOfMonth + "/" + (month + 1) + "/" + year;
                binding.dateEt.setText(selectedDate);
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        // الوقت
        binding.timeEt.setOnClickListener(view -> {
            MaterialTimePicker picker = new MaterialTimePicker.Builder()
                    .setTimeFormat(TimeFormat.CLOCK_12H)
                    .setHour(12)
                    .setMinute(0)
                    .setTitleText("اختر الوقت")
                    .build();

            picker.show(getSupportFragmentManager(), "TIME_PICKER");

            picker.addOnPositiveButtonClickListener(dialog -> {
                int hour = picker.getHour();
                int minute = picker.getMinute();
                String period = hour >= 12 ? "م" : "ص";
                int hourFormatted = (hour > 12) ? hour - 12 : hour;
                hourFormatted = (hourFormatted == 0) ? 12 : hourFormatted;
                String selectedTime = String.format(Locale.getDefault(), "%02d:%02d %s", hourFormatted, minute, period);
                binding.timeEt.setText(selectedTime);
            });
        });

        // عند الضغط على زر تأكيد الطلب
        binding.confirmRequestBt.setOnClickListener(view -> {
            String description = binding.requestDescriptionEt.getText().toString().trim();
            String date = binding.dateEt.getText().toString().trim();
            String time = binding.timeEt.getText().toString().trim();
            String location = binding.locationEt.getText().toString().trim();

            if (description.isEmpty() || date.isEmpty() || time.isEmpty() || location.isEmpty()) {
                Toast.makeText(this, "يرجى تعبئة جميع الحقول", Toast.LENGTH_SHORT).show();
                return;
            }

            String requestId = UUID.randomUUID().toString();
            String dateTime = date + " " + time;
            String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                    .format(Calendar.getInstance().getTime());

            // إنشاء الطلب
            ServiceRequest request = new ServiceRequest();
            request.id = requestId;
            request.client_id = currentUserId;
            request.service_id = service.id;
            request.provider_id = service.provider_id;
            request.status = "pending";
            request.notes = description;
            request.request_date = dateTime;
            request.price = service.price;
            request.location_address = location;

            // إضافة الطلب
            serviceRequestController.insert(request);

            // إرسال إشعار لصاحب الخدمة
            Notification notification = new Notification(
                    UUID.randomUUID().toString(),
                    service.provider_id,
                    "service_request",
                    "تم تقديم طلب جديد لخدمتك: " + service.name,
                    false,
                    currentDate,
                    "service",
                    service.id,
                    0
            );
            notificationController.insert(notification);

            Toast.makeText(this, "تم إرسال الطلب بنجاح", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
