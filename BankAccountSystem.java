
import java.sql.*;
import java.util.Scanner;

public class BankAccountSystem {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/bankdb";
        String user = "root";
        String pass = "root123"; // change if needed

        Scanner sc = new Scanner(System.in);

        try {
            // Load JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Establish connection
            Connection con = DriverManager.getConnection(url, user, pass);
            System.out.println("Connected to Bank Database Successfully!");

            while (true) {
                System.out.println("\n=== BANK ACCOUNT MANAGEMENT SYSTEM ===");
                System.out.println("1. Open New Account");
                System.out.println("2. View All Accounts");
                System.out.println("3. Deposit Money");
                System.out.println("4. Withdraw Money");
                System.out.println("5. Close Account");
                System.out.println("6. Exit");
                System.out.print("Enter your choice: ");
                int ch = sc.nextInt();

                switch (ch) {

                    case 1:
                        // Open new account
                        System.out.print("Enter Account Number: ");
                        int accNo = sc.nextInt();
                        sc.nextLine(); // consume newline
                        System.out.print("Enter Account Holder Name: ");
                        String name = sc.nextLine();
                        System.out.print("Enter Initial Balance: ");
                        double balance = sc.nextDouble();

                        String insertQuery = "INSERT INTO accounts VALUES (?, ?, ?)";
                        PreparedStatement psInsert = con.prepareStatement(insertQuery);
                        psInsert.setInt(1, accNo);
                        psInsert.setString(2, name);
                        psInsert.setDouble(3, balance);
                        psInsert.executeUpdate();

                        System.out.println("✅ Account created successfully!");
                        psInsert.close();
                        break;

                    case 2:
                        // View all accounts
                        String selectQuery = "SELECT * FROM accounts";
                        Statement stmt = con.createStatement();
                        ResultSet rs = stmt.executeQuery(selectQuery);

                        System.out.println("\nAcc No\tName\t\tBalance");
                        System.out.println("------------------------------");
                        while (rs.next()) {
                            System.out.printf("%d\t%-10s\t₹%.2f\n",
                                    rs.getInt("acc_no"),
                                    rs.getString("name"),
                                    rs.getDouble("balance"));
                        }
                        rs.close();
                        stmt.close();
                        break;

                    case 3:
                        // Deposit
                        System.out.print("Enter Account Number: ");
                        int depNo = sc.nextInt();
                        System.out.print("Enter Deposit Amount: ");
                        double depAmt = sc.nextDouble();

                        String depQuery = "UPDATE accounts SET balance = balance + ? WHERE acc_no = ?";
                        PreparedStatement psDep = con.prepareStatement(depQuery);
                        psDep.setDouble(1, depAmt);
                        psDep.setInt(2, depNo);
                        int depRows = psDep.executeUpdate();

                        if (depRows > 0) {
                            System.out.println(" Deposit successful!");
                        } else {
                            System.out.println(" Account not found!");
                        }

                        psDep.close();
                        break;

                    case 4:
                        // Withdraw
                        System.out.print("Enter Account Number: ");
                        int wNo = sc.nextInt();
                        System.out.print("Enter Withdraw Amount: ");
                        double wAmt = sc.nextDouble();

                        // Check balance first
                        String balQuery = "SELECT balance FROM accounts WHERE acc_no=?";
                        PreparedStatement psBal = con.prepareStatement(balQuery);
                        psBal.setInt(1, wNo);
                        ResultSet rsBal = psBal.executeQuery();

                        if (rsBal.next()) {
                            double currBal = rsBal.getDouble("balance");
                            if (currBal >= wAmt) {
                                String wQuery = "UPDATE accounts SET balance = balance - ? WHERE acc_no = ?";
                                PreparedStatement psWith = con.prepareStatement(wQuery);
                                psWith.setDouble(1, wAmt);
                                psWith.setInt(2, wNo);
                                psWith.executeUpdate();
                                System.out.println(" Withdrawal successful! Remaining balance: ₹" + (currBal - wAmt));
                                psWith.close();
                            } else {
                                System.out.println("Insufficient balance!");
                            }
                        } else {
                            System.out.println(" Account not found!");
                        }
                        rsBal.close();
                        psBal.close();
                        break;

                    case 5:
                        // Close account
                        System.out.print("Enter Account Number to Close: ");
                        int delNo = sc.nextInt();

                        String delQuery = "DELETE FROM accounts WHERE acc_no=?";
                        PreparedStatement psDel = con.prepareStatement(delQuery);
                        psDel.setInt(1, delNo);
                        int delRows = psDel.executeUpdate();

                        if (delRows > 0) {
                            System.out.println(" Account closed successfully!");
                        } else {
                            System.out.println(" Account not found!");
                        }

                        psDel.close();
                        break;

                    case 6:
                        System.out.println(" Exiting... Thank you for using the Bank System!");
                        con.close();
                        sc.close();
                        System.exit(0);
                        break;

                    default:
                        System.out.println(" Invalid choice! Try again.");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
