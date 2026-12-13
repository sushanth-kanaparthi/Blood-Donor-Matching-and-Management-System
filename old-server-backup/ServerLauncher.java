package main.java.server;

public class ServerLauncher {

    public static void main(String[] args) throws Exception {

        System.out.println("Starting Blood Donor Management System...");

        Thread loginThread = new Thread(() -> {
            try {
                LoginServer.main(new String[0]);
            } catch (Exception e) {
                System.err.println("Login Server failed:");
                e.printStackTrace();
            }
        });

        Thread dashboardThread = new Thread(() -> {
            try {
                DashboardServer.main(new String[0]);
            } catch (Exception e) {
                System.err.println("Dashboard Server failed:");
                e.printStackTrace();
            }
        });

        loginThread.start();
        dashboardThread.start();

        loginThread.join();
        dashboardThread.join();
    }
}