/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package common;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
/**
 *
 * @author ADMIN
 */
public class DBContext {

    // Keep MySQL TIMESTAMP values and JDBC interpretation on one timezone. The UI
    // converts instants to local time explicitly instead of applying a second offset.
    private static final String URL = "jdbc:mysql://localhost:3306/dementia_care?useSSL=false&connectionTimeZone=%2B00:00&forceConnectionTimeZoneToSession=true&preserveInstants=true";
    private static final String USER = "root";
    private static final String PASS = "123456"; // Điền mật khẩu MySQL của bạn

    public static Connection getConnection() throws SQLException, ClassNotFoundException {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
