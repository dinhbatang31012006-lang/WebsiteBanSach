/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author PC
 */
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectDB {

    public static Connection getConnection()
            throws SQLException {

        String url = "jdbc:mysql://127.0.0.1:3306/WebsiteBanSach";
        String user = "root";
        String password = "Hoanganh@2k6";

        return DriverManager.getConnection(
                url, user, password);
    }

    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println("Ket noi thanh cong!");
        } catch (SQLException e) {
            System.out.println("Loi: " + e.getMessage());
        }
    }
}