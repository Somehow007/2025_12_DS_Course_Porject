package io.somehow.ds.ui;

import io.somehow.ds.entity.KnowledgePoint;
import io.somehow.ds.graph.KnowledgeGraph;
import io.somehow.ds.service.KnowledgePointService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Collection;

/**
 * 知识点管理面板
 */
public class KnowledgePointPanel extends JPanel {
    private KnowledgeGraph graph;
    private KnowledgePointService pointService;
    private MainWindow mainWindow;
    private JTable table;
    private DefaultTableModel tableModel;

    public KnowledgePointPanel(KnowledgeGraph graph, MainWindow mainWindow) {
        this.graph = graph;
        this.mainWindow = mainWindow;
        this.pointService = new KnowledgePointService(graph);
        initializeComponents();
    }

    private void initializeComponents() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 顶部：说明和操作按钮区域
        JPanel topPanel = new JPanel(new BorderLayout());
        JLabel infoLabel = new JLabel("<html><body style='width: 600px; padding: 5px;'>" +
            "<b>知识点管理</b><br>" +
            "功能：添加、删除、修改和查看知识点。知识点包含ID、名称、描述和难度等级（1-5星）。<br>" +
            "操作：点击表格中的行可查看详细信息，使用上方按钮进行添加、删除、修改操作。</body></html>");
        infoLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addBtn = new JButton("添加知识点");
        JButton deleteBtn = new JButton("删除选中");
        JButton updateBtn = new JButton("修改选中");
        JButton refreshBtn = new JButton("刷新列表");

        addBtn.addActionListener(e -> showAddDialog());
        deleteBtn.addActionListener(e -> deleteSelected());
        updateBtn.addActionListener(e -> showUpdateDialog());
        refreshBtn.addActionListener(e -> refreshData());

        buttonPanel.add(addBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(refreshBtn);
        
        topPanel.add(infoLabel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.CENTER);

        // 中间：表格显示区域
        String[] columnNames = {"ID", "名称", "描述", "难度"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(0, 400));

        // 底部：详细信息显示区域
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createTitledBorder("选中知识点详细信息"));
        JTextArea detailArea = new JTextArea();
        detailArea.setEditable(false);
        detailArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        detailArea.setPreferredSize(new Dimension(0, 120));
        JScrollPane detailScroll = new JScrollPane(detailArea);
        bottomPanel.add(detailScroll, BorderLayout.CENTER);

        // 添加表格选择监听
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    String id = (String) tableModel.getValueAt(row, 0);
                    KnowledgePoint point = pointService.getKnowledgePoint(id);
                    if (point != null) {
                        StringBuilder sb = new StringBuilder();
                        sb.append("ID: ").append(point.getId()).append("\n");
                        sb.append("名称: ").append(point.getName()).append("\n");
                        sb.append("描述: ").append(point.getDescription()).append("\n");
                        sb.append("难度: ").append(point.getDifficulty()).append("星");
                        detailArea.setText(sb.toString());
                    }
                } else {
                    detailArea.setText("请从上方表格中选择一个知识点查看详细信息");
                }
            }
        });

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        refreshData();
    }

    private void showAddDialog() {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "添加知识点", true);
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        JTextField idField = new JTextField(20);
        JTextField nameField = new JTextField(20);
        JTextField descField = new JTextField(20);
        JTextField diffField = new JTextField(20);

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1;
        panel.add(idField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("名称:"), gbc);
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("描述:"), gbc);
        gbc.gridx = 1;
        panel.add(descField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(new JLabel("难度(1-5):"), gbc);
        gbc.gridx = 1;
        panel.add(diffField, gbc);

        JButton okBtn = new JButton("确定");
        JButton cancelBtn = new JButton("取消");
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(okBtn);
        buttonPanel.add(cancelBtn);

        okBtn.addActionListener(e -> {
            try {
                String id = idField.getText().trim();
                String name = nameField.getText().trim();
                String desc = descField.getText().trim();
                int difficulty = Integer.parseInt(diffField.getText().trim());

                if (pointService.addKnowledgePoint(id, name, desc, difficulty)) {
                    JOptionPane.showMessageDialog(dialog, "添加成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    refreshData();
                } else {
                    JOptionPane.showMessageDialog(dialog, "添加失败（ID可能已存在）！", "错误", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "难度必须是1-5之间的整数！", "错误", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的知识点！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = (String) tableModel.getValueAt(row, 0);
        int option = JOptionPane.showConfirmDialog(this, 
            "确定要删除知识点 \"" + tableModel.getValueAt(row, 1) + "\" 吗？", 
            "确认删除", 
            JOptionPane.YES_NO_OPTION);

        if (option == JOptionPane.YES_OPTION) {
            if (pointService.removeKnowledgePoint(id)) {
                JOptionPane.showMessageDialog(this, "删除成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showUpdateDialog() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要修改的知识点！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String id = (String) tableModel.getValueAt(row, 0);
        KnowledgePoint point = pointService.getKnowledgePoint(id);
        if (point == null) {
            JOptionPane.showMessageDialog(this, "知识点不存在！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "修改知识点", true);
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        JTextField nameField = new JTextField(point.getName(), 20);
        JTextField descField = new JTextField(point.getDescription(), 20);
        JTextField diffField = new JTextField(String.valueOf(point.getDifficulty()), 20);

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("名称:"), gbc);
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("描述:"), gbc);
        gbc.gridx = 1;
        panel.add(descField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("难度(1-5):"), gbc);
        gbc.gridx = 1;
        panel.add(diffField, gbc);

        JButton okBtn = new JButton("确定");
        JButton cancelBtn = new JButton("取消");
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(okBtn);
        buttonPanel.add(cancelBtn);

        okBtn.addActionListener(e -> {
            try {
                String name = nameField.getText().trim();
                String desc = descField.getText().trim();
                int difficulty = -1;
                if (!diffField.getText().trim().isEmpty()) {
                    difficulty = Integer.parseInt(diffField.getText().trim());
                }

                if (pointService.updateKnowledgePoint(id, name, desc, difficulty)) {
                    JOptionPane.showMessageDialog(dialog, "修改成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    refreshData();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "难度必须是1-5之间的整数！", "错误", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.add(panel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        Collection<KnowledgePoint> points = pointService.getAllKnowledgePoints();
        for (KnowledgePoint point : points) {
            tableModel.addRow(new Object[]{
                point.getId(),
                point.getName(),
                point.getDescription(),
                point.getDifficulty() + "星"
            });
        }
    }
}

