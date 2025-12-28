package io.somehow.ds.algorithm;

import io.somehow.ds.entity.KnowledgePoint;
import io.somehow.ds.graph.KnowledgeGraph;

import java.util.*;

/**
 * Dijkstra路径查找算法
 * 用于查找从起点到终点的最小总难度路径
 */
public class DijkstraPathFinder {
    private KnowledgeGraph graph;

    /**
     * 构造函数
     * @param graph 知识图谱
     */
    public DijkstraPathFinder(KnowledgeGraph graph) {
        this.graph = graph;
    }

    /**
     * 路径结果类
     * 包含路径详情和总难度
     */
    public static class PathResult {
        private List<PathStep> path;  // 路径步骤列表
        private int totalDifficulty;   // 总难度

        public PathResult(List<PathStep> path, int totalDifficulty) {
            this.path = path;
            this.totalDifficulty = totalDifficulty;
        }

        public List<PathStep> getPath() {
            return path;
        }

        public int getTotalDifficulty() {
            return totalDifficulty;
        }
    }

    /**
     * 路径步骤类
     * 表示路径中的一步
     */
    public static class PathStep {
        private KnowledgePoint from;      // 起始知识点
        private KnowledgePoint to;        // 目标知识点
        private int weight;               // 这一步的难度权重

        public PathStep(KnowledgePoint from, KnowledgePoint to, int weight) {
            this.from = from;
            this.to = to;
            this.weight = weight;
        }

        public KnowledgePoint getFrom() {
            return from;
        }

        public KnowledgePoint getTo() {
            return to;
        }

        public int getWeight() {
            return weight;
        }

        @Override
        public String toString() {
            return String.format("%s -> %s (难度: %d)", 
                    from.getName(), to.getName(), weight);
        }
    }

    /**
     * 查找从起点到终点的最短路径（最小总难度）
     * @param startId 起始知识点ID
     * @param targetId 目标知识点ID
     * @return 路径结果，如果路径不存在则返回null
     */
    public PathResult findShortestPath(String startId, String targetId) {
        // 检查起点和终点是否存在
        KnowledgePoint start = graph.getKnowledgePoint(startId);
        KnowledgePoint target = graph.getKnowledgePoint(targetId);
        if (start == null || target == null) {
            return null;
        }

        // 如果起点和终点相同
        if (startId.equals(targetId)) {
            List<PathStep> path = new ArrayList<>();
            return new PathResult(path, 0);
        }

        // Dijkstra算法
        Map<String, Integer> distances = new HashMap<>();  // 最短距离
        Map<String, String> previous = new HashMap<>();   // 前驱节点
        Map<String, Integer> edgeWeights = new HashMap<>(); // 存储边的权重信息
        Set<String> visited = new HashSet<>();
        PriorityQueue<String> queue = new PriorityQueue<>(
            Comparator.comparingInt(node -> distances.getOrDefault(node, Integer.MAX_VALUE))
        );

        // 初始化距离
        for (KnowledgePoint point : graph.getAllKnowledgePoints()) {
            distances.put(point.getId(), Integer.MAX_VALUE);
        }
        distances.put(startId, 0);
        queue.offer(startId);

        while (!queue.isEmpty()) {
            String currentId = queue.poll();
            
            if (visited.contains(currentId)) {
                continue;
            }
            visited.add(currentId);

            // 如果到达目标节点
            if (currentId.equals(targetId)) {
                break;
            }

            // 遍历当前节点的所有邻接节点（考虑所有关系类型：依赖和关联）
            List<KnowledgeGraph.Edge> edges = graph.getAdjacencyList().get(currentId);
            if (edges != null) {
                for (KnowledgeGraph.Edge edge : edges) {
                    String neighborId = edge.getTargetId();
                    if (visited.contains(neighborId)) {
                        continue;
                    }

                    // 考虑所有关系类型（DEPENDENCY和ASSOCIATION）进行路径查找
                    int newDistance = distances.get(currentId) + edge.getWeight();
                    if (newDistance < distances.get(neighborId)) {
                        distances.put(neighborId, newDistance);
                        previous.put(neighborId, currentId);
                        // 存储边的权重信息，用于后续构建路径
                        edgeWeights.put(neighborId + "_from_" + currentId, edge.getWeight());
                        queue.offer(neighborId);
                    }
                }
            }
        }

        // 如果目标节点不可达
        if (distances.get(targetId) == Integer.MAX_VALUE) {
            return null;
        }

        // 构建路径
        List<PathStep> path = new ArrayList<>();
        List<String> pathIds = new ArrayList<>();
        String current = targetId;
        
        // 从终点回溯到起点
        while (current != null) {
            pathIds.add(0, current); // 插入到列表开头
            current = previous.get(current);
        }

        // 构建路径步骤
        for (int i = 0; i < pathIds.size() - 1; i++) {
            String fromId = pathIds.get(i);
            String toId = pathIds.get(i + 1);
            KnowledgePoint fromPoint = graph.getKnowledgePoint(fromId);
            KnowledgePoint toPoint = graph.getKnowledgePoint(toId);
            
            // 查找边的权重
            int weight = 0;
            List<KnowledgeGraph.Edge> edges = graph.getAdjacencyList().get(fromId);
            if (edges != null) {
                for (KnowledgeGraph.Edge edge : edges) {
                    if (edge.getTargetId().equals(toId)) {
                        weight = edge.getWeight();
                        break;
                    }
                }
            }
            
            path.add(new PathStep(fromPoint, toPoint, weight));
        }

        return new PathResult(path, distances.get(targetId));
    }

    /**
     * 获取从指定节点可达的所有节点（使用BFS，考虑所有关系类型）
     * @param nodeId 起始节点ID
     * @return 可达节点集合
     */
    public Set<String> getReachableNodes(String nodeId) {
        Set<String> reachable = new HashSet<>();
        Queue<String> queue = new LinkedList<>();
        queue.offer(nodeId);
        reachable.add(nodeId);
        
        while (!queue.isEmpty()) {
            String current = queue.poll();
            List<KnowledgeGraph.Edge> edges = graph.getAdjacencyList().get(current);
            if (edges != null) {
                for (KnowledgeGraph.Edge edge : edges) {
                    String targetId = edge.getTargetId();
                    if (!reachable.contains(targetId)) {
                        reachable.add(targetId);
                        queue.offer(targetId);
                    }
                }
            }
        }
        return reachable;
    }

    /**
     * 获取能到达指定节点的所有节点（反向BFS，考虑所有关系类型）
     * @param nodeId 目标节点ID
     * @return 能到达该节点的节点集合
     */
    public Set<String> getReverseReachableNodes(String nodeId) {
        Set<String> reverseReachable = new HashSet<>();
        Queue<String> queue = new LinkedList<>();
        queue.offer(nodeId);
        reverseReachable.add(nodeId);
        
        // 使用反向邻接表进行反向BFS
        Map<String, List<KnowledgeGraph.Edge>> reverseAdjList = graph.getReverseAdjacencyList();
        
        while (!queue.isEmpty()) {
            String current = queue.poll();
            List<KnowledgeGraph.Edge> reverseEdges = reverseAdjList.get(current);
            if (reverseEdges != null) {
                for (KnowledgeGraph.Edge edge : reverseEdges) {
                    // 在反向邻接表中，edge.getTargetId()实际上是源节点（指向current的节点）
                    String sourceId = edge.getTargetId();
                    if (!reverseReachable.contains(sourceId)) {
                        reverseReachable.add(sourceId);
                        queue.offer(sourceId);
                    }
                }
            }
        }
        return reverseReachable;
    }

    /**
     * 通过中间节点查找路径
     * @param startId 起点ID
     * @param targetId 终点ID
     * @return 路径结果，如果找不到则返回null
     */
    public PathResult findPathWithIntermediateNodes(String startId, String targetId) {
        // 1. 找起点可达节点
        Set<String> reachableFromStart = getReachableNodes(startId);
        
        // 2. 找能到达终点的节点
        Set<String> canReachTarget = getReverseReachableNodes(targetId);
        
        // 3. 找交集（这些是可能的中间节点）
        Set<String> intermediateNodes = new HashSet<>(reachableFromStart);
        intermediateNodes.retainAll(canReachTarget);
        
        // 移除起点和终点
        intermediateNodes.remove(startId);
        intermediateNodes.remove(targetId);
        
        if (intermediateNodes.isEmpty()) {
            return null; // 没有中间节点
        }
        
        // 4. 对每个中间节点，计算路径并选择最优
        PathResult bestPath = null;
        int minDifficulty = Integer.MAX_VALUE;
        
        for (String intermediate : intermediateNodes) {
            PathResult path1 = findShortestPath(startId, intermediate);
            PathResult path2 = findShortestPath(intermediate, targetId);
            
            if (path1 != null && path2 != null) {
                int totalDifficulty = path1.getTotalDifficulty() + path2.getTotalDifficulty();
                if (totalDifficulty < minDifficulty) {
                    minDifficulty = totalDifficulty;
                    // 合并路径
                    List<PathStep> combinedPath = new ArrayList<>(path1.getPath());
                    combinedPath.addAll(path2.getPath());
                    bestPath = new PathResult(combinedPath, totalDifficulty);
                }
            }
        }
        
        return bestPath;
    }

    /**
     * 学习建议结果类
     */
    public static class LearningSuggestion {
        private List<KnowledgePoint> suggestedPoints;  // 建议学习的知识点
        private String reason;                        // 为什么提供建议

        public LearningSuggestion(List<KnowledgePoint> suggestedPoints, String reason) {
            this.suggestedPoints = suggestedPoints;
            this.reason = reason;
        }

        public List<KnowledgePoint> getSuggestedPoints() {
            return suggestedPoints;
        }

        public String getReason() {
            return reason;
        }
    }

    /**
     * 生成学习建议（优先使用拓扑排序，失败时使用备选方案）
     * @param startId 起点ID
     * @param targetId 终点ID
     * @return 学习建议
     */
    public LearningSuggestion generateLearningSuggestion(String startId, String targetId) {
        KnowledgePoint start = graph.getKnowledgePoint(startId);
        KnowledgePoint target = graph.getKnowledgePoint(targetId);
        
        if (start == null || target == null) {
            return new LearningSuggestion(new ArrayList<>(), "起点或终点不存在");
        }
        
        // 优先尝试使用拓扑排序
        io.somehow.ds.algorithm.TopologicalSort topoSort = new io.somehow.ds.algorithm.TopologicalSort(graph);
        List<KnowledgePoint> sorted = topoSort.topologicalSort();
        
        if (!sorted.isEmpty()) {
            // 拓扑排序成功，使用原有逻辑
            // 找到起点和终点在排序中的位置
            int startIndex = -1;
            int targetIndex = -1;
            for (int i = 0; i < sorted.size(); i++) {
                if (sorted.get(i).getId().equals(startId)) {
                    startIndex = i;
                }
                if (sorted.get(i).getId().equals(targetId)) {
                    targetIndex = i;
                }
            }
            
            if (startIndex != -1 && targetIndex != -1) {
                // 提取从起点到终点之间的知识点
                List<KnowledgePoint> suggested = new ArrayList<>();
                if (startIndex <= targetIndex) {
                    suggested = new ArrayList<>(sorted.subList(startIndex, targetIndex + 1));
                    // 移除起点（因为已经掌握）
                    if (!suggested.isEmpty() && suggested.get(0).getId().equals(startId)) {
                        suggested.remove(0);
                    }
                } else {
                    // 如果起点在终点之后，说明需要先学一些前置知识
                    suggested = new ArrayList<>(sorted.subList(0, targetIndex + 1));
                }
                
                // 按难度排序（在保持依赖关系的前提下）
                suggested.sort((a, b) -> {
                    int diff = Integer.compare(a.getDifficulty(), b.getDifficulty());
                    if (diff != 0) return diff;
                    return a.getName().compareTo(b.getName());
                });
                
                String reason = String.format(
                    "起点 \"%s\" 和终点 \"%s\" 之间没有直接或间接的连接路径。\n" +
                    "建议按照以下顺序学习相关知识点（已按难度排序）：",
                    start.getName(), target.getName());
                
                return new LearningSuggestion(suggested, reason);
            }
        }
        
        // 拓扑排序失败或起点/终点不在排序中，使用备选方案
        return generateFallbackSuggestion(startId, targetId, start, target);
    }

    /**
     * 生成备选学习建议（不依赖拓扑排序）
     * 基于图的遍历找到相关知识点
     * @param startId 起点ID
     * @param targetId 终点ID
     * @param start 起点知识点
     * @param target 终点知识点
     * @return 学习建议
     */
    private LearningSuggestion generateFallbackSuggestion(String startId, String targetId, 
            KnowledgePoint start, KnowledgePoint target) {
        // 找到起点可达的所有节点
        Set<String> reachableFromStart = getReachableNodes(startId);
        
        // 找到能到达终点的所有节点
        Set<String> canReachTarget = getReverseReachableNodes(targetId);
        
        // 找交集：这些节点既可以从起点到达，又能到达终点（可能的中间节点）
        Set<String> intermediateNodes = new HashSet<>(reachableFromStart);
        intermediateNodes.retainAll(canReachTarget);
        
        // 移除起点和终点
        intermediateNodes.remove(startId);
        intermediateNodes.remove(targetId);
        
        // 转换为知识点列表
        List<KnowledgePoint> suggested = new ArrayList<>();
        for (String nodeId : intermediateNodes) {
            KnowledgePoint point = graph.getKnowledgePoint(nodeId);
            if (point != null) {
                suggested.add(point);
            }
        }
        
        // 如果交集为空，使用并集（所有相关节点）
        if (suggested.isEmpty()) {
            // 合并起点可达节点和能到达终点的节点
            Set<String> allRelevant = new HashSet<>(reachableFromStart);
            allRelevant.addAll(canReachTarget);
            allRelevant.remove(startId);
            allRelevant.remove(targetId);
            
            for (String nodeId : allRelevant) {
                KnowledgePoint point = graph.getKnowledgePoint(nodeId);
                if (point != null) {
                    suggested.add(point);
                }
            }
        }
        
        // 如果仍然为空，提供所有知识点（按难度排序）
        if (suggested.isEmpty()) {
            suggested = new ArrayList<>(graph.getAllKnowledgePoints());
            suggested.removeIf(p -> p.getId().equals(startId) || p.getId().equals(targetId));
        }
        
        // 按难度排序
        suggested.sort((a, b) -> {
            int diff = Integer.compare(a.getDifficulty(), b.getDifficulty());
            if (diff != 0) return diff;
            return a.getName().compareTo(b.getName());
        });
        
        // 限制建议数量，避免过多
        if (suggested.size() > 10) {
            suggested = suggested.subList(0, 10);
        }
        
        String reason = String.format(
            "起点 \"%s\" 和终点 \"%s\" 之间没有直接或间接的连接路径。\n" +
            "（注意：图中可能存在循环依赖，无法进行拓扑排序）\n" +
            "建议学习以下相关知识点（已按难度排序）：",
            start.getName(), target.getName());
        
        return new LearningSuggestion(suggested, reason);
    }

    /**
     * 改进的路径查找方法：优先直接路径，其次中间节点路径，最后学习建议
     * @param startId 起点ID
     * @param targetId 终点ID
     * @return 路径结果或学习建议
     */
    public Object findPathOrSuggestion(String startId, String targetId) {
        // 1. 尝试直接路径
        PathResult directPath = findShortestPath(startId, targetId);
        if (directPath != null) {
            return directPath;
        }
        
        // 2. 尝试通过中间节点的路径
        PathResult intermediatePath = findPathWithIntermediateNodes(startId, targetId);
        if (intermediatePath != null) {
            return intermediatePath;
        }
        
        // 3. 提供学习建议
        return generateLearningSuggestion(startId, targetId);
    }
}

