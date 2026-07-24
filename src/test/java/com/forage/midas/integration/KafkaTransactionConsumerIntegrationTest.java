package com.forage.midas.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.forage.midas.domain.TransactionMessage;
import com.forage.midas.persistence.TransactionRepository;
import com.forage.midas.persistence.UserEntity;
import com.forage.midas.persistence.UserRepository;
import com.forage.midas.service.IncentiveClient;
import java.math.BigDecimal;
import java.time.Duration;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@EmbeddedKafka(partitions = 1, topics = {"transactions"})
@DirtiesContext
@TestPropertySource(properties = {
        "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
        "app.kafka.transaction-topic=transactions",
        "spring.kafka.consumer.auto-offset-reset=earliest"
})
class KafkaTransactionConsumerIntegrationTest {

    @Autowired
    private KafkaTemplate<String, TransactionMessage> kafkaTemplate;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @MockBean
    private IncentiveClient incentiveClient;

    @BeforeEach
    void setUp() {
        transactionRepository.deleteAll();
        userRepository.deleteAll();
        userRepository.save(new UserEntity(1L, new BigDecimal("100.00")));
        userRepository.save(new UserEntity(2L, new BigDecimal("40.00")));
    }

    @Test
    void consumesKafkaTransaction_andUpdatesBalancesAndPersistence() {
        when(incentiveClient.fetchIncentive(new TransactionMessage(1L, 2L, new BigDecimal("20.00"))))
                .thenReturn(new BigDecimal("2.50"));

        kafkaTemplate.send("transactions", new TransactionMessage(1L, 2L, new BigDecimal("20.00")));

        Awaitility.await()
                .atMost(Duration.ofSeconds(10))
                .untilAsserted(() -> {
                    assertThat(transactionRepository.count()).isEqualTo(1);
                    assertThat(userRepository.findById(1L).orElseThrow().getBalance())
                            .isEqualByComparingTo("80.00");
                    assertThat(userRepository.findById(2L).orElseThrow().getBalance())
                            .isEqualByComparingTo("62.50");
                });
    }
}
