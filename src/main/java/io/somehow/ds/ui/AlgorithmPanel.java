package io.somehow.ds.ui;

import io.somehow.ds.algorithm.DijkstraPathFinder;
import io.somehow.ds.algorithm.TopologicalSort;
import io.somehow.ds.entity.KnowledgePoint;
import io.somehow.ds.graph.CycleDetector;
import io.somehow.ds.graph.KnowledgeGraph;
import io.somehow.ds.service.KnowledgePointService;

import javax.swing.*;
import java.awt.*;
import java.util.Collection;
import java.util.List;

/**
 * 算法面板
 * 提供拓扑排序和路径推荐功能
 */
public class AlgorithmPanel extends JPanel {
    private KnowledgeGraph graph;
    private KnowledgePointService pointService;
    private TopologicalSort topologicalSort;
    private DijkstraPathFinder pathFinder;
    private MainWindow mainWindow;
    private JComboBox<String> startCombo, targetCombo;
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

    public AlgorithmPanel(KnowledgeGraph graph, MainWindow mainWindow) {
        this.graph = graph;
        this.mainWindow = mainWindow;
        this.pointService = new KnowledgePointService(graph);
        this.topologicalSort = new TopologicalSort(graph);
        this.pathFinder = new DijkstraPathFinder(graph);
        initializeComponents();
    }

    private void initializeComponents() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 左侧：操作区域
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setPreferredSize(new Dimension(300, 0));

        // 拓扑排序
        JPanel topoPanel = new JPanel();
        topoPanel.setLayout(new BoxLayout(topoPanel, BoxLayout.Y_AXIS));
        topoPanel.setBorder(BorderFactory.createTitledBorder("拓扑排序 - 生成学习顺序"));
        JLabel topoLabel = new JLabel("<html><body style='width: 250px; padding: 5px;'>" +
            "功能：生成合法的学习顺序，确保先学前置知识点，再学后继知识点。<br>" +
            "要求：图中不能存在循环依赖。</body></html>");
        topoLabel.setPreferredSize(new Dimension(250, 60));
        JButton topoBtn = new JButton("执行拓扑排序");
        topoBtn.addActionListener(e -> performTopologicalSort());
        topoPanel.add(topoLabel);
        topoPanel.add(Box.createVerticalStrut(5));
        topoPanel.add(topoBtn);

        // 路径推荐
        JPanel pathPanel = new JPanel(new BorderLayout());
        pathPanel.setBorder(BorderFactory.createTitledBorder("路径推荐 - 最小难度学习路径"));
        JLabel pathLabel = new JLabel("<html><body style='width: 250px; padding: 5px;'>" +
            "功能：从已掌握的知识点（起点）到目标知识点（终点），<br>" +
            "推荐最小总难度的学习路径（使用Dijkstra算法）。</body></html>");
        pathLabel.setPreferredSize(new Dimension(250, 50));
        
        JPanel pathInputPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        pathInputPanel.add(new JLabel("起点（已掌握）:"), gbc);
        gbc.gridx = 1;
        startCombo = new JComboBox<>();
        startCombo.setPreferredSize(new Dimension(200, 25));
        pathInputPanel.add(startCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        pathInputPanel.add(new JLabel("终点（目标）:"), gbc);
        gbc.gridx = 1;
        targetCombo = new JComboBox<>();
        targetCombo.setPreferredSize(new Dimension(200, 25));
        pathInputPanel.add(targetCombo, gbc);

        JButton pathBtn = new JButton("推荐路径");
        pathBtn.addActionListener(e -> recommendPath());
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        pathInputPanel.add(pathBtn, gbc);
        
        pathPanel.add(pathLabel, BorderLayout.NORTH);
        pathPanel.add(pathInputPanel, BorderLayout.CENTER);

        leftPanel.add(topoPanel);
        leftPanel.add(Box.createVerticalStrut(20));
        leftPanel.add(pathPanel);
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

    private void performTopologicalSort() {
        CycleDetector cycleDetector = graph.getCycleDetector();
        if (cycleDetector.hasCycle()) {
            String cycleInfo = cycleDetector.getCycleInfo();
            resultArea.setText("错误：图中存在循环依赖，无法进行拓扑排序！\n\n" +
                cycleInfo + "\n\n" +
                "请删除或修改形成环的依赖关系，然后重试。");
            return;
        }

        List<KnowledgePoint> sorted = topologicalSort.topologicalSort();

        if (sorted.isEmpty()) {
            resultArea.setText("拓扑排序失败！\n\n" +
                "可能的原因：\n" +
                "1. 图中存在环（请使用上面的提示检查）\n" +
                "2. 图中没有知识点\n\n" +
                "提示：拓扑排序会生成一个合法的学习顺序，确保先学前置知识点，再学后继知识点。");
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("✓ 拓扑排序成功！合法的学习顺序（共 ").append(sorted.size()).append(" 个知识点）\n");
            sb.append("=".repeat(60)).append("\n\n");
            sb.append("说明：按照以下顺序学习，可以确保先掌握前置知识点，再学习后续知识点。\n\n");
            for (int i = 0; i < sorted.size(); i++) {
                KnowledgePoint point = sorted.get(i);
                sb.append(String.format("%d. %s\n", i + 1, point.getName()));
                sb.append(String.format("   ID: %s | 难度: %d星 | 描述: %s\n\n", 
                    point.getId(),
                    point.getDifficulty(),
                    point.getDescription()));
            }
            resultArea.setText(sb.toString());
        }
    }

    private void recommendPath() {
        String startId = (String) startCombo.getSelectedItem();
        String targetId = (String) targetCombo.getSelectedItem();

        if (startId == null || targetId == null) {
            JOptionPane.showMessageDialog(this, "请选择起点和终点！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 从下拉框中提取ID（格式："名称 (ID)"）
        startId = extractIdFromDisplayText(startId);
        targetId = extractIdFromDisplayText(targetId);

        KnowledgePoint start = pointService.getKnowledgePoint(startId);
        KnowledgePoint target = pointService.getKnowledgePoint(targetId);

        if (start == null || target == null) {
            JOptionPane.showMessageDialog(this, "起点或终点不存在！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 使用改进的路径查找方法：优先直接路径，其次中间节点路径，最后学习建议
        Object result = pathFinder.findPathOrSuggestion(startId, targetId);

        if (result == null) {
            resultArea.setText(String.format("✗ 无法找到从 \"%s\" 到 \"%s\" 的路径！\n\n" +
                "可能的原因：\n" +
                "1. 两个知识点之间没有连接路径（通过依赖或关联关系）\n" +
                "2. 图中存在孤立的知识点", 
                start.getName(), target.getName()));
        } else if (result instanceof DijkstraPathFinder.PathResult) {
            // 找到了完整路径（直接路径或通过中间节点的路径）
            DijkstraPathFinder.PathResult pathResult = (DijkstraPathFinder.PathResult) result;
            StringBuilder sb = new StringBuilder();
            sb.append("✓ 推荐学习路径（完整路径）\n");
            sb.append("=".repeat(60)).append("\n\n");
            sb.append("起点: ").append(start.getName()).append(" (ID: ").append(startId).append(")\n\n");

            List<DijkstraPathFinder.PathStep> path = pathResult.getPath();
            if (path.isEmpty()) {
                sb.append("（起点和终点相同，无需学习路径）\n");
            } else {
                sb.append("学习步骤：\n");
                for (int i = 0; i < path.size(); i++) {
                    DijkstraPathFinder.PathStep step = path.get(i);
                    sb.append(String.format("步骤 %d: %s -> %s (难度权重: %d)\n", 
                        i + 1,
                        step.getFrom().getName(),
                        step.getTo().getName(),
                        step.getWeight()));
                }
                sb.append("\n终点: ").append(target.getName()).append(" (ID: ").append(targetId).append(")\n");
            }

            sb.append("\n").append("=".repeat(60)).append("\n");
            sb.append("总难度: ").append(pathResult.getTotalDifficulty());
            resultArea.setText(sb.toString());
        } else if (result instanceof DijkstraPathFinder.LearningSuggestion) {
            // 提供学习建议
            DijkstraPathFinder.LearningSuggestion suggestion = (DijkstraPathFinder.LearningSuggestion) result;
            StringBuilder sb = new StringBuilder();
            sb.append("⚠ 学习建议（无法找到完整路径）\n");
            sb.append("=".repeat(60)).append("\n\n");
            sb.append(suggestion.getReason()).append("\n\n");
            
            List<KnowledgePoint> suggestedPoints = suggestion.getSuggestedPoints();
            if (suggestedPoints.isEmpty()) {
                sb.append("无法提供具体的学习建议。");
            } else {
                sb.append("建议学习的知识点（按难度排序）：\n\n");
                for (int i = 0; i < suggestedPoints.size(); i++) {
                    KnowledgePoint point = suggestedPoints.get(i);
                    sb.append(String.format("%d. %s (ID: %s, 难度: %d星)\n", 
                        i + 1,
                        point.getName(),
                        point.getId(),
                        point.getDifficulty()));
                    sb.append(String.format("   描述: %s\n\n", point.getDescription()));
                }
                sb.append("提示：这些知识点可能有助于你从 \"").append(start.getName())
                  .append("\" 学习到 \"").append(target.getName()).append("\"。");
            }
            
            resultArea.setText(sb.toString());
        }
    }

    public void refreshData() {
        startCombo.removeAllItems();
        targetCombo.removeAllItems();
        Collection<KnowledgePoint> points = pointService.getAllKnowledgePoints();
        for (KnowledgePoint point : points) {
            // 统一格式：名称 (ID)
            String item = point.getName() + " (" + point.getId() + ")";
            startCombo.addItem(item);
            targetCombo.addItem(item);
        }
        if (points.size() > 0) {
            startCombo.setSelectedIndex(0);
            if (points.size() > 1) {
                targetCombo.setSelectedIndex(1);
            } else {
                targetCombo.setSelectedIndex(0);
            }
        }
    }
}

