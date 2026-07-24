package com.forage.midas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.forage.midas.domain.TransactionMessage;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

class IncentiveClientTest {

    private MockRestServiceServer mockServer;
    private IncentiveClient incentiveClient;

    @BeforeEach
    void setUp() {
        RestTemplate restTemplate = new RestTemplate();
        mockServer = MockRestServiceServer.createServer(restTemplate);
        incentiveClient = new IncentiveClient(restTemplate, "http://localhost:8081/incentive");
    }

    @Test
    void fetchIncentive_returnsValueFromApi() {
        mockServer.expect(requestTo("http://localhost:8081/incentive"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().json("{\"senderId\":1,\"recipientId\":2,\"amount\":50.00}"))
                .andRespond(withSuccess("{\"incentiveAmount\":5.25}", MediaType.APPLICATION_JSON));

        BigDecimal amount = incentiveClient.fetchIncentive(new TransactionMessage(1L, 2L, new BigDecimal("50.00")));

        assertThat(amount).isEqualByComparingTo("5.25");
        mockServer.verify();
    }
}
