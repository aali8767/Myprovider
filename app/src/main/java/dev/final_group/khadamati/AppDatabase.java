package dev.final_group.khadamati;



import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import dev.final_group.khadamati.Entityes.Category;
import dev.final_group.khadamati.Entityes.Company;
import dev.final_group.khadamati.Entityes.Notification;
import dev.final_group.khadamati.Entityes.ProviderDetails;
import dev.final_group.khadamati.Entityes.Rating;
import dev.final_group.khadamati.Entityes.Service;
import dev.final_group.khadamati.Entityes.ServiceRequest;
import dev.final_group.khadamati.Entityes.User;
import dev.final_group.khadamati.daos.CategoryDao;
import dev.final_group.khadamati.daos.CompanyDao;
import dev.final_group.khadamati.daos.NotificationDao;
import dev.final_group.khadamati.daos.ProviderDetailsDao;
import dev.final_group.khadamati.daos.RatingDao;
import dev.final_group.khadamati.daos.ServiceDao;
import dev.final_group.khadamati.daos.ServiceRequestDao;
import dev.final_group.khadamati.daos.UserDao;

@Database(
        entities = {
                Category.class,
                Company.class,
                Notification.class,
                ProviderDetails.class,
                Rating.class,
                Service.class,
                ServiceRequest.class,
                User.class
        },
        version = 10,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    public abstract CategoryDao categoryDao();
    public abstract CompanyDao companyDao();
    public abstract NotificationDao notificationDao();
    public abstract ProviderDetailsDao providerDetailsDao();
    public abstract RatingDao ratingDao();
    public abstract ServiceDao serviceDao();
    public abstract ServiceRequestDao serviceRequestDao();
    public abstract UserDao userDao();

    private static volatile AppDatabase INSTANCE;

    public static AppDatabase getInstance(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                                    AppDatabase.class, "my_provider_db")
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
