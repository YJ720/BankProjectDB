package com.bank.view;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * 전체 계좌 조회 패널 - JTable 기반 목록 표시
 */
public class AccountTablePanel extends JPanel {

    private static final String[] COLUMN_NAMES = {"계좌번호", "은행명", "고객 ID", "고객이름", "연락처", "잔액"};

    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMN_NAMES, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable accountTable = new JTable(tableModel);
    private final JButton refreshBtn = new JButton("새로고침");

    public AccountTablePanel() {
        UITheme.styleContentPanel(this);
        setLayout(new BorderLayout(0, 12));
        setPreferredSize(new Dimension(480, 0));

        UITheme.styleTable(accountTable);
        accountTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        UITheme.styleSecondaryButton(refreshBtn);

        JPanel tableCard = UITheme.wrapCard(UITheme.wrapScrollPane(accountTable));
        add(tableCard, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        bottom.add(refreshBtn);
        add(bottom, BorderLayout.SOUTH);
    }

    public JTable getAccountTable() { return accountTable; }
    public DefaultTableModel getTableModel() { return tableModel; }
    public JButton getRefreshBtn() { return refreshBtn; }

    public void clearTable() {
        tableModel.setRowCount(0);
    }

    public void addRow(String accId, String bankName, String memId, String custName, String phone, int balance) {
        tableModel.addRow(new Object[]{accId, bankName, memId, custName, phone, balance});
    }
}
