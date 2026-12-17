/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package shopquanao.util;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author TripleD
 */
public class DBConnect {
    private static final String URL = "jdbc:mysql://localhost:3306/shop_quan_ao"
            + "?useUnicode=true&characterEncoding=UTF-8";
    private static final String USER = "root";
    private static final String PASS = "";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("Chưa thêm thư viện MySQL Connector/J vào project!");
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public static void main(String[] args) {
        try (Connection conn = DBConnect.getConnection()) {
            DatabaseMetaData md = conn.getMetaData();
            System.out.println("Kết nối thành công!");
            System.out.println("CSDL    : " + conn.getCatalog());
            System.out.println("Máy chủ : " + md.getDatabaseProductName()
                    + " " + md.getDatabaseProductVersion());
        } catch (SQLException e) {
            System.out.println("Lỗi kết nối: " + e.getMessage());
        }
    }
}