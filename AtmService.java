package ATM;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AtmService {

    public static boolean authenticate(String accNo, String pin) {

        try (Connection con = DBConnection.getConnection()) {

            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM accounts WHERE account_no=? AND pin=?"
            );

            ps.setString(1, accNo);
            ps.setString(2, pin);

            ResultSet rs = ps.executeQuery();

            return rs.next();

        } catch (Exception e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public static String getHolderName(String accNo) {

        try (Connection con = DBConnection.getConnection()) {

            PreparedStatement ps = con.prepareStatement(
                    "SELECT holder_name FROM accounts WHERE account_no=?"
            );

            ps.setString(1, accNo);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("holder_name");
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return "";
    }

    public static double getBalance(String accNo) {

        try (Connection con = DBConnection.getConnection()) {

            PreparedStatement ps = con.prepareStatement(
                    "SELECT balance FROM accounts WHERE account_no=?"
            );

            ps.setString(1, accNo);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getDouble("balance");
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return 0;
    }

    public static boolean deposit(String accNo, double amount) {

        try (Connection con = DBConnection.getConnection()) {

            PreparedStatement ps = con.prepareStatement(
                    "UPDATE accounts SET balance = balance + ? WHERE account_no=?"
            );

            ps.setDouble(1, amount);
            ps.setString(2, accNo);

            int rows = ps.executeUpdate();

            logTransaction(accNo, "DEPOSIT", amount, "Cash Deposit");

            return rows > 0;

        } catch (Exception e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public static String withdraw(String accNo, double amount) {

        try (Connection con = DBConnection.getConnection()) {

            double balance = getBalance(accNo);

            if (amount > balance) {
                return "Insufficient Balance";
            }

            PreparedStatement ps = con.prepareStatement(
                    "UPDATE accounts SET balance = balance - ? WHERE account_no=?"
            );

            ps.setDouble(1, amount);
            ps.setString(2, accNo);

            ps.executeUpdate();

            logTransaction(accNo, "WITHDRAW", amount, "Cash Withdraw");

            return "Withdraw Successful";

        } catch (Exception e) {
            System.out.println(e.getMessage());
            return "Withdraw Failed";
        }
    }

    public static String transfer(String fromAcc, String toAcc, double amount) {

        try (Connection con = DBConnection.getConnection()) {

            double balance = getBalance(fromAcc);

            if (amount > balance) {
                return "Insufficient Balance";
            }

            PreparedStatement deduct = con.prepareStatement(
                    "UPDATE accounts SET balance = balance - ? WHERE account_no=?"
            );

            deduct.setDouble(1, amount);
            deduct.setString(2, fromAcc);
            deduct.executeUpdate();

            PreparedStatement add = con.prepareStatement(
                    "UPDATE accounts SET balance = balance + ? WHERE account_no=?"
            );

            add.setDouble(1, amount);
            add.setString(2, toAcc);
            add.executeUpdate();

            logTransaction(fromAcc, "TRANSFER OUT", amount,
                    "Transfer to " + toAcc);

            logTransaction(toAcc, "TRANSFER IN", amount,
                    "Transfer from " + fromAcc);

            return "Transfer Successful";

        } catch (Exception e) {
            System.out.println(e.getMessage());
            return "Transfer Failed";
        }
    }

    public static List<String[]> getHistory(String accNo) {

        List<String[]> list = new ArrayList<>();

        try (Connection con = DBConnection.getConnection()) {

            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM transactions WHERE account_no=? ORDER BY txn_date DESC"
            );

            ps.setString(1, accNo);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                list.add(new String[]{
                        rs.getString("type"),
                        rs.getString("amount"),
                        rs.getString("remarks"),
                        rs.getString("txn_date")
                });
            }

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }

        return list;
    }

    private static void logTransaction(
            String accNo,
            String type,
            double amount,
            String remarks
    ) {

        try (Connection con = DBConnection.getConnection()) {

            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO transactions(account_no,type,amount,remarks) VALUES(?,?,?,?)"
            );

            ps.setString(1, accNo);
            ps.setString(2, type);
            ps.setDouble(3, amount);
            ps.setString(4, remarks);

            ps.executeUpdate();

        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}