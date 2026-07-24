package com.forage.midas.service;

import com.forage.midas.domain.TransactionMessage;
import com.forage.midas.persistence.TransactionEntity;
import com.forage.midas.persistence.TransactionRepository;
import com.forage.midas.persistence.UserEntity;
import com.forage.midas.persistence.UserRepository;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.stereotype.Service;

@Service
public class TransactionService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final IncentiveClient incentiveClient;

    public TransactionService(UserRepository userRepository,
                              TransactionRepository transactionRepository,
                              IncentiveClient incentiveClient) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.incentiveClient = incentiveClient;
    }

    @Transactional
    public void processTransaction(TransactionMessage message) {
        if (message == null || message.senderId() == null || message.recipientId() == null || message.amount() == null) {
            return;
        }
        if (message.amount().compareTo(BigDecimal.ZERO) <= 0 || message.senderId().equals(message.recipientId())) {
            return;
        }

        UserEntity sender = userRepository.findById(message.senderId()).orElse(null);
        UserEntity recipient = userRepository.findById(message.recipientId()).orElse(null);
        if (sender == null || recipient == null) {
            return;
        }
        if (sender.getBalance().compareTo(message.amount()) < 0) {
            return;
        }

        BigDecimal incentiveAmount = incentiveClient.fetchIncentive(message);

        sender.setBalance(sender.getBalance().subtract(message.amount()));
        recipient.setBalance(recipient.getBalance().add(message.amount()).add(incentiveAmount));

        userRepository.save(sender);
        userRepository.save(recipient);
        transactionRepository.save(new TransactionEntity(
                sender.getId(),
                recipient.getId(),
                message.amount(),
                incentiveAmount,
                Instant.now()
        ));
    }

    public BigDecimal getUserBalance(Long userId) {
        return userRepository.findById(userId)
                .map(UserEntity::getBalance)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }
}
