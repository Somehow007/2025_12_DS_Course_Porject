package io.somehow.ds.graph;

import io.somehow.ds.entity.KnowledgePoint;
import io.somehow.ds.entity.Relationship;
import io.somehow.ds.entity.RelationshipType;

import java.util.*;

/**
 * 知识图谱类
 * 使用邻接表实现有向加权图，存储知识点及其关系
 */
public class KnowledgeGraph {

    /**
     * 存储所有知识点，key为知识点ID
     */
    private Map<String, KnowledgePoint> knowledgePoints;

    /**
     * 邻接表：存储每个知识点指向的其他知识点及其关系信息
     */
    private Map<String, List<Edge>> adjacencyList;

    /**
     * 反向邻接表：用于快速查找被依赖的知识点
     */
    private Map<String, List<Edge>> reverseAdjacencyList;

    /**
     * 边内部类，表示图中的一条边
     */
    public static class Edge {

        /**
         * 目标知识点ID
         */
        private String targetId;

        /**
         * 关系类型
         */
        private RelationshipType type;

        /**
         * 权重
         */
        private int weight;

        public Edge(String targetId, RelationshipType type, int weight) {
            this.targetId = targetId;
            this.type = type;
            this.weight = weight;
        }

        public String getTargetId() {
            return targetId;
        }

        public RelationshipType getType() {
            return type;
        }

        public int getWeight() {
            return weight;
        }
    }

    /**
     * 构造函数
     */
    public KnowledgeGraph() {
        this.knowledgePoints = new HashMap<>();
        this.adjacencyList = new HashMap<>();
        this.reverseAdjacencyList = new HashMap<>();
    }

    /**
     * 添加知识点
     *
     * @param knowledgePoint 知识点对象
     * @return 是否添加成功（如果 ID 已存在则返回 false）
     */
    public boolean addKnowledgePoint(KnowledgePoint knowledgePoint) {
        if (Objects.isNull(knowledgePoint) || Objects.isNull(knowledgePoint.getId())) {
            return false;
        }
        if (knowledgePoints.containsKey(knowledgePoint.getId())) {
            // ID已存在
            return false;
        }

        knowledgePoints.put(knowledgePoint.getId(), knowledgePoint);
        adjacencyList.put(knowledgePoint.getId(), new ArrayList<>());
        reverseAdjacencyList.put(knowledgePoint.getId(), new ArrayList<>());
        return true;
    }

    /**
     * 删除知识点
     *
     * @param id 知识点ID
     * @return 是否删除成功
     */
    public boolean removeKnowledgePoint(String id) {
        if (!knowledgePoints.containsKey(id)) {
            return false;
        }
        
        // 删除该知识点
        knowledgePoints.remove(id);
        
        // 删除所有以该知识点为起点的边
        adjacencyList.remove(id);
        
        // 删除所有以该知识点为终点的边
        reverseAdjacencyList.remove(id);
        
        // 从其他知识点的邻接表中删除指向该知识点的边
        for (List<Edge> edges : adjacencyList.values()) {
            edges.removeIf(edge -> edge.getTargetId().equals(id));
        }
        
        // 从其他知识点的反向邻接表中删除指向该知识点的边
        for (List<Edge> edges : reverseAdjacencyList.values()) {
            edges.removeIf(edge -> edge.getTargetId().equals(id));
        }
        
        return true;
    }

    /**
     * 添加关系
     *
     * @param relationship 关系对象
     * @return 是否添加成功
     */
    public boolean addRelationship(Relationship relationship) {
        if (Objects.isNull(relationship)) {
            return false;
        }

        String sourceId = relationship.getSourceId();
        String targetId = relationship.getTargetId();
        
        // 检查源和目标知识点是否存在
        if (!knowledgePoints.containsKey(sourceId) || !knowledgePoints.containsKey(targetId)) {
            return false;
        }
        
        // 检查关系是否已存在
        List<Edge> edges = adjacencyList.get(sourceId);
        for (Edge edge : edges) {
            if (edge.getTargetId().equals(targetId)) {
                return false; // 关系已存在
            }
        }
        
        // 添加边到邻接表
        edges.add(new Edge(targetId, relationship.getType(), relationship.getWeight()));
        
        // 添加边到反向邻接表
        reverseAdjacencyList.get(targetId).add(
            new Edge(sourceId, relationship.getType(), relationship.getWeight()));
        
        return true;
    }

    /**
     * 删除关系
     *
     * @param sourceId 源知识点ID
     * @param targetId 目标知识点ID
     * @return 是否删除成功
     */
    public boolean removeRelationship(String sourceId, String targetId) {
        if (!adjacencyList.containsKey(sourceId)) {
            return false;
        }
        
        List<Edge> edges = adjacencyList.get(sourceId);
        boolean removed = edges.removeIf(edge -> edge.getTargetId().equals(targetId));
        
        if (removed && reverseAdjacencyList.containsKey(targetId)) {
            reverseAdjacencyList.get(targetId).removeIf(edge -> edge.getTargetId().equals(sourceId));
        }
        
        return removed;
    }

    /**
     * 获取直接依赖的知识点（该知识点依赖的其他知识点）
     *
     * @param id 知识点ID
     * @return 直接依赖的知识点列表
     */
    public List<KnowledgePoint> getDirectDependencies(String id) {
        List<KnowledgePoint> dependencies = new ArrayList<>();
        if (!adjacencyList.containsKey(id)) {
            return dependencies;
        }
        
        List<Edge> edges = adjacencyList.get(id);
        for (Edge edge : edges) {
            if (edge.getType() == RelationshipType.DEPENDENCY) {
                KnowledgePoint point = knowledgePoints.get(edge.getTargetId());
                if (point != null) {
                    dependencies.add(point);
                }
            }
        }
        return dependencies;
    }

    /**
     * 获取直接被依赖的知识点（依赖该知识点的其他知识点）
     *
     * @param id 知识点ID
     * @return 直接被依赖的知识点列表
     */
    public List<KnowledgePoint> getDirectDependents(String id) {
        List<KnowledgePoint> dependents = new ArrayList<>();
        if (!reverseAdjacencyList.containsKey(id)) {
            return dependents;
        }
        
        List<Edge> edges = reverseAdjacencyList.get(id);
        for (Edge edge : edges) {
            if (edge.getType() == RelationshipType.DEPENDENCY) {
                KnowledgePoint point = knowledgePoints.get(edge.getTargetId());
                if (point != null) {
                    dependents.add(point);
                }
            }
        }
        return dependents;
    }

    /**
     * 获取关联的知识点
     *
     * @param id 知识点ID
     * @return 关联的知识点列表
     */
    public List<KnowledgePoint> getAssociations(String id) {
        List<KnowledgePoint> associations = new ArrayList<>();
        if (!adjacencyList.containsKey(id)) {
            return associations;
        }
        
        List<Edge> edges = adjacencyList.get(id);
        for (Edge edge : edges) {
            if (edge.getType() == RelationshipType.ASSOCIATION) {
                KnowledgePoint point = knowledgePoints.get(edge.getTargetId());
                if (point != null) {
                    associations.add(point);
                }
            }
        }
        
        // 同时查找反向关联
        if (reverseAdjacencyList.containsKey(id)) {
            List<Edge> reverseEdges = reverseAdjacencyList.get(id);
            for (Edge edge : reverseEdges) {
                if (edge.getType() == RelationshipType.ASSOCIATION) {
                    KnowledgePoint point = knowledgePoints.get(edge.getTargetId());
                    if (point != null && !associations.contains(point)) {
                        associations.add(point);
                    }
                }
            }
        }
        
        return associations;
    }

    /**
     * 获取所有知识点
     *
     * @return 所有知识点的集合
     */
    public Collection<KnowledgePoint> getAllKnowledgePoints() {
        return new ArrayList<>(knowledgePoints.values());
    }

    /**
     * 根据ID获取知识点
     *
     * @param id 知识点ID
     * @return 知识点对象，如果不存在则返回null
     */
    public KnowledgePoint getKnowledgePoint(String id) {
        return knowledgePoints.get(id);
    }

    /**
     * 获取邻接表（用于算法实现）
     *
     * @return 邻接表
     */
    public Map<String, List<Edge>> getAdjacencyList() {
        return adjacencyList;
    }

    /**
     * 获取反向邻接表（用于算法实现）
     *
     * @return 反向邻接表
     */
    public Map<String, List<Edge>> getReverseAdjacencyList() {
        return reverseAdjacencyList;
    }

    /**
     * 检测图中是否存在环
     * 使用DFS进行环检测
     *
     * @return 如果存在环返回true，否则返回false
     */
    public boolean hasCycle() {
        Set<String> visited = new HashSet<>();
        Set<String> recStack = new HashSet<>();
        
        for (String nodeId : knowledgePoints.keySet()) {
            if (hasCycleDFS(nodeId, visited, recStack)) {
                return true;
            }
        }
        return false;
    }

    /**
     * DFS辅助方法，用于检测环
     */
    private boolean hasCycleDFS(String nodeId, Set<String> visited, Set<String> recStack) {
        if (recStack.contains(nodeId)) {
            return true; // 发现环
        }
        if (visited.contains(nodeId)) {
            return false;
        }
        
        visited.add(nodeId);
        recStack.add(nodeId);
        
        List<Edge> edges = adjacencyList.get(nodeId);
        if (edges != null) {
            for (Edge edge : edges) {
                // 只考虑依赖关系，关联关系不形成依赖环
                if (edge.getType() == RelationshipType.DEPENDENCY) {
                    if (hasCycleDFS(edge.getTargetId(), visited, recStack)) {
                        return true;
                    }
                }
            }
        }
        
        recStack.remove(nodeId);
        return false;
    }

    /**
     * 获取环检测器（用于获取环的详细信息）
     *
     * @return CycleDetector实例
     */
    public CycleDetector getCycleDetector() {
        return new CycleDetector(this);
    }

    /**
     * 获取知识点的入度（只计算依赖关系）
     *
     * @param id 知识点ID
     * @return 入度
     */
    public int getInDegree(String id) {
        if (!reverseAdjacencyList.containsKey(id)) {
            return 0;
        }
        int count = 0;
        for (Edge edge : reverseAdjacencyList.get(id)) {
            if (edge.getType() == RelationshipType.DEPENDENCY) {
                count++;
            }
        }
        return count;
    }

    /**
     * 获取知识点的出度（只计算依赖关系）
     *
     * @param id 知识点ID
     * @return 出度
     */
    public int getOutDegree(String id) {
        if (!adjacencyList.containsKey(id)) {
            return 0;
        }
        int count = 0;
        for (Edge edge : adjacencyList.get(id)) {
            if (edge.getType() == RelationshipType.DEPENDENCY) {
                count++;
            }
        }
        return count;
    }

    /**
     * 获取知识点的总度数（入度+出度，包括所有关系类型）
     *
     * @param id 知识点ID
     * @return 总度数
     */
    public int getTotalDegree(String id) {
        int inDegree = reverseAdjacencyList.containsKey(id) ? 
            reverseAdjacencyList.get(id).size() : 0;
        int outDegree = adjacencyList.containsKey(id) ? 
            adjacencyList.get(id).size() : 0;
        return inDegree + outDegree;
    }
}


