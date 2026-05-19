package com.bank.model.service;

import com.bank.model.dto.AccountNotFoundException;
import com.bank.model.dto.InsufficientBalanceException;
import com.bank.model.dto.Account;
import com.bank.model.dto.Bank;
import com.bank.model.dto.Member;
import com.bank.model.dto.Transaction;
import com.bank.model.store.InMemoryDataStore;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 테스트용 서비스: DB는 시작 시 초기 데이터 로드만 수행하고,
 * 실행 중 모든 변경은 메모리에만 반영한다.
 */
public class BankServiceImp implements BankService {

    private static final BankServiceImp INSTANCE = new BankServiceImp();

    private final InMemoryDataStore store = InMemoryDataStore.getInstance();
    private final List<Transaction> sessionTransactions = new ArrayList<>();
    private int nextTxId = 1;

    private BankServiceImp() {}

    public static BankServiceImp getInstance() {
        return INSTANCE;
    }

    private void ensureLoaded() throws SQLException {
        store.ensureLoaded();
    }

    @Override
    public void transfer(String fromAcc, String toAcc, int amount)
            throws SQLException, AccountNotFoundException, InsufficientBalanceException {
        ensureLoaded();

        Account fromAccount = store.getAccountOrThrow(fromAcc);
        if (fromAccount.getBalance() < amount) {
            throw new InsufficientBalanceException(
                    "잔액이 부족합니다. (현재 잔액: " + fromAccount.getBalance() + "원)");
        }

        Account toAccount = store.getAccountOrThrow(toAcc);

        store.updateBalance(fromAcc, fromAccount.getBalance() - amount);
        store.updateBalance(toAcc, toAccount.getBalance() + amount);
        recordSessionTransaction(fromAcc, toAcc, amount);
    }

    @Override
    public Member getMemberByAccountId(String accId) throws SQLException, AccountNotFoundException {
        ensureLoaded();

        Account account = store.getAccountOrThrow(accId);
        Member member = store.getMember(account.getMemId());
        if (member == null) {
            throw new AccountNotFoundException("해당 계좌에 연결된 고객 정보가 없습니다.");
        }
        return member;
    }

    @Override
    public void addAccount(Account account, Member member) throws SQLException, Exception {
        ensureLoaded();

        if (store.hasAccount(account.getAccId())) {
            throw new Exception("이미 존재하는 계좌번호입니다.");
        }

        store.saveMember(member);
        store.addAccount(account);
    }

    @Override
    public void modifyAccount(Account account, Member member) throws SQLException, AccountNotFoundException {
        ensureLoaded();

        store.updateAccount(account);
        store.saveMember(member);
    }

    @Override
    public void removeAccount(String accId) throws SQLException, AccountNotFoundException {
        ensureLoaded();
        store.removeAccount(accId);
    }

    @Override
    public List<Account> getAllAccounts() throws SQLException {
        ensureLoaded();
        return store.getAllAccounts();
    }

    @Override
    public Account getAccountById(String accId) throws SQLException, AccountNotFoundException {
        ensureLoaded();
        return store.getAccountOrThrow(accId);
    }

    @Override
    public List<Bank> getAllBanks() throws SQLException {
        ensureLoaded();
        return store.getAllBanks();
    }

    @Override
    public List<Transaction> getAllTransactions() {
        List<Transaction> copy = new ArrayList<>(sessionTransactions);
        Collections.reverse(copy);
        return copy;
    }

    private void recordSessionTransaction(String fromAcc, String toAcc, int amount) {
        sessionTransactions.add(new Transaction(
                nextTxId++,
                fromAcc,
                toAcc,
                amount,
                LocalDateTime.now()
        ));
    }
}
