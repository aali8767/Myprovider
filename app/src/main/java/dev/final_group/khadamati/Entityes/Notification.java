package dev.final_group.khadamati.Entityes;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "notifications")
public class Notification {

    @PrimaryKey
    @NonNull
    public String id;

    public String user_id;
    public String type;
    public String message;
    public boolean is_read;
    public String created_at;
    public String target_type;
    public String target_id;


    public float rating;

    public Notification() {}

    @Ignore
    public Notification(@NonNull String id, String user_id, String type, String message,
                        boolean is_read, String created_at, String target_type, String target_id, float rating) {
        this.id = id;
        this.user_id = user_id;
        this.type = type;
        this.message = message;
        this.is_read = is_read;
        this.created_at = created_at;
        this.target_type = target_type;
        this.target_id = target_id;
        this.rating = rating;
    }
}
