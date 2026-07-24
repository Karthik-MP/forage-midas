package com.jpmc.midascore.foundation;

import com.jpmc.midascore.entity.UserRecord;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class TransactionRecord {

	@Id
	@GeneratedValue
	private long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "sender_id", nullable = false)
	private UserRecord sender;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "recipient_id", nullable = false)
	private UserRecord recipient;

	@Column(nullable = false)
	private float amount;

	@Column()
	private float incentiveAmount;

	protected TransactionRecord() {
	}

	public TransactionRecord(UserRecord sender, UserRecord recipient, float amount) {
		this.sender = sender;
		this.recipient = recipient;
		this.amount = amount;
	}

	public TransactionRecord(UserRecord sender, UserRecord recipient, float amount, float incentiveAmount) {
		this.sender = sender;
		this.recipient = recipient;
		this.amount = amount;
		this.incentiveAmount = incentiveAmount;
	}

	
	public long getId() {
		return id;
	}

	public UserRecord getSender() {
		return sender;
	}

	public UserRecord getRecipient() {
		return recipient;
	}

	public float getAmount() {
		return amount;
	}

	public float getIncentiveAmount() {
		return incentiveAmount;
	}
}
