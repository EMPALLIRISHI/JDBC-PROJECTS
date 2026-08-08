import java.sql.*;
import java.util.Scanner;

public class BankingSystem {

    static final String url = "jdbc:mysql://localhost:3306/rishistack";
    static final String user = "root";
    static final String pass = "3355";

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(url, user, pass);

            Statement st = con.createStatement();

            // Create Customers Table
            st.executeUpdate("CREATE TABLE IF NOT EXISTS customers("
                    + "customer_id INT PRIMARY KEY,"
                    + "customer_name VARCHAR(50),"
                    + "phone VARCHAR(15),"
                    + "city VARCHAR(30))");

            // Create Accounts Table
            st.executeUpdate("CREATE TABLE IF NOT EXISTS accounts("
                    + "account_no INT PRIMARY KEY,"
                    + "customer_id INT,"
                    + "account_type VARCHAR(20),"
                    + "balance DOUBLE,"
                    + "FOREIGN KEY(customer_id) REFERENCES customers(customer_id))");

            // Create Transactions Table
            st.executeUpdate("CREATE TABLE IF NOT EXISTS transactions("
                    + "transaction_id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "from_account INT,"
                    + "to_account INT,"
                    + "amount DOUBLE,"
                    + "transaction_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            int ch;

            do {

                System.out.println("\n===== BANKING MANAGEMENT SYSTEM =====");
                System.out.println("1. Create Account");
                System.out.println("2. Deposit");
                System.out.println("3. Withdraw");
                System.out.println("4. Fund Transfer");
                System.out.println("5. Transaction History");
                System.out.println("6. Exit");

                System.out.print("Enter Your Choice : ");
                ch = sc.nextInt();

                switch(ch) {

                    case 1:

                        System.out.print("How many accounts do you want to create? : ");
                        int n = sc.nextInt();

                        for(int i = 1; i <= n; i++) {

                            System.out.println("\nEnter Details of Customer " + i);

                            System.out.print("Customer ID : ");
                            int cid = sc.nextInt();
                            sc.nextLine();

                            System.out.print("Customer Name : ");
                            String cname = sc.nextLine();

                            System.out.print("Phone Number : ");
                            String phone = sc.nextLine();

                            System.out.print("City : ");
                            String city = sc.nextLine();

                            System.out.print("Account Number : ");
                            int acc = sc.nextInt();
                            sc.nextLine();

                            System.out.print("Account Type (Savings/Current) : ");
                            String type = sc.nextLine();

                            System.out.print("Initial Balance : ");
                            double bal = sc.nextDouble();

                            // Insert Customer
                            String customerQuery =
                                    "INSERT INTO customers VALUES(?,?,?,?)";

                            PreparedStatement ps1 =
                                    con.prepareStatement(customerQuery);

                            ps1.setInt(1, cid);
                            ps1.setString(2, cname);
                            ps1.setString(3, phone);
                            ps1.setString(4, city);

                            ps1.executeUpdate();

                            // Insert Account
                            String accountQuery =
                                    "INSERT INTO accounts VALUES(?,?,?,?)";

                            PreparedStatement ps2 =
                                    con.prepareStatement(accountQuery);

                            ps2.setInt(1, acc);
                            ps2.setInt(2, cid);
                            ps2.setString(3, type);
                            ps2.setDouble(4, bal);

                            ps2.executeUpdate();

                            System.out.println("Account Created Successfully.");
                        }

                        break;

                    case 2:

                        System.out.print("Enter Account Number : ");
                        int accNo = sc.nextInt();

                        // Check whether account exists
                        PreparedStatement check = con.prepareStatement(
                                "SELECT * FROM accounts WHERE account_no=?");
                        check.setInt(1, accNo);

                        ResultSet rs = check.executeQuery();

                        if(rs.next())
                        {
                            System.out.print("Enter Deposit Amount : ");
                            double amount = sc.nextDouble();

                            PreparedStatement deposit = con.prepareStatement(
                                    "UPDATE accounts SET balance = balance + ? WHERE account_no = ?");

                            deposit.setDouble(1, amount);
                            deposit.setInt(2, accNo);

                            int rows = deposit.executeUpdate();

                            if(rows > 0)
                            {
                                System.out.println("Amount Deposited Successfully.");

                                ResultSet rs1 = st.executeQuery(
                                        "SELECT * FROM accounts WHERE account_no=" + accNo);

                                if(rs1.next())
                                {
                                    System.out.println("Current Balance : "
                                            + rs1.getDouble("balance"));
                                }
                            }
                        }
                        else
                        {
                            System.out.println("Account Not Found.");
                        }

                        break;
                    case 3:

                        System.out.print("Enter Account Number : ");
                        accNo = sc.nextInt();

                        PreparedStatement check1 = con.prepareStatement(
                                "SELECT * FROM accounts WHERE account_no=?");

                        check1.setInt(1, accNo);

                        ResultSet rs2 = check1.executeQuery();

                        if(rs2.next())
                        {
                            double balance = rs2.getDouble("balance");

                            System.out.print("Enter Withdrawal Amount : ");
                            double amount = sc.nextDouble();

                            if(balance >= amount)
                            {
                                PreparedStatement withdraw = con.prepareStatement(
                                        "UPDATE accounts SET balance = balance - ? WHERE account_no=?");

                                withdraw.setDouble(1, amount);
                                withdraw.setInt(2, accNo);

                                withdraw.executeUpdate();

                                System.out.println("Withdrawal Successful.");

                                ResultSet rs3 = st.executeQuery(
                                        "SELECT * FROM accounts WHERE account_no=" + accNo);

                                if(rs3.next())
                                {
                                    System.out.println("Remaining Balance : "
                                            + rs3.getDouble("balance"));
                                }
                            }
                            else
                            {
                                System.out.println("Insufficient Balance.");
                            }
                        }
                        else
                        {
                            System.out.println("Account Not Found.");
                        }

                        break;
                    case 4:

                        System.out.print("Enter From Account Number : ");
                        int fromAcc = sc.nextInt();

                        System.out.print("Enter To Account Number : ");
                        int toAcc = sc.nextInt();

                        System.out.print("Enter Transfer Amount : ");
                        double amount = sc.nextDouble();

                        try
                        {
                            con.setAutoCommit(false);

                            // Check sender account
                            PreparedStatement psFrom = con.prepareStatement(
                                    "SELECT balance FROM accounts WHERE account_no=?");
                            psFrom.setInt(1, fromAcc);
                            ResultSet rsFrom = psFrom.executeQuery();

                            // Check receiver account
                            PreparedStatement psTo = con.prepareStatement(
                                    "SELECT * FROM accounts WHERE account_no=?");
                            psTo.setInt(1, toAcc);
                            ResultSet rsTo = psTo.executeQuery();

                            if(rsFrom.next() && rsTo.next())
                            {
                                double balance = rsFrom.getDouble("balance");

                                if(balance >= amount)
                                {
                                    // Debit sender
                                    PreparedStatement debit = con.prepareStatement(
                                            "UPDATE accounts SET balance = balance - ? WHERE account_no=?");
                                    debit.setDouble(1, amount);
                                    debit.setInt(2, fromAcc);
                                    debit.executeUpdate();

                                    // Credit receiver
                                    PreparedStatement credit = con.prepareStatement(
                                            "UPDATE accounts SET balance = balance + ? WHERE account_no=?");
                                    credit.setDouble(1, amount);
                                    credit.setInt(2, toAcc);
                                    credit.executeUpdate();

                                    // Store transaction
                                    PreparedStatement trans = con.prepareStatement(
                                            "INSERT INTO transactions(from_account,to_account,amount) VALUES(?,?,?)");

                                    trans.setInt(1, fromAcc);
                                    trans.setInt(2, toAcc);
                                    trans.setDouble(3, amount);
                                    trans.executeUpdate();

                                    con.commit();

                                    System.out.println("Fund Transfer Successful.");
                                }
                                else
                                {
                                    con.rollback();
                                    System.out.println("Insufficient Balance.");
                                }
                            }
                            else
                            {
                                con.rollback();
                                System.out.println("Invalid Account Number.");
                            }

                            con.setAutoCommit(true);
                        }
                        catch(Exception e)
                        {
                            con.rollback();
                            System.out.println("Transfer Failed.");
                            System.out.println(e);
                        }

                        break;
                    case 5:

                        System.out.println("\n------ TRANSACTION HISTORY ------");

                        ResultSet rs4 = st.executeQuery("SELECT * FROM transactions");

                        if(!rs4.isBeforeFirst())
                        {
                            System.out.println("No Transactions Found.");
                        }
                        else
                        {
                            System.out.println("---------------------------------------------------------------");
                            System.out.println("TransactionID\tFrom\tTo\tAmount\tDate");
                            System.out.println("---------------------------------------------------------------");

                            while(rs4.next())
                            {
                                System.out.println(
                                        rs4.getInt("transaction_id") + "\t\t"
                                                + rs4.getInt("from_account") + "\t"
                                                + rs4.getInt("to_account") + "\t"
                                                + rs4.getDouble("amount") + "\t"
                                                + rs4.getTimestamp("transaction_date"));
                            }
                        }

                        System.out.println("\n------ ACCOUNT DETAILS ------");

                         rs4 = st.executeQuery("SELECT * FROM accounts");

                        System.out.println("-----------------------------------------------");
                        System.out.println("Account No\tCustomer ID\tType\tBalance");
                        System.out.println("-----------------------------------------------");

                        while(rs4.next())
                        {
                            System.out.println(
                                    rs4.getInt("account_no") + "\t\t"
                                            + rs4.getInt("customer_id") + "\t\t"
                                            + rs4.getString("account_type") + "\t"
                                            + rs4.getDouble("balance"));
                        }

                        break;

                    case 6:

                        System.out.println("================================");
                        System.out.println("Thank You for Using Banking System");
                        System.out.println("================================");

                        con.close();
                        sc.close();

                        break;

                    default:
                        System.out.println("Invalid Choice");

                }

            } while(ch != 6);

            con.close();

        }
        catch(Exception e) {
            System.out.println(e);
        }

        sc.close();
    }
}