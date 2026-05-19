package com.bank.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * 계좌 이체 내역 조회 패널
 */
public class TransactionHistoryPanel extends JPanel {

    private static final String[] COLUMN_NAMES = {"거래ID", "출금계좌", "입금계좌", "금액", "거래일시"};

    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMN_NAMES, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable transactionTable = new JTable(tableModel);
    private final JButton refreshBtn = new JButton("새로고침");

    public TransactionHistoryPanel() {
        UITheme.styleContentPanel(this);
        setLayout(new BorderLayout(0, 12));

        UITheme.styleTable(transactionTable);
        transactionTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        UITheme.styleSecondaryButton(refreshBtn);

        JLabel hint = new JLabel("현재 실행 세션에서 발생한 이체만 표시됩니다.");
        hint.setFont(UITheme.FONT_SUBTITLE);
        hint.setForeground(UITheme.TEXT_MUTED);
        hint.setBorder(BorderFactory.createEmptyBorder(0, 4, 8, 0));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(hint, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(UITheme.wrapCard(UITheme.wrapScrollPane(transactionTable)), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        bottom.add(refreshBtn);
        add(bottom, BorderLayout.SOUTH);
    }

    public JTable getTransactionTable() { return transactionTable; }
    public DefaultTableModel getTableModel() { return tableModel; }
    public JButton getRefreshBtn() { return refreshBtn; }

    public void clearTable() {
        tableModel.setRowCount(0);
    }

    public void addRow(int txId, String fromAcc, String toAcc, int amount, String txDate) {
        tableModel.addRow(new Object[]{txId, fromAcc, toAcc, amount, txDate});
    }
}
