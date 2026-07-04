package com.example.medicinedemo.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AlertSubscriberService {

    public void handleAlert(String message) {
        try {
            log.info("📥 Nhận được message từ Redis Pub/Sub");
            log.info("📝 Raw message: {}", message);

            // Parse JSON thủ công (lấy type và message)
            String type = extractValue(message, "type");
            String msg = extractValue(message, "message");
            String topic = extractValue(message, "topicListen");

            // Hiển thị thông báo
            displayAlert(type, msg, topic);

        } catch (Exception e) {
            log.error("❌ Lỗi xử lý message: {}", e.getMessage());
            displayRawAlert(message);
        }
    }

    /**
     * Trích xuất giá trị từ JSON string thủ công
     */
    private String extractValue(String json, String key) {
        String searchKey = "\"" + key + "\"";
        int keyIndex = json.indexOf(searchKey);
        if (keyIndex == -1) return null;

        int colonIndex = json.indexOf(":", keyIndex);
        if (colonIndex == -1) return null;

        int startQuote = json.indexOf("\"", colonIndex + 1);
        if (startQuote == -1) return null;

        int endQuote = json.indexOf("\"", startQuote + 1);
        if (endQuote == -1) return null;

        return json.substring(startQuote + 1, endQuote);
    }

    /**
     * Hiển thị thông báo dạng Dashboard
     */
    private void displayAlert(String type, String message, String topic) {
        System.out.println("\n========================================");
        System.out.println("📢 === THÔNG BÁO DASHBOARD QUẢN LÝ ===");
        System.out.println("========================================");
        if (topic != null && !topic.isEmpty()) {
            System.out.println("📌 Topic: " + topic);
        }
        System.out.println("🏷️  Type : " + (type != null ? type : "UNKNOWN"));
        System.out.println("📝 Nội dung: " + (message != null ? message : "Không có nội dung"));
        System.out.println("========================================\n");

        log.info("=== THÔNG BÁO DASHBOARD QUẢN LÝ ===");
        log.info("Type : {}", type != null ? type : "UNKNOWN");
        log.info("Nội dung: {}", message != null ? message : "Không có nội dung");
        log.info("========================================");
    }

    /**
     * Hiển thị raw message nếu parse thất bại
     */
    private void displayRawAlert(String message) {
        System.out.println("\n========================================");
        System.out.println("📢 === THÔNG BÁO DASHBOARD QUẢN LÝ ===");
        System.out.println("========================================");
        System.out.println("📝 Raw Message: " + message);
        System.out.println("========================================\n");
    }
}