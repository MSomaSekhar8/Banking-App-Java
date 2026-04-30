import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Scanner;

// ─────────────────────────────────────────────
//  Database Helper Class
// ─────────────────────────────────────────────
class Database {
    Connection con;

    public Database() {
        try {
            Class.forName("org.sqlite.JDBC");
            con = DriverManager.getConnection("jdbc:sqlite:Banking.db");
            System.out.println("Bank Database Connected.");
        } catch (Exception e) {
            System.out.println("Connection Error: " + e.getMessage());
        }
    }

    // CREATE
    public void createAccount(String name, String addr, String city, int pin, int deposit) {
        try {
            String sql = "INSERT INTO banking_table VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, addr);
            ps.setString(3, city);
            ps.setInt(4, pin);
            ps.setInt(5, deposit);
            ps.executeUpdate();
            System.out.println("Account created for " + name);
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    // READ
    public void listAccounts() {
        try {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM banking_table");
            while (rs.next()) {
                System.out.println(
                    rs.getString("name") + " | " +
                    rs.getString("city") + " | Bal: " +
                    rs.getInt("initial_deposit")
                );
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    // UPDATE
    public void updateDeposit(String name, int newAmount) {
        try {
            String sql = "UPDATE banking_table SET initial_deposit = ? WHERE name = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, newAmount);
            ps.setString(2, name);
            int rows = ps.executeUpdate();
            if (rows > 0) System.out.println("Deposit updated.");
            else System.out.println("Account not found.");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }

    // DELETE
    public void closeAccount(String name) {
        try {
            String sql = "DELETE FROM banking_table WHERE name = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, name);
            ps.executeUpdate();
            System.out.println("Account closed.");
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}

// ─────────────────────────────────────────────
//  Main Class - Banking Application
// ─────────────────────────────────────────────
public class BankingApp {
    public static void main(String[] args) {
        Database db = new Database();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== Banking Menu =====");
            System.out.println("1. Open Account  (Create)");
            System.out.println("2. View Accounts (Read)");
            System.out.println("3. Update Balance (Update)");
            System.out.println("4. Close Account (Delete)");
            System.out.println("5. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine(); // Clear buffer

            if (choice == 1) {
                System.out.print("Name: ");        String name = sc.nextLine();
                System.out.print("Address: ");     String addr = sc.nextLine();
                System.out.print("City: ");        String city = sc.nextLine();
                System.out.print("Pincode: ");     int pin = sc.nextInt();
                System.out.print("Initial Deposit: "); int dep = sc.nextInt();
                db.createAccount(name, addr, city, pin, dep);
            }
            else if (choice == 2) {
                db.listAccounts();
            }
            else if (choice == 3) {
                System.out.print("Enter name: ");          String name = sc.nextLine();
                System.out.print("Enter new deposit amount: "); int amt = sc.nextInt();
                db.updateDeposit(name, amt);
            }
            else if (choice == 4) {
                System.out.print("Enter name to close: "); String name = sc.nextLine();
                db.closeAccount(name);
            }
            else if (choice == 5) {
                System.out.println("Goodbye!");
                break;
            }
            else {
                System.out.println("Invalid choice. Try again.");
            }
        }
        sc.close();
    }
}