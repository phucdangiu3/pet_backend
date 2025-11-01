package com.example.backend_project.controller;

import com.example.backend_project.entity.Payment;
import com.example.backend_project.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    /** 🔹 1. Tạo link thanh toán VNPay */
    @PostMapping("/create-qr")
    public Map<String, Object> createPayment(
            @RequestBody Map<String, Object> body,
            HttpServletRequest request
    ) {
        String orderId = (String) body.get("orderId");
        double amount = Double.parseDouble(body.get("amount").toString());
        String ipAddr = request.getRemoteAddr();

        String paymentUrl = paymentService.createPaymentUrl(orderId, amount, ipAddr);
        return Map.of("paymentUrl", paymentUrl);
    }

    /** 🔹 2. VNPay redirect về để check */
    @GetMapping("/check-payment-vnpay")
    public Map<String, Object> checkPayment(@RequestParam Map<String, String> params) {
        SortedMap<String, String> sorted = new TreeMap<>(params);
        boolean verified = paymentService.verifySignature(sorted);

        if (!verified) {
            return Map.of("success", false, "message", "Chữ ký không hợp lệ");
        }

        String responseCode = sorted.get("vnp_ResponseCode");
        if ("00".equals(responseCode)) {
            String orderId = sorted.get("vnp_TxnRef");
            Payment payment = paymentService.markAsPaid(orderId);
            return Map.of(
                    "success", true,
                    "message", "Thanh toán thành công",
                    "orderId", orderId,
                    "payment", payment
            );
        } else {
            return Map.of("success", false, "message", "Thanh toán thất bại, mã lỗi: " + responseCode);
        }
    }

    /** 🔹 3. Admin đánh dấu thủ công (nếu cần) */
    @PostMapping("/mark-paid")
    public Map<String, Object> markPaid(@RequestBody Map<String, Object> body) {
        String orderId = (String) body.get("orderId");
        Payment payment = paymentService.markAsPaid(orderId);
        return Map.of("status", "OK", "message", "Cập nhật thanh toán thành công", "data", payment);
    }
}
