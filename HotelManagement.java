import java.sql.*;
import java.util.Scanner;

public class HotelManagement {

    static final String URL = "jdbc:mysql://localhost:3306/hotel_db";
    static final String USER = "root";
    static final String PASS = "anvi@27"; // change if needed

    static Connection con;
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        con = DriverManager.getConnection(URL, USER, PASS);

        while (true) {
            System.out.println("\n===== HOTEL MANAGEMENT =====");
            System.out.println("1. Add Guest");
            System.out.println("2. View Guests");
            System.out.println("3. Book Room");
            System.out.println("4. View Bookings");
            System.out.println("5. Exit");
            System.out.print("Choose: ");
            int ch = sc.nextInt();

            switch (ch) {
                case 1: addGuest(); break;
                case 2: viewGuests(); break;
                case 3: bookRoom(); break;
                case 4: viewBookings(); break;
                case 5: System.exit(0);
            }
        }
    }

    static void addGuest() throws Exception {
        sc.nextLine();
        System.out.print("Name: ");
        String name = sc.nextLine();
        System.out.print("Phone: ");
        String phone = sc.nextLine();
        System.out.print("City: ");
        String city = sc.nextLine();

        PreparedStatement ps = con.prepareStatement(
            "INSERT INTO guests(name,phone,city) VALUES(?,?,?)");
        ps.setString(1, name);
        ps.setString(2, phone);
        ps.setString(3, city);
        ps.executeUpdate();
        System.out.println("Guest Added!");
    }

    static void viewGuests() throws Exception {
        ResultSet rs = con.createStatement().executeQuery("SELECT * FROM guests");
        while (rs.next()) {
            System.out.println(rs.getInt(1) + " " + rs.getString(2) +
                               " " + rs.getString(3) + " " + rs.getString(4));
        }
    }

    static void bookRoom() throws Exception {
        System.out.print("Guest ID: ");
        int gid = sc.nextInt();

        ResultSet rs = con.createStatement()
            .executeQuery("SELECT * FROM rooms WHERE status='Available'");
        while (rs.next()) {
            System.out.println(rs.getInt(1) + " " + rs.getString(2) +
                               " ₹" + rs.getInt(3));
        }

        System.out.print("Select Room ID: ");
        int rid = sc.nextInt();
        sc.nextLine();
        System.out.print("Check-in date (YYYY-MM-DD): ");
        String date = sc.nextLine();

        PreparedStatement ps = con.prepareStatement(
            "INSERT INTO bookings(guest_id, room_id, checkin_date) VALUES(?,?,?)");
        ps.setInt(1, gid);
        ps.setInt(2, rid);
        ps.setString(3, date);
        ps.executeUpdate();

        con.createStatement().executeUpdate(
            "UPDATE rooms SET status='Booked' WHERE room_id=" + rid);

        System.out.println("Room Booked!");
    }

    static void viewBookings() throws Exception {
        ResultSet rs = con.createStatement().executeQuery(
            "SELECT b.booking_id, g.name, r.room_type, b.checkin_date " +
            "FROM bookings b JOIN guests g ON b.guest_id=g.guest_id " +
            "JOIN rooms r ON b.room_id=r.room_id");

        while (rs.next()) {
            System.out.println("Booking#" + rs.getInt(1) +
                               " Guest:" + rs.getString(2) +
                               " Room:" + rs.getString(3) +
                               " Date:" + rs.getString(4));
        }
    }
}
