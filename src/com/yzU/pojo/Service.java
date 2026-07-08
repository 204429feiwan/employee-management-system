package com.yzU.pojo;

import com.yzU.pojo.Emp;
import com.yzU.pojo.User;

import java.sql.*;

/**
 * 服务层核心类
 * 包含：用户登录/注册（MD5+盐值加密）、员工CRUD（适配生日/职位）、唯一性校验
 */
public class Service {
    // ==================== 用户相关（登录+注册） ====================
    /**
     * 用户登录（验证码+密码加密验证）
     * @param user 登录用户（含用户名、明文密码）
     * @param inputCaptcha 输入的验证码
     * @param realCaptcha 真实验证码
     * @return 登录状态码（User类中定义：LOGIN_SUCCESS/USERNAME_NOT_EXIST/PASSWORD_ERROR/CAPTCHA_ERROR/SYSTEM_ERROR）
     */
    public int login(User user, String inputCaptcha, String realCaptcha) {
        // 1. 验证码校验
        if (inputCaptcha == null || inputCaptcha.trim().isEmpty() || !inputCaptcha.equalsIgnoreCase(realCaptcha)) {
            return User.CAPTCHA_ERROR;
        }

        // 2. 查询用户+密码加密验证
        String sql = "select id, username, password, salt from user where username = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtils.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, user.getUsername().trim());
            rs = stmt.executeQuery();

            if (rs.next()) {
                // 存在该用户，验证密码（明文+盐值→MD5对比）
                String dbPassword = rs.getString("password");
                String salt = rs.getString("salt");
                String encryptInputPwd = EncryptUtils.md5Encrypt(user.getPassword().trim(), salt);

                if (dbPassword.equals(encryptInputPwd)) {
                    return User.LOGIN_SUCCESS; // 密码正确，登录成功
                } else {
                    return User.PASSWORD_ERROR; // 密码错误
                }
            } else {
                return User.USERNAME_NOT_EXIST; // 用户名不存在
            }
        } catch (SQLException e) {
            System.err.println("登录出错：" + e.getMessage());
            return User.SYSTEM_ERROR; // 系统异常
        } finally {
            DBUtils.close(rs, stmt, conn);
        }
    }

    /**
     * 用户注册（自动生成盐值+MD5加密存储）
     * @param user 注册用户（含用户名、明文密码）
     * @return 1=注册成功，0=用户名已存在/失败
     */
    public int addUser(User user) {
        // 1. 生成随机盐值（16位）+ MD5加密密码
        String salt = EncryptUtils.generateSalt();
        String encryptPwd = EncryptUtils.md5Encrypt(user.getPassword().trim(), salt);

        // 2. 插入数据库（仅存用户名+加密密码+盐值，不存明文）
        String sql = "insert into user(username, password, salt) values(?,?,?)";
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DBUtils.getConnection();
            // 先校验用户名是否已存在
            if (checkUsernameExist(user.getUsername().trim())) {
                return 0;
            }
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, user.getUsername().trim());
            stmt.setString(2, encryptPwd);
            stmt.setString(3, salt);
            return stmt.executeUpdate(); // 1=成功，0=失败
        } catch (SQLException e) {
            System.err.println("注册用户出错：" + e.getMessage());
            return 0;
        } finally {
            DBUtils.close(stmt, conn);
        }
    }

    /**
     * 校验用户名是否已存在（注册时用）
     */
    private boolean checkUsernameExist(String username) {
        String sql = "select count(*) from user where username = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("校验用户名出错：" + e.getMessage());
        }
        return false;
    }

    // ==================== 员工相关（CRUD+适配生日/职位） ====================
    /**
     * 查询员工（支持姓名模糊查询，返回二维数组适配表格展示）
     * @param name 员工姓名（可为null，null时查全部）
     * @return 员工数据：[[ID,姓名,年龄,性别,手机号,邮箱,生日,职位], ...]
     */
    public Object[][] query(String name) {
        Object[][] data = null;
        // 1. 先查总数，确定数组长度
        String countSql = "select count(*) from emp";
        if (name != null && !name.trim().isEmpty()) {
            countSql += " where name like ?";
        }

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtils.getConnection();
            stmt = conn.prepareStatement(countSql);
            if (name != null && !name.trim().isEmpty()) {
                stmt.setString(1, "%" + name.trim() + "%");
            }
            rs = stmt.executeQuery();
            if (rs.next()) {
                int count = rs.getInt(1);
                data = new Object[count][8]; // 8列：ID/姓名/年龄/性别/手机号/邮箱/生日/职位
            }

            // 2. 查具体数据（包含生日、职位）
            String dataSql = "select id, name, age, gender, phone, email, birthday, position from emp";
            if (name != null && !name.trim().isEmpty()) {
                dataSql += " where name like ?";
            }
            stmt = conn.prepareStatement(dataSql);
            if (name != null && !name.trim().isEmpty()) {
                stmt.setString(1, "%" + name.trim() + "%");
            }
            rs = stmt.executeQuery();
            int i = 0;
            while (rs.next()) {
                data[i][0] = rs.getString("id");
                data[i][1] = rs.getString("name");
                data[i][2] = rs.getString("age");
                data[i][3] = rs.getString("gender");
                data[i][4] = rs.getString("phone");
                data[i][5] = rs.getString("email");
                data[i][6] = rs.getString("birthday") == null ? "" : rs.getString("birthday"); // 空值兜底
                data[i][7] = rs.getString("position") == null ? "" : rs.getString("position"); // 空值兜底
                i++;
            }
        } catch (SQLException e) {
            System.err.println("查询员工出错：" + e.getMessage());
        } finally {
            DBUtils.close(rs, stmt, conn);
        }
        return data;
    }

    /**
     * 新增员工（含手机号/邮箱唯一性校验，适配生日/职位）
     */
    public int add(Emp emp) {
        // 1. 唯一性校验
        if (!checkPhoneUnique(emp.getPhone(), 0)) {
            throw new RuntimeException("手机号已存在！");
        }
        if (!checkEmailUnique(emp.getEmail(), 0)) {
            throw new RuntimeException("邮箱已存在！");
        }

        // 2. 插入数据（包含生日、职位）
        String sql = "insert into emp(name, age, gender, phone, email, birthday, position) values(?,?,?,?,?,?,?)";
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DBUtils.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, emp.getName().trim());
            stmt.setInt(2, emp.getAge());
            stmt.setString(3, emp.getGender().trim());
            stmt.setString(4, emp.getPhone().trim());
            stmt.setString(5, emp.getEmail().trim());
            stmt.setString(6, emp.getBirthday() == null ? "" : emp.getBirthday().trim());
            stmt.setString(7, emp.getPosition() == null ? "" : emp.getPosition().trim());
            return stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("新增员工出错：" + e.getMessage());
            return 0;
        } finally {
            DBUtils.close(stmt, conn);
        }
    }

    /**
     * 修改员工（含手机号/邮箱唯一性校验，适配生日/职位）
     */
    public int update(Emp emp) {
        // 1. 唯一性校验（排除自身ID）
        if (!checkPhoneUnique(emp.getPhone(), emp.getId())) {
            throw new RuntimeException("手机号已存在！");
        }
        if (!checkEmailUnique(emp.getEmail(), emp.getId())) {
            throw new RuntimeException("邮箱已存在！");
        }

        // 2. 更新数据（包含生日、职位）
        String sql = "update emp set name=?, age=?, gender=?, phone=?, email=?, birthday=?, position=? where id=?";
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DBUtils.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, emp.getName().trim());
            stmt.setInt(2, emp.getAge());
            stmt.setString(3, emp.getGender().trim());
            stmt.setString(4, emp.getPhone().trim());
            stmt.setString(5, emp.getEmail().trim());
            stmt.setString(6, emp.getBirthday() == null ? "" : emp.getBirthday().trim());
            stmt.setString(7, emp.getPosition() == null ? "" : emp.getPosition().trim());
            stmt.setInt(8, emp.getId());
            return stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("修改员工出错：" + e.getMessage());
            return 0;
        } finally {
            DBUtils.close(stmt, conn);
        }
    }

    /**
     * 根据ID查询单个员工（修改时回显数据用，包含生日/职位）
     */
    public Emp queryById(int id) {
        String sql = "select id, name, age, gender, phone, email, birthday, position from emp where id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = DBUtils.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            rs = stmt.executeQuery();
            if (rs.next()) {
                Emp emp = new Emp();
                emp.setId(rs.getInt("id"));
                emp.setName(rs.getString("name"));
                emp.setAge(rs.getInt("age"));
                emp.setGender(rs.getString("gender"));
                emp.setPhone(rs.getString("phone"));
                emp.setEmail(rs.getString("email"));
                emp.setBirthday(rs.getString("birthday"));
                emp.setPosition(rs.getString("position"));
                return emp;
            }
        } catch (SQLException e) {
            System.err.println("查询员工ID出错：" + e.getMessage());
        } finally {
            DBUtils.close(rs, stmt, conn);
        }
        return null;
    }

    /**
     * 删除员工
     */
    public int delete(int id) {
        String sql = "delete from emp where id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DBUtils.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            return stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("删除员工出错：" + e.getMessage());
            return 0;
        } finally {
            DBUtils.close(stmt, conn);
        }
    }

    /**
     * 手机号唯一性校验（排除指定ID，修改时用）
     */
    private boolean checkPhoneUnique(String phone, int excludeId) {
        String sql = "select count(*) from emp where phone = ? and id != ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, phone.trim());
            stmt.setInt(2, excludeId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) == 0;
            }
        } catch (SQLException e) {
            System.err.println("校验手机号出错：" + e.getMessage());
        }
        return false;
    }

    /**
     * 邮箱唯一性校验（排除指定ID，修改时用）
     */
    private boolean checkEmailUnique(String email, int excludeId) {
        String sql = "select count(*) from emp where email = ? and id != ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email.trim());
            stmt.setInt(2, excludeId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) == 0;
            }
        } catch (SQLException e) {
            System.err.println("校验邮箱出错：" + e.getMessage());
        }
        return false;
    }
}