package io.somehow.ds.ui;

import io.somehow.ds.algorithm.CentralityAnalyzer;
import io.somehow.ds.algorithm.DijkstraPathFinder;
import io.somehow.ds.algorithm.TopologicalSort;
import io.somehow.ds.entity.KnowledgePoint;
import io.somehow.ds.graph.KnowledgeGraph;
import io.somehow.ds.persistence.DataPersistence;
import io.somehow.ds.service.KnowledgePointService;
import io.somehow.ds.service.RelationshipService;

import java.util.List;
import java.util.Scanner;

/**
 * 命令行菜单系统
 * 提供友好的用户交互界面
 */
public class MenuSystem {
    private KnowledgeGraph graph;
    private KnowledgePointService pointService;
    private RelationshipService relationshipService;
    private TopologicalSort topologicalSort;
    private DijkstraPathFinder pathFinder;
    private CentralityAnalyzer centralityAnalyzer;
    private Scanner scanner;
    private static final String DATA_FILE = "knowledge_graph.json";

    /**
     * 构造函数
     * @param graph 知识图谱
     */
    public MenuSystem(KnowledgeGraph graph) {
        this.graph = graph;
        this.pointService = new KnowledgePointService(graph);
        this.relationshipService = new RelationshipService(graph);
        this.topologicalSort = new TopologicalSort(graph);
        this.pathFinder = new DijkstraPathFinder(graph);
        this.centralityAnalyzer = new CentralityAnalyzer(graph);
        this.scanner = new Scanner(System.in);
    }

    /**
     * 启动菜单系统
     */
    public void start() {
        System.out.println("========================================");
        System.out.println("  数据结构课程知识点学习路径推荐系统");
        System.out.println("========================================");
        
        while (true) {
            printMainMenu();
            int choice = getIntInput("请选择功能（输入数字）: ");
            
            switch (choice) {
                case 1:
                    manageKnowledgePoints();
                    break;
                case 2:
                    manageRelationships();
                    break;
                case 3:
                    queryRelatedPoints();
                    break;
                case 4:
                    identifyCorePoints();
                    break;
                case 5:
                    performTopologicalSort();
                    break;
                case 6:
                    recommendPath();
                    break;
                case 7:
                    manageData();
                    break;
                case 8:
                    System.out.println("感谢使用，再见！");
                    return;
                default:
                    System.out.println("无效的选择，请重新输入！");
            }
            
            System.out.println("\n按回车键继续...");
            scanner.nextLine();
        }
    }

    /**
     * 打印主菜单
     */
    private void printMainMenu() {
        System.out.println("\n========== 主菜单 ==========");
        System.out.println("1. 知识点管理（添加/删除/修改/查询）");
        System.out.println("2. 关系管理（添加/删除）");
        System.out.println("3. 相关知识点查询");
        System.out.println("4. 核心知识点识别（Top 5）");
        System.out.println("5. 拓扑排序");
        System.out.println("6. 路径推荐");
        System.out.println("7. 数据保存/加载");
        System.out.println("8. 退出程序");
        System.out.println("============================");
    }

    /**
     * 知识点管理菜单
     */
    private void manageKnowledgePoints() {
        while (true) {
            System.out.println("\n========== 知识点管理 ==========");
            System.out.println("1. 添加知识点");
            System.out.println("2. 删除知识点");
            System.out.println("3. 修改知识点");
            System.out.println("4. 查询知识点");
            System.out.println("5. 查看所有知识点");
            System.out.println("6. 返回主菜单");
            System.out.println("================================");
            
            int choice = getIntInput("请选择操作: ");
            
            switch (choice) {
                case 1:
                    addKnowledgePoint();
                    break;
                case 2:
                    deleteKnowledgePoint();
                    break;
                case 3:
                    updateKnowledgePoint();
                    break;
                case 4:
                    queryKnowledgePoint();
                    break;
                case 5:
                    listAllKnowledgePoints();
                    break;
                case 6:
                    return;
                default:
                    System.out.println("无效的选择！");
            }
        }
    }

    /**
     * 添加知识点
     */
    private void addKnowledgePoint() {
        System.out.println("\n--- 添加知识点 ---");
        String id = getStringInput("请输入知识点ID: ");
        String name = getStringInput("请输入知识点名称: ");
        String description = getStringInput("请输入知识点描述（可选，直接回车跳过）: ");
        int difficulty = getIntInput("请输入难度等级（1-5星）: ");
        
        try {
            if (pointService.addKnowledgePoint(id, name, description, difficulty)) {
                System.out.println("✓ 知识点添加成功！");
            } else {
                System.out.println("✗ 知识点添加失败（ID可能已存在）！");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("✗ 错误: " + e.getMessage());
        }
    }

    /**
     * 删除知识点
     */
    private void deleteKnowledgePoint() {
        System.out.println("\n--- 删除知识点 ---");
        String id = getStringInput("请输入要删除的知识点ID: ");
        
        if (pointService.removeKnowledgePoint(id)) {
            System.out.println("✓ 知识点删除成功！");
        } else {
            System.out.println("✗ 知识点删除失败（ID不存在）！");
        }
    }

    /**
     * 修改知识点
     */
    private void updateKnowledgePoint() {
        System.out.println("\n--- 修改知识点 ---");
        String id = getStringInput("请输入要修改的知识点ID: ");
        
        KnowledgePoint point = pointService.getKnowledgePoint(id);
        if (point == null) {
            System.out.println("✗ 知识点不存在！");
            return;
        }
        
        System.out.println("当前知识点信息: " + point);
        System.out.println("（直接回车表示不修改该字段）");
        
        String name = getStringInput("请输入新名称: ");
        String description = getStringInput("请输入新描述: ");
        String difficultyStr = getStringInput("请输入新难度（1-5）: ");
        int difficulty = difficultyStr.isEmpty() ? -1 : Integer.parseInt(difficultyStr);
        
        try {
            if (pointService.updateKnowledgePoint(id, 
                    name.isEmpty() ? null : name,
                    description.isEmpty() ? null : description,
                    difficulty)) {
                System.out.println("✓ 知识点修改成功！");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("✗ 错误: " + e.getMessage());
        }
    }

    /**
     * 查询知识点
     */
    private void queryKnowledgePoint() {
        System.out.println("\n--- 查询知识点 ---");
        String id = getStringInput("请输入知识点ID或名称: ");
        
        KnowledgePoint point = pointService.getKnowledgePoint(id);
        if (point == null) {
            point = pointService.getKnowledgePointByName(id);
        }
        
        if (point != null) {
            System.out.println("找到知识点: " + point);
        } else {
            System.out.println("✗ 未找到知识点！");
        }
    }

    /**
     * 列出所有知识点
     */
    private void listAllKnowledgePoints() {
        System.out.println("\n--- 所有知识点 ---");
        List<KnowledgePoint> points = new java.util.ArrayList<>(pointService.getAllKnowledgePoints());
        if (points.isEmpty()) {
            System.out.println("当前没有知识点！");
        } else {
            for (int i = 0; i < points.size(); i++) {
                System.out.println((i + 1) + ". " + points.get(i));
            }
            System.out.println("共 " + points.size() + " 个知识点");
        }
    }

    /**
     * 关系管理菜单
     */
    private void manageRelationships() {
        while (true) {
            System.out.println("\n========== 关系管理 ==========");
            System.out.println("1. 添加关系");
            System.out.println("2. 删除关系");
            System.out.println("3. 返回主菜单");
            System.out.println("============================");
            
            int choice = getIntInput("请选择操作: ");
            
            switch (choice) {
                case 1:
                    addRelationship();
                    break;
                case 2:
                    deleteRelationship();
                    break;
                case 3:
                    return;
                default:
                    System.out.println("无效的选择！");
            }
        }
    }

    /**
     * 添加关系
     */
    private void addRelationship() {
        System.out.println("\n--- 添加关系 ---");
        String sourceId = getStringInput("请输入源知识点ID: ");
        String targetId = getStringInput("请输入目标知识点ID: ");
        System.out.println("关系类型: 1. 依赖(DEPENDENCY)  2. 关联(ASSOCIATION)");
        int typeChoice = getIntInput("请选择关系类型（1或2）: ");
        String type = (typeChoice == 1) ? "DEPENDENCY" : "ASSOCIATION";
        int weight = getIntInput("请输入难度权重（1-10，值越小难度越低）: ");
        
        try {
            if (relationshipService.addRelationship(sourceId, targetId, type, weight)) {
                System.out.println("✓ 关系添加成功！");
            } else {
                System.out.println("✗ 关系添加失败（关系可能已存在）！");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("✗ 错误: " + e.getMessage());
        }
    }

    /**
     * 删除关系
     */
    private void deleteRelationship() {
        System.out.println("\n--- 删除关系 ---");
        String sourceId = getStringInput("请输入源知识点ID: ");
        String targetId = getStringInput("请输入目标知识点ID: ");
        
        if (relationshipService.removeRelationship(sourceId, targetId)) {
            System.out.println("✓ 关系删除成功！");
        } else {
            System.out.println("✗ 关系删除失败（关系不存在）！");
        }
    }

    /**
     * 相关知识点查询
     */
    private void queryRelatedPoints() {
        System.out.println("\n--- 相关知识点查询 ---");
        String id = getStringInput("请输入知识点ID或名称: ");
        
        KnowledgePoint point = pointService.getKnowledgePoint(id);
        if (point == null) {
            point = pointService.getKnowledgePointByName(id);
        }
        
        if (point == null) {
            System.out.println("✗ 知识点不存在！");
            return;
        }
        
        String pointId = point.getId();
        System.out.println("\n知识点: " + point.getName());
        
        // 直接依赖
        List<KnowledgePoint> dependencies = relationshipService.getDirectDependencies(pointId);
        System.out.println("\n直接依赖的知识点（" + dependencies.size() + "个）:");
        if (dependencies.isEmpty()) {
            System.out.println("  无");
        } else {
            for (KnowledgePoint dep : dependencies) {
                System.out.println("  - " + dep.getName());
            }
        }
        
        // 直接被依赖
        List<KnowledgePoint> dependents = relationshipService.getDirectDependents(pointId);
        System.out.println("\n直接被依赖的知识点（" + dependents.size() + "个）:");
        if (dependents.isEmpty()) {
            System.out.println("  无");
        } else {
            for (KnowledgePoint dep : dependents) {
                System.out.println("  - " + dep.getName());
            }
        }
        
        // 关联
        List<KnowledgePoint> associations = relationshipService.getAssociations(pointId);
        System.out.println("\n关联的知识点（" + associations.size() + "个）:");
        if (associations.isEmpty()) {
            System.out.println("  无");
        } else {
            for (KnowledgePoint assoc : associations) {
                System.out.println("  - " + assoc.getName());
            }
        }
    }

    /**
     * 核心知识点识别
     */
    private void identifyCorePoints() {
        System.out.println("\n--- 核心知识点识别（Top 5）---");
        List<CentralityAnalyzer.CoreKnowledgePoint> corePoints = 
            centralityAnalyzer.getTopCoreKnowledgePoints(5);
        
        if (corePoints.isEmpty()) {
            System.out.println("当前没有知识点！");
        } else {
            System.out.println("核心知识点排名（按度中心性从高到低）:");
            for (int i = 0; i < corePoints.size(); i++) {
                System.out.println((i + 1) + ". " + corePoints.get(i));
            }
        }
    }

    /**
     * 拓扑排序
     */
    private void performTopologicalSort() {
        System.out.println("\n--- 拓扑排序 ---");
        
        if (graph.hasCycle()) {
            System.out.println("✗ 图中存在环，无法进行拓扑排序！");
            return;
        }
        
        List<KnowledgePoint> sorted = topologicalSort.topologicalSort();
        
        if (sorted.isEmpty()) {
            System.out.println("✗ 拓扑排序失败！");
        } else {
            System.out.println("合法的学习顺序（共 " + sorted.size() + " 个知识点）:");
            for (int i = 0; i < sorted.size(); i++) {
                System.out.println((i + 1) + ". " + sorted.get(i).getName() + 
                    " (ID: " + sorted.get(i).getId() + ")");
            }
        }
    }

    /**
     * 路径推荐
     */
    private void recommendPath() {
        System.out.println("\n--- 路径推荐 ---");
        String startId = getStringInput("请输入已掌握的知识点ID或名称: ");
        String targetId = getStringInput("请输入目标知识点ID或名称: ");
        
        // 尝试通过ID或名称查找
        KnowledgePoint start = pointService.getKnowledgePoint(startId);
        if (start == null) {
            start = pointService.getKnowledgePointByName(startId);
        }
        
        KnowledgePoint target = pointService.getKnowledgePoint(targetId);
        if (target == null) {
            target = pointService.getKnowledgePointByName(targetId);
        }
        
        if (start == null || target == null) {
            System.out.println("✗ 起点或终点不存在！");
            return;
        }
        
        DijkstraPathFinder.PathResult result = pathFinder.findShortestPath(
            start.getId(), target.getId());
        
        if (result == null) {
            System.out.println("✗ 无法找到从 \"" + start.getName() + 
                "\" 到 \"" + target.getName() + "\" 的路径！");
        } else {
            System.out.println("\n推荐学习路径:");
            System.out.println("起点: " + start.getName());
            
            List<DijkstraPathFinder.PathStep> path = result.getPath();
            if (path.isEmpty()) {
                System.out.println("（起点和终点相同，无需学习路径）");
            } else {
                for (int i = 0; i < path.size(); i++) {
                    DijkstraPathFinder.PathStep step = path.get(i);
                    System.out.println("步骤 " + (i + 1) + ": " + step);
                }
                System.out.println("终点: " + target.getName());
            }
            
            System.out.println("\n总难度: " + result.getTotalDifficulty());
        }
    }

    /**
     * 数据管理菜单
     */
    private void manageData() {
        while (true) {
            System.out.println("\n========== 数据管理 ==========");
            System.out.println("1. 保存数据到文件");
            System.out.println("2. 从文件加载数据");
            System.out.println("3. 返回主菜单");
            System.out.println("==============================");
            
            int choice = getIntInput("请选择操作: ");
            
            switch (choice) {
                case 1:
                    if (DataPersistence.saveToFile(graph, DATA_FILE)) {
                        System.out.println("✓ 数据保存成功！文件: " + DATA_FILE);
                    } else {
                        System.out.println("✗ 数据保存失败！");
                    }
                    break;
                case 2:
                    KnowledgeGraph loadedGraph = DataPersistence.loadFromFile(DATA_FILE);
                    if (loadedGraph != null) {
                        this.graph = loadedGraph;
                        // 重新初始化服务
                        this.pointService = new KnowledgePointService(graph);
                        this.relationshipService = new RelationshipService(graph);
                        this.topologicalSort = new TopologicalSort(graph);
                        this.pathFinder = new DijkstraPathFinder(graph);
                        this.centralityAnalyzer = new CentralityAnalyzer(graph);
                        System.out.println("✓ 数据加载成功！");
                    } else {
                        System.out.println("✗ 数据加载失败（文件不存在或格式错误）！");
                    }
                    break;
                case 3:
                    return;
                default:
                    System.out.println("无效的选择！");
            }
        }
    }

    /**
     * 获取整数输入
     */
    private int getIntInput(String prompt) {
        System.out.print(prompt);
        try {
            int value = Integer.parseInt(scanner.nextLine().trim());
            return value;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * 获取字符串输入
     */
    private String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}

