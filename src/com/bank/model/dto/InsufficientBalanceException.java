package com.bank.model.dto;

public class InsufficientBalanceException extends Exception {
	public InsufficientBalanceException(String message) {
        super(message);
    }
}
