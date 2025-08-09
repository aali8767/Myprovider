package dev.final_group.khadamati.daos;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import dev.final_group.khadamati.Entityes.Notification;

import java.util.List;

@Dao
public interface NotificationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Notification notification);

    @Update
    void update(Notification notification);

    @Delete
    void delete(Notification notification);

    @Query("SELECT * FROM notifications WHERE id = :id LIMIT 1")
    LiveData<Notification> getById(String id);

    @Query("SELECT * FROM notifications")
    LiveData<List<Notification>> getAll();
    @Query("SELECT * FROM notifications ORDER BY created_at DESC")
    LiveData<List<Notification>> getAllOrderedByDate();

    @Query("SELECT * FROM notifications WHERE user_id = :userId ORDER BY created_at DESC")
    LiveData<List<Notification>> getAllByUserId(String userId);
    @Query("UPDATE notifications SET is_read = 1 WHERE id = :id")
    void markAsRead(String id);

}
