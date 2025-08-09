package dev.final_group.khadamati.Entityes;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "provider_details")
public class ProviderDetails {

    @PrimaryKey
    @NonNull
    public String user_id;

    public String national_id;
    public String id_card_image;
    public String address;


    public ProviderDetails() {}
    @Ignore
    public ProviderDetails(@NonNull String user_id, String national_id, String id_card_image, String address) {
        this.user_id = user_id;
        this.national_id = national_id;
        this.id_card_image = id_card_image;
        this.address = address;
    }
}
