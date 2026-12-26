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

    private static final String URL =
        "jdbc:sqlserver://LAPTOP-J7:1433;"
        + "databaseName=WebsiteBanSach;"
        + "encrypt=true;"
        + "trustServerCertificate=true;";

    private static final String USER = "sa";
    private static final String PASSWORD = "123456";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void main(String[] args) {
        try (Connection conn = getConnection()) {

            System.out.println("Kết nối database thành công!");

        } catch (SQLException e) {

            System.out.println("Kết nối database thất bại!");
            e.printStackTrace();

        }
    }
}
