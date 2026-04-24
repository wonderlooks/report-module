package com.example.reportsystem.service;

import com.example.reportsystem.entity.ReportSubscription;
import com.example.reportsystem.repository.ReportSubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportSubscriptionService {

    private final ReportSubscriptionRepository subscriptionRepository;

    public ReportSubscription subscribe(ReportSubscription subscription) {
        return subscriptionRepository.save(subscription);
    }

    public List<ReportSubscription> getSubscriptionsByUserId(Long userId) {
        return subscriptionRepository.findByUserId(userId);
    }

    public void unsubscribe(Long id) {
        ReportSubscription subscription = subscriptionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subscription not found"));
        subscription.setIsActive(false);
        subscriptionRepository.save(subscription);
    }
}
