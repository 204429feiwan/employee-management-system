package com.yzU.pojo;

import java.sql.*;

/**
 * 数据库工具类 - 修正密码为204429，优化异常日志
 */
public class DBUtils {
    // 静态块：加载驱动
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("驱动加载失败：" + e.getMessage());
        }
    }

    // 数据库连接参数（密码修正为204429）
    private static final String URL = "jdbc:mysql://localhost:3306/employee_sys?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai";
    private static final String USER = "root";
    private static final String PASSWORD = "204429";

    /**
     * 获取数据库连接
     */
    public static Connection getConnection() {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            conn.setAutoCommit(true); // 自动提交事务
        } catch (SQLException e) {
            System.err.println("获取连接失败：" + e.getMessage());
        }
        return conn;
    }

    /**
     * 关闭资源（ResultSet + Statement + Connection）
     */
    public static void close(ResultSet rs, Statement stmt, Connection conn) {
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            System.err.println("关闭资源失败：" + e.getMessage());
        }
    }

    // 简化关闭（无ResultSet时）
    public static void close(Statement stmt, Connection conn) {
        close(null, stmt, conn);
    }
}