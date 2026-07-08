package com.yzU.pojo;


import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * 用户注册窗口
 */
public class RegisterWindow extends JDialog {
    private JTextField usernameField; // 用户名输入框
    private JPasswordField passwordField; // 密码输入框（隐藏明文）
    private JPasswordField confirmPwdField; // 确认密码输入框
    private Service service; // 调用服务层

    public RegisterWindow(Frame owner) {
        super(owner, "管理员注册", true); // 模态窗口
        this.service = new Service();
        initUI(); // 初始化界面
        this.setSize(400, 300);
        this.setLocationRelativeTo(owner); // 居中显示
        this.setResizable(false);
    }

    /**
     * 初始化注册界面
     */
    private void initUI() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 1. 用户名
        panel.add(new JLabel("用户名："));
        usernameField = new JTextField();
        panel.add(usernameField);

        // 2. 密码（用JPasswordField隐藏明文）
        panel.add(new JLabel("密码："));
        passwordField = new JPasswordField();
        panel.add(passwordField);

        // 3. 确认密码
        panel.add(new JLabel("确认密码："));
        confirmPwdField = new JPasswordField();
        panel.add(confirmPwdField);

        // 4. 注册按钮
        JButton registerBtn = new JButton("注册");
        registerBtn.addActionListener(new RegisterListener());
        panel.add(registerBtn);

        // 5. 取消按钮
        JButton cancelBtn = new JButton("取消");
        cancelBtn.addActionListener(e -> this.dispose()); // 关闭窗口
        panel.add(cancelBtn);

        this.add(panel);
    }

    /**
     * 注册按钮点击事件 - 核心加密+校验逻辑
     */
    private class RegisterListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            // 1. 获取输入值（密码转字符串，JPasswordField需用char[]）
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            String confirmPwd = new String(confirmPwdField.getPassword()).trim();

            // 2. 输入校验
            if (username.isEmpty()) {
                JOptionPane.showMessageDialog(RegisterWindow.this, "用户名不能为空！", "提示", JOptionPane.WARNING_MESSAGE);
                usernameField.requestFocus();
                return;
            }
            if (password.isEmpty() || password.length() < 6) {
                JOptionPane.showMessageDialog(RegisterWindow.this, "密码不能为空且长度≥6！", "提示", JOptionPane.WARNING_MESSAGE);
                passwordField.requestFocus();
                return;
            }
            if (!password.equals(confirmPwd)) {
                JOptionPane.showMessageDialog(RegisterWindow.this, "两次密码输入不一致！", "提示", JOptionPane.WARNING_MESSAGE);
                confirmPwdField.requestFocus();
                return;
            }

            // 3. 调用服务层注册（自动加密）
            try {
                User user = new User();
                user.setUsername(username);
                user.setPassword(password); // 传入明文，服务层自动加密
                int result = service.addUser(user);
                if (result > 0) {
                    JOptionPane.showMessageDialog(RegisterWindow.this, "注册成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                    RegisterWindow.this.dispose(); // 关闭注册窗口
                } else {
                    JOptionPane.showMessageDialog(RegisterWindow.this, "注册失败！用户名已存在", "失败", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(RegisterWindow.this, "注册异常：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}