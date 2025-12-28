package io.somehow.ds.service;

import io.somehow.ds.entity.KnowledgePoint;
import io.somehow.ds.graph.KnowledgeGraph;

import java.util.Collection;

/**
 * 知识点管理服务
 * 封装对KnowledgeGraph的知识点操作，提供业务逻辑和验证
 */
public class KnowledgePointService {
    private KnowledgeGraph graph;

    /**
     * 构造函数
     *
     * @param graph 知识图谱
     */
    public KnowledgePointService(KnowledgeGraph graph) {
        this.graph = graph;
    }

    /**
     * 添加知识点
     *
     * @param id 知识点ID
     * @param name 知识点名称
     * @param description 知识点描述
     * @param difficulty 难度等级（1-5）
     * @return 是否添加成功
     * @throws IllegalArgumentException 如果参数不合法
     */
    public boolean addKnowledgePoint(String id, String name, String description, int difficulty) 
            throws IllegalArgumentException {
        // 参数验证
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("知识点ID不能为空");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("知识点名称不能为空");
        }
        if (difficulty < 1 || difficulty > 5) {
            throw new IllegalArgumentException("难度等级必须在1-5之间");
        }
        
        // 检查ID是否已存在
        if (graph.getKnowledgePoint(id) != null) {
            throw new IllegalArgumentException("知识点ID已存在: " + id);
        }
        
        KnowledgePoint point = new KnowledgePoint(id.trim(), name.trim(), 
                description != null ? description.trim() : "", difficulty);
        return graph.addKnowledgePoint(point);
    }

    /**
     * 删除知识点
     *
     * @param id 知识点ID
     * @return 是否删除成功
     */
    public boolean removeKnowledgePoint(String id) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        return graph.removeKnowledgePoint(id.trim());
    }

    /**
     * 修改知识点
     *
     * @param id 知识点ID
     * @param name 新名称（可为null，表示不修改）
     * @param description 新描述（可为null，表示不修改）
     * @param difficulty 新难度（-1表示不修改）
     * @return 是否修改成功
     * @throws IllegalArgumentException 如果参数不合法
     */
    public boolean updateKnowledgePoint(String id, String name, String description, int difficulty) 
            throws IllegalArgumentException {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("知识点ID不能为空");
        }
        
        KnowledgePoint point = graph.getKnowledgePoint(id.trim());
        if (point == null) {
            throw new IllegalArgumentException("知识点不存在: " + id);
        }
        
        // 验证难度
        if (difficulty != -1 && (difficulty < 1 || difficulty > 5)) {
            throw new IllegalArgumentException("难度等级必须在1-5之间");
        }
        
        // 更新字段
        if (name != null && !name.trim().isEmpty()) {
            point.setName(name.trim());
        }
        if (description != null) {
            point.setDescription(description.trim());
        }
        if (difficulty != -1) {
            point.setDifficulty(difficulty);
        }
        
        return true;
    }

    /**
     * 查询知识点
     *
     * @param id 知识点ID
     * @return 知识点对象，如果不存在则返回null
     */
    public KnowledgePoint getKnowledgePoint(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        return graph.getKnowledgePoint(id.trim());
    }

    /**
     * 根据名称查询知识点
     *
     * @param name 知识点名称
     * @return 知识点对象，如果不存在则返回null
     */
    public KnowledgePoint getKnowledgePointByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        
        Collection<KnowledgePoint> points = graph.getAllKnowledgePoints();
        for (KnowledgePoint point : points) {
            if (point.getName().equals(name.trim())) {
                return point;
            }
        }
        return null;
    }

    /**
     * 获取所有知识点
     *
     * @return 所有知识点的集合
     */
    public Collection<KnowledgePoint> getAllKnowledgePoints() {
        return graph.getAllKnowledgePoints();
    }

    /**
     * 检查知识点是否存在
     *
     * @param id 知识点ID
     * @return 如果存在返回true，否则返回false
     */
    public boolean exists(String id) {
        return graph.getKnowledgePoint(id) != null;
    }
}


