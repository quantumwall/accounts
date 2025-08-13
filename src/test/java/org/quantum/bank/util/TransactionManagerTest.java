package org.quantum.bank.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.quantum.bank.exception.InsufficientMoneyException;
import org.quantum.bank.model.Account;
import org.quantum.bank.model.Transaction;

public class TransactionManagerTest {

	@Test
	void testRollback() {
		long accountFromBalance = 100L;
		long transferMoney = 1L;
		Account accountFrom = new Account("a1", accountFromBalance);
		Account accountTo = Mockito.mock(Account.class);
		Mockito.doThrow(InsufficientMoneyException.class).when(accountTo).deposit(transferMoney);
		Transaction transaction = new Transaction(accountFrom, accountTo, transferMoney);
		assertThatExceptionOfType(InsufficientMoneyException.class)
				.isThrownBy(() -> TransactionManager.getInstance().transferMoney(transaction));
		assertThat(accountFrom.getBalance()).isEqualTo(accountFromBalance);
	}

	@Test
	void testSuccessTransfer() {
		long accountsInitialBalance = 100L;
		Account accountFrom = new Account("a1", accountsInitialBalance);
		Account accountTo = new Account("a2", accountsInitialBalance);
		long transferAmount = 100L;
		Transaction transaction = new Transaction(accountFrom, accountTo, transferAmount);
		assertAll(
				() -> assertDoesNotThrow(() -> TransactionManager.getInstance().transferMoney(transaction)),
				() -> assertThat(accountFrom.getBalance()).isEqualTo(accountsInitialBalance - transferAmount),
				() -> assertThat(accountTo.getBalance()).isEqualTo(accountsInitialBalance + transferAmount));

	}
}
