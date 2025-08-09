package dev.final_group.khadamati.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import dev.final_group.khadamati.Entityes.ServiceRequest;
import dev.final_group.khadamati.R;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ServiceRequestAdapter extends RecyclerView.Adapter<ServiceRequestAdapter.ViewHolder> {

    private Context context;
    private List<ServiceRequest> requestList;
    private String type; // "pending", "ongoing", "completed"
    private OnRequestActionListener listener;
    private ClientDataFetcher clientDataFetcher;

    public interface OnRequestActionListener {
        void onAccept(ServiceRequest request);
        void onReject(ServiceRequest request);
        void onComplete(ServiceRequest request);
    }

    public interface ClientDataFetcher {
        void fetchClientData(String clientId, ClientDataCallback callback);
    }

    public interface ClientDataCallback {
        void onClientDataLoaded(String name, String phone, String imageUrl, boolean isApproved, float rating);
    }

    public ServiceRequestAdapter(Context context, List<ServiceRequest> requestList, String type, OnRequestActionListener listener, ClientDataFetcher clientDataFetcher) {
        this.context = context;
        this.requestList = requestList;
        this.type = type;
        this.listener = listener;
        this.clientDataFetcher = clientDataFetcher;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_request_provider, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ServiceRequest request = requestList.get(position);

        holder.tvRequestTitle.setText("الخدمة: " + (request.service_id != null ? request.service_id : "غير محدد"));
        holder.tvRequestDescription.setText(request.notes != null ? request.notes : "");
        holder.tvClintAddress.setText("العنوان: " + (request.location_address != null ? request.location_address : "غير محدد"));
        holder.requestTime.setText(formatDateTime(request.request_date));
        holder.tvStatus.setText(getStatusText(request.status));

        if ("pending".equals(type)) {
            holder.containerButtons.setVisibility(View.VISIBLE);
            holder.containerOnProgress.setVisibility(View.GONE);
        } else if ("ongoing".equals(type)) {
            holder.containerOnProgress.setVisibility(View.VISIBLE);
            holder.containerButtons.setVisibility(View.GONE);
        } else {
            holder.containerButtons.setVisibility(View.GONE);
            holder.containerOnProgress.setVisibility(View.GONE);
        }

        holder.btnAccept.setOnClickListener(v -> {
            if (listener != null) listener.onAccept(request);
        });

        holder.btnReject.setOnClickListener(v -> {
            if (listener != null) listener.onReject(request);
        });

        holder.btnCompleteRequest.setOnClickListener(v -> {
            if (listener != null) listener.onComplete(request);
        });

        // 🔹 جلب بيانات العميل من الكنترولر
        if (request.client_id != null && clientDataFetcher != null) {
            clientDataFetcher.fetchClientData(request.client_id, (name, phone, imageUrl, isApproved, rating) -> {
                holder.clintName.setText(name != null ? name : "غير معروف");
                holder.tvClintPhone.setText("رقم الهاتف: " + (phone != null ? phone : "غير متوفر"));

                if (isApproved) {
                    holder.ivApproved.setVisibility(View.VISIBLE);
                    holder.tvApproved.setVisibility(View.VISIBLE);
                } else {
                    holder.ivApproved.setVisibility(View.GONE);
                    holder.tvApproved.setVisibility(View.GONE);
                }

                holder.ratingbar.setRating(rating);
                holder.noRatingYet.setText(String.valueOf(rating));

                Glide.with(context)
                        .load(imageUrl != null ? imageUrl : R.drawable.fake_image)
                        .placeholder(R.drawable.fake_image)
                        .into(holder.clintImage);
            });
        }
    }

    @Override
    public int getItemCount() {
        return requestList != null ? requestList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRequestTitle, tvRequestDescription, tvClintAddress, requestTime, tvStatus;
        TextView clintName, tvClintPhone, tvApproved, noRatingYet;
        ImageView clintImage, ivApproved;
        RatingBar ratingbar;
        Button btnAccept, btnReject, btnCompleteRequest;
        View containerButtons, containerOnProgress;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRequestTitle = itemView.findViewById(R.id.tvRequestTitle);
            tvRequestDescription = itemView.findViewById(R.id.tvRequestDescription);
            tvClintAddress = itemView.findViewById(R.id.tvClintAddress);
            requestTime = itemView.findViewById(R.id.requestTime);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnAccept = itemView.findViewById(R.id.btnAccept);
            btnReject = itemView.findViewById(R.id.btnReject);
            btnCompleteRequest = itemView.findViewById(R.id.btnCompleteRequest);
            containerButtons = itemView.findViewById(R.id.containerButtons);
            containerOnProgress = itemView.findViewById(R.id.containerOnProgress);

            clintName = itemView.findViewById(R.id.clintName);
            tvClintPhone = itemView.findViewById(R.id.tvClintPhone);
            clintImage = itemView.findViewById(R.id.clintImage);
            ivApproved = itemView.findViewById(R.id.ivApproved);
            tvApproved = itemView.findViewById(R.id.tvApproved);
            ratingbar = itemView.findViewById(R.id.ratingbar);
            noRatingYet = itemView.findViewById(R.id.noRatingYet);
        }
    }

    private String formatDateTime(String rawDateTime) {
        if (rawDateTime == null) return "";
        // Try parsing with the original format first
        SimpleDateFormat inputFormat1 = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
        SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy - h:mm a", new Locale("ar"));
        try {
            Date date = inputFormat1.parse(rawDateTime);
            return outputFormat.format(date);
        } catch (ParseException e) {
            // If the first format fails, try the other format
            SimpleDateFormat inputFormat2 = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            try {
                Date date = inputFormat2.parse(rawDateTime);
                return outputFormat.format(date);
            } catch (ParseException ex) {
                // If both formats fail, return the original string
                return rawDateTime;
            }
        }
    }

    private String getStatusText(String status) {
        if (status == null) return "غير محدد";
        switch (status) {
            case "pending":
                return "قيد الانتظار";
            case "accepted":
                return "تم القبول";
            case "rejected":
                return "مرفوض";
            case "completed":
                return "مكتمل";
            default:
                return status;
        }
    }
}
