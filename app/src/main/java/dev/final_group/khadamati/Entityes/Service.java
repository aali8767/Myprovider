package dev.final_group.khadamati.Entityes;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "services")
public class Service implements Serializable {
    private static final long serialVersionUID = 1L;

    @PrimaryKey
    @NonNull
    public String id;

    public String provider_id;
    public String name;
    public String description;
    public double price;
    public String image;
    public String category_id;
    public boolean is_active;
    public int views_count;

    public Service() {}
    @Ignore
    public Service(@NonNull String id, String provider_id, String name, String description,
                   double price, String image, String category_id,
                   boolean is_active, int views_count) {
        this.id = id;
        this.provider_id = provider_id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.image = image;
        this.category_id = category_id;
        this.is_active = is_active;
        this.views_count = views_count;
    }
}
