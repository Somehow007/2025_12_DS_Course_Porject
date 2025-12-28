package io.somehow.ds.graph;

import io.somehow.ds.entity.RelationshipType;

import java.util.*;

/**
 * 环检测器
 * 用于检测图中是否存在环，并提供环的详细信息
 */
public class CycleDetector {

    private KnowledgeGraph graph;

    public CycleDetector(KnowledgeGraph graph) {
        this.graph = graph;
    }

    /**
     * 检测是否存在环
     *
     * @return 如果存在环返回true，否则返回false
     */
    public boolean hasCycle() {
        Set<String> visited = new HashSet<>();
        Set<String> recStack = new HashSet<>();
        
        for (var point : graph.getAllKnowledgePoints()) {
            String nodeId = point.getId();
            if (hasCycleDFS(nodeId, visited, recStack, new ArrayList<>())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 获取环的路径信息
     *
     * @return 环的路径列表，如果不存在环则返回空列表
     */
    public List<String> getCyclePath() {
        Set<String> visited = new HashSet<>();
        Set<String> recStack = new HashSet<>();
        List<String> path = new ArrayList<>();
        
        for (var point : graph.getAllKnowledgePoints()) {
            String nodeId = point.getId();
            path.clear();
            if (hasCycleDFS(nodeId, visited, recStack, path)) {
                return path;
            }
        }
        return new ArrayList<>();
    }

    /**
     * DFS辅助方法，用于检测环
     */
    private boolean hasCycleDFS(String nodeId, Set<String> visited, Set<String> recStack, List<String> path) {
        if (recStack.contains(nodeId)) {
            // 发现环，构建环的路径
            int startIndex = path.indexOf(nodeId);
            if (startIndex >= 0) {
                path.add(nodeId); // 添加回到起点的节点
                // 只保留环的部分
                List<String> cycle = new ArrayList<>(path.subList(startIndex, path.size()));
                path.clear();
                path.addAll(cycle);
            }
            return true; // 发现环
        }
        if (visited.contains(nodeId)) {
            return false;
        }
        
        visited.add(nodeId);
        recStack.add(nodeId);
        path.add(nodeId);
        
        List<KnowledgeGraph.Edge> edges = graph.getAdjacencyList().get(nodeId);
        if (edges != null) {
            for (KnowledgeGraph.Edge edge : edges) {
                // 只考虑依赖关系，关联关系不形成依赖环
                if (edge.getType() == RelationshipType.DEPENDENCY) {
                    if (hasCycleDFS(edge.getTargetId(), visited, recStack, path)) {
                        return true;
                    }
                }
            }
        }
        
        recStack.remove(nodeId);
        path.remove(path.size() - 1);
        return false;
    }

    /**
     * 获取环的详细信息（包含知识点名称）
     *
     * @return 环的详细信息字符串
     */
    public String getCycleInfo() {
        List<String> cyclePath = getCyclePath();
        if (cyclePath.isEmpty()) {
            return "图中不存在环";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("检测到循环依赖！环的路径：\n");
        for (int i = 0; i < cyclePath.size(); i++) {
            String nodeId = cyclePath.get(i);
            var point = graph.getKnowledgePoint(nodeId);
            if (point != null) {
                sb.append(String.format("%d. %s (ID: %s)", i + 1, point.getName(), nodeId));
            } else {
                sb.append(String.format("%d. %s", i + 1, nodeId));
            }
            if (i < cyclePath.size() - 1) {
                sb.append(" -> ");
            }
            if ((i + 1) % 3 == 0) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }
}

