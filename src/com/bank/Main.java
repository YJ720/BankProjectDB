package com.bank;

import com.bank.view.BankUI;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Swing GUI 스레드의 안정성을 위해 invokeLater 안에서 UI를 실행합니다.
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                // 이름을 그대로 유지한 BankUI 객체를 생성하고 화면에 띄웁니다.
                BankUI ui = new BankUI();
                ui.setVisible(true);
            }
        });
    }
}