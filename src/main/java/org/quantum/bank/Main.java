package org.quantum.bank;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {

	private static final Logger logger = LoggerFactory.getLogger(Main.class);

	public static void main(String[] args) {
		try {
			BankRunner.run();
		} catch (Exception e) {
			logger.warn(e.getMessage());
		}
	}
}
