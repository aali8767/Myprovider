package dev.final_group.khadamati.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import dev.final_group.khadamati.Entityes.Notification;
import dev.final_group.khadamati.R;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class NotificationAdapter_PR extends RecyclerView.Adapter<NotificationAdapter_PR.NotificationViewHolder> {

    private List<Notification> notifications;

    // مستمع الحذف
    public interface OnNotificationDeleteListener {
        void onDelete(Notification notification, int position);
    }

    private OnNotificationDeleteListener deleteListener;

    public void setOnNotificationDeleteListener(OnNotificationDeleteListener listener) {
        this.deleteListener = listener;
    }

    public NotificationAdapter_PR(List<Notification> notifications) {
        this.notifications = notifications;
    }

    public void setNotifications(List<Notification> notifications) {
        this.notifications = notifications;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_notification_provider, parent, false);
        return new NotificationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        Notification notification = notifications.get(position);

        // عرض التاريخ بشكل مرتب
        holder.notificationDateTime.setText(formatDateTime(notification.created_at));

        // عرض عنوان الإشعار
        holder.notificationTitle.setText(notification.type != null ? notification.type : "إشعار جديد");

        // عرض رسالة الإشعار
        holder.notificationMessage.setText(notification.message != null ? notification.message : "");

        // عرض التقييم إذا كان موجودًا، إخفاؤه إذا لم يكن
        if (notification.rating > 0) {
            holder.ratingBar.setVisibility(View.VISIBLE);
            holder.ratingBar.setRating(notification.rating);
        } else {
            holder.ratingBar.setVisibility(View.GONE);
        }

        // حدث حذف الإشعار عند الضغط على الزر
        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDelete(notification, position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return notifications == null ? 0 : notifications.size();
    }

    static class NotificationViewHolder extends RecyclerView.ViewHolder {
        TextView notificationDateTime, notificationTitle, notificationMessage;
        RatingBar ratingBar;
        Button btnDelete;

        public NotificationViewHolder(@NonNull View itemView) {
            super(itemView);
            notificationDateTime = itemView.findViewById(R.id.notificationDateTime);
            notificationTitle = itemView.findViewById(R.id.notificationTitle);
            notificationMessage = itemView.findViewById(R.id.notificationMessage);
            ratingBar = itemView.findViewById(R.id.ratingbar1);
            btnDelete = itemView.findViewById(R.id.btnDeleteNotification);

            // اختبار للتأكد أن RatingBar موجود
            if (ratingBar == null) {
                throw new RuntimeException("RatingBar with id 'ratingbar1' not found in item_notification_provider.xml");
            }

            // اختبار للتأكد أن الزر موجود
            if (btnDelete == null) {
                throw new RuntimeException("Button with id 'btnDeleteNotification' not found in item_notification_provider.xml");
            }
        }
    }

    private String formatDateTime(String rawDateTime) {
        if (rawDateTime == null) return "";

        // Try parsing with the original format first
        SimpleDateFormat inputFormatWithT = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault());
        // Add a format for dates that might already be in the desired output locale but need parsing
        SimpleDateFormat inputFormatArabic = new SimpleDateFormat("dd/MM/yyyy hh:mm a", new Locale("ar"));
        SimpleDateFormat outputFormat = new SimpleDateFormat("dd/MM/yyyy - h:mm a", new Locale("ar"));

        try {
            Date date = inputFormatWithT.parse(rawDateTime);
            return outputFormat.format(date);
        } catch (ParseException e) {
            // If parsing with 'T' fails, try the Arabic format
            try {
                Date date = inputFormatArabic.parse(rawDateTime);
                return outputFormat.format(date); // Re-format to ensure consistency if needed, or just return rawDateTime if it's already correct
            } catch (ParseException ex) {
                return rawDateTime; // إذا لم ينجح التحويل بأي من الصيغ، عرض النص الخام
            }
        }
    }
}
