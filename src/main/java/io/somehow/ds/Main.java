package io.somehow.ds;

import io.somehow.ds.entity.KnowledgePoint;
import io.somehow.ds.entity.Relationship;
import io.somehow.ds.entity.RelationshipType;
import io.somehow.ds.graph.KnowledgeGraph;
import io.somehow.ds.persistence.DataPersistence;
import io.somehow.ds.ui.MainWindow;

import javax.swing.*;
import java.util.List;

/**
 * 主程序入口
 * 数据结构课程知识点构建与学习路径推荐系统
 */
public class Main {
    private static final String DATA_FILE = "knowledge_graph.json";

    public static void main(String[] args) {
        // 设置系统外观
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 在事件分发线程中启动GUI
        SwingUtilities.invokeLater(() -> {
            KnowledgeGraph graph;
            
            // 尝试从文件加载数据
            graph = DataPersistence.loadFromFile(DATA_FILE);
            
            if (graph == null) {
                // 如果文件不存在或加载失败，创建新图并加载示例数据
                System.out.println("未找到数据文件或加载失败，正在初始化示例数据...");
                graph = new KnowledgeGraph();
                initializeSampleData(graph);
                // 保存示例数据到文件
                if (DataPersistence.saveToFile(graph, DATA_FILE)) {
                    System.out.println("示例数据已初始化并保存到文件。");
                } else {
                    System.out.println("警告：示例数据保存失败。");
                }
            } else {
                // 验证加载的数据
                int pointCount = graph.getAllKnowledgePoints().size();
                int relationshipCount = 0;
                for (var point : graph.getAllKnowledgePoints()) {
                    List<KnowledgeGraph.Edge> edges = graph.getAdjacencyList().get(point.getId());
                    if (edges != null) {
                        relationshipCount += edges.size();
                    }
                }
                
                System.out.println("已从文件加载数据：知识点 " + pointCount + " 个，关系 " + relationshipCount + " 个");
                
                // 检查是否有环
                if (graph.hasCycle()) {
                    System.out.println("警告：加载的数据中存在循环依赖！");
                    io.somehow.ds.graph.CycleDetector detector = graph.getCycleDetector();
                    System.out.println(detector.getCycleInfo());
                } else {
                    System.out.println("数据验证通过：无循环依赖");
                }
            }
            
            // 创建并显示主窗口
            MainWindow mainWindow = new MainWindow(graph);
            mainWindow.setVisible(true);
        });
    }

    /**
     * 检查添加关系后是否会形成环（只检查依赖关系）
     * @param graph 知识图谱
     * @param sourceId 源知识点ID
     * @param targetId 目标知识点ID
     * @return 如果会形成环返回true，否则返回false
     */
    private static boolean wouldCreateCycle(KnowledgeGraph graph, String sourceId, String targetId) {
        // 如果添加的是关联关系，不会形成依赖环
        // 这里只检查依赖关系
        
        // 检查关系是否已存在
        List<KnowledgeGraph.Edge> edges = graph.getAdjacencyList().get(sourceId);
        if (edges != null) {
            for (KnowledgeGraph.Edge edge : edges) {
                if (edge.getTargetId().equals(targetId) && 
                    edge.getType() == RelationshipType.DEPENDENCY) {
                    // 关系已存在，检查当前图是否有环
                    return graph.hasCycle();
                }
            }
        }
        
        // 检查反向关系：如果 targetId -> sourceId 已经存在（依赖关系），
        // 那么添加 sourceId -> targetId 会形成环
        List<KnowledgeGraph.Edge> reverseEdges = graph.getAdjacencyList().get(targetId);
        if (reverseEdges != null) {
            for (KnowledgeGraph.Edge edge : reverseEdges) {
                if (edge.getTargetId().equals(sourceId) && 
                    edge.getType() == RelationshipType.DEPENDENCY) {
                    // 反向依赖关系已存在，添加此关系会形成环
                    return true;
                }
            }
        }
        
        // 临时添加关系
        Relationship tempRel = new Relationship(sourceId, targetId, RelationshipType.DEPENDENCY, 1);
        boolean added = graph.addRelationship(tempRel);
        
        if (!added) {
            return false; // 关系已存在或添加失败
        }
        
        // 检查是否形成环
        boolean hasCycle = graph.hasCycle();
        
        // 移除临时关系
        graph.removeRelationship(sourceId, targetId);
        
        return hasCycle;
    }

    /**
     * 初始化示例数据
     * 根据课程设计要求添加知识点和关系
     * 确保添加的关系不会形成环
     */
    private static void initializeSampleData(KnowledgeGraph graph) {
        // 添加基础概念
        graph.addKnowledgePoint(new KnowledgePoint("base_001", "数据结构定义", 
            "数据结构是计算机存储、组织数据的方式", 1));
        graph.addKnowledgePoint(new KnowledgePoint("base_002", "时间复杂度", 
            "算法执行时间随输入规模增长的趋势", 2));
        graph.addKnowledgePoint(new KnowledgePoint("base_003", "空间复杂度", 
            "算法执行所需内存空间随输入规模增长的趋势", 2));
        graph.addKnowledgePoint(new KnowledgePoint("base_004", "递归", 
            "函数直接或间接调用自身的方法", 3));

        // 添加线性结构
        graph.addKnowledgePoint(new KnowledgePoint("linear_001", "数组", 
            "连续内存空间存储的线性数据结构", 1));
        graph.addKnowledgePoint(new KnowledgePoint("linear_002", "链表", 
            "通过指针连接的线性数据结构", 2));
        graph.addKnowledgePoint(new KnowledgePoint("linear_003", "栈", 
            "后进先出(LIFO)的线性数据结构", 2));
        graph.addKnowledgePoint(new KnowledgePoint("linear_004", "队列", 
            "先进先出(FIFO)的线性数据结构", 2));
        graph.addKnowledgePoint(new KnowledgePoint("linear_005", "串", 
            "字符序列的线性数据结构", 1));

        // 添加树形结构
        graph.addKnowledgePoint(new KnowledgePoint("tree_001", "树", 
            "具有层次关系的非线性数据结构", 3));
        graph.addKnowledgePoint(new KnowledgePoint("tree_002", "二叉树", 
            "每个节点最多有两个子节点的树结构", 3));
        graph.addKnowledgePoint(new KnowledgePoint("tree_003", "二叉搜索树", 
            "左子树所有节点值小于根节点，右子树所有节点值大于根节点", 4));
        graph.addKnowledgePoint(new KnowledgePoint("tree_004", "平衡二叉树", 
            "左右子树高度差不超过1的二叉搜索树", 5));
        graph.addKnowledgePoint(new KnowledgePoint("tree_005", "堆", 
            "完全二叉树，满足堆序性质", 4));

        // 添加图结构
        graph.addKnowledgePoint(new KnowledgePoint("graph_001", "图", 
            "由顶点和边组成的非线性数据结构", 4));
        graph.addKnowledgePoint(new KnowledgePoint("graph_002", "邻接表", 
            "图的链式存储结构", 4));
        graph.addKnowledgePoint(new KnowledgePoint("graph_003", "邻接矩阵", 
            "图的顺序存储结构", 3));
        graph.addKnowledgePoint(new KnowledgePoint("graph_004", "BFS", 
            "广度优先搜索，图的遍历算法", 4));
        graph.addKnowledgePoint(new KnowledgePoint("graph_005", "DFS", 
            "深度优先搜索，图的遍历算法", 4));
        graph.addKnowledgePoint(new KnowledgePoint("graph_006", "最短路径", 
            "图中两点间路径权重和最小的路径", 5));

        // 添加查找算法
        graph.addKnowledgePoint(new KnowledgePoint("search_001", "顺序查找", 
            "逐个比较的查找方法", 1));
        graph.addKnowledgePoint(new KnowledgePoint("search_002", "二分查找", 
            "在有序数组中折半查找的方法", 3));
        graph.addKnowledgePoint(new KnowledgePoint("search_003", "哈希查找", 
            "通过哈希函数直接定位的查找方法", 4));

        // 添加排序算法
        graph.addKnowledgePoint(new KnowledgePoint("sort_001", "冒泡排序", 
            "通过相邻元素比较交换的排序算法", 2));
        graph.addKnowledgePoint(new KnowledgePoint("sort_002", "快速排序", 
            "基于分治思想的排序算法", 4));
        graph.addKnowledgePoint(new KnowledgePoint("sort_003", "归并排序", 
            "基于分治和归并的排序算法", 4));
        graph.addKnowledgePoint(new KnowledgePoint("sort_004", "堆排序", 
            "利用堆的性质进行排序的算法", 5));

        // 添加依赖关系（只添加依赖关系，关联关系不形成环）
        // 使用辅助方法添加关系，如果会形成环则跳过
        addRelationshipIfNoCycle(graph, "linear_002", "linear_003", RelationshipType.DEPENDENCY, 3);
        addRelationshipIfNoCycle(graph, "linear_002", "linear_004", RelationshipType.DEPENDENCY, 3);
        addRelationshipIfNoCycle(graph, "tree_001", "base_004", RelationshipType.DEPENDENCY, 5);
        addRelationshipIfNoCycle(graph, "tree_003", "search_002", RelationshipType.ASSOCIATION, 4); // 关联关系不会形成环
        addRelationshipIfNoCycle(graph, "sort_002", "base_004", RelationshipType.DEPENDENCY, 6);
        addRelationshipIfNoCycle(graph, "linear_004", "graph_004", RelationshipType.DEPENDENCY, 7);
        addRelationshipIfNoCycle(graph, "sort_002", "sort_003", RelationshipType.ASSOCIATION, 5); // 关联关系不会形成环
        addRelationshipIfNoCycle(graph, "tree_005", "tree_002", RelationshipType.ASSOCIATION, 5); // 关联关系不会形成环
        addRelationshipIfNoCycle(graph, "tree_005", "linear_001", RelationshipType.DEPENDENCY, 5);

        // 添加更多依赖关系以构建完整的学习路径
        addRelationshipIfNoCycle(graph, "base_001", "linear_001", RelationshipType.DEPENDENCY, 2);
        addRelationshipIfNoCycle(graph, "linear_001", "linear_002", RelationshipType.DEPENDENCY, 2);
        addRelationshipIfNoCycle(graph, "linear_001", "tree_001", RelationshipType.DEPENDENCY, 4);
        addRelationshipIfNoCycle(graph, "tree_002", "tree_003", RelationshipType.DEPENDENCY, 3);
        addRelationshipIfNoCycle(graph, "tree_003", "tree_004", RelationshipType.DEPENDENCY, 4);
        addRelationshipIfNoCycle(graph, "tree_001", "graph_001", RelationshipType.DEPENDENCY, 4);
        addRelationshipIfNoCycle(graph, "graph_001", "graph_002", RelationshipType.DEPENDENCY, 3);
        addRelationshipIfNoCycle(graph, "graph_001", "graph_003", RelationshipType.DEPENDENCY, 3);
        addRelationshipIfNoCycle(graph, "graph_002", "graph_005", RelationshipType.DEPENDENCY, 4);
        addRelationshipIfNoCycle(graph, "graph_003", "graph_004", RelationshipType.DEPENDENCY, 4);
        addRelationshipIfNoCycle(graph, "graph_004", "graph_006", RelationshipType.DEPENDENCY, 5);
        addRelationshipIfNoCycle(graph, "graph_005", "graph_006", RelationshipType.DEPENDENCY, 5);
        addRelationshipIfNoCycle(graph, "linear_001", "search_001", RelationshipType.DEPENDENCY, 2);
        addRelationshipIfNoCycle(graph, "linear_001", "search_002", RelationshipType.DEPENDENCY, 3);
        addRelationshipIfNoCycle(graph, "search_002", "search_003", RelationshipType.DEPENDENCY, 4);
        addRelationshipIfNoCycle(graph, "linear_001", "sort_001", RelationshipType.DEPENDENCY, 2);
        // 注意：sort_002 -> base_004 已在第172行添加（快速排序依赖递归）
        // 因此不能添加 base_004 -> sort_002，否则会形成环
        // addRelationshipIfNoCycle(io.somehow.ds.graph, "base_004", "sort_002", RelationshipType.DEPENDENCY, 5); // 已删除，避免形成环
        addRelationshipIfNoCycle(graph, "base_004", "sort_003", RelationshipType.DEPENDENCY, 5);
        addRelationshipIfNoCycle(graph, "tree_005", "sort_004", RelationshipType.DEPENDENCY, 5);
    }

    /**
     * 添加关系，如果会形成环则跳过（只检查依赖关系）
     */
    private static void addRelationshipIfNoCycle(KnowledgeGraph graph, String sourceId, 
            String targetId, RelationshipType type, int weight) {
        // 如果是关联关系，不会形成依赖环，直接添加
        if (type == RelationshipType.ASSOCIATION) {
            graph.addRelationship(new Relationship(sourceId, targetId, type, weight));
            return;
        }
        
        // 对于依赖关系，检查是否会形成环
        if (!wouldCreateCycle(graph, sourceId, targetId)) {
            boolean added = graph.addRelationship(new Relationship(sourceId, targetId, type, weight));
            if (!added) {
                System.out.println("警告：关系 " + sourceId + " -> " + targetId + " 添加失败（可能已存在）");
            }
        } else {
            System.out.println("警告：跳过关系 " + sourceId + " -> " + targetId + "，因为会形成环");
        }
    }
}


