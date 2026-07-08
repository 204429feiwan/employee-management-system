package com.yzU.pojo;

import java.io.Serializable;

/**
 * 用户实体类
 * 包含：登录状态常量、核心字段（id/username/password/salt）、完整的getter/setter/构造器/toString
 */
public class User implements Serializable {
    // 序列化版本号（保证对象序列化/反序列化一致性）
    private static final long serialVersionUID = 1L;

    // ==================== 登录状态常量（Service/Login中使用） ====================
    public static final int LOGIN_SUCCESS = 1;        // 登录成功
    public static final int USERNAME_NOT_EXIST = 2;   // 用户名不存在
    public static final int PASSWORD_ERROR = 3;       // 密码错误
    public static final int CAPTCHA_ERROR = 4;        // 验证码错误
    public static final int SYSTEM_ERROR = 5;         // 系统异常

    // ==================== 核心字段（对应数据库user表） ====================
    private int id;          // 用户ID（主键，自增）
    private String username; // 用户名（唯一）
    private String password; // 加密后的密码（MD5+盐值）
    private String salt;     // 盐值（用于密码加密/验证）

    // ==================== 构造器 ====================
    /**
     * 空构造器（反射/ORM框架必备）
     */
    public User() {
    }

    /**
     * 全参构造器（快速创建用户对象）
     * @param id 用户ID
     * @param username 用户名
     * @param password 加密密码
     * @param salt 盐值
     */
    public User(int id, String username, String password, String salt) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.salt = salt;
    }

    /**
     * 无ID构造器（注册用户时使用，ID自增）
     * @param username 用户名
     * @param password 明文密码（注册时传入，Service层加密）
     */
    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // ==================== getter/setter 方法（完整） ====================
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getSalt() {
        return salt;
    }

    public void setSalt(String salt) {
        this.salt = salt;
    }

    // ==================== toString 方法（便于调试） ====================
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", password='" + password + '\'' +
                ", salt='" + salt + '\'' +
                '}';
    }
}