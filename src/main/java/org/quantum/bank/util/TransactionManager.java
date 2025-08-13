package org.quantum.bank.util;

import java.util.Objects;

import org.quantum.bank.model.Account;
import org.quantum.bank.model.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TransactionManager {

	private static final TransactionManager INSTANCE = new TransactionManager();
	private static final Logger logger = LoggerFactory.getLogger(TransactionManager.class);

	private TransactionManager() {

	}

	public static TransactionManager getInstance() {
		return INSTANCE;
	}

	public void transferMoney(Transaction transaction) {
		Objects.requireNonNull(transaction);
		String transactionUuid = transaction.getUuid();
		Account accountFrom = transaction.getAccountFrom();
		Account accountTo = transaction.getAccountTo();
		long amount = transaction.getAmount();
		long accountFromBalanceBackUp = accountFrom.getBalance();
		long accountToBalanceBackUp = accountTo.getBalance();
		transaction.addRollbackListener(() -> {
			if (accountFrom.getBalance() < accountFromBalanceBackUp) {
				accountFrom.deposit(amount);
			}
			if (accountTo.getBalance() > accountToBalanceBackUp) {
				accountTo.withdraw(amount);
			}
		});
		try {
			logger.info("transaction {}, withdraw {} from account {}", transactionUuid, amount, accountFrom.getId());
			accountFrom.withdraw(amount);

			logger.info("transaction {}, deposit {} to account {}", transactionUuid, amount, accountTo.getId());
			accountTo.deposit(amount);
		} catch (Exception e) {
			logger.warn("transaction {} failed, rolling back, cause: {}", transaction.getUuid(), e.getMessage());
			transaction.rollback();
			throw e;
		}
		logger.info("transaction {} terminated successfully", transaction.getUuid());
	}
}
