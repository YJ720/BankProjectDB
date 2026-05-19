package com.bank.model.store;

import com.bank.model.dao.AccountDao;
import com.bank.model.dao.AccountDaoImp;
import com.bank.model.dao.BankDao;
import com.bank.model.dao.BankDaoImp;
import com.bank.model.dao.MemberDao;
import com.bank.model.dao.MemberDaoImp;
import com.bank.model.dto.Account;
import com.bank.model.dto.AccountNotFoundException;
import com.bank.model.dto.Bank;
import com.bank.model.dto.Member;
import com.bank.util.DBUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 테스트용 메모리 저장소.
 * 시작 시 DB에서 초기 데이터만 읽고, 이후 변경은 메모리에만 반영한다.
 */
public class InMemoryDataStore {

    private static final InMemoryDataStore INSTANCE = new InMemoryDataStore();

    private final Map<String, Account> accounts = new LinkedHashMap<>();
    private final Map<String, Member> members = new LinkedHashMap<>();
    private List<Bank> banks = new ArrayList<>();

    private final DBUtil dbUtil = DBUtil.getInstance();
    private final AccountDao accountDao = AccountDaoImp.getInstance();
    private final MemberDao memberDao = MemberDaoImp.getInstance();
    private final BankDao bankDao = BankDaoImp.getInstance();

    private boolean loaded;

    private InMemoryDataStore() {}

    public static InMemoryDataStore getInstance() {
        return INSTANCE;
    }

    public synchronized void ensureLoaded() throws SQLException {
        if (!loaded) {
            loadFromDatabase();
            loaded = true;
        }
    }

    private void loadFromDatabase() throws SQLException {
        accounts.clear();
        members.clear();
        banks = new ArrayList<>();

        Connection conn = null;
        try {
            conn = dbUtil.getConnection();

            for (Account account : accountDao.selectAllAccounts(conn)) {
                accounts.put(account.getAccId(), copyAccount(account));
                String memId = account.getMemId();
                if (memId != null && !members.containsKey(memId)) {
                    Member member = memberDao.selectMember(conn, memId);
                    if (member != null) {
                        members.put(member.getCustId(), copyMember(member));
                    }
                }
            }

            banks = new ArrayList<>(bankDao.selectAllBanks(conn));
        } finally {
            dbUtil.close(conn);
        }
    }

    public synchronized List<Account> getAllAccounts() {
        List<Account> list = new ArrayList<>();
        for (Account account : accounts.values()) {
            list.add(copyAccount(account));
        }
        return list;
    }

    public synchronized Account getAccount(String accId) {
        Account account = accounts.get(accId);
        return account != null ? copyAccount(account) : null;
    }

    public synchronized Account getAccountOrThrow(String accId) throws AccountNotFoundException {
        Account account = accounts.get(accId);
        if (account == null) {
            throw new AccountNotFoundException("해당 계좌번호(" + accId + ") 정보가 존재하지 않습니다.");
        }
        return copyAccount(account);
    }

    public synchronized boolean hasAccount(String accId) {
        return accounts.containsKey(accId);
    }

    public synchronized void addAccount(Account account) {
        accounts.put(account.getAccId(), copyAccount(account));
    }

    public synchronized void updateAccount(Account account) throws AccountNotFoundException {
        if (!accounts.containsKey(account.getAccId())) {
            throw new AccountNotFoundException("수정할 계좌가 존재하지 않습니다.");
        }
        accounts.put(account.getAccId(), copyAccount(account));
    }

    public synchronized void removeAccount(String accId) throws AccountNotFoundException {
        if (!accounts.containsKey(accId)) {
            throw new AccountNotFoundException("삭제할 계좌가 존재하지 않습니다.");
        }
        accounts.remove(accId);
    }

    public synchronized void updateBalance(String accId, int balance) throws AccountNotFoundException {
        Account account = accounts.get(accId);
        if (account == null) {
            throw new AccountNotFoundException("해당 계좌번호(" + accId + ") 정보가 존재하지 않습니다.");
        }
        account.setBalance(balance);
    }

    public synchronized Member getMember(String custId) {
        Member member = members.get(custId);
        return member != null ? copyMember(member) : null;
    }

    public synchronized void saveMember(Member member) {
        members.put(member.getCustId(), copyMember(member));
    }

    public synchronized List<Bank> getAllBanks() {
        return new ArrayList<>(banks);
    }

    private Account copyAccount(Account source) {
        return new Account(source.getAccId(), source.getMemId(), source.getBankCode(), source.getBalance());
    }

    private Member copyMember(Member source) {
        return new Member(source.getCustId(), source.getName(), source.getPhone());
    }
}
