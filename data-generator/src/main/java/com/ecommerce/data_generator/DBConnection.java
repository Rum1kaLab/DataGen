package com.ecommerce.data_generator;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    public static Connection getConnection() throws SQLException {
        // TODO: Thay YOUR_DB_USER và YOUR_DB_PASSWORD bằng thông tin DB của bạn
        // Mặc định schema là "ecommerce1" — đổi trong URL nếu tên DB khác
        String url = "jdbc:mysql://localhost:3306/ecommerce1"
                   + "?rewriteBatchedStatements=true"
                   + "&useSSL=false"
                   + "&serverTimezone=UTC"
                   + "&connectTimeout=0"
                   + "&socketTimeout=0";
        return DriverManager.getConnection(url, "YOUR_DB_USER", "YOUR_DB_PASSWORD");
    }
}
