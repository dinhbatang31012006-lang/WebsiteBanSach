/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author PC
 */
import java.sql.Connection;
import java.sql.SQLException;
import database.DBConnection;

public class ConnectDB {

    public static Connection getConnection()
            throws SQLException {

        return DBConnection.getConnection();
    }

    public static void main(String[] args) {

        try (Connection conn = getConnection()) {

            System.out.println("Ket noi MySQL thanh cong!");

        } catch (SQLException e) {

            System.out.println("Ket noi that bai!");
            e.printStackTrace();
        }
    }
}