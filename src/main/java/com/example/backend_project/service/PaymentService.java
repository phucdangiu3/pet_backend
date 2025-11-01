package com.example.backend_project.service;

import com.example.backend_project.entity.Payment;
import com.example.backend_project.entity.Order;
import com.example.backend_project.repository.PaymentRepository;
import com.example.backend_project.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private OrderRepository orderRepository;

    private final String vnp_TmnCode = "EU34Z09C";
    private final String vnp_HashSecret = "YEFITI6TNUNB00IP6VHL0P2NC4YGEKNI";
    private final String vnp_Url = "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html";
    private final String returnUrl = "http://localhost:3000/payment-result";

    public String createPaymentUrl(String orderId, double amount, String ipAddr) {
        try {
            SortedMap<String, String> params = new TreeMap<>();
            params.put("vnp_Version", "2.1.0");
            params.put("vnp_Command", "pay");
            params.put("vnp_TmnCode", vnp_TmnCode);
            params.put("vnp_Amount", String.valueOf((long) (amount * 100))); // *100 theo VNPay
            params.put("vnp_CurrCode", "VND");
            params.put("vnp_TxnRef", orderId);
            params.put("vnp_OrderInfo", "Thanh toan don hang " + orderId);
            params.put("vnp_OrderType", "other");
            params.put("vnp_Locale", "vn");
            params.put("vnp_IpAddr", ipAddr);
            params.put("vnp_ReturnUrl", returnUrl);
            params.put("vnp_CreateDate",
                    DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(java.time.LocalDateTime.now()));


            String query = params.entrySet().stream()
                    .map(e -> e.getKey() + "=" + URLEncoder.encode(e.getValue(), StandardCharsets.US_ASCII))
                    .collect(Collectors.joining("&"));

            String hashData = params.entrySet().stream()
                    .map(e -> e.getKey() + "=" + e.getValue())
                    .collect(Collectors.joining("&"));

            String secureHash = hmacSHA512(vnp_HashSecret, hashData);
            String paymentUrl = vnp_Url + "?" + query + "&vnp_SecureHash=" + secureHash;


            Payment payment = new Payment();
            payment.setOrderId(orderId);
            payment.setAmount(amount);
            payment.setPaymentUrl(paymentUrl);
            paymentRepository.save(payment);

            return paymentUrl;
        } catch (Exception e) {
            throw new RuntimeException("Error generating VNPay URL: " + e.getMessage());
        }
    }

    private String hmacSHA512(String key, String data) throws Exception {
        Mac hmac512 = Mac.getInstance("HmacSHA512");
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA512");
        hmac512.init(secretKey);
        byte[] bytes = hmac512.doFinal(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder(2 * bytes.length);
        for (byte b : bytes) sb.append(String.format("%02x", b & 0xff));
        return sb.toString();
    }

    public boolean verifySignature(SortedMap<String, String> params) {
        try {
            String receivedHash = params.remove("vnp_SecureHash");
            String hashData = params.entrySet().stream()
                    .map(e -> e.getKey() + "=" + e.getValue())
                    .collect(Collectors.joining("&"));
            String calculatedHash = hmacSHA512(vnp_HashSecret, hashData);
            return calculatedHash.equalsIgnoreCase(receivedHash);
        } catch (Exception e) {
            return false;
        }
    }


    public Payment markAsPaid(String orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId);
        if (payment == null) throw new RuntimeException("Payment not found");
        payment.setPaid(true);
        payment.setPaidAt(Instant.now());
        paymentRepository.save(payment);

        // Cập nhật Order
        Order order = orderRepository.findByOrderCode(orderId);
        if (order != null) {
            order.setIsPaid(true);
            order.setPaidAt(Instant.now());
            orderRepository.save(order);
        }

        return payment;
    }
}
