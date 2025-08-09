package dev.final_group.khadamati.controllers;


import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import dev.final_group.khadamati.Entityes.Notification;
import dev.final_group.khadamati.firestore.NotificationRepository;

import java.util.List;

public class NotificationController extends ViewModel {

    private final NotificationRepository repository;
    private final LiveData<List<Notification>> notifications;

    public NotificationController(NotificationRepository repository, String userId) {
        this.repository = repository;
        // بدء الاستماع لإشعارات المستخدم من فايرستور وتخزينها في قاعدة البيانات المحلية
        repository.listenToUserNotifications(userId);
        // جلب كل الإشعارات المخزنة محلياً (LiveData لعرضها)
        this.notifications = repository.getAll();
    }

    public void insert(Notification item) {
        repository.insert(item);
    }

    public void update(Notification item) {
        repository.update(item);
    }

    public void delete(Notification item) {
        repository.delete(item);
    }
    public LiveData<List<Notification>> getAllOrderedByDate() {
        return repository.getAllOrderedByDate();
    }
    public LiveData<List<Notification>> getAllByUserId(String userId) {
        return repository.getAllByUserId(userId);
    }
    public void markAsRead(String id) {
        repository.markAsRead(id);
    }

    public LiveData<Notification> getById(String id) {
        return repository.getById(id);
    }

    public LiveData<List<Notification>> getAll() {
        return notifications;
    }
}
