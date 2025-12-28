package io.somehow.ds.algorithm;

import io.somehow.ds.entity.KnowledgePoint;
import io.somehow.ds.graph.KnowledgeGraph;

import java.util.*;

/**
 * 拓扑排序算法
 * 用于生成合法的学习顺序，确保先学前置知识点，再学后继知识点
 */
public class TopologicalSort {
    private KnowledgeGraph graph;

    /**
     * 构造函数
     * @param graph 知识图谱
     */
    public TopologicalSort(KnowledgeGraph graph) {
        this.graph = graph;
    }

    /**
     * 执行拓扑排序
     * 使用Kahn算法实现
     * @return 拓扑排序后的知识点列表，如果存在环则返回空列表
     */
    public List<KnowledgePoint> topologicalSort() {
        List<KnowledgePoint> result = new ArrayList<>();
        
        // 如果图中存在环，无法进行拓扑排序
        if (graph.hasCycle()) {
            return result; // 返回空列表表示无法排序
        }
        
        // 计算每个知识点的入度（只考虑依赖关系）
        Map<String, Integer> inDegree = new HashMap<>();
        Queue<String> queue = new LinkedList<>();
        
        // 初始化入度
        for (KnowledgePoint point : graph.getAllKnowledgePoints()) {
            int degree = graph.getInDegree(point.getId());
            inDegree.put(point.getId(), degree);
            if (degree == 0) {
                queue.offer(point.getId()); // 入度为0的节点入队
            }
        }
        
        // Kahn算法主循环
        while (!queue.isEmpty()) {
            String currentId = queue.poll();
            KnowledgePoint current = graph.getKnowledgePoint(currentId);
            if (current != null) {
                result.add(current);
            }
            
            // 遍历当前节点的所有出边（只考虑依赖关系）
            List<io.somehow.ds.graph.KnowledgeGraph.Edge> edges = graph.getAdjacencyList().get(currentId);
            if (edges != null) {
                for (io.somehow.ds.graph.KnowledgeGraph.Edge edge : edges) {
                    if (edge.getType() == io.somehow.ds.entity.RelationshipType.DEPENDENCY) {
                        String targetId = edge.getTargetId();
                        int newDegree = inDegree.get(targetId) - 1;
                        inDegree.put(targetId, newDegree);
                        if (newDegree == 0) {
                            queue.offer(targetId);
                        }
                    }
                }
            }
        }
        
        // 如果结果数量小于节点总数，说明存在环或某些节点未被处理
        // 添加剩余的孤立节点（没有依赖关系的节点）
        Set<String> processed = new HashSet<>();
        for (KnowledgePoint point : result) {
            processed.add(point.getId());
        }
        
        // 添加所有未处理的节点（这些节点可能是孤立的，或者因为环检测失败而未处理）
        for (KnowledgePoint point : graph.getAllKnowledgePoints()) {
            if (!processed.contains(point.getId())) {
                result.add(point);
            }
        }
        
        // 如果结果数量仍然小于节点总数，说明存在严重问题
        if (result.size() < graph.getAllKnowledgePoints().size()) {
            return new ArrayList<>(); // 返回空列表
        }
        
        return result;
    }

    /**
     * 从指定起点到目标点的拓扑排序路径
     * @param startId 起始知识点ID
     * @param targetId 目标知识点ID
     * @return 从起点到终点的拓扑排序路径，如果路径不存在或存在环则返回空列表
     */
    public List<KnowledgePoint> topologicalPath(String startId, String targetId) {
        // 先进行完整的拓扑排序
        List<KnowledgePoint> fullSort = topologicalSort();
        if (fullSort.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 找到起点和终点在排序中的位置
        int startIndex = -1;
        int targetIndex = -1;
        for (int i = 0; i < fullSort.size(); i++) {
            if (fullSort.get(i).getId().equals(startId)) {
                startIndex = i;
            }
            if (fullSort.get(i).getId().equals(targetId)) {
                targetIndex = i;
            }
        }
        
        // 如果起点或终点不在图中，返回空列表
        if (startIndex == -1 || targetIndex == -1) {
            return new ArrayList<>();
        }
        
        // 如果起点在终点之后，说明无法从起点到达终点（违反依赖关系）
        if (startIndex > targetIndex) {
            return new ArrayList<>();
        }
        
        // 返回从起点到终点的子路径
        return fullSort.subList(startIndex, targetIndex + 1);
    }
}


