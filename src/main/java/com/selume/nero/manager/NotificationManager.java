package com.selume.nero.manager;

import java.util.concurrent.CopyOnWriteArrayList;

public class NotificationManager {
    private final CopyOnWriteArrayList<NotificationInstance> notifications = new CopyOnWriteArrayList<>();

    public void add(String title, String message, Type type) {
        notifications.add(new NotificationInstance(title, message, type));
    }

    public void update() {
        notifications.removeIf(NotificationInstance::isFinished);
    }

    public CopyOnWriteArrayList<NotificationInstance> getNotifications() {
        return notifications;
    }

    public static class NotificationInstance {
        public String title, message;
        public Type type;
        public long start;
        public long duration = 2500;

        public NotificationInstance(String title, String message, Type type) {
            this.title = title;
            this.message = message;
            this.type = type;
            this.start = System.currentTimeMillis();
        }

        public boolean isFinished() {
            return System.currentTimeMillis() - start > duration + 500;
        }

        public double getAnimProgress() {
            long elapsed = System.currentTimeMillis() - start;
            if (elapsed < 400) return Math.pow(elapsed / 400.0, 0.5); // 滑入
            if (elapsed > duration) return 1.0 - ((elapsed - duration) / 500.0); // 滑出
            return 1.0;
        }
    }

    public enum Type { ENABLE, DISABLE, INFO }
}