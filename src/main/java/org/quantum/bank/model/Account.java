package org.quantum.bank.model;

import java.util.Objects;

import org.quantum.bank.exception.InsufficientMoneyException;

public class Account {

	private final String id;
	private long money;

	public Account(String id, long money) {
		if (money < 0) {
			throw new IllegalArgumentException("balance must be zero or positive");
		}
		this.id = Objects.requireNonNull(id);
		this.money = money;
	}

	public synchronized void withdraw(long amount) {
		if (amount < 1) {
			throw new IllegalArgumentException("money have to be a positive number");
		}
		if (money - amount < 0) {
			throw new InsufficientMoneyException("account %s have no sufficient funds for withdraw".formatted(id));
		}
		money -= amount;
	}

	public synchronized void deposit(long amount) {
		if (amount < 1) {
			throw new IllegalArgumentException("money have to be a positive number");
		}
		money += amount;
	}

	public String getId() {
		return id;
	}

	public long getBalance() {
		return money;
	}
}
