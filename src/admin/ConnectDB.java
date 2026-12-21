
package admin;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectDB {

    private static final String URL =
        "jdbc:sqlserver://localhost:1433;"
        + "databaseName=WebsiteBanSach;"
        + "encrypt=true;"
        + "trustServerCertificate=true;";

    private static final String USER = "sa";

    private static final String PASSWORD = "123456";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
            URL, USER, PASSWORD
        );
    }

    public static void main(String[] args) {

        try (Connection conn = getConnection()) {

            System.out.println("Ket noi SQL Server thanh cong!");

        } catch (SQLException e) {

            System.out.println("Ket noi that bai!");
            e.printStackTrace();

        }
    }
}
