package com.bank.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * 계좌 이체 탭 - 출금/입금 계좌 및 은행명, 이체 금액 입력
 */
public class TransferPanel extends JPanel {

    private final JTextField fromAccField = new JTextField(15);
    private final JTextField fromBankField = new JTextField(15);
    private final JTextField toAccField = new JTextField(15);
    private final JTextField toBankField = new JTextField(15);
    private final JTextField amountField = new JTextField(15);
    private final JButton transferBtn = new JButton("이체");

    public TransferPanel() {
        UITheme.styleContentPanel(this);
        setLayout(new BorderLayout(0, 16));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        UITheme.styleTextField(fromAccField);
        UITheme.styleTextField(fromBankField);
        UITheme.styleTextField(toAccField);
        UITheme.styleTextField(toBankField);
        UITheme.styleTextField(amountField);

        addFormRow(formPanel, gbc, 0, "출금 계좌번호", fromAccField);
        addFormRow(formPanel, gbc, 1, "출금 은행명", fromBankField);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 8, 8, 8);
        JSeparator separator = new JSeparator();
        separator.setForeground(UITheme.BORDER);
        formPanel.add(separator, gbc);
        gbc.gridwidth = 1;
        gbc.insets = new Insets(8, 8, 8, 8);

        addFormRow(formPanel, gbc, 3, "입금 계좌번호", toAccField);
        addFormRow(formPanel, gbc, 4, "입금 은행명", toBankField);
        addFormRow(formPanel, gbc, 5, "이체 금액 (원)", amountField);

        UITheme.styleButton(transferBtn, UITheme.PRIMARY_LIGHT);
        transferBtn.setPreferredSize(new Dimension(160, 42));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(new EmptyBorder(8, 0, 0, 0));
        buttonPanel.add(transferBtn);

        add(UITheme.wrapCard(formPanel), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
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

    public JTextField getFromAccField() { return fromAccField; }
    public JTextField getFromBankField() { return fromBankField; }
    public JTextField getToAccField() { return toAccField; }
    public JTextField getToBankField() { return toBankField; }
    public JTextField getAmountField() { return amountField; }
    public JButton getTransferBtn() { return transferBtn; }

    public void clearForm() {
        fromAccField.setText("");
        fromBankField.setText("");
        toAccField.setText("");
        toBankField.setText("");
        amountField.setText("");
    }
}
