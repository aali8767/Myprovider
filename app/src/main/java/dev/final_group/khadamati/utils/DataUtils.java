package dev.final_group.khadamati.utils;

import android.content.Context;
import android.util.Log;


import dev.final_group.khadamati.AppDatabase;
import dev.final_group.khadamati.Entityes.Category;
import dev.final_group.khadamati.Entityes.Company;
import dev.final_group.khadamati.Entityes.Notification;
import dev.final_group.khadamati.Entityes.ProviderDetails;
import dev.final_group.khadamati.Entityes.Rating;
import dev.final_group.khadamati.Entityes.Service;
import dev.final_group.khadamati.Entityes.ServiceRequest;
import dev.final_group.khadamati.Entityes.User;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.UUID;

public class DataUtils {

    public static void insertSampleData(Context context, AppDatabase db) {
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        // Users
        User user1 = new User();
        user1.id = "user_1";
        user1.name = "Ahmed";
        user1.phone = "0591234567";
        user1.image = "";

        db.userDao().insert(user1);
        firestore.collection("users").document(user1.id).set(user1);
        Log.d("ROOM_TEST", "Inserted user: " + db.userDao().getById("user_1"));

        // Categories
        Category cat1 = new Category();
        cat1.name = "Electrician";
        cat1.description = "Electrical maintenance";

        db.categoryDao().insert(cat1);
        firestore.collection("categories").add(cat1);

        // Company
        Company company = new Company();
        company.owner_id = "user_1";
        company.company_name = "Tech Solutions";
        company.is_verified = true;
        company.description = "Tech company";
        company.address = "Gaza";
        company.latitude = 31.5;
        company.longitude = 34.47;

        db.companyDao().insert(company);
        firestore.collection("companies").add(company);

        // Notification
        Notification noti = new Notification();
        noti.id = UUID.randomUUID().toString();
        noti.user_id = "user_1";
        noti.type = "info";
        noti.message = "Welcome!";
        noti.is_read = false;
        noti.created_at = "2025-06-21";
        noti.target_type = "service";
        noti.target_id = "service_1";

        db.notificationDao().insert(noti);
        firestore.collection("notifications").document(noti.id).set(noti);

        // ProviderDetails
        ProviderDetails pd = new ProviderDetails();
        pd.user_id = "user_1";
        pd.national_id = "123456789";
        pd.id_card_image = "";
        pd.address = "Gaza";


        db.providerDetailsDao().insert(pd);
        firestore.collection("providerdetails").document(pd.user_id).set(pd);

        // Rating
        Rating rating = new Rating();
        rating.id = UUID.randomUUID().toString();
        rating.service_id = "service_1";
        rating.provider_id = "user_1";
        rating.client_id = "user_1";
        rating.rating = 5;
        rating.comment = "Excellent!";
        rating.created_at = "2025-06-21";

        db.ratingDao().insert(rating);
        firestore.collection("ratings").document(rating.id).set(rating);

        // Service
        Service service = new Service();
        service.id = "service_1";
        service.provider_id = "user_1";
        service.name = "Wiring Service";
        service.description = "House wiring";
        service.price = 100;
        service.image = "";
        service.category_id = cat1.name;
        service.is_active = true;
        service.views_count = 0;

        db.serviceDao().insert(service);
        firestore.collection("services").document(service.id).set(service);

        // Service Request
        ServiceRequest request = new ServiceRequest();
        request.id = UUID.randomUUID().toString();
        request.service_id = "service_1";
        request.client_id = "user_1";
        request.provider_id = "user_1";
        request.request_date = "2025-06-21";
        request.status = "pending";
        request.notes = "Please do it quickly";
        request.price = 100;
        request.location_address = "Gaza";
        request.latitude = 31.5;
        request.longitude = 34.47;

        db.serviceRequestDao().insert(request);
        firestore.collection("servicerequests").document(request.id).set(request);
    }

    public static void seedCategories(Context context, AppDatabase db) {
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();

        Category cat1 = new Category();
        cat1.name = "كهرباء";
        cat1.description = "خدمات كهربائية";
        db.categoryDao().insert(cat1);
        firestore.collection("categories").add(cat1);

        Category cat2 = new Category();
        cat2.name = "سباكة";
        cat2.description = "خدمات السباكة";
        db.categoryDao().insert(cat2);
        firestore.collection("categories").add(cat2);

        Category cat3 = new Category();
        cat3.name = "نجارة";
        cat3.description = "خدمات النجارة";
        db.categoryDao().insert(cat3);
        firestore.collection("categories").add(cat3);

        Category cat4 = new Category();
        cat4.name = "دهان";
        cat4.description = "خدمات الدهان والطلاء";
        db.categoryDao().insert(cat4);
        firestore.collection("categories").add(cat4);

        Category cat5 = new Category();
        cat5.name = "تنظيف";
        cat5.description = "خدمات التنظيف";
        db.categoryDao().insert(cat5);
        firestore.collection("categories").add(cat5);
    }
}
