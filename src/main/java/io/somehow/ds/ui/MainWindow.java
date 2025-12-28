package io.somehow.ds.ui;

import io.somehow.ds.graph.KnowledgeGraph;
import io.somehow.ds.persistence.DataPersistence;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * 主窗口类
 * 提供简洁的GUI界面，使用CardLayout管理不同功能面板
 */
public class MainWindow extends JFrame {
    private KnowledgeGraph graph;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private static final String DATA_FILE = "knowledge_graph.json";
    
    // 功能面板
    private KnowledgePointPanel knowledgePointPanel;
    private RelationshipPanel relationshipPanel;
    private QueryPanel queryPanel;
    private AlgorithmPanel algorithmPanel;

    /**
     * 构造函数
     * @param graph 知识图谱
     */
    public MainWindow(KnowledgeGraph graph) {
        this.graph = graph;
        initializeComponents();
        setupMenuBar();
        setupLayout();
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleWindowClosing();
            }
        });
    }

    /**
     * 初始化组件
     */
    private void initializeComponents() {
        setTitle("数据结构课程知识点学习路径推荐系统");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        
        // 创建功能面板
        knowledgePointPanel = new KnowledgePointPanel(graph, this);
        relationshipPanel = new RelationshipPanel(graph, this);
        queryPanel = new QueryPanel(graph, this);
        algorithmPanel = new AlgorithmPanel(graph, this);
        
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
    }

    /**
     * 设置菜单栏
     */
    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        // 文件菜单
        JMenu fileMenu = new JMenu("文件");
        
        JMenuItem saveItem = new JMenuItem("保存数据");
        saveItem.addActionListener(e -> saveData());
        fileMenu.add(saveItem);
        
        JMenuItem loadItem = new JMenuItem("加载数据");
        loadItem.addActionListener(e -> loadData());
        fileMenu.add(loadItem);
        
        fileMenu.addSeparator();
        
        JMenuItem exitItem = new JMenuItem("退出");
        exitItem.addActionListener(e -> handleWindowClosing());
        fileMenu.add(exitItem);
        
        menuBar.add(fileMenu);
        
        // 功能菜单
        JMenu functionMenu = new JMenu("功能");
        
        JMenuItem knowledgeItem = new JMenuItem("知识点管理");
        knowledgeItem.addActionListener(e -> showPanel("knowledge"));
        functionMenu.add(knowledgeItem);
        
        JMenuItem relationshipItem = new JMenuItem("关系管理");
        relationshipItem.addActionListener(e -> showPanel("relationship"));
        functionMenu.add(relationshipItem);
        
        JMenuItem queryItem = new JMenuItem("查询功能");
        queryItem.addActionListener(e -> showPanel("query"));
        functionMenu.add(queryItem);
        
        JMenuItem algorithmItem = new JMenuItem("算法功能");
        algorithmItem.addActionListener(e -> showPanel("algorithm"));
        functionMenu.add(algorithmItem);
        
        menuBar.add(functionMenu);
        
        setJMenuBar(menuBar);
    }

    /**
     * 设置布局
     */
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // 左侧功能按钮面板
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.Y_AXIS));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        buttonPanel.setPreferredSize(new Dimension(150, 0));
        
        // 创建功能按钮
        JButton knowledgeBtn = createMenuButton("知识点管理", "knowledge");
        JButton relationshipBtn = createMenuButton("关系管理", "relationship");
        JButton queryBtn = createMenuButton("查询功能", "query");
        JButton algorithmBtn = createMenuButton("算法功能", "algorithm");
        
        buttonPanel.add(knowledgeBtn);
        buttonPanel.add(Box.createVerticalStrut(10));
        buttonPanel.add(relationshipBtn);
        buttonPanel.add(Box.createVerticalStrut(10));
        buttonPanel.add(queryBtn);
        buttonPanel.add(Box.createVerticalStrut(10));
        buttonPanel.add(algorithmBtn);
        buttonPanel.add(Box.createVerticalGlue());
        
        // 添加面板到CardLayout
        mainPanel.add(knowledgePointPanel, "knowledge");
        mainPanel.add(relationshipPanel, "relationship");
        mainPanel.add(queryPanel, "query");
        mainPanel.add(algorithmPanel, "algorithm");
        
        // 默认显示知识点管理面板
        cardLayout.show(mainPanel, "knowledge");
        
        add(buttonPanel, BorderLayout.WEST);
        add(mainPanel, BorderLayout.CENTER);
    }

    /**
     * 创建菜单按钮
     */
    private JButton createMenuButton(String text, String panelName) {
        JButton button = new JButton(text);
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(130, 40));
        button.setPreferredSize(new Dimension(130, 40));
        button.addActionListener(e -> showPanel(panelName));
        return button;
    }

    /**
     * 显示指定面板
     */
    public void showPanel(String panelName) {
        cardLayout.show(mainPanel, panelName);
        // 刷新面板数据
        switch (panelName) {
            case "knowledge":
                knowledgePointPanel.refreshData();
                break;
            case "relationship":
                relationshipPanel.refreshData();
                break;
            case "query":
                queryPanel.refreshData();
                break;
            case "algorithm":
                algorithmPanel.refreshData();
                break;
        }
    }

    /**
     * 保存数据
     */
    private void saveData() {
        if (DataPersistence.saveToFile(graph, DATA_FILE)) {
            JOptionPane.showMessageDialog(this, 
                "数据保存成功！\n文件: " + DATA_FILE, 
                "保存成功", 
                JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, 
                "数据保存失败！", 
                "错误", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 加载数据
     */
    private void loadData() {
        int option = JOptionPane.showConfirmDialog(this, 
            "加载数据将覆盖当前数据，是否继续？", 
            "确认", 
            JOptionPane.YES_NO_OPTION);
        
        if (option == JOptionPane.YES_OPTION) {
            KnowledgeGraph loadedGraph = DataPersistence.loadFromFile(DATA_FILE);
            if (loadedGraph != null) {
                this.graph = loadedGraph;
                // 重新初始化所有面板
                knowledgePointPanel = new KnowledgePointPanel(graph, this);
                relationshipPanel = new RelationshipPanel(graph, this);
                queryPanel = new QueryPanel(graph, this);
                algorithmPanel = new AlgorithmPanel(graph, this);
                
                // 更新CardLayout中的面板
                mainPanel.removeAll();
                mainPanel.add(knowledgePointPanel, "knowledge");
                mainPanel.add(relationshipPanel, "relationship");
                mainPanel.add(queryPanel, "query");
                mainPanel.add(algorithmPanel, "algorithm");
                mainPanel.revalidate();
                mainPanel.repaint();
                
                showPanel("knowledge");
                
                JOptionPane.showMessageDialog(this, 
                    "数据加载成功！", 
                    "加载成功", 
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, 
                    "数据加载失败（文件不存在或格式错误）！", 
                    "错误", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * 处理窗口关闭事件
     */
    private void handleWindowClosing() {
        int option = JOptionPane.showConfirmDialog(this, 
            "是否保存数据后退出？", 
            "退出确认", 
            JOptionPane.YES_NO_CANCEL_OPTION);
        
        if (option == JOptionPane.YES_OPTION) {
            saveData();
            System.exit(0);
        } else if (option == JOptionPane.NO_OPTION) {
            System.exit(0);
        }
        // CANCEL_OPTION 不做任何操作，窗口保持打开
    }

    /**
     * 获取知识图谱（供子面板使用）
     */
    public KnowledgeGraph getGraph() {
        return graph;
    }
}

