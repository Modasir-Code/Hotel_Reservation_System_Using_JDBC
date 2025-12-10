import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.util.Scanner;

import static java.lang.System.exit;

public class HotelReservationSystem {

    private static final String url = "jdbc:mysql://localhost:3306/hotel_db";
    private static final String username = "root";
    private static final String password = "root@123";

    public static void main(String[] args) throws ClassNotFoundException, SQLException {

        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
        }
        catch (ClassNotFoundException e){
            System.out.println(e.getMessage());
        }

        try{
            Connection con = DriverManager.getConnection(url, username, password);
            while(true){
                System.out.println();
                System.out.println("HOTEL MANAGEMENT SYSTEM");
                Scanner sc = new Scanner(System.in);
                System.out.println("1. Reserve a ROOM");
                System.out.println("2. View a Reservation");
                System.out.println("3. Get Room Number");
                System.out.println("4. Update Reservation");
                System.out.println("5. Delete Reservation");
                System.out.println("0. Exit");
                System.out.println("Choose an Option: ");
                int choice = sc.nextInt();

                switch (choice){
                    case 1:
                        reserveRoom(con, sc);
                        break;

                    case 2:
                        viewReservation(con);
                        break;

                    case 3:
                        getRoomNo(con, sc);
                        break;

                    case 4:
                        updateReservation(con, sc);
                        break;

                    case 5:
                        deleteReservation(con, sc);
                        break;

                    case 0:
                        exit();
                        sc.close();
                        return;

                    default:
                        System.out.println("Invalid Choice. Try Again");
                }
            }
        }
        catch (SQLException e){
            System.out.println(e.getMessage());
        }
        catch (InterruptedException e){
            throw new RuntimeException(e);
        }
    }


    //    -----------------------------  RESERVE ROOM  --------------------------

    private static void reserveRoom(Connection con, Scanner sc) throws SQLException {

        try{
            System.out.println("Enter a Guest Name: ");
            String guestName = sc.next();
            sc.nextLine();
            System.out.println("Enter a Room Number: ");
            int roomNo = sc.nextInt();
            System.out.println("Enter Contact Number");
            String contactNo = sc.next();

            String query = "INSERT INTO reservation (guest_name, room_no, contact_no) " +
                    "VALUES ('" + guestName + "', " + roomNo + ", '" + contactNo + "')";

            try (Statement st = con.createStatement()){
                int affectrow = st.executeUpdate(query);

                if(affectrow > 0){
                    System.out.println("Reservation Successfully !!!");
                }
                else {
                    System.out.println("Reservation Failed !!!");
                }
            }
        }
        catch (SQLException e){
            e.printStackTrace();
        }
    }


    //    -----------------------------  VIEW RESERVATION  --------------------------

    private static void viewReservation(Connection con) throws SQLException{
        String query = "SELECT reservation_id, guest_name, room_no, contact_no, reservation_date FROM reservation";

        try(Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(query)){

            System.out.println("Current Reservation: ");
            while (rs.next()){
                int reservationId = rs.getInt("reservation_id");
                String guestName = rs.getString("guest_name");
                int roomNumber = rs.getInt("room_no");
                String contactNumber = rs.getString("contact_no");
                String reservationDate = rs.getTimestamp("reservation_date").toString();

                System.out.println("RESERVATION ID: "+ reservationId +
                                   "\n GUEST NAME: " + guestName +
                                   "\n ROOM NUMBER: " + roomNumber +
                                   "\n CONTACT NUMBER: " + contactNumber +
                                   "\n RESERVATION DATE: " + reservationDate );
            }
        }
    }


    //    -----------------------------  GET ROOM NUMBER  --------------------------

    private static void getRoomNo(Connection con, Scanner sc) {
        try{
            System.out.println("Enter reservation ID: ");
            int reservationId = sc.nextInt();
            System.out.println("Enter Guest Name: ");
            String guestName = sc.next();

            String query = "SELECT room_no FROM reservation " + "WHERE reservation_id = " + reservationId + " AND guest_name = '" + guestName + "'";
            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(query)){
                if(rs.next()){
                    int roomNo = rs.getInt("room_no");
                    System.out.println("Room Number For Reservation Id " + reservationId + " and Guest Name " + guestName + " is: "+roomNo);
                }
                else {
                    System.out.println("Reservation not found for the given Id and Guest Name.");
                }
            }
        }
        catch (SQLException e){
            e.printStackTrace();
        }
    }



    //    -----------------------------  RESERVATION UPDATE  --------------------------


    private static void updateReservation(Connection con, Scanner sc) {
        try{
            System.out.println("Enter Reservation Id To Update");
            int reservationId = sc.nextInt();
            sc.nextLine();

            if(!reservationExits(con, reservationId)){
                System.out.println("Reservation Not found For Given Id");
                return;
            }
            System.out.println("Enter a Guest Name: ");
            String newGuestName = sc.nextLine();
            System.out.println("Enter new Room Number: ");
            int newRoomNo = sc.nextInt();
            System.out.println("Enter New Contact Number: ");
            String newContactNo = sc.next();

            String query = "UPDATE reservation SET guest_name = '" + newGuestName + "', " + "room_no = " + newRoomNo + ", " + "contact_no = '" + newContactNo + "' " + "WHERE reservation_id = " + reservationId;

            try(Statement st = con.createStatement()){
                int affectrow = st.executeUpdate(query);
                if(affectrow > 0){
                    System.out.println("Reservation Update Successfully...");
                }
                else {
                    System.out.println("Reservation update Failed.");
                }
            }

        }
        catch (SQLException e){
            e.printStackTrace();
        }
    }


//    -----------------------------  RESERVATION DELETE  --------------------------



    private static void deleteReservation(Connection con, Scanner sc) {
        try {
            System.out.println("Enter Reservation Id to Delete: ");
            int reservationId = sc.nextInt();
            if (!reservationExits(con, reservationId)) {
                System.out.println("Reservation Not Found For Given ID.");
                return;
            }

            String query = "DELETE FROM reservation WHERE reservation_id = " + reservationId;

            try(Statement st = con.createStatement()){
                int affectrow = st.executeUpdate(query);

                if(affectrow > 0){
                    System.out.println("Reservation ID  Deleted Successfully.");
                }
                else {
                    System.out.println("Reservation Delete Failed");
                }
            }
        }
        catch (SQLException e){
            e.printStackTrace();
        }
    }


//    -----------------------------  RESERVATION EXIST --------------------------


    private static boolean reservationExits(Connection con, int reservationId) {
        try{
            String query = "SELECT reservation_id FROM reservation WHERE reservation_id = " + reservationId;

            try(Statement st = con.createStatement()){
                ResultSet rs = st.executeQuery(query);

                return rs.next();  // If there's a result, the reservation exists
            }
        }
        catch (SQLException e){
            e.printStackTrace();
            return false;          // Handle database errors as needed
        }
    }


    //    -----------------------------  EXIST --------------------------

    private static void exit() throws InterruptedException {
        System.out.print("Existing System");
        int i = 5;
        while (i != 0){
            System.out.print(".");
            Thread.sleep(1000);
            i--;
        }
        System.out.println();
        System.out.println("Thank You For Using Hotel Reservation System!!!");
    }
}
