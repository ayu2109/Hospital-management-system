package HospitalManagementSystem;

import java.sql.*;
import java.util.Scanner;

public class HospitalManagement {
    private static final String url = "jdbc:mysql://localhost:3306/hospital";
    private static final String username = "root";
    private static  final  String password = "Ayush@21";


    public static void main(String[] args) {
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
        }
        catch (ClassNotFoundException e){
            e.printStackTrace();
        }
        Scanner scanner =new Scanner(System.in);

        try {
            Connection connection = DriverManager.getConnection(url, username, password);
            patient patientt = new patient(connection, scanner);
            Doctor doctor = new Doctor(connection);
            while (true){
                System.out.println("HOSPITAL MANAGEMENT SYSTEM ");
                System.out.println("1. Add Patiennt");
                System.out.println("2. View Patient");
                System.out.println("3. View Doctor");
                System.out.println("4. Book Appointment");
                System.out.println("Exit");
                System.out.println("Enter Your Choice:  ");
                int choice = scanner.nextInt();

                switch (choice){
                    case 1:
                        // Add Patient
                       patientt.addPatient();
                       break;
                    case 2:
                        //View Patient
                        patientt.viewPatient();
                        break;
                    case 3:
                        // view Doctor
                        doctor.viewDoctors();
                        break;
                    case 4:
                        // Book Appoinment
                        bookAppointment(patientt,doctor,connection,scanner);
                        System.out.println();
                        break;

                    case 5:
                        return;
                    default:
                        System.out.println("Enter valid Choice!!!");
                        break;
                }
            }
        }
        catch (SQLException e ){
            e.printStackTrace();
        }
    }


    public static void bookAppointment( patient patient, Doctor doctor, Connection connection, Scanner scanner){
        System.out.println("Enter Patient ID:  ");
        int patientId = scanner.nextInt();
        System.out.println("Enter Doctor  Id: ");
        int doctorId = scanner.nextInt();
        System.out.println("Enter appointment date (YYYY-MM-DD)");
        String appintmentDate = scanner.next();
        if (patient.getPatientById(patientId)&& doctor.getDoctorById(doctorId)){
            if (checkDoctorAvailability (doctorId, appintmentDate, connection)){
                String appointmentQuery = "Insert INTO appointments(patient_id, doctor_id, appointment_date) values (?, ?, ?)";
                try{
                    PreparedStatement preparedStatement = connection.prepareStatement(appointmentQuery);
                   preparedStatement.setInt(1, patientId);
                   preparedStatement.setInt(2,doctorId);
                   preparedStatement.setString(3,appintmentDate);
                   int rowsAffected = preparedStatement.executeUpdate();
                   if (rowsAffected>0){
                       System.out.println("Appointment Booked");
                   }
                   else {
                       System.out.println("Failed to Book Appointment ");
                   }

                }
                catch(SQLException e){
                    e.printStackTrace();
                }

            }
            else {
                System.out.println("Doctor not available on this date ");
            }

        }
        else {
            System.out.println("Either doctor or patient doesnot exist!!");
        }
    }



    public static boolean checkDoctorAvailability(int doctorId , String appointmentDate , Connection connection ){
        String query = "select count(*) from appointments where id = ? and appointment_date = ?";
        try {
            PreparedStatement preparedStatement = connection.prepareStatement(query);
            preparedStatement.setInt(1,doctorId);
            preparedStatement.setString(2, appointmentDate);
            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                int count = resultSet.getInt(1);
                if(count==0){
                    return true;
                }
                else {
                    return  false;
                }
            }

        }
        catch (SQLException e){
            e.printStackTrace();
        }
        return  false;
    }
}









