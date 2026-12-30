package admin;
import java.sql.*;
public class MysqlSmokeTest {
    public static void main(String[] args) throws Exception {
        AdminData d = new AdminData();
        SachDAO.load(d);
        System.out.println("SachDAO.load OK: books=" + d.books.size() + ", categories=" + d.categories.size());
        System.out.println("TheLoaiDAO.getAll OK: " + TheLoaiDAO.getAll().length);
        QuanLyDAO.load(d);
        System.out.println("QuanLyDAO.load OK: customers=" + d.customers.size() + ", accounts=" + d.accounts.size() + ", orders=" + d.orders.size() + ", orderLines=" + d.orderLines.size());
        try(Connection c=ConnectDB.getConnection()) {
          try(ResultSet rs=c.getMetaData().getExportedKeys(c.getCatalog(),null,"Sach")) {
            while(rs.next()) System.out.println("Book FK: " + rs.getString("FKTABLE_NAME") + " delete rule=" + rs.getShort("DELETE_RULE"));
          }
        }
    }
}