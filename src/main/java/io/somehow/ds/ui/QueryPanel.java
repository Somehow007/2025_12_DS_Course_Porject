package io.somehow.ds.ui;

import io.somehow.ds.algorithm.CentralityAnalyzer;
import io.somehow.ds.entity.KnowledgePoint;
import io.somehow.ds.graph.KnowledgeGraph;
import io.somehow.ds.service.KnowledgePointService;
import io.somehow.ds.service.RelationshipService;

import javax.swing.*;
import java.awt.*;
import java.util.Collection;
import java.util.List;

/**
 * 查询面板
 * 提供相关知识点查询和核心知识点识别功能
 */
public class QueryPanel extends JPanel {
    private KnowledgeGraph graph;
    private KnowledgePointService pointService;
    private RelationshipService relationshipService;
    private CentralityAnalyzer centralityAnalyzer;
    private MainWindow mainWindow;
    private JComboBox<String> pointCombo;
    private JTextArea resultArea;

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

    public QueryPanel(KnowledgeGraph graph, MainWindow mainWindow) {
        this.graph = graph;
        this.mainWindow = mainWindow;
        this.pointService = new KnowledgePointService(graph);
        this.relationshipService = new RelationshipService(graph);
        this.centralityAnalyzer = new CentralityAnalyzer(graph);
        initializeComponents();
    }

    private void initializeComponents() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 左侧：查询区域
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setPreferredSize(new Dimension(300, 0));

        // 相关知识点查询
        JPanel queryPanel = new JPanel(new BorderLayout());
        queryPanel.setBorder(BorderFactory.createTitledBorder("相关知识点查询"));
        JLabel queryLabel = new JLabel("<html><body style='width: 250px; padding: 5px;'>" +
            "功能：查询指定知识点的相关知识点，包括：<br>" +
            "• 直接依赖：该知识点依赖的其他知识点<br>" +
            "• 直接被依赖：依赖该知识点的其他知识点<br>" +
            "• 关联：与该知识点有关联关系的知识点</body></html>");
        queryLabel.setPreferredSize(new Dimension(250, 80));
        
        JPanel queryInputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        queryInputPanel.add(new JLabel("选择知识点:"), gbc);
        gbc.gridx = 1;
        pointCombo = new JComboBox<>();
        pointCombo.setPreferredSize(new Dimension(200, 25));
        queryInputPanel.add(pointCombo, gbc);

        JButton queryBtn = new JButton("查询相关知识点");
        queryBtn.addActionListener(e -> queryRelatedPoints());
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        queryInputPanel.add(queryBtn, gbc);
        
        queryPanel.add(queryLabel, BorderLayout.NORTH);
        queryPanel.add(queryInputPanel, BorderLayout.CENTER);

        // 核心知识点识别
        JPanel corePanel = new JPanel();
        corePanel.setLayout(new BoxLayout(corePanel, BoxLayout.Y_AXIS));
        corePanel.setBorder(BorderFactory.createTitledBorder("核心知识点识别"));
        JLabel coreLabel = new JLabel("<html><body style='width: 250px; padding: 5px;'>" +
            "功能：使用度中心性算法识别Top 5核心知识点。<br>" +
            "核心知识点是指连接关系最多的知识点。</body></html>");
        coreLabel.setPreferredSize(new Dimension(250, 50));
        JButton coreBtn = new JButton("识别Top 5核心知识点");
        coreBtn.addActionListener(e -> identifyCorePoints());
        corePanel.add(coreLabel);
        corePanel.add(Box.createVerticalStrut(5));
        corePanel.add(coreBtn);

        leftPanel.add(queryPanel);
        leftPanel.add(Box.createVerticalStrut(20));
        leftPanel.add(corePanel);
        leftPanel.add(Box.createVerticalGlue());

        // 右侧：结果显示区域
        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(resultArea);

        add(leftPanel, BorderLayout.WEST);
        add(scrollPane, BorderLayout.CENTER);

        refreshData();
    }

    private void queryRelatedPoints() {
        String selectedItem = (String) pointCombo.getSelectedItem();
        if (selectedItem == null) {
            JOptionPane.showMessageDialog(this, "请选择知识点！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 从下拉框选中项中提取ID（格式："名称 (ID)"）
        String pointId = extractIdFromDisplayText(selectedItem);

        KnowledgePoint point = pointService.getKnowledgePoint(pointId);
        if (point == null) {
            JOptionPane.showMessageDialog(this, "知识点不存在！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("知识点: ").append(point.getName()).append(" (ID: ").append(pointId).append(")\n");
        sb.append("=".repeat(50)).append("\n\n");

        // 直接依赖
        List<KnowledgePoint> dependencies = relationshipService.getDirectDependencies(pointId);
        sb.append("直接依赖的知识点 (").append(dependencies.size()).append("个):\n");
        if (dependencies.isEmpty()) {
            sb.append("  无\n");
        } else {
            for (KnowledgePoint dep : dependencies) {
                sb.append("  - ").append(dep.getName()).append(" (ID: ").append(dep.getId()).append(")\n");
            }
        }
        sb.append("\n");

        // 直接被依赖
        List<KnowledgePoint> dependents = relationshipService.getDirectDependents(pointId);
        sb.append("直接被依赖的知识点 (").append(dependents.size()).append("个):\n");
        if (dependents.isEmpty()) {
            sb.append("  无\n");
        } else {
            for (KnowledgePoint dep : dependents) {
                sb.append("  - ").append(dep.getName()).append(" (ID: ").append(dep.getId()).append(")\n");
            }
        }
        sb.append("\n");

        // 关联
        List<KnowledgePoint> associations = relationshipService.getAssociations(pointId);
        sb.append("关联的知识点 (").append(associations.size()).append("个):\n");
        if (associations.isEmpty()) {
            sb.append("  无\n");
        } else {
            for (KnowledgePoint assoc : associations) {
                sb.append("  - ").append(assoc.getName()).append(" (ID: ").append(assoc.getId()).append(")\n");
            }
        }

        resultArea.setText(sb.toString());
    }

    private void identifyCorePoints() {
        List<CentralityAnalyzer.CoreKnowledgePoint> corePoints = 
            centralityAnalyzer.getTopCoreKnowledgePoints(5);

        StringBuilder sb = new StringBuilder();
        sb.append("核心知识点排名（按度中心性从高到低）\n");
        sb.append("=".repeat(50)).append("\n\n");

        if (corePoints.isEmpty()) {
            sb.append("当前没有知识点！\n");
        } else {
            for (int i = 0; i < corePoints.size(); i++) {
                CentralityAnalyzer.CoreKnowledgePoint core = corePoints.get(i);
                sb.append(String.format("%d. %s (ID: %s)\n", 
                    i + 1, 
                    core.getPoint().getName(), 
                    core.getPoint().getId()));
                sb.append(String.format("   中心性值: %d (总边数: 入边+出边)\n\n", core.getCentrality()));
            }
        }

        resultArea.setText(sb.toString());
    }

    public void refreshData() {
        pointCombo.removeAllItems();
        Collection<KnowledgePoint> points = pointService.getAllKnowledgePoints();
        for (KnowledgePoint point : points) {
            // 统一格式：名称 (ID)
            pointCombo.addItem(point.getName() + " (" + point.getId() + ")");
        }
        if (points.size() > 0) {
            pointCombo.setSelectedIndex(0);
        }
    }
}

