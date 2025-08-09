package dev.final_group.khadamati.adapters_client;



import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import dev.final_group.khadamati.Entityes.ServiceRequest;
import dev.final_group.khadamati.R;

import java.util.List;

public class MyRequestsAdapter extends RecyclerView.Adapter<MyRequestsAdapter.RequestViewHolder> {

    private final Context context;
    private final List<ServiceRequest> requestsList;
    private final OnRequestInteractionListener listener;

    public interface OnRequestInteractionListener {
        void onCompleteRequest(ServiceRequest request);
        void onRateRequest(ServiceRequest request);
    }

    public MyRequestsAdapter(Context context, List<ServiceRequest> requestsList, OnRequestInteractionListener listener) {
        this.context = context;
        this.requestsList = requestsList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_request, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        ServiceRequest request = requestsList.get(position);

        holder.serviceName.setText(request.notes);
        holder.serviceDescription.setText(request.location_address);
        holder.tvStatus.setText(getStatusText(request.status));
        holder.tvStatus.setTextColor(getStatusColor(request.status));

        // تحميل صورة الخدمة إذا أردت لاحقًا باستخدام Glide
        // Glide.with(context).load(imageUrl).into(holder.serviceImage);

        if ("ongoing".equals(request.status)) {
            holder.btnCompleteRequest.setVisibility(View.VISIBLE);
            holder.reviewButton.setVisibility(View.GONE);
        } else if ("completed".equals(request.status)) {
            holder.btnCompleteRequest.setVisibility(View.GONE);
            holder.reviewButton.setVisibility(View.VISIBLE);
        } else {
            holder.btnCompleteRequest.setVisibility(View.GONE);
            holder.reviewButton.setVisibility(View.GONE);
        }

        holder.btnCompleteRequest.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCompleteRequest(request);
            }
        });

        holder.reviewButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRateRequest(request);
            }
        });
    }

    private String getStatusText(String status) {
        switch (status) {
            case "pending":
                return "في الانتظار";
            case "ongoing":
                return "جار التنفيذ";
            case "completed":
                return "مكتمل";
            case "rejected":
                return "مرفوض";
            default:
                return status;
        }
    }

    private int getStatusColor(String status) {
        switch (status) {
            case "pending":
                return context.getColor(R.color.pending_status);
            case "ongoing":
                return context.getColor(R.color.underway_status);
            case "completed":
                return context.getColor(R.color.underway_status);
            case "rejected":
                return context.getColor(R.color.gray);
            default:
                return context.getColor(R.color.black);
        }
    }

    @Override
    public int getItemCount() {
        return requestsList.size();
    }

    public static class RequestViewHolder extends RecyclerView.ViewHolder {
        ImageView serviceImage;
        TextView serviceName, serviceDescription, tvStatus;
        Button reviewButton, btnCompleteRequest;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            serviceImage = itemView.findViewById(R.id.serviceImage);
            serviceName = itemView.findViewById(R.id.serviceName);
            serviceDescription = itemView.findViewById(R.id.serviceDescription);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            reviewButton = itemView.findViewById(R.id.reviewButton);
            btnCompleteRequest = itemView.findViewById(R.id.btnCompleteRequest);
        }
    }
}
