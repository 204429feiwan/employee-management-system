package com.yzU.pojo;

import java.io.Serializable;

/**
 * 员工实体类
 * 完整包含：ID、姓名、年龄、性别、手机号、邮箱、生日、职位字段
 * 适配新增/修改/查询全流程，提供完整的构造器、getter/setter、toString方法
 */
public class Emp implements Serializable {
    // 序列化版本号（避免反序列化异常）
    private static final long serialVersionUID = 1L;

    // 核心字段（新增生日、职位）
    private int id;             // 员工ID（主键）
    private String name;        // 员工名称
    private int age;            // 员工年龄
    private String gender;      // 员工性别
    private String phone;       // 员工手机号
    private String email;       // 员工邮箱
    private String birthday;    // 员工生日（格式：yyyy-mm-dd）
    private String position;    // 员工职位

    /**
     * 空构造器（必须保留，反射/ORM框架常用）
     */
    public Emp() {
    }

    /**
     * 全参构造器（新增/修改时快速创建对象）
     * @param id 员工ID
     * @param name 员工名称
     * @param age 员工年龄
     * @param gender 员工性别
     * @param phone 员工手机号
     * @param email 员工邮箱
     * @param birthday 员工生日
     * @param position 员工职位
     */
    public Emp(int id, String name, int age, String gender, String phone, String email, String birthday, String position) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.phone = phone;
        this.email = email;
        this.birthday = birthday;
        this.position = position;
    }

    /**
     * 无ID构造器（新增员工时使用，ID自增）
     */
    public Emp(String name, int age, String gender, String phone, String email, String birthday, String position) {
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.phone = phone;
        this.email = email;
        this.birthday = birthday;
        this.position = position;
    }

    // ==================== 所有字段的getter/setter方法 ====================
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getBirthday() {
        return birthday;
    }

    public void setBirthday(String birthday) {
        this.birthday = birthday;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    /**
     * toString方法（便于调试，打印员工完整信息）
     */
    @Override
    public String toString() {
        return "Emp{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", age=" + age +
                ", gender='" + gender + '\'' +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                ", birthday='" + birthday + '\'' +
                ", position='" + position + '\'' +
                '}';
    }
}