package com.bank.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * 계좌 정보 관리 탭 - 등록/수정/삭제/조회 입력 폼
 */
public class AccountFormPanel extends JPanel {

    private final JTextField accIdField = new JTextField(15);
    private final JTextField bankNameField = new JTextField(15);
    private final JTextField memIdField = new JTextField(15);
    private final JTextField custNameField = new JTextField(15);
    private final JTextField phoneField = new JTextField(15);
    private final JTextField balanceField = new JTextField(15);

    private final JButton registerBtn = new JButton("등록");
    private final JButton modifyBtn = new JButton("수정");
    private final JButton deleteBtn = new JButton("삭제");
    private final JButton searchBtn = new JButton("조회");
    private final JButton clearBtn = new JButton("초기화");

    public AccountFormPanel() {
        UITheme.styleContentPanel(this);
        setLayout(new BorderLayout(0, 16));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        styleField(accIdField);
        styleField(bankNameField);
        styleField(memIdField);
        styleField(custNameField);
        styleField(phoneField);
        styleField(balanceField);

        addFormRow(formPanel, gbc, 0, "계좌번호", accIdField);
        addFormRow(formPanel, gbc, 1, "은행명", bankNameField);
        addFormRow(formPanel, gbc, 2, "고객 ID", memIdField);
        addFormRow(formPanel, gbc, 3, "고객 이름", custNameField);
        addFormRow(formPanel, gbc, 4, "연락처", phoneField);
        addFormRow(formPanel, gbc, 5, "잔액 (원)", balanceField);

        UITheme.styleButton(registerBtn, UITheme.SUCCESS);
        UITheme.styleButton(modifyBtn, UITheme.PRIMARY_LIGHT);
        UITheme.styleButton(deleteBtn, UITheme.DANGER);
        UITheme.styleButton(searchBtn, UITheme.ACCENT);
        UITheme.styleSecondaryButton(clearBtn);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(8, 0, 0, 0));
        buttonPanel.add(registerBtn);
        buttonPanel.add(modifyBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(searchBtn);
        buttonPanel.add(clearBtn);

        add(UITheme.wrapCard(formPanel), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void styleField(JTextField field) {
        UITheme.styleTextField(field);
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(UITheme.createFormLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    public JTextField getAccIdField() { return accIdField; }
    public JTextField getBankNameField() { return bankNameField; }
    public JTextField getMemIdField() { return memIdField; }
    public JTextField getCustNameField() { return custNameField; }
    public JTextField getPhoneField() { return phoneField; }
    public JTextField getBalanceField() { return balanceField; }

    public JButton getRegisterBtn() { return registerBtn; }
    public JButton getModifyBtn() { return modifyBtn; }
    public JButton getDeleteBtn() { return deleteBtn; }
    public JButton getSearchBtn() { return searchBtn; }
    public JButton getClearBtn() { return clearBtn; }

    public void clearForm() {
        accIdField.setText("");
        bankNameField.setText("");
        memIdField.setText("");
        custNameField.setText("");
        phoneField.setText("");
        balanceField.setText("");
    }

    public void setFormData(String accId, String bankName, String memId,
                            String custName, String phone, String balance) {
        accIdField.setText(accId);
        bankNameField.setText(bankName);
        memIdField.setText(memId);
        custNameField.setText(custName);
        phoneField.setText(phone);
        balanceField.setText(balance);
    }
}
