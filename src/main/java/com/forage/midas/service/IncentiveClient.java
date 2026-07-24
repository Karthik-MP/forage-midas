package com.forage.midas.service;

import com.forage.midas.domain.IncentiveRequest;
import com.forage.midas.domain.IncentiveResponse;
import com.forage.midas.domain.TransactionMessage;
import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class IncentiveClient {

    private final RestTemplate restTemplate;
    private final String incentiveApiUrl;

    public IncentiveClient(RestTemplate restTemplate, @Value("${app.incentive-api.url}") String incentiveApiUrl) {
        this.restTemplate = restTemplate;
        this.incentiveApiUrl = incentiveApiUrl;
    }

    public BigDecimal fetchIncentive(TransactionMessage message) {
        IncentiveResponse response = restTemplate.postForObject(
                incentiveApiUrl,
                new IncentiveRequest(message.senderId(), message.recipientId(), message.amount()),
                IncentiveResponse.class
        );
        if (response == null || response.incentiveAmount() == null) {
            return BigDecimal.ZERO;
        }
        return response.incentiveAmount().max(BigDecimal.ZERO);
    }
}
