package io.somehow.ds.service;

import io.somehow.ds.entity.Relationship;
import io.somehow.ds.entity.RelationshipType;
import io.somehow.ds.graph.KnowledgeGraph;

import java.util.List;

/**
 * 关系管理服务
 * 封装对KnowledgeGraph的关系操作，提供业务逻辑和验证
 */
public class RelationshipService {
    private KnowledgeGraph graph;

    /**
     * 构造函数
     *
     * @param graph 知识图谱
     */
    public RelationshipService(KnowledgeGraph graph) {
        this.graph = graph;
    }

    /**
     * 添加关系
     *
     * @param sourceId 源知识点ID
     * @param targetId 目标知识点ID
     * @param type 关系类型（"DEPENDENCY"或"ASSOCIATION"）
     * @param weight 难度权重（1-10）
     * @return 是否添加成功
     * @throws IllegalArgumentException 如果参数不合法
     */
    public boolean addRelationship(String sourceId, String targetId, String type, int weight) 
            throws IllegalArgumentException {
        // 参数验证
        if (sourceId == null || sourceId.trim().isEmpty()) {
            throw new IllegalArgumentException("源知识点ID不能为空");
        }
        if (targetId == null || targetId.trim().isEmpty()) {
            throw new IllegalArgumentException("目标知识点ID不能为空");
        }
        if (sourceId.equals(targetId)) {
            throw new IllegalArgumentException("源知识点和目标知识点不能相同");
        }
        if (weight < 1 || weight > 10) {
            throw new IllegalArgumentException("难度权重必须在1-10之间");
        }
        
        // 解析关系类型
        RelationshipType relationshipType;
        try {
            relationshipType = RelationshipType.valueOf(type.toUpperCase().trim());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("关系类型必须是DEPENDENCY或ASSOCIATION");
        }
        
        // 检查源和目标知识点是否存在
        if (graph.getKnowledgePoint(sourceId.trim()) == null) {
            throw new IllegalArgumentException("源知识点不存在: " + sourceId);
        }
        if (graph.getKnowledgePoint(targetId.trim()) == null) {
            throw new IllegalArgumentException("目标知识点不存在: " + targetId);
        }
        
        Relationship relationship = new Relationship(
            sourceId.trim(), 
            targetId.trim(), 
            relationshipType, 
            weight
        );
        
        return graph.addRelationship(relationship);
    }

    /**
     * 删除关系
     *
     * @param sourceId 源知识点ID
     * @param targetId 目标知识点ID
     * @return 是否删除成功
     */
    public boolean removeRelationship(String sourceId, String targetId) {
        if (sourceId == null || sourceId.trim().isEmpty()) {
            return false;
        }
        if (targetId == null || targetId.trim().isEmpty()) {
            return false;
        }
        return graph.removeRelationship(sourceId.trim(), targetId.trim());
    }

    /**
     * 获取直接依赖的知识点
     *
     * @param id 知识点ID
     * @return 直接依赖的知识点列表
     */
    public List<io.somehow.ds.entity.KnowledgePoint> getDirectDependencies(String id) {
        if (id == null || id.trim().isEmpty()) {
            return new java.util.ArrayList<>();
        }
        return graph.getDirectDependencies(id.trim());
    }

    /**
     * 获取直接被依赖的知识点
     *
     * @param id 知识点ID
     * @return 直接被依赖的知识点列表
     */
    public List<io.somehow.ds.entity.KnowledgePoint> getDirectDependents(String id) {
        if (id == null || id.trim().isEmpty()) {
            return new java.util.ArrayList<>();
        }
        return graph.getDirectDependents(id.trim());
    }

    /**
     * 获取关联的知识点
     *
     * @param id 知识点ID
     * @return 关联的知识点列表
     */
    public List<io.somehow.ds.entity.KnowledgePoint> getAssociations(String id) {
        if (id == null || id.trim().isEmpty()) {
            return new java.util.ArrayList<>();
        }
        return graph.getAssociations(id.trim());
    }
}


