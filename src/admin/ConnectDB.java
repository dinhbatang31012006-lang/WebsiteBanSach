package admin;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectDB {

    // Đường dẫn kết nối MySQL
    private static final String URL =
            "jdbc:mysql://127.0.0.1:3306/WebsiteBanSach"
            + "?characterEncoding=UTF-8"
            + "&sslMode=REQUIRED"
            + "&connectTimeout=5000";

    // Tên tài khoản MySQL
    private static final String USER = "bookapp";

    // Mật khẩu lấy từ biến môi trường
    private static final String PASSWORD =
            System.getenv("BOOK_DB_PASSWORD");

    // Hàm kết nối
    public static Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(
                URL, USER, PASSWORD
        );
    }

    // Hàm kiểm tra kết nối
    public static void main(String[] args) {

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            System.out.println("Đã nhận MySQL JDBC Driver!");

            try (Connection conn = getConnection()) {

                System.out.println(
                        "Kết nối MySQL thành công!"
                );

                System.out.println(
                        "Tên CSDL: " + conn.getCatalog()
                );
            }

        } catch (ClassNotFoundException ex) {

            System.out.println(
                    "Chưa thêm thư viện MySQL JDBC!"
            );

            ex.printStackTrace();

        } catch (SQLException ex) {

            System.out.println("Kết nối thất bại!");

            ex.printStackTrace();
        }
    }
}