package com.yzU.pojo;

import com.yzU.pojo.User;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.io.InputStream;

/**
 * 登录窗口（最终优化版）
 * 特性：1. 输入框左对齐 2. 界面美观（配色/字体/间距/按钮样式）
 *      3. 彩色验证码 4. 点击验证码图片刷新（带视觉反馈）
 */
public class Login extends JFrame {
    // 界面常量（统一管理配色/字体/尺寸，便于维护）
    private static final Color BG_COLOR = new Color(245, 248, 250); // 浅蓝灰背景
    private static final Color LABEL_COLOR = new Color(51, 51, 51); // 深灰色标签文字
    private static final Color BUTTON_COLOR = new Color(66, 133, 244); // 谷歌蓝按钮
    private static final Color BUTTON_TEXT_COLOR = Color.WHITE; // 按钮文字白色
    private static final Color CAPTCHA_HOVER_COLOR = new Color(230, 240, 250); // 验证码悬停背景
    private static final Font NORMAL_FONT = new Font("微软雅黑", Font.PLAIN, 14); // 常规字体
    private static final Font BUTTON_FONT = new Font("微软雅黑", Font.BOLD, 14); // 按钮字体
    private static final int INPUT_WIDTH = 220; // 输入框宽度
    private static final int BUTTON_WIDTH = 140; // 按钮宽度
    private static final int BUTTON_HEIGHT = 40; // 按钮高度

    // 组件声明
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField captchaField;
    private JLabel captchaLabel; // 验证码图片标签
    private JPanel captchaPanel; // 验证码外层面板（用于悬停反馈）
    private String realCaptcha;
    private Service service = new Service(); // 直接初始化，消除警告

    public Login() {
        initUI(); // 初始化界面
        // 延迟初始化验证码，确保组件加载完成
        SwingUtilities.invokeLater(this::refreshCaptcha);
    }

    /**
     * 初始化界面（核心：美观+输入框左对齐+验证码点击刷新）
     */
    private void initUI() {
        // 1. 窗口基础配置
        this.setTitle("员工信息管理系统 - 登录");
        this.setSize(500, 450); // 调整窗口高度，更宽松
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null); // 窗口居中
        this.setResizable(false); // 禁止缩放
        this.getContentPane().setBackground(BG_COLOR); // 窗口背景色

        // 2. 主面板：圆角边框+浅背景+垂直布局
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(BG_COLOR);
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1), // 外边框
                BorderFactory.createEmptyBorder(40, 50, 30, 50) // 内边距
        ));

        // 3. 标题标签（居中+大号字体）
        JLabel titleLabel = new JLabel("系统登录");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 22));
        titleLabel.setForeground(LABEL_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT); // 水平居中
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(30)); // 垂直间距

        // 4. 用户名行（标签+输入框，输入框左对齐）
        JPanel usernamePanel = createInputPanel("用户名：", true);
        usernameField = new JTextField();
        usernameField.setFont(NORMAL_FONT);
        usernameField.setPreferredSize(new Dimension(INPUT_WIDTH, 35));
        usernameField.setHorizontalAlignment(SwingConstants.LEFT); // 输入框左对齐
        usernameField.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1)); // 输入框边框
        usernamePanel.add(usernameField);
        mainPanel.add(usernamePanel);
        mainPanel.add(Box.createVerticalStrut(20));

        // 5. 密码行（标签+输入框，输入框左对齐）
        JPanel passwordPanel = createInputPanel("密  码：", true);
        passwordField = new JPasswordField();
        passwordField.setFont(NORMAL_FONT);
        passwordField.setPreferredSize(new Dimension(INPUT_WIDTH, 35));
        passwordField.setHorizontalAlignment(SwingConstants.LEFT); // 输入框左对齐
        passwordField.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        passwordPanel.add(passwordField);
        mainPanel.add(passwordPanel);
        mainPanel.add(Box.createVerticalStrut(20));

        // 6. 验证码行（标签+输入框+图片，输入框左对齐）
        JPanel captchaInputPanel = createInputPanel("验证码：", false);
        // 验证码输入框
        captchaField = new JTextField();
        captchaField.setFont(NORMAL_FONT);
        captchaField.setPreferredSize(new Dimension(100, 35)); // 验证码输入框稍窄
        captchaField.setHorizontalAlignment(SwingConstants.LEFT); // 输入框左对齐
        captchaField.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        captchaInputPanel.add(captchaField);

        // 验证码外层面板（用于悬停背景反馈）
        captchaPanel = new JPanel();
        captchaPanel.setBackground(BG_COLOR);
        captchaPanel.setPreferredSize(new Dimension(100, 40));
        captchaPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        // 验证码图片标签
        captchaLabel = new JLabel();
        captchaLabel.setPreferredSize(new Dimension(100, 40)); // 适配彩色验证码尺寸
        captchaLabel.setHorizontalAlignment(SwingConstants.CENTER);
        captchaLabel.setVerticalAlignment(SwingConstants.CENTER);
        captchaPanel.add(captchaLabel);

        // ========== 核心：添加验证码点击刷新 + 悬停反馈 ==========
        captchaPanel.addMouseListener(new MouseAdapter() {
            // 鼠标悬停：改变背景色，提示可点击
            @Override
            public void mouseEntered(MouseEvent e) {
                captchaPanel.setBackground(CAPTCHA_HOVER_COLOR);
                captchaPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            }

            // 鼠标离开：恢复背景色
            @Override
            public void mouseExited(MouseEvent e) {
                captchaPanel.setBackground(BG_COLOR);
                captchaPanel.setCursor(Cursor.getDefaultCursor());
            }

            // 鼠标点击：刷新验证码
            @Override
            public void mouseClicked(MouseEvent e) {
                refreshCaptcha();
                // 可选：清空验证码输入框，提升体验
                captchaField.setText("");
            }
        });

        // 组装验证码行
        captchaInputPanel.add(Box.createHorizontalStrut(10)); // 输入框和图片间距
        captchaInputPanel.add(captchaPanel);
        mainPanel.add(captchaInputPanel);
        mainPanel.add(Box.createVerticalStrut(30));

        // 7. 登录按钮（美化+居中）
        JButton loginBtn = createStyledButton("登  录");
        loginBtn.addActionListener(new LoginListener());
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(loginBtn);
        mainPanel.add(Box.createVerticalStrut(15));

        // 8. 注册按钮（美化+居中）
        JButton registerBtn = createStyledButton("注  册");
        registerBtn.addActionListener(e -> new RegisterWindow(Login.this).setVisible(true));
        registerBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(registerBtn);

        // 9. 添加主面板到窗口
        this.add(mainPanel);
    }

    /**
     * 刷新验证码（核心方法：点击后调用）
     */
    private void refreshCaptcha() {
        try {
            // 生成新的4位验证码
            realCaptcha = CaptchaUtils.generateCaptcha(4);
            // 生成彩色验证码图片
            InputStream inputStream = CaptchaUtils.generateCaptchaImage(realCaptcha);
            // 更新验证码图片
            captchaLabel.setIcon(new ImageIcon(ImageIO.read(inputStream)));
        } catch (IOException e) {
            System.err.println("验证码生成失败：" + e.getMessage());
            JOptionPane.showMessageDialog(this, "验证码图片生成失败！", "错误", JOptionPane.ERROR_MESSAGE);
            // 降级显示：提示文字
            captchaLabel.setIcon(null);
            captchaLabel.setText("点击刷新");
            captchaLabel.setFont(NORMAL_FONT);
            captchaLabel.setForeground(LABEL_COLOR);
        }
    }

    /**
     * 创建统一样式的输入行面板（标签+输入区域）
     */
    private JPanel createInputPanel(String labelText, boolean fullWidth) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panel.setBackground(BG_COLOR);
        // 标签样式
        JLabel label = new JLabel(labelText);
        label.setFont(NORMAL_FONT);
        label.setForeground(LABEL_COLOR);
        label.setPreferredSize(new Dimension(70, 35)); // 标签固定宽度，对齐
        label.setHorizontalAlignment(SwingConstants.RIGHT); // 标签文字右对齐，更规整
        panel.add(label);
        // 补全宽度（验证码行不需要）
        if (fullWidth) {
            panel.add(Box.createHorizontalGlue()); // 填充空白，让输入框左对齐
        }
        return panel;
    }

    /**
     * 创建美化的按钮（统一样式）
     */
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setForeground(BUTTON_TEXT_COLOR);
        button.setBackground(BUTTON_COLOR);
        button.setPreferredSize(new Dimension(BUTTON_WIDTH, BUTTON_HEIGHT));
        button.setBorderPainted(false); // 隐藏默认边框
        button.setFocusPainted(false); // 隐藏焦点框
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        // 鼠标悬停效果
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent evt) {
                button.setBackground(new Color(46, 113, 224)); // 加深蓝色
            }

            @Override
            public void mouseExited(MouseEvent evt) {
                button.setBackground(BUTTON_COLOR); // 恢复原颜色
            }
        });
        return button;
    }

    /**
     * 登录按钮事件处理
     */
    private class LoginListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            // 1. 获取输入值
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            String inputCaptcha = captchaField.getText().trim();

            // 2. 非空校验
            if (username.isEmpty()) {
                showWarn("用户名不能为空！", usernameField);
                return;
            }
            if (password.isEmpty()) {
                showWarn("密码不能为空！", passwordField);
                return;
            }
            if (inputCaptcha.isEmpty()) {
                showWarn("验证码不能为空！", captchaField);
                return;
            }

            // 3. 调用登录逻辑
            User user = new User();
            user.setUsername(username);
            user.setPassword(password);
            int loginResult = service.login(user, inputCaptcha, realCaptcha);

            // 4. 处理结果
            switch (loginResult) {
                case User.LOGIN_SUCCESS:
                    JOptionPane.showMessageDialog(Login.this, "登录成功！", "成功",
                            JOptionPane.INFORMATION_MESSAGE);
                    Login.this.dispose();
                    new Main().setVisible(true);
                    break;
                case User.USERNAME_NOT_EXIST:
                    showWarn("用户名不存在！", usernameField);
                    refreshCaptcha(); // 登录失败也刷新验证码
                    break;
                case User.PASSWORD_ERROR:
                    showWarn("密码错误！", passwordField);
                    refreshCaptcha();
                    break;
                case User.CAPTCHA_ERROR:
                    showWarn("验证码错误！", captchaField);
                    refreshCaptcha();
                    break;
                case User.SYSTEM_ERROR:
                    JOptionPane.showMessageDialog(Login.this, "系统异常，请稍后重试！", "错误",
                            JOptionPane.ERROR_MESSAGE);
                    refreshCaptcha();
                    break;
                default:
                    JOptionPane.showMessageDialog(Login.this, "登录失败！", "错误", JOptionPane.ERROR_MESSAGE);
                    refreshCaptcha();
            }
        }

        /**
         * 统一显示警告提示，并聚焦到对应输入框
         */
        private void showWarn(String msg, JComponent component) {
            JOptionPane.showMessageDialog(Login.this, msg, "提示", JOptionPane.WARNING_MESSAGE);
            component.requestFocus(); // 聚焦到出错的输入框
        }
    }

    public static void main(String[] args) {
        // 确保Swing组件在事件线程运行
        SwingUtilities.invokeLater(() -> new Login().setVisible(true));
    }
}