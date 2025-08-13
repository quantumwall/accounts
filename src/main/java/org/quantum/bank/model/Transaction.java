package org.quantum.bank.model;

import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class Transaction {

	private final String uuid;
	private final Account accountFrom;
	private final Account accountTo;
	private final long amount;
	private List<Runnable> rollbackListeners = new LinkedList<>();

	public Transaction(Account accountFrom, Account accountTo, long amount) {
		this.accountFrom = Objects.requireNonNull(accountFrom);
		this.accountTo = Objects.requireNonNull(accountTo);
		this.amount = amount;
		uuid = UUID.randomUUID().toString();
	}

	public String getUuid() {
		return uuid;
	}

	public Account getAccountFrom() {
		return accountFrom;
	}

	public Account getAccountTo() {
		return accountTo;
	}

	public long getAmount() {
		return amount;
	}

	public void addRollbackListener(Runnable... listeners) {
		for (Runnable listener : listeners) {
			rollbackListeners.add(listener);
		}
	}

	public void rollback() {
		rollbackListeners.forEach(Runnable::run);
	}

}
