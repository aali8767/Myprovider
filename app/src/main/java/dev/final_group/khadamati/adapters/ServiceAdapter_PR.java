package dev.final_group.khadamati.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import dev.final_group.khadamati.Entityes.Service;
import dev.final_group.khadamati.R;

import java.util.ArrayList;
import java.util.List;

public class ServiceAdapter_PR extends RecyclerView.Adapter<ServiceAdapter_PR.ServiceViewHolder> {

    private List<Service> services = new ArrayList<>();

    public interface OnItemClickListener {
        void onItemClick(Service service);
    }

    private OnItemClickListener listener;

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setServices(List<Service> services) {
        this.services = services;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ServiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_my_service, parent, false);
        return new ServiceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ServiceViewHolder holder, int position) {
        Service service = services.get(position);

        holder.serviceNameTv.setText(service.name);
        holder.serviceDescriptionTv.setText(service.description);

        if (service.image != null && !service.image.isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(service.image)
                    .placeholder(R.drawable.image1)
                    .into(holder.ivServiceImage);
        } else {
            holder.ivServiceImage.setImageResource(R.drawable.image1);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(service);
            }
        });
    }

    @Override
    public int getItemCount() {
        return services.size();
    }

    static class ServiceViewHolder extends RecyclerView.ViewHolder {
        ImageView ivServiceImage;
        TextView serviceNameTv, serviceDescriptionTv;

        public ServiceViewHolder(@NonNull View itemView) {
            super(itemView);
            ivServiceImage = itemView.findViewById(R.id.ivServiceImage);
            serviceNameTv = itemView.findViewById(R.id.serviceNameTv);
            serviceDescriptionTv = itemView.findViewById(R.id.serviceDescriptionTv);
        }
    }
}
