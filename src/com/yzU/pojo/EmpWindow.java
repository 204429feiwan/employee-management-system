package com.yzU.pojo;

import com.yzU.pojo.Emp;

import javax.swing.*;
import java.awt.*;

/**
 * 员工新增/修改窗口 - 新增生日、职位字段录入，优化交互体验
 */
public class EmpWindow extends JDialog {
    // 表单字段组件（新增birthday、position字段）
    private JTextField nameField;
    private JTextField ageField;
    private JComboBox<String> genderComboBox;
    private JTextField phoneField;
    private JTextField emailField;
    private JTextField birthdayField; // 新增生日输入框
    private JTextField positionField; // 新增职位输入框

        // 当前编辑的员工对象（修改时赋值，新增时为null）
    private Emp emp;

    /**
     * 新增员工构造器
     * @param owner 父窗口（Main）
     * @param title 窗口标题
     */
    public EmpWindow(Frame owner, String title) {
        super(owner, true); // 模态窗口，阻塞父窗口操作
        this.setTitle("员工信息管理-" + title);
        this.setSize(450, 450); // 调整窗口高度适配新字段
        this.setLocationRelativeTo(null); // 窗口居中
        this.setResizable(false); // 禁止调整大小
        init(); // 初始化界面组件
    }

    /**
     * 修改员工构造器
     * @param owner 父窗口（Main）
     * @param title 窗口标题
     * @param emp 要修改的员工对象
     */
    public EmpWindow(Frame owner, String title, Emp emp) {
        this(owner, title);
        this.emp = emp;
        // 填充已有员工数据到表单（新增生日、职位）
        nameField.setText(emp.getName());
        ageField.setText(String.valueOf(emp.getAge()));
        genderComboBox.setSelectedItem(emp.getGender());
        phoneField.setText(emp.getPhone());
        emailField.setText(emp.getEmail());
        birthdayField.setText(emp.getBirthday() == null ? "" : emp.getBirthday());
        positionField.setText(emp.getPosition() == null ? "" : emp.getPosition());
    }

    /**
     * 初始化界面组件
     */
    private void init() {
        // 主面板，使用网格袋布局实现表单对齐
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.LIGHT_GRAY);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8); // 组件间距
        gbc.anchor = GridBagConstraints.EAST; // 标签右对齐

        // 1. 员工名称
        addFormField(panel, gbc, "员工名称：", 0, nameField = new JTextField(20));
        // 2. 员工年龄
        addFormField(panel, gbc, "员工年龄：", 1, ageField = new JTextField(20));
        // 3. 员工性别（下拉框）
        addFormField(panel, gbc, "员工性别：", 2, genderComboBox = new JComboBox<>(new String[]{"男", "女"}));
        // 4. 员工手机号
        addFormField(panel, gbc, "员工手机号：", 3, phoneField = new JTextField(20));
        // 5. 员工邮箱
        addFormField(panel, gbc, "员工邮箱：", 4, emailField = new JTextField(20));
        // 6. 员工生日（新增）
        addFormField(panel, gbc, "员工生日：", 5, birthdayField = new JTextField(20));
        // 7. 员工职位（新增）
        addFormField(panel, gbc, "员工职位：", 6, positionField = new JTextField(20));

        // 8. 提交按钮
        JButton okButton = new JButton("提交");
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2; // 跨两列
        gbc.anchor = GridBagConstraints.CENTER; // 按钮居中
        okButton.addActionListener(e -> doSubmit()); // 绑定提交事件
        okButton.setPreferredSize(new Dimension(150, 30)); // 按钮大小
        panel.add(okButton, gbc);

        // 将面板加入窗口
        this.add(panel);
    }

    /**
     * 统一添加表单字段（复用布局逻辑）
     * @param panel 面板
     * @param gbc 布局约束
     * @param labelText 标签文本
     * @param row 行号
     * @param field 输入组件
     */
    private void addFormField(JPanel panel, GridBagConstraints gbc, String labelText, int row, JComponent field) {
        // 添加标签
        gbc.gridx = 0;
        gbc.gridy = row;
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        panel.add(label, gbc);

        // 添加输入框/下拉框
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST; // 输入组件左对齐
        if (field instanceof JTextField) {
            ((JTextField) field).setFont(new Font("微软雅黑", Font.PLAIN, 14));
        }
        panel.add(field, gbc);
        gbc.anchor = GridBagConstraints.EAST; // 恢复标签对齐方式
    }

    /**
     * 提交表单（新增/修改员工，包含生日、职位字段）
     */
    private void doSubmit() {
        // 1. 获取表单输入值（新增生日、职位）
        String name = nameField.getText().trim();
        String ageStr = ageField.getText().trim();
        String gender = (String) genderComboBox.getSelectedItem();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String birthday = birthdayField.getText().trim(); // 新增生日
        String position = positionField.getText().trim(); // 新增职位

        // 2. 非空校验
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "员工名称不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
            nameField.requestFocus(); // 焦点定位到错误字段
            return;
        }
        if (ageStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "员工年龄不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
            ageField.requestFocus();
            return;
        }
        if (phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "手机号不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
            phoneField.requestFocus();
            return;
        }
        if (email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "邮箱不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
            emailField.requestFocus();
            return;
        }

        // 3. 格式校验
        // 年龄校验（18-65岁）
        int age;
        try {
            age = Integer.parseInt(ageStr);
            if (age < 18 || age > 65) {
                JOptionPane.showMessageDialog(this, "年龄需在18-65岁之间！", "提示", JOptionPane.WARNING_MESSAGE);
                ageField.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "年龄必须是数字！", "提示", JOptionPane.WARNING_MESSAGE);
            ageField.requestFocus();
            return;
        }

        // 手机号校验（13/15/18/19开头11位）
        if (!phone.matches("^1(3|5|8|9)\\d{9}$")) {
            JOptionPane.showMessageDialog(this, "手机号格式错误！示例：13800138000", "提示", JOptionPane.WARNING_MESSAGE);
            phoneField.requestFocus();
            return;
        }

        // 邮箱校验
        if (!email.matches("^[a-zA-Z0-9_]+@[a-zA-Z0-9-]+(\\.[a-zA-Z0-9-]+)*\\.[a-zA-Z0-9]{2,6}$")) {
            JOptionPane.showMessageDialog(this, "邮箱格式错误！示例：test@yzu.com", "提示", JOptionPane.WARNING_MESSAGE);
            emailField.requestFocus();
            return;
        }

        // 生日格式校验（可选填，填则需符合yyyy-mm-dd）
        if (!birthday.isEmpty() && !birthday.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            JOptionPane.showMessageDialog(this, "生日格式错误！请输入yyyy-mm-dd（如2000-01-01）", "提示", JOptionPane.WARNING_MESSAGE);
            birthdayField.requestFocus();
            return;
        }
        // 职位长度校验（避免输入过长）
        if (position.length() > 50) {
            JOptionPane.showMessageDialog(this, "职位名称不能超过50个字符！", "提示", JOptionPane.WARNING_MESSAGE);
            positionField.requestFocus(); // 聚焦到职位输入框
            return;
        }

        // 4. 封装员工对象（新增生日、职位）
        Emp submitEmp = new Emp();
        submitEmp.setName(name);
        submitEmp.setAge(age);
        submitEmp.setGender(gender);
        submitEmp.setPhone(phone);
        submitEmp.setEmail(email);
        submitEmp.setBirthday(birthday); // 新增生日
        submitEmp.setPosition(position); // 新增职位

        // 职位长度校验（避免输入过长）
        if (position.length() > 50) {
            JOptionPane.showMessageDialog(this, "职位名称不能超过50个字符！", "提示", JOptionPane.WARNING_MESSAGE);
            positionField.requestFocus();
            return;
        }

        // 5. 调用服务层提交数据
        Service service = new Service();
        int result = 0;
        try {
            if (this.emp == null) {
                // 新增员工
                result = service.add(submitEmp);
            } else {
                // 修改员工（赋值原有ID）
                submitEmp.setId(this.emp.getId());
                result = service.update(submitEmp);
            }

            // 6. 提交结果提示
            if (result > 0) {
                JOptionPane.showMessageDialog(this, "操作成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                this.dispose(); // 关闭当前窗口
                ((Main) this.getOwner()).loadData(null); // 刷新主界面表格
            } else {
                JOptionPane.showMessageDialog(this, "操作失败！数据库未更新", "失败", JOptionPane.ERROR_MESSAGE);
            }
        } catch (RuntimeException e) {
            // 捕获手机号/邮箱重复等业务异常
            JOptionPane.showMessageDialog(this, "操作失败：" + e.getMessage(), "失败", JOptionPane.ERROR_MESSAGE);
        }
    }
}