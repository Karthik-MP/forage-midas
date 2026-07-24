package com.forage.midas.kafka;

import com.forage.midas.domain.TransactionMessage;
import com.forage.midas.service.TransactionService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TransactionConsumer {

    private final TransactionService transactionService;

    public TransactionConsumer(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @KafkaListener(topics = "${app.kafka.transaction-topic}")
    public void consume(TransactionMessage message) {
        transactionService.processTransaction(message);
    }
}
