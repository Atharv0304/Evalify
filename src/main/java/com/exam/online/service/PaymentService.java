package com.exam.online.service;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Service
public class PaymentService {

    @Value("${razorpay.key.id}")
    private String razorpayKeyId;

    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;

    @Value("${razorpay.subscription.amount}")
    private Integer subscriptionAmount;

    public String createOrder(Integer userId) throws RazorpayException {
        RazorpayClient client = new RazorpayClient(razorpayKeyId, razorpayKeySecret);
        
        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", subscriptionAmount); // Amount in paise (₹500 = 50000 paise)
        orderRequest.put("currency", "INR");
        orderRequest.put("receipt", "order_rcptid_" + userId);
        
        Order order = client.orders.create(orderRequest);
        return order.get("id");
    }

    public boolean verifyPaymentSignature(String orderId, String paymentId, String signature) {
        try {
            String payload = orderId + "|" + paymentId;
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(razorpayKeySecret.getBytes(), "HmacSHA256");
            mac.init(secretKey);
            byte[] hash = mac.doFinal(payload.getBytes());
            String generatedSignature = Base64.getEncoder().encodeToString(hash);
            return generatedSignature.equals(signature);
        } catch (Exception e) {
            return false;
        }
    }

    public String getRazorpayKeyId() {
        return razorpayKeyId;
    }

    public Integer getSubscriptionAmount() {
        return subscriptionAmount;
    }
}
