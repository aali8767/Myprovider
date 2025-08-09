package dev.final_group.khadamati.Entityes;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {

    @PrimaryKey
    @NonNull
    public String id;

    public String name;
    public String phone;

    public String image;

    public String password;
    public String profileImageUri;
    public String idImageUri;
    public String userType;

    public Double rating;
   public User() {}
    @Ignore
    public User(@NonNull String id, String name, String phone, String image ,String password, String profileImageUri, String idImageUri ,String userType) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.image = image;
        this.password = password;
        this.profileImageUri = profileImageUri;
        this.idImageUri = idImageUri;
        this.userType = userType;
    }
}
