package com.bank.view;

import com.bank.model.dto.Account;
import com.bank.model.dto.AccountNotFoundException;
import com.bank.model.dto.Bank;
import com.bank.model.dto.InsufficientBalanceException;
import com.bank.model.dto.Member;
import com.bank.model.dto.Transaction;
import com.bank.model.service.BankService;
import com.bank.model.service.BankServiceImp;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * UI 이벤트 처리 및 Service 연동 컨트롤러
 */
public class BankUIController {

    private static final DateTimeFormatter TX_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final BankService bankService = BankServiceImp.getInstance();
    private final AccountFormPanel accountFormPanel;
    private final TransferPanel transferPanel;
    private final AccountTablePanel accountTablePanel;
    private final TransactionHistoryPanel transactionHistoryPanel;
    private final JTabbedPane leftTabbedPane;

    private Map<String, String> bankCodeToName = new HashMap<>();
    private Map<String, String> bankNameToCode = new HashMap<>();

    public BankUIController(AccountFormPanel accountFormPanel,
                            TransferPanel transferPanel,
                            AccountTablePanel accountTablePanel,
                            TransactionHistoryPanel transactionHistoryPanel,
                            JTabbedPane leftTabbedPane) {
        this.accountFormPanel = accountFormPanel;
        this.transferPanel = transferPanel;
        this.accountTablePanel = accountTablePanel;
        this.transactionHistoryPanel = transactionHistoryPanel;
        this.leftTabbedPane = leftTabbedPane;

        bindEvents();
        loadBankCache();
        refreshTableData();
        refreshTransactionHistory();
    }

    private void bindEvents() {
        accountFormPanel.getRegisterBtn().addActionListener(e -> handleRegister());
        accountFormPanel.getModifyBtn().addActionListener(e -> handleModify());
        accountFormPanel.getDeleteBtn().addActionListener(e -> handleDelete());
        accountFormPanel.getSearchBtn().addActionListener(e -> handleSearch());
        accountFormPanel.getClearBtn().addActionListener(e -> accountFormPanel.clearForm());

        transferPanel.getTransferBtn().addActionListener(e -> handleTransfer());
        accountTablePanel.getRefreshBtn().addActionListener(e -> refreshTableData());
        transactionHistoryPanel.getRefreshBtn().addActionListener(e -> refreshTransactionHistory());

        accountTablePanel.getAccountTable().addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleTableRowClick();
            }
        });
    }

    private void loadBankCache() {
        try {
            bankCodeToName.clear();
            bankNameToCode.clear();
            List<Bank> banks = bankService.getAllBanks();
            for (Bank bank : banks) {
                bankCodeToName.put(bank.getBankCode(), bank.getBankName());
                bankNameToCode.put(bank.getBankName().trim(), bank.getBankCode());
            }
        } catch (SQLException e) {
            showError(accountFormPanel, "은행 정보를 불러오지 못했습니다.\nDB 연결을 확인해주세요.");
        }
    }

    public void refreshTableData() {
        accountTablePanel.clearTable();
        try {
            List<Account> accounts = bankService.getAllAccounts();
            for (Account account : accounts) {
                Member member = bankService.getMemberByAccountId(account.getAccId());
                String bankName = bankCodeToName.getOrDefault(account.getBankCode(), account.getBankCode());
                String custName = member != null ? member.getName() : "";
                String phone = member != null ? member.getPhone() : "";
                accountTablePanel.addRow(
                        account.getAccId(), bankName, account.getMemId(), custName, phone, account.getBalance());
            }
        } catch (SQLException e) {
            showError(accountTablePanel, "계좌 목록을 불러오지 못했습니다.\n" + e.getMessage());
        } catch (AccountNotFoundException e) {
            showError(accountTablePanel, e.getMessage());
        }
    }

    public void refreshTransactionHistory() {
        transactionHistoryPanel.clearTable();
        List<Transaction> transactions = bankService.getAllTransactions();
        for (Transaction tx : transactions) {
            String txDate = tx.getTxDate() != null
                    ? tx.getTxDate().format(TX_DATE_FORMAT)
                    : "";
            transactionHistoryPanel.addRow(
                    tx.getTxId(),
                    tx.getFromAcc(),
                    tx.getToAcc(),
                    tx.getAmount(),
                    txDate
            );
        }
    }

    private void handleRegister() {
        Component parent = accountFormPanel;
        try {
            String accId = requireText(accountFormPanel.getAccIdField(), "계좌번호");
            String bankName = requireText(accountFormPanel.getBankNameField(), "은행명");
            String memId = requireText(accountFormPanel.getMemIdField(), "고객 ID");
            String custName = requireText(accountFormPanel.getCustNameField(), "고객 이름");
            String phone = requireText(accountFormPanel.getPhoneField(), "연락처");
            int balance = parseBalance(accountFormPanel.getBalanceField().getText().trim());

            String bankCode = resolveBankCode(bankName);
            Account account = new Account(accId, memId, bankCode, balance);
            Member member = new Member(memId, custName, phone);
            bankService.addAccount(account, member);

            showInfo(parent, "계좌가 성공적으로 등록되었습니다.");
            accountFormPanel.clearForm();
            refreshTableData();
        } catch (IllegalArgumentException ex) {
            showWarning(parent, ex.getMessage());
        } catch (Exception ex) {
            showError(parent, ex.getMessage());
        }
    }

    private void handleModify() {
        Component parent = accountFormPanel;
        try {
            String accId = requireText(accountFormPanel.getAccIdField(), "계좌번호");
            String bankName = requireText(accountFormPanel.getBankNameField(), "은행명");
            String memId = requireText(accountFormPanel.getMemIdField(), "고객 ID");
            String custName = requireText(accountFormPanel.getCustNameField(), "고객 이름");
            String phone = requireText(accountFormPanel.getPhoneField(), "연락처");
            int balance = parseBalance(accountFormPanel.getBalanceField().getText().trim());

            String bankCode = resolveBankCode(bankName);
            Account account = new Account(accId, memId, bankCode, balance);
            Member member = new Member(memId, custName, phone);
            bankService.modifyAccount(account, member);

            showInfo(parent, "계좌 정보가 성공적으로 수정되었습니다.");
            refreshTableData();
        } catch (IllegalArgumentException ex) {
            showWarning(parent, ex.getMessage());
        } catch (AccountNotFoundException ex) {
            showError(parent, ex.getMessage());
        } catch (SQLException ex) {
            showError(parent, "시스템 오류가 발생했습니다.\n" + ex.getMessage());
        }
    }

    private void handleDelete() {
        Component parent = accountFormPanel;
        try {
            String accId = requireText(accountFormPanel.getAccIdField(), "계좌번호");

            int confirm = JOptionPane.showConfirmDialog(parent,
                    "계좌번호 [" + accId + "]를 삭제하시겠습니까?",
                    "삭제 확인", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            bankService.removeAccount(accId);
            showInfo(parent, "계좌가 성공적으로 삭제되었습니다.");
            accountFormPanel.clearForm();
            refreshTableData();
        } catch (IllegalArgumentException ex) {
            showWarning(parent, ex.getMessage());
        } catch (AccountNotFoundException ex) {
            showError(parent, ex.getMessage());
        } catch (SQLException ex) {
            showError(parent, "시스템 오류가 발생했습니다.\n" + ex.getMessage());
        }
    }

    private void handleSearch() {
        Component parent = accountFormPanel;
        try {
            String accId = requireText(accountFormPanel.getAccIdField(), "계좌번호");

            Account account = bankService.getAccountById(accId);
            Member member = bankService.getMemberByAccountId(accId);
            String bankName = bankCodeToName.getOrDefault(account.getBankCode(), account.getBankCode());
            String phone = member != null && member.getPhone() != null ? member.getPhone() : "";

            accountFormPanel.setFormData(
                    account.getAccId(),
                    bankName,
                    account.getMemId(),
                    member.getName(),
                    phone,
                    String.valueOf(account.getBalance())
            );
            showInfo(parent, "계좌 정보를 조회했습니다.");
        } catch (IllegalArgumentException ex) {
            showWarning(parent, ex.getMessage());
        } catch (AccountNotFoundException ex) {
            showError(parent, ex.getMessage());
        } catch (SQLException ex) {
            showError(parent, "시스템 오류가 발생했습니다.\n" + ex.getMessage());
        }
    }

    private void handleTransfer() {
        Component parent = transferPanel;
        try {
            String fromAcc = requireText(transferPanel.getFromAccField(), "출금 계좌번호");
            String fromBank = requireText(transferPanel.getFromBankField(), "출금 은행명");
            String toAcc = requireText(transferPanel.getToAccField(), "입금 계좌번호");
            String toBank = requireText(transferPanel.getToBankField(), "입금 은행명");
            int amount = parseAmount(transferPanel.getAmountField().getText().trim());

            validateAccountBank(fromAcc, fromBank, "출금");
            validateAccountBank(toAcc, toBank, "입금");

            if (fromAcc.equals(toAcc)) {
                throw new IllegalArgumentException("출금 계좌와 입금 계좌가 동일할 수 없습니다.");
            }

            bankService.transfer(fromAcc, toAcc, amount);
            showInfo(parent, "이체가 성공적으로 완료되었습니다!");
            transferPanel.clearForm();
            refreshTableData();
            refreshTransactionHistory();
        } catch (IllegalArgumentException ex) {
            showWarning(parent, ex.getMessage());
        } catch (AccountNotFoundException | InsufficientBalanceException ex) {
            showError(parent, ex.getMessage());
        } catch (SQLException ex) {
            showError(parent, "시스템 오류가 발생했습니다.\n" + ex.getMessage());
        }
    }

    private void validateAccountBank(String accId, String bankName, String label)
            throws SQLException, AccountNotFoundException {
        Account account = bankService.getAccountById(accId);
        String expectedBank = bankCodeToName.getOrDefault(account.getBankCode(), account.getBankCode());
        if (!expectedBank.trim().equals(bankName.trim())) {
            throw new IllegalArgumentException(
                    label + " 계좌의 은행명이 일치하지 않습니다. (등록 은행: " + expectedBank + ")");
        }
    }

    private void handleTableRowClick() {
        int row = accountTablePanel.getAccountTable().getSelectedRow();
        if (row < 0) {
            return;
        }

        String accId = accountTablePanel.getTableModel().getValueAt(row, 0).toString();
        String bankName = accountTablePanel.getTableModel().getValueAt(row, 1).toString();
        String memId = accountTablePanel.getTableModel().getValueAt(row, 2).toString();
        String custName = accountTablePanel.getTableModel().getValueAt(row, 3).toString();
        String phone = accountTablePanel.getTableModel().getValueAt(row, 4).toString();
        String balance = accountTablePanel.getTableModel().getValueAt(row, 5).toString();

        if (leftTabbedPane.getSelectedIndex() == 0) {
            accountFormPanel.setFormData(accId, bankName, memId, custName, phone, balance);
        } else if (leftTabbedPane.getSelectedIndex() == 1) {
            transferPanel.getFromAccField().setText(accId);
            transferPanel.getFromBankField().setText(bankName);
            if (!transferPanel.getToAccField().getText().trim().isEmpty()) {
                return;
            }
            transferPanel.getToAccField().requestFocusInWindow();
        }
    }

    private String resolveBankCode(String bankName) {
        String code = bankNameToCode.get(bankName.trim());
        if (code == null) {
            throw new IllegalArgumentException("등록되지 않은 은행명입니다: " + bankName);
        }
        return code;
    }

    private String requireText(JTextField field, String label) {
        String value = field.getText().trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException(label + "을(를) 입력해주세요.");
        }
        return value;
    }

    private int parseBalance(String text) {
        if (text.isEmpty()) {
            throw new IllegalArgumentException("잔액을 입력해주세요.");
        }
        return parsePositiveInt(text, "잔액");
    }

    private int parseAmount(String text) {
        if (text.isEmpty()) {
            throw new IllegalArgumentException("이체 금액을 입력해주세요.");
        }
        return parsePositiveInt(text, "이체 금액");
    }

    private int parsePositiveInt(String text, String label) {
        try {
            int value = Integer.parseInt(text);
            if (value < 0) {
                throw new NumberFormatException();
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + "은(는) 0 이상의 정수로 입력해주세요.");
        }
    }

    private void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "알림", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showWarning(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "입력 오류", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "오류", JOptionPane.ERROR_MESSAGE);
    }
}
