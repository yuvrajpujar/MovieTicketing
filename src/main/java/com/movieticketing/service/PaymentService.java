package com.movieticketing.service;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    @Value("${stripe.api.key}")
    private String stripeApiKey;

    private final Environment environment;

    public PaymentService(Environment environment) {
        this.environment = environment;
    }

    public PaymentIntent createPaymentIntent(Long amountInCents, String currency) {
        if (isLocalProfile()) {
            // Mock for local testing
            PaymentIntent mock = new PaymentIntent();
            mock.setId("pi_mock_" + System.currentTimeMillis());
            mock.setStatus("requires_payment_method");
            return mock;
        }
        try {
            Stripe.apiKey = stripeApiKey;

            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                    .setAmount(amountInCents)
                    .setCurrency(currency)
                    .build();

            return PaymentIntent.create(params);
        } catch (StripeException e) {
            throw new RuntimeException("Payment creation failed", e);
        }
    }

    public PaymentIntent confirmPaymentIntent(String paymentIntentId) {
        if (isLocalProfile()) {
            // Mock for local testing
            PaymentIntent mock = new PaymentIntent();
            mock.setId(paymentIntentId);
            mock.setStatus("succeeded");
            return mock;
        }
        try {
            Stripe.apiKey = stripeApiKey;

            PaymentIntent paymentIntent = PaymentIntent.retrieve(paymentIntentId);
            return paymentIntent.confirm();
        } catch (StripeException e) {
            throw new RuntimeException("Payment confirmation failed", e);
        }
    }

    private boolean isLocalProfile() {
        return environment.matchesProfiles("local");
    }
}