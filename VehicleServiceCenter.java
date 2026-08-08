import java.sql.*;
import java.util.Scanner;

public class VehicleServiceCenter {

    static final String url = "jdbc:mysql://localhost:3306/rishistack";
    static final String user = "root";
    static final String pass = "3355";

    public static void main(String args[]) {

        Scanner sc = new Scanner(System.in);

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection con = DriverManager.getConnection(url, user, pass);

            Statement st = con.createStatement();

            // Create Customers Table
            st.executeUpdate("CREATE TABLE IF NOT EXISTS customer("
                    + "customer_id INT PRIMARY KEY,"
                    + "customer_name VARCHAR(50),"
                    + "phone VARCHAR(15),"
                    + "address VARCHAR(100))");

            // Create Vehicles Table
            st.executeUpdate("CREATE TABLE IF NOT EXISTS vehicles("
                    + "vehicle_id INT PRIMARY KEY,"
                    + "customer_id INT,"
                    + "vehicle_no VARCHAR(20),"
                    + "vehicle_model VARCHAR(50),"
                    + "vehicle_type VARCHAR(30),"
                    + "FOREIGN KEY(customer_id) REFERENCES customer(customer_id))");

            // Create Service Records Table
            st.executeUpdate("CREATE TABLE IF NOT EXISTS service_records("
                    + "service_id INT PRIMARY KEY,"
                    + "vehicle_id INT,"
                    + "service_date DATE,"
                    + "service_type VARCHAR(50),"
                    + "service_charge DOUBLE,"
                    + "FOREIGN KEY(vehicle_id) REFERENCES vehicles(vehicle_id))");

            int ch;

            do {

                System.out.println("\n===== VEHICLE SERVICE CENTER =====");
                System.out.println("1. Customer Registration");
                System.out.println("2. Service Booking");
                System.out.println("3. Search");
                System.out.println("4. Service History");
                System.out.println("5. Exit");

                System.out.print("Enter Choice : ");
                ch = sc.nextInt();

                switch(ch) {

                    case 1:

                        System.out.print("How many customers do you want to register? ");
                        int n = sc.nextInt();

                        for(int i = 1; i <= n; i++) {

                            System.out.println("\nEnter Customer " + i + " Details");

                            System.out.print("Customer ID : ");
                            int cid = sc.nextInt();
                            sc.nextLine();

                            System.out.print("Customer Name : ");
                            String cname = sc.nextLine();

                            System.out.print("Phone Number : ");
                            String phone = sc.nextLine();

                            System.out.print("Address : ");
                            String address = sc.nextLine();

                            PreparedStatement ps1 = con.prepareStatement(
                                    "INSERT INTO customer VALUES(?,?,?,?)");

                            ps1.setInt(1, cid);
                            ps1.setString(2, cname);
                            ps1.setString(3, phone);
                            ps1.setString(4, address);

                            ps1.executeUpdate();

                            System.out.print("Vehicle ID : ");
                            int vid = sc.nextInt();
                            sc.nextLine();

                            System.out.print("Vehicle Number : ");
                            String vno = sc.nextLine();

                            System.out.print("Vehicle Model : ");
                            String model = sc.nextLine();

                            System.out.print("Vehicle Type : ");
                            String type = sc.nextLine();

                            PreparedStatement ps2 = con.prepareStatement(
                                    "INSERT INTO vehicles VALUES(?,?,?,?,?)");

                            ps2.setInt(1, vid);
                            ps2.setInt(2, cid);
                            ps2.setString(3, vno);
                            ps2.setString(4, model);
                            ps2.setString(5, type);

                            ps2.executeUpdate();

                            System.out.println("Customer and Vehicle Registered Successfully.");
                        }

                        break;

                    case 2:

                        System.out.print("How many service bookings do you want to add? : ");
                        int a = sc.nextInt();

                        for(int i = 1; i <= a; i++)
                        {
                            System.out.println("\nEnter Service Details " + i);

                            System.out.print("Service ID : ");
                            int sid = sc.nextInt();

                            System.out.print("Vehicle ID : ");
                            int vid = sc.nextInt();
                            sc.nextLine();

                            // Check whether vehicle exists
                            PreparedStatement check = con.prepareStatement(
                                    "SELECT * FROM vehicles WHERE vehicle_id=?");
                            check.setInt(1, vid);

                            ResultSet rs = check.executeQuery();

                            if(rs.next())
                            {
                                System.out.print("Service Date (YYYY-MM-DD) : ");
                                String date = sc.nextLine();

                                System.out.print("Service Type : ");
                                String stype = sc.nextLine();

                                System.out.print("Service Charge : ");
                                double charge = sc.nextDouble();

                                PreparedStatement ps = con.prepareStatement(
                                        "INSERT INTO service_records VALUES(?,?,?,?,?)");

                                ps.setInt(1, sid);
                                ps.setInt(2, vid);
                                ps.setDate(3, Date.valueOf(date));
                                ps.setString(4, stype);
                                ps.setDouble(5, charge);

                                ps.executeUpdate();

                                System.out.println("Service Booked Successfully.");
                            }
                            else
                            {
                                System.out.println("Vehicle ID Not Found.");
                            }
                        }
                        break;

                    case 3:
                        int choice;

                        System.out.println("\n------ SEARCH MENU ------");
                        System.out.println("1. Search Customer");
                        System.out.println("2. Search Vehicle");
                        System.out.println("3. Search Service Record");
                        System.out.print("Enter Choice : ");
                        choice = sc.nextInt();

                        switch(choice)
                        {

                            case 1:

                                System.out.print("Enter Customer ID : ");
                                int cid = sc.nextInt();

                                PreparedStatement ps1 = con.prepareStatement(
                                        "SELECT * FROM customer WHERE customer_id=?");

                                ps1.setInt(1, cid);

                                ResultSet rs1 = ps1.executeQuery();

                                if(rs1.next())
                                {
                                    System.out.println("\nCustomer Details");
                                    System.out.println("-----------------------------");
                                    System.out.println("Customer ID   : " + rs1.getInt("customer_id"));
                                    System.out.println("Customer Name : " + rs1.getString("customer_name"));
                                    System.out.println("Phone Number  : " + rs1.getString("phone"));
                                    System.out.println("Address       : " + rs1.getString("address"));
                                }
                                else
                                {
                                    System.out.println("Customer Not Found.");
                                }

                                break;

                            case 2:

                                System.out.print("Enter Vehicle ID : ");
                                int vid = sc.nextInt();

                                PreparedStatement ps2 = con.prepareStatement(
                                        "SELECT * FROM vehicles WHERE vehicle_id=?");

                                ps2.setInt(1, vid);

                                ResultSet rs2 = ps2.executeQuery();

                                if(rs2.next())
                                {
                                    System.out.println("\nVehicle Details");
                                    System.out.println("-----------------------------");
                                    System.out.println("Vehicle ID     : " + rs2.getInt("vehicle_id"));
                                    System.out.println("Customer ID    : " + rs2.getInt("customer_id"));
                                    System.out.println("Vehicle Number : " + rs2.getString("vehicle_no"));
                                    System.out.println("Vehicle Model  : " + rs2.getString("vehicle_model"));
                                    System.out.println("Vehicle Type   : " + rs2.getString("vehicle_type"));
                                }
                                else
                                {
                                    System.out.println("Vehicle Not Found.");
                                }

                                break;

                            case 3:

                                System.out.print("Enter Service ID : ");
                                int sid = sc.nextInt();

                                PreparedStatement ps3 = con.prepareStatement(
                                        "SELECT * FROM service_records WHERE service_id=?");

                                ps3.setInt(1, sid);

                                ResultSet rs3 = ps3.executeQuery();

                                if(rs3.next())
                                {
                                    System.out.println("\nService Record");
                                    System.out.println("-----------------------------");
                                    System.out.println("Service ID     : " + rs3.getInt("service_id"));
                                    System.out.println("Vehicle ID     : " + rs3.getInt("vehicle_id"));
                                    System.out.println("Service Date   : " + rs3.getDate("service_date"));
                                    System.out.println("Service Type   : " + rs3.getString("service_type"));
                                    System.out.println("Service Charge : " + rs3.getDouble("service_charge"));
                                }
                                else
                                {
                                    System.out.println("Service Record Not Found.");
                                }

                                break;

                            default:
                                System.out.println("Invalid Choice.");
                        }

                        break;

                    case 4:

                        System.out.println("\n========== SERVICE HISTORY ==========");

                        String query =
                                "SELECT c.customer_id, c.customer_name, " +
                                        "v.vehicle_no, v.vehicle_model, " +
                                        "s.service_id, s.service_date, " +
                                        "s.service_type, s.service_charge " +
                                        "FROM customer c " +
                                        "INNER JOIN vehicles v ON c.customer_id = v.customer_id " +
                                        "INNER JOIN service_records s ON v.vehicle_id = s.vehicle_id";

                        ResultSet rs = st.executeQuery(query);

                        if(!rs.isBeforeFirst())
                        {
                            System.out.println("No Service Records Found.");
                        }
                        else
                        {
                            System.out.println("-----------------------------------------------------------------------------------------------");
                            System.out.printf("%-5s %-15s %-12s %-12s %-8s %-12s %-18s %-10s%n",
                                    "CID","Customer","Vehicle No","Model","SID","Date","Service","Charge");
                            System.out.println("-----------------------------------------------------------------------------------------------");

                            while(rs.next())
                            {
                                System.out.printf("%-5d %-15s %-12s %-12s %-8d %-12s %-18s %-10.2f%n",
                                        rs.getInt("customer_id"),
                                        rs.getString("customer_name"),
                                        rs.getString("vehicle_no"),
                                        rs.getString("vehicle_model"),
                                        rs.getInt("service_id"),
                                        rs.getDate("service_date"),
                                        rs.getString("service_type"),
                                        rs.getDouble("service_charge"));
                            }
                        }

                        break;

                    case 5:

                        System.out.println("\n=================================");
                        System.out.println(" Thank You for Using");
                        System.out.println(" Vehicle Service Center System ");
                        System.out.println("=================================");

                        con.close();
                        sc.close();

                        System.exit(0);

                        break;

                    default:
                        System.out.println("Invalid Choice");
                }

            } while(ch != 5);

            con.close();
            sc.close();

        }
        catch(Exception e) {
            System.out.println(e);
        }
    }
}