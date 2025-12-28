package io.somehow.ds.ui;

import io.somehow.ds.entity.KnowledgePoint;
import io.somehow.ds.graph.KnowledgeGraph;
import io.somehow.ds.service.RelationshipService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Collection;
import java.util.List;

/**
 * 关系管理面板
 */
public class RelationshipPanel extends JPanel {
    private KnowledgeGraph graph;
    private RelationshipService relationshipService;
    private MainWindow mainWindow;
    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> sourceCombo, targetCombo, typeCombo;
    private JTextField weightField;

    public RelationshipPanel(KnowledgeGraph graph, MainWindow mainWindow) {
        this.graph = graph;
        this.mainWindow = mainWindow;
        this.relationshipService = new RelationshipService(graph);
        initializeComponents();
    }

    private void initializeComponents() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 顶部：说明区域
        JLabel infoLabel = new JLabel("<html><body style='width: 600px; padding: 5px;'>" +
            "<b>关系管理</b><br>" +
            "功能：添加和删除知识点之间的关系。关系类型包括：<br>" +
            "• <b>依赖(DEPENDENCY)</b>：表示学习目标知识点需要先掌握源知识点<br>" +
            "• <b>关联(ASSOCIATION)</b>：表示两个知识点有相关联系，但不构成依赖<br>" +
            "难度权重（1-10）：值越小表示从源到目标的学习难度越低。</body></html>");
        infoLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 10, 5));

        // 添加关系区域
        JPanel topPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        topPanel.add(new JLabel("源知识点:"), gbc);
        gbc.gridx = 1;
        sourceCombo = new JComboBox<>();
        sourceCombo.setPreferredSize(new Dimension(200, 25));
        topPanel.add(sourceCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        topPanel.add(new JLabel("目标知识点:"), gbc);
        gbc.gridx = 1;
        targetCombo = new JComboBox<>();
        targetCombo.setPreferredSize(new Dimension(200, 25));
        topPanel.add(targetCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        topPanel.add(new JLabel("关系类型:"), gbc);
        gbc.gridx = 1;
        typeCombo = new JComboBox<>(new String[]{"DEPENDENCY", "ASSOCIATION"});
        typeCombo.setPreferredSize(new Dimension(200, 25));
        topPanel.add(typeCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        topPanel.add(new JLabel("难度权重(1-10):"), gbc);
        gbc.gridx = 1;
        weightField = new JTextField(20);
        topPanel.add(weightField, gbc);

        JButton addBtn = new JButton("添加关系");
        JButton deleteBtn = new JButton("删除选中");
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(addBtn);
        buttonPanel.add(deleteBtn);

        addBtn.addActionListener(e -> addRelationship());
        deleteBtn.addActionListener(e -> deleteSelected());

        // 中间：表格显示区域
        String[] columnNames = {"源知识点", "目标知识点", "关系类型", "权重"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(table);

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(infoLabel, BorderLayout.NORTH);
        topContainer.add(topPanel, BorderLayout.CENTER);
        topContainer.add(buttonPanel, BorderLayout.SOUTH);

        add(topContainer, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        refreshData();
    }

    /**
     * 从显示文本中提取ID
     * 格式可能是 "名称 (ID)" 或直接是ID
     */
    private String extractIdFromDisplayText(String displayText) {
        if (displayText == null) return null;
        // 如果包含 " (" 说明是 "名称 (ID)" 格式
        int index = displayText.lastIndexOf(" (");
        if (index >= 0 && displayText.endsWith(")")) {
            return displayText.substring(index + 2, displayText.length() - 1);
        }
        // 否则直接返回（可能是ID）
        return displayText;
    }

    private void addRelationship() {
        try {
            String sourceDisplay = (String) sourceCombo.getSelectedItem();
            String targetDisplay = (String) targetCombo.getSelectedItem();
            String type = (String) typeCombo.getSelectedItem();
            int weight = Integer.parseInt(weightField.getText().trim());

            if (sourceDisplay == null || targetDisplay == null) {
                JOptionPane.showMessageDialog(this, "请选择源知识点和目标知识点！", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 从显示文本中提取ID
            String sourceId = extractIdFromDisplayText(sourceDisplay);
            String targetId = extractIdFromDisplayText(targetDisplay);

            if (relationshipService.addRelationship(sourceId, targetId, type, weight)) {
                JOptionPane.showMessageDialog(this, "关系添加成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                weightField.setText("");
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "关系添加失败（关系可能已存在）！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "权重必须是1-10之间的整数！", "错误", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "请先选择要删除的关系！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 表格中存储的是ID，但显示的是名称
        // 我们需要从隐藏列或通过名称查找ID
        String sourceName = (String) tableModel.getValueAt(row, 0);
        String targetName = (String) tableModel.getValueAt(row, 1);
        
        // 从名称查找ID（表格中实际存储的是ID，但显示的是名称）
        // 我们需要修改表格模型来同时存储ID和名称
        String sourceId = extractIdFromDisplayText(sourceName);
        String targetId = extractIdFromDisplayText(targetName);
        
        // 如果提取失败，尝试直接使用（可能是ID格式）
        if (sourceId == null) sourceId = sourceName;
        if (targetId == null) targetId = targetName;

        int option = JOptionPane.showConfirmDialog(this, 
            "确定要删除关系 \"" + sourceName + " -> " + targetName + "\" 吗？", 
            "确认删除", 
            JOptionPane.YES_NO_OPTION);

        if (option == JOptionPane.YES_OPTION) {
            if (relationshipService.removeRelationship(sourceId, targetId)) {
                JOptionPane.showMessageDialog(this, "删除成功！", "成功", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "删除失败！", "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void refreshData() {
        // 刷新下拉框：显示"名称 (ID)"格式
        sourceCombo.removeAllItems();
        targetCombo.removeAllItems();
        Collection<KnowledgePoint> points = graph.getAllKnowledgePoints();
        for (KnowledgePoint point : points) {
            String displayText = point.getName() + " (" + point.getId() + ")";
            sourceCombo.addItem(displayText);
            targetCombo.addItem(displayText);
        }

        // 刷新表格：显示名称而不是ID
        tableModel.setRowCount(0);
        for (KnowledgePoint point : points) {
            String sourceId = point.getId();
            List<io.somehow.ds.graph.KnowledgeGraph.Edge> edges = graph.getAdjacencyList().get(sourceId);
            if (edges != null) {
                for (io.somehow.ds.graph.KnowledgeGraph.Edge edge : edges) {
                    KnowledgePoint sourcePoint = graph.getKnowledgePoint(sourceId);
                    KnowledgePoint targetPoint = graph.getKnowledgePoint(edge.getTargetId());
                    if (sourcePoint != null && targetPoint != null) {
                        // 显示名称，但我们需要存储ID以便删除时使用
                        // 使用自定义表格模型或隐藏列来存储ID
                        tableModel.addRow(new Object[]{
                            sourcePoint.getName() + " (" + sourceId + ")",  // 显示名称+ID
                            targetPoint.getName() + " (" + edge.getTargetId() + ")",  // 显示名称+ID
                            edge.getType().name(),
                            edge.getWeight()
                        });
                    }
                }
            }
        }
    }
}

