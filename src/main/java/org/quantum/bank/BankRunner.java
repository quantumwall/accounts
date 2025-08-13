package org.quantum.bank;

import java.util.Objects;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.quantum.bank.model.Account;
import org.quantum.bank.model.Transaction;
import org.quantum.bank.util.TransactionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BankRunner {

	private static final long DEFAULT_BALANCE = 10000L;
	private static BlockingQueue<Account> accounts = new LinkedBlockingQueue<>();
	private static AtomicInteger transactionsCount = new AtomicInteger();
	private static Random random = new Random();
	private static Logger logger = LoggerFactory.getLogger(BankRunner.class);
	private static Thread[] workers;

	public static void run() throws InterruptedException {
		prepareAccounts(4);
		workers = getWorkers(2);
		for (Thread worker : workers) {
			worker.start();
		}
		for (Thread worker : workers) {
			worker.join();
		}
	}
	
	public static Iterable<Account> getAccounts() {
		return accounts.stream().toList();
	}

	private static void prepareAccounts(int accountsCount) {
		for (int i = 0; i < 4; i++) {
			accounts.offer(new Account(UUID.randomUUID().toString(), DEFAULT_BALANCE));
		}
	}
	
	private static Thread[] getWorkers(int workersCount) {
		Runnable transferMoneyTask = () -> {
			Account accountFrom = null;
			Account accountTo = null;
			TransactionManager transactionManager = TransactionManager.getInstance();
			while (transactionsCount.get() < 30) {
				try {
					accountFrom = accounts.poll(15, TimeUnit.SECONDS);
					accountTo = accounts.poll(15, TimeUnit.SECONDS);
					long amount = random.nextLong(DEFAULT_BALANCE / 2 + 1);
					Transaction transaction = new Transaction(accountFrom, accountTo, amount);
					transactionManager.transferMoney(transaction);
					transactionsCount.incrementAndGet();
					Thread.sleep((random.nextInt(2) + 1) * 1000);
				} catch (InterruptedException e) {
					logger.warn("account waiting time is expired");
				} catch (Exception e) {
					logger.warn(e.getMessage());
				} finally {
					if (Objects.nonNull(accountFrom)) {
						accounts.offer(accountFrom);
					}
					if (Objects.nonNull(accountTo)) {
						accounts.offer(accountTo);
					}
				}
			}
		};
		
		Thread[] workers = new Thread[workersCount];
		for (int i = 0; i < workersCount; i++) {
			workers[i] = new Thread(transferMoneyTask);
		}
		return workers;
	}
}
