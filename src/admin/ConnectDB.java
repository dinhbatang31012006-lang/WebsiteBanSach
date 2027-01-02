package admin;
final class ConnectDB {
    static java.sql.Connection getConnection() throws java.sql.SQLException {
        return database.DBConnection.getConnection();
    }
}