package com.yzU.pojo;

import com.yzU.pojo.Emp;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * 主界面 - 移除Excel导出功能，保留批量删除、主题切换等个性化功能
 */
public class Main extends JFrame {
    private JTable mainTable;
    private String[] columnNames = {"员工ID", "员工名称", "员工年龄", "员工性别", "员工手机号", "员工邮箱","员工生日","员工职位"};
    private JPanel mainPanel; // 主题切换用

    public Main() {
        this.setTitle("员工信息管理系统");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(1280, 720);
        this.setLocationRelativeTo(null);
        this.setLayout(new BorderLayout());
        init();
    }

    public void init() {
        // 顶部面板（移除导出Excel按钮）
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.DARK_GRAY);
        mainPanel = topPanel;

        // 左侧：查询
        JPanel leftPanel = new JPanel();
        leftPanel.setOpaque(false);
        JLabel nameLabel = new JLabel("员工名称：");
        nameLabel.setForeground(Color.WHITE);
        JTextField nameField = new JTextField(15);
        JButton searchButton = new JButton("查询");
        searchButton.addActionListener(e -> loadData(nameField.getText().trim()));
        leftPanel.add(nameLabel);
        leftPanel.add(nameField);
        leftPanel.add(searchButton);
        topPanel.add(leftPanel, BorderLayout.WEST);

        // 右侧：功能按钮（保留新增/修改/删除/批量删除/主题切换）
        JPanel rightPanel = new JPanel();
        rightPanel.setOpaque(false);
        JButton addButton = new JButton("新增");
        JButton updateButton = new JButton("修改");
        JButton deleteButton = new JButton("删除");
        JButton batchDeleteButton = new JButton("批量删除");
        JButton themeButton = new JButton("切换主题");

        addButton.addActionListener(e -> openEmpForm());
        updateButton.addActionListener(e -> initUpdate());
        deleteButton.addActionListener(e -> doDelete(false));
        batchDeleteButton.addActionListener(e -> doDelete(true));
        themeButton.addActionListener(e -> switchTheme());

        rightPanel.add(addButton);
        rightPanel.add(updateButton);
        rightPanel.add(deleteButton);
        rightPanel.add(batchDeleteButton);
        rightPanel.add(themeButton);
        topPanel.add(rightPanel, BorderLayout.EAST);

        // 表格面板
        JScrollPane scrollPane = new JScrollPane();
        scrollPane.setBackground(Color.WHITE);
        mainTable = new JTable();
        mainTable.setRowHeight(40);
        mainTable.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        // 单元格居中
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setHorizontalAlignment(SwingConstants.CENTER);
        mainTable.setDefaultRenderer(Object.class, renderer);
        loadData(null);
        scrollPane.setViewportView(mainTable);


        // 加入界面
        this.add(topPanel, BorderLayout.NORTH);
        this.add(scrollPane, BorderLayout.CENTER);
    }

    // 主题切换
    private void switchTheme() {
        Color current = mainPanel.getBackground();
        if (current.equals(Color.DARK_GRAY)) {
            mainPanel.setBackground(Color.LIGHT_GRAY);
            // 文字颜色适配
            for (Component c : mainPanel.getComponents()) {
                if (c instanceof JPanel) {
                    for (Component cc : ((JPanel) c).getComponents()) {
                        if (cc instanceof JLabel) {
                            ((JLabel) cc).setForeground(Color.BLACK);
                        }
                    }
                }
            }
        } else {
            mainPanel.setBackground(Color.DARK_GRAY);
            for (Component c : mainPanel.getComponents()) {
                if (c instanceof JPanel) {
                    for (Component cc : ((JPanel) c).getComponents()) {
                        if (cc instanceof JLabel) {
                            ((JLabel) cc).setForeground(Color.WHITE);
                        }
                    }
                }
            }
        }
    }

    // 删除（支持批量/单条）
    private void doDelete(boolean isBatch) {
        int[] rows = mainTable.getSelectedRows();
        if (rows.length == 0) {
            JOptionPane.showMessageDialog(this, "请选择要删除的员工！");
            return;
        }
        if (!isBatch && rows.length > 1) {
            JOptionPane.showMessageDialog(this, "单条删除仅支持选择一条数据！");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "确认删除选中的" + rows.length + "条员工数据吗？", "删除确认", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        Service service = new Service();
        int successCount = 0;
        for (int row : rows) {
            int id = Integer.parseInt(mainTable.getValueAt(row, 0).toString());
            if (service.delete(id) > 0) {
                successCount++;
            }
        }

        JOptionPane.showMessageDialog(this, "删除完成！成功：" + successCount + "条，失败：" + (rows.length - successCount) + "条");
        loadData(null);
    }

    // 修改员工
    private void initUpdate() {
        int[] rows = mainTable.getSelectedRows();
        if (rows.length != 1) {
            JOptionPane.showMessageDialog(this, "请选择一条要修改的员工！");
            return;
        }
        int id = Integer.parseInt(mainTable.getValueAt(rows[0], 0).toString());
        Service service = new Service();
        Emp emp = service.queryById(id);
        new EmpWindow(this, "修改", emp).setVisible(true);
    }

    // 新增员工
    private void openEmpForm() {
        new EmpWindow(this, "新增").setVisible(true);
    }

    // 加载表格数据
    public void loadData(String name) {
        Service service = new Service();
        Object[][] data = service.query(name);
        mainTable.setModel(new DefaultTableModel(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // 单元格不可编辑
            }
        });
    }
}