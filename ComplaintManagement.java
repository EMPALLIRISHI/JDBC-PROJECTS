import java.sql.*;
import java.util.Scanner;

public class ComplaintManagement {

    static final String url = "jdbc:mysql://localhost:3306/rishistack";
    static final String user = "root";
    static final String pass = "3355";

    public static void main(String args[]) {

        Scanner sc = new Scanner(System.in);

        try {

            // JDBC Connection
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(url, user, pass);

            Statement st = con.createStatement();

            // Create Users Table
            st.executeUpdate("CREATE TABLE IF NOT EXISTS users("
                    + "user_id INT PRIMARY KEY,"
                    + "user_name VARCHAR(50),"
                    + "phone VARCHAR(15),"
                    + "address VARCHAR(100))");

            // Create Officers Table
            st.executeUpdate("CREATE TABLE IF NOT EXISTS officers("
                    + "officer_id INT PRIMARY KEY,"
                    + "officer_name VARCHAR(50),"
                    + "department VARCHAR(50))");

            // Create Complaints Table
            st.executeUpdate("CREATE TABLE IF NOT EXISTS complaints("
                    + "complaint_id INT PRIMARY KEY,"
                    + "user_id INT,"
                    + "officer_id INT,"
                    + "complaint_text VARCHAR(200),"
                    + "status VARCHAR(30),"
                    + "resolution VARCHAR(200),"
                    + "FOREIGN KEY(user_id) REFERENCES users(user_id),"
                    + "FOREIGN KEY(officer_id) REFERENCES officers(officer_id))");

            int ch;

            do {

                System.out.println("\n===== COMPLAINT MANAGEMENT SYSTEM =====");
                System.out.println("1. Register User");
                System.out.println("2. Register Complaint");
                System.out.println("3. Assign Officer");
                System.out.println("4. Update Complaint Status");
                System.out.println("5. View Resolution");
                System.out.println("6. Exit");

                System.out.print("Enter Choice : ");
                ch = sc.nextInt();

                switch(ch) {

                    case 1:

                        System.out.print("How many users do you want to register? : ");
                        int n = sc.nextInt();

                        for(int i = 1; i <= n; i++) {

                            System.out.println("\nEnter User " + i + " Details");

                            System.out.print("User ID : ");
                            int uid = sc.nextInt();
                            sc.nextLine();

                            System.out.print("User Name : ");
                            String uname = sc.nextLine();

                            System.out.print("Phone Number : ");
                            String phone = sc.nextLine();

                            System.out.print("Address : ");
                            String address = sc.nextLine();

                            PreparedStatement ps = con.prepareStatement(
                                    "INSERT INTO users VALUES(?,?,?,?)");

                            ps.setInt(1, uid);
                            ps.setString(2, uname);
                            ps.setString(3, phone);
                            ps.setString(4, address);

                            ps.executeUpdate();

                            System.out.println("User Registered Successfully.");
                        }

                        break;

                    case 2:

                        System.out.print("How many complaints do you want to register? : ");
                        int m = sc.nextInt();

                        for(int i = 1; i <= m; i++)
                        {
                            System.out.println("\nEnter Complaint " + i + " Details");

                            System.out.print("Complaint ID : ");
                            int complaintId = sc.nextInt();

                            System.out.print("User ID : ");
                            int userId = sc.nextInt();
                            sc.nextLine();

                            // Check whether user exists
                            PreparedStatement check = con.prepareStatement(
                                    "SELECT * FROM users WHERE user_id=?");

                            check.setInt(1, userId);

                            ResultSet rs = check.executeQuery();

                            if(rs.next())
                            {
                                System.out.print("Complaint : ");
                                String complaint = sc.nextLine();

                                PreparedStatement ps = con.prepareStatement(
                                        "INSERT INTO complaints"
                                                + "(complaint_id,user_id,complaint_text,status)"
                                                + " VALUES(?,?,?,?)");

                                ps.setInt(1, complaintId);
                                ps.setInt(2, userId);
                                ps.setString(3, complaint);
                                ps.setString(4, "Pending");

                                ps.executeUpdate();

                                System.out.println("Complaint Registered Successfully.");
                            }
                            else
                            {
                                System.out.println("User ID Not Found.");
                            }
                        }

                        break;

                    case 3:

                        System.out.println("\n------ OFFICER MANAGEMENT ------");
                        System.out.println("1. Register Officer");
                        System.out.println("2. Assign Officer");
                        System.out.print("Enter Choice : ");

                        int choice = sc.nextInt();

                        switch(choice)
                        {
                            case 1:

                                System.out.print("How many officers do you want to register? : ");
                                int q = sc.nextInt();

                                for(int i = 1; i <= q; i++)
                                {
                                    System.out.println("\nEnter Officer " + i + " Details");

                                    System.out.print("Officer ID : ");
                                    int officerId = sc.nextInt();
                                    sc.nextLine();

                                    System.out.print("Officer Name : ");
                                    String officerName = sc.nextLine();

                                    System.out.print("Department : ");
                                    String department = sc.nextLine();

                                    PreparedStatement ps = con.prepareStatement(
                                            "INSERT INTO officers VALUES(?,?,?)");

                                    ps.setInt(1, officerId);
                                    ps.setString(2, officerName);
                                    ps.setString(3, department);

                                    ps.executeUpdate();

                                    System.out.println("Officer Registered Successfully.");
                                }

                                break;


                            case 2:

                                System.out.print("Enter Complaint ID : ");
                                int complaintId = sc.nextInt();

                                System.out.print("Enter Officer ID : ");
                                int officerId = sc.nextInt();

                                // Check Officer
                                PreparedStatement checkOfficer = con.prepareStatement(
                                        "SELECT * FROM officers WHERE officer_id=?");

                                checkOfficer.setInt(1, officerId);

                                ResultSet rs1 = checkOfficer.executeQuery();

                                if(rs1.next())
                                {
                                    // Check Complaint
                                    PreparedStatement checkComplaint = con.prepareStatement(
                                            "SELECT * FROM complaints WHERE complaint_id=?");

                                    checkComplaint.setInt(1, complaintId);

                                    ResultSet rs2 = checkComplaint.executeQuery();

                                    if(rs2.next())
                                    {
                                        PreparedStatement ps = con.prepareStatement(
                                                "UPDATE complaints SET officer_id=? "
                                                        + "WHERE complaint_id=?");

                                        ps.setInt(1, officerId);
                                        ps.setInt(2, complaintId);

                                        ps.executeUpdate();

                                        System.out.println("Officer Assigned Successfully.");
                                    }
                                    else
                                    {
                                        System.out.println("Complaint ID Not Found.");
                                    }
                                }
                                else
                                {
                                    System.out.println("Officer ID Not Found.");
                                }

                                break;


                            default:
                                System.out.println("Invalid Choice.");
                        }

                        break;

                    case 4:

                        System.out.println("\n------ UPDATE COMPLAINT ------");

                        System.out.print("Enter Complaint ID : ");
                        int complaintId = sc.nextInt();
                        sc.nextLine();

                        // Check whether complaint exists
                        PreparedStatement check = con.prepareStatement(
                                "SELECT * FROM complaints WHERE complaint_id=?");

                        check.setInt(1, complaintId);

                        ResultSet rs = check.executeQuery();

                        if(rs.next())
                        {
                            System.out.println("\n1. Update Status");
                            System.out.println("2. Update Status and Resolution");
                            System.out.print("Enter Choice : ");

                            int choices = sc.nextInt();
                            sc.nextLine();

                            if(choices == 1)
                            {
                                System.out.print("Enter New Status : ");
                                String status = sc.nextLine();

                                PreparedStatement ps = con.prepareStatement(
                                        "UPDATE complaints SET status=? "
                                                + "WHERE complaint_id=?");

                                ps.setString(1, status);
                                ps.setInt(2, complaintId);

                                ps.executeUpdate();

                                System.out.println("Complaint Status Updated Successfully.");
                            }
                            else if(choices == 2)
                            {
                                System.out.print("Enter New Status : ");
                                String status = sc.nextLine();

                                System.out.print("Enter Resolution : ");
                                String resolution = sc.nextLine();

                                PreparedStatement ps = con.prepareStatement(
                                        "UPDATE complaints SET status=?, resolution=? "
                                                + "WHERE complaint_id=?");

                                ps.setString(1, status);
                                ps.setString(2, resolution);
                                ps.setInt(3, complaintId);

                                ps.executeUpdate();

                                System.out.println("Complaint Status and Resolution Updated Successfully.");
                            }
                            else
                            {
                                System.out.println("Invalid Choice.");
                            }
                        }
                        else
                        {
                            System.out.println("Complaint ID Not Found.");
                        }

                        break;

                    case 5:

                        System.out.println("\n------ COMPLAINT DETAILS ------");

                        System.out.print("Enter Complaint ID : ");
                        complaintId = sc.nextInt();

                        PreparedStatement ps = con.prepareStatement(
                                "SELECT c.complaint_id, "
                                        + "u.user_name, "
                                        + "o.officer_name, "
                                        + "o.department, "
                                        + "c.complaint_text, "
                                        + "c.status, "
                                        + "c.resolution "
                                        + "FROM complaints c "
                                        + "INNER JOIN users u "
                                        + "ON c.user_id = u.user_id "
                                        + "LEFT JOIN officers o "
                                        + "ON c.officer_id = o.officer_id "
                                        + "WHERE c.complaint_id=?");

                        ps.setInt(1, complaintId);

                        ResultSet rs1 = ps.executeQuery();

                        if(rs1.next())
                        {
                            System.out.println("\n--------------------------------");
                            System.out.println("Complaint ID : "
                                    + rs1.getInt("complaint_id"));

                            System.out.println("User Name : "
                                    + rs1.getString("user_name"));

                            System.out.println("Officer Name : "
                                    + rs1.getString("officer_name"));

                            System.out.println("Department : "
                                    + rs1.getString("department"));

                            System.out.println("Complaint : "
                                    + rs1.getString("complaint_text"));

                            System.out.println("Status : "
                                    + rs1.getString("status"));

                            System.out.println("Resolution : "
                                    + rs1.getString("resolution"));

                            System.out.println("--------------------------------");
                        }
                        else
                        {
                            System.out.println("Complaint Not Found.");
                        }

                        break;

                    case 6:

                        System.out.println("\n======================================");
                        System.out.println(" Thank You for Using Complaint System");
                        System.out.println("======================================");

                        con.close();
                        sc.close();

                        System.exit(0);

                        break;

                    default:
                        System.out.println("Invalid Choice");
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
