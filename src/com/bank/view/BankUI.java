package com.bank.view;

import javax.swing.*;
import java.awt.*;

/**
 * 메인 Swing 화면 - JSplitPane 좌우 분할 레이아웃
 */
public class BankUI extends JFrame {

    private final AccountFormPanel accountFormPanel = new AccountFormPanel();
    private final TransferPanel transferPanel = new TransferPanel();
    private final AccountTablePanel accountTablePanel = new AccountTablePanel();
    private final TransactionHistoryPanel transactionHistoryPanel = new TransactionHistoryPanel();
    private final JTabbedPane leftTabbedPane = new JTabbedPane();
    private final JTabbedPane rightTabbedPane = new JTabbedPane();

    public BankUI() {
        UITheme.applyGlobalStyle();

        setTitle("URECA Bank · 계좌 관리 시스템");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 680);
        setMinimumSize(new Dimension(960, 560));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BACKGROUND);
        setLayout(new BorderLayout());

        leftTabbedPane.addTab("  계좌 정보 관리  ", accountFormPanel);
        leftTabbedPane.addTab("  계좌 이체  ", transferPanel);
        UITheme.styleTabbedPane(leftTabbedPane);

        rightTabbedPane.addTab("  전체 계좌 목록  ", accountTablePanel);
        rightTabbedPane.addTab("  이체 내역  ", transactionHistoryPanel);
        UITheme.styleTabbedPane(rightTabbedPane);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                leftTabbedPane,
                rightTabbedPane
        );
        splitPane.setResizeWeight(0.42);
        splitPane.setDividerLocation(500);
        UITheme.styleSplitPane(splitPane);

        add(UITheme.createHeader(), BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);

        new BankUIController(
                accountFormPanel,
                transferPanel,
                accountTablePanel,
                transactionHistoryPanel,
                leftTabbedPane
        );
    }
}
