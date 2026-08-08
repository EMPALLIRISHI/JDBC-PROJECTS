import java.sql.*;
import java.util.Scanner;

public class EmployeeLeaveManagement {

    static final String url = "jdbc:mysql://localhost:3306/rishistack" +
            "";
    static final String user = "root";
    static final String pass = "3355";

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con = DriverManager.getConnection(url, user, pass);

            Statement st = con.createStatement();

            // Create employees table
            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS employees(" +
                            "employee_id INT PRIMARY KEY," +
                            "employee_name VARCHAR(50)," +
                            "department VARCHAR(50))"
            );

            // Create leave_balance table
            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS leave_balance(" +
                            "employee_id INT PRIMARY KEY," +
                            "total_leave INT," +
                            "used_leave INT," +
                            "remaining_leave INT," +
                            "FOREIGN KEY(employee_id) REFERENCES employees(employee_id))"
            );

            // Create leave_requests table
            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS leave_requests(" +
                            "leave_id INT PRIMARY KEY," +
                            "employee_id INT," +
                            "from_date DATE," +
                            "to_date DATE," +
                            "reason VARCHAR(200)," +
                            "status VARCHAR(20)," +
                            "FOREIGN KEY(employee_id) REFERENCES employees(employee_id))"
            );

            int ch;

            do {

                System.out.println("\n===== EMPLOYEE LEAVE MANAGEMENT SYSTEM =====");
                System.out.println("1. Employee Registration");
                System.out.println("2. Apply Leave");
                System.out.println("3. Approve/Reject Leave");
                System.out.println("4. View Leave Balance");
                System.out.println("5. View Leave Requests");
                System.out.println("6. Exit");

                System.out.print("Enter Choice : ");
                ch = sc.nextInt();

                switch(ch) {

                    // =========================
                    // 1. EMPLOYEE REGISTRATION
                    // =========================
                    case 1:

                        System.out.print("How many employees do you want to register? : ");
                        int n = sc.nextInt();

                        for(int i = 1; i <= n; i++) {

                            System.out.println("\nEnter Employee " + i + " Details");

                            System.out.print("Employee ID : ");
                            int eid = sc.nextInt();
                            sc.nextLine();

                            System.out.print("Employee Name : ");
                            String ename = sc.nextLine();

                            System.out.print("Department : ");
                            String dept = sc.nextLine();

                            PreparedStatement ps1 = con.prepareStatement(
                                    "INSERT INTO employees VALUES(?,?,?)"
                            );

                            ps1.setInt(1, eid);
                            ps1.setString(2, ename);
                            ps1.setString(3, dept);

                            ps1.executeUpdate();

                            // Give each employee 30 days leave
                            PreparedStatement ps2 = con.prepareStatement(
                                    "INSERT INTO leave_balance VALUES(?,?,?,?)"
                            );

                            ps2.setInt(1, eid);
                            ps2.setInt(2, 30);
                            ps2.setInt(3, 0);
                            ps2.setInt(4, 30);

                            ps2.executeUpdate();

                            System.out.println(
                                    "Employee Registered Successfully."
                            );
                        }

                        break;


                    // =========================
                    // 2. APPLY LEAVE
                    // =========================
                    case 2:

                        System.out.print("Enter Leave ID : ");
                        int leaveId = sc.nextInt();

                        System.out.print("Enter Employee ID : ");
                        int eid = sc.nextInt();
                        sc.nextLine();

                        // Check employee
                        PreparedStatement checkEmp = con.prepareStatement(
                                "SELECT * FROM employees WHERE employee_id=?"
                        );

                        checkEmp.setInt(1, eid);

                        ResultSet empResult = checkEmp.executeQuery();

                        if(empResult.next()) {

                            System.out.print(
                                    "Enter From Date (YYYY-MM-DD) : "
                            );
                            String fromDate = sc.nextLine();

                            System.out.print(
                                    "Enter To Date (YYYY-MM-DD) : "
                            );
                            String toDate = sc.nextLine();

                            System.out.print("Enter Reason : ");
                            String reason = sc.nextLine();

                            PreparedStatement ps = con.prepareStatement(
                                    "INSERT INTO leave_requests " +
                                            "(leave_id,employee_id,from_date,to_date,reason,status) " +
                                            "VALUES(?,?,?,?,?,?)"
                            );

                            ps.setInt(1, leaveId);
                            ps.setInt(2, eid);
                            ps.setDate(3, Date.valueOf(fromDate));
                            ps.setDate(4, Date.valueOf(toDate));
                            ps.setString(5, reason);
                            ps.setString(6, "Pending");

                            ps.executeUpdate();

                            System.out.println(
                                    "Leave Applied Successfully."
                            );

                        }
                        else {

                            System.out.println(
                                    "Employee ID Not Found."
                            );
                        }

                        break;


                    // =========================
                    // 3. APPROVE / REJECT LEAVE
                    // =========================
                    case 3:

                        System.out.print("Enter Leave ID : ");
                        leaveId = sc.nextInt();

                        System.out.println("\n1. Approve Leave");
                        System.out.println("2. Reject Leave");

                        System.out.print("Enter Choice : ");
                        int option = sc.nextInt();

                        try {

                            con.setAutoCommit(false);

                            // Get leave request
                            PreparedStatement checkLeave =
                                    con.prepareStatement(
                                            "SELECT * FROM leave_requests " +
                                                    "WHERE leave_id=?"
                                    );

                            checkLeave.setInt(1, leaveId);

                            ResultSet leaveResult =
                                    checkLeave.executeQuery();

                            if(leaveResult.next()) {

                                int employeeId =
                                        leaveResult.getInt("employee_id");

                                Date fromDate =
                                        leaveResult.getDate("from_date");

                                Date toDate =
                                        leaveResult.getDate("to_date");

                                long difference =
                                        toDate.getTime() -
                                                fromDate.getTime();

                                int days =
                                        (int)(difference /
                                                (1000 * 60 * 60 * 24)) + 1;

                                if(option == 1) {

                                    // Check leave balance
                                    PreparedStatement balanceCheck =
                                            con.prepareStatement(
                                                    "SELECT remaining_leave " +
                                                            "FROM leave_balance " +
                                                            "WHERE employee_id=?"
                                            );

                                    balanceCheck.setInt(1, employeeId);

                                    ResultSet balanceResult =
                                            balanceCheck.executeQuery();

                                    if(balanceResult.next()) {

                                        int remaining =
                                                balanceResult.getInt(
                                                        "remaining_leave"
                                                );

                                        if(remaining >= days) {

                                            // Update leave request
                                            PreparedStatement update =
                                                    con.prepareStatement(
                                                            "UPDATE leave_requests " +
                                                                    "SET status='Approved' " +
                                                                    "WHERE leave_id=?"
                                                    );

                                            update.setInt(1, leaveId);
                                            update.executeUpdate();

                                            // Update leave balance
                                            PreparedStatement updateBalance =
                                                    con.prepareStatement(
                                                            "UPDATE leave_balance " +
                                                                    "SET used_leave = used_leave + ?, " +
                                                                    "remaining_leave = remaining_leave - ? " +
                                                                    "WHERE employee_id=?"
                                                    );

                                            updateBalance.setInt(1, days);
                                            updateBalance.setInt(2, days);
                                            updateBalance.setInt(3, employeeId);

                                            updateBalance.executeUpdate();

                                            con.commit();

                                            System.out.println(
                                                    "Leave Approved Successfully."
                                            );
                                        }
                                        else {

                                            con.rollback();

                                            System.out.println(
                                                    "Insufficient Leave Balance."
                                            );
                                        }
                                    }

                                }
                                else if(option == 2) {

                                    PreparedStatement reject =
                                            con.prepareStatement(
                                                    "UPDATE leave_requests " +
                                                            "SET status='Rejected' " +
                                                            "WHERE leave_id=?"
                                            );

                                    reject.setInt(1, leaveId);

                                    reject.executeUpdate();

                                    con.commit();

                                    System.out.println(
                                            "Leave Rejected."
                                    );
                                }
                                else {

                                    con.rollback();

                                    System.out.println(
                                            "Invalid Choice."
                                    );
                                }

                            }
                            else {

                                con.rollback();

                                System.out.println(
                                        "Leave ID Not Found."
                                );
                            }

                            con.setAutoCommit(true);

                        }
                        catch(Exception e) {

                            con.rollback();
                            con.setAutoCommit(true);

                            System.out.println(
                                    "Transaction Failed."
                            );

                            System.out.println(e);
                        }

                        break;


                    // =========================
                    // 4. VIEW LEAVE BALANCE
                    // =========================
                    case 4:

                        System.out.print("Enter Employee ID : ");
                        eid = sc.nextInt();

                        PreparedStatement balance =
                                con.prepareStatement(
                                        "SELECT e.employee_name, " +
                                                "l.total_leave, l.used_leave, " +
                                                "l.remaining_leave " +
                                                "FROM employees e " +
                                                "INNER JOIN leave_balance l " +
                                                "ON e.employee_id=l.employee_id " +
                                                "WHERE e.employee_id=?"
                                );

                        balance.setInt(1, eid);

                        ResultSet balanceRs =
                                balance.executeQuery();

                        if(balanceRs.next()) {

                            System.out.println(
                                    "\n------ LEAVE BALANCE ------"
                            );

                            System.out.println(
                                    "Employee Name : " +
                                            balanceRs.getString(
                                                    "employee_name"
                                            )
                            );

                            System.out.println(
                                    "Total Leave : " +
                                            balanceRs.getInt(
                                                    "total_leave"
                                            )
                            );

                            System.out.println(
                                    "Used Leave : " +
                                            balanceRs.getInt(
                                                    "used_leave"
                                            )
                            );

                            System.out.println(
                                    "Remaining Leave : " +
                                            balanceRs.getInt(
                                                    "remaining_leave"
                                            )
                            );
                        }
                        else {

                            System.out.println(
                                    "Employee Not Found."
                            );
                        }

                        break;


                    // =========================
                    // 5. VIEW LEAVE REQUESTS
                    // =========================
                    case 5:

                        System.out.println(
                                "\n------ LEAVE REQUESTS ------"
                        );

                        ResultSet rs = st.executeQuery(
                                "SELECT l.leave_id, " +
                                        "e.employee_name, " +
                                        "l.from_date, " +
                                        "l.to_date, " +
                                        "l.reason, " +
                                        "l.status " +
                                        "FROM leave_requests l " +
                                        "INNER JOIN employees e " +
                                        "ON l.employee_id=e.employee_id"
                        );

                        while(rs.next()) {

                            System.out.println(
                                    "\nLeave ID : " +
                                            rs.getInt("leave_id")
                            );

                            System.out.println(
                                    "Employee : " +
                                            rs.getString("employee_name")
                            );

                            System.out.println(
                                    "From : " +
                                            rs.getDate("from_date")
                            );

                            System.out.println(
                                    "To : " +
                                            rs.getDate("to_date")
                            );

                            System.out.println(
                                    "Reason : " +
                                            rs.getString("reason")
                            );

                            System.out.println(
                                    "Status : " +
                                            rs.getString("status")
                            );
                        }

                        break;


                    // =========================
                    // 6. EXIT
                    // =========================
                    case 6:

                        System.out.println(
                                "\nThank You for Using " +
                                        "Employee Leave Management System."
                        );

                        break;


                    default:

                        System.out.println(
                                "Invalid Choice."
                        );
                }

            } while(ch != 6);

            con.close();
            sc.close();

        }
        catch(Exception e) {

            System.out.println(e);
        }
    }
}

