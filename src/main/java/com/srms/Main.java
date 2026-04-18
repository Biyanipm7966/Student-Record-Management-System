package com.srms;

import com.srms.db.DatabaseManager;
import com.srms.ui.ConsoleMenu;

public class Main {
    public static void main(String[] args) {
        try {
            DatabaseManager.getInstance(); // initialize DB + schema
            new ConsoleMenu().run();
        } catch (Exception e) {
            System.err.println("Fatal error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try { DatabaseManager.getInstance().close(); }
            catch (Exception ignored) {}
        }
    }
}
