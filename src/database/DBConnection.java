package database;

import java.sql.*;

// Thông tin và hàm kết nối SQL Server
public final class DBConnection {

    private static final String URL =
            "jdbc:sqlserver://localhost:1433;databaseName=QuanLyThuVien;encrypt=true;trustServerCertificate=true;";
    private static final String USERNAME = "sa";
    private static final String PASSWORD = "123456";

    // Mở kết nối mới tới CSDL
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Không tìm thấy SQL Server JDBC Driver.", e);
        }
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    // Kết nối và in kết quả ra màn hình
    public static Connection DoConnection() {
        try {
            Connection cNT = getConnection();
            System.out.println("-> KET NOI THANH CONG");
            return cNT;
        } catch (SQLException e) {
            System.err.println("-> KET NOI THAT BAI");
            e.printStackTrace();
            return null;
        }
    }

    // Đóng kết nối
    public static void DisConnection(Connection cNT) {
        try {
            if (cNT != null) {
                cNT.close();
                System.out.println("NGAT KET NOI THANH CONG");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // In thông tin CSDL
    public static void printInfo(Connection cNT) {
        if (cNT != null) {
            try {
                DatabaseMetaData mtdt = cNT.getMetaData();
                System.out.println(mtdt.getDatabaseProductName() + " " + mtdt.getDatabaseProductVersion());
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
