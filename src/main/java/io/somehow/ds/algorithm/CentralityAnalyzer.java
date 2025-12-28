package io.somehow.ds.algorithm;

import io.somehow.ds.entity.KnowledgePoint;
import io.somehow.ds.graph.KnowledgeGraph;

import java.util.*;

/**
 * 度中心性分析器
 * 用于识别核心知识点（度中心性算法）
 */
public class CentralityAnalyzer {
    private KnowledgeGraph graph;

    /**
     * 构造函数
     * @param graph 知识图谱
     */
    public CentralityAnalyzer(KnowledgeGraph graph) {
        this.graph = graph;
    }

    /**
     * 核心知识点结果类
     */
    public static class CoreKnowledgePoint {
        private KnowledgePoint point;  // 知识点
        private int centrality;        // 中心性值（总边数）

        public CoreKnowledgePoint(KnowledgePoint point, int centrality) {
            this.point = point;
            this.centrality = centrality;
        }

        public KnowledgePoint getPoint() {
            return point;
        }

        public int getCentrality() {
            return centrality;
        }

        @Override
        public String toString() {
            return String.format("%s (中心性: %d)", point.getName(), centrality);
        }
    }

    /**
     * 获取Top N核心知识点
     * @param topN 返回前N个核心知识点
     * @return 核心知识点列表，按中心性从高到低排序
     */
    public List<CoreKnowledgePoint> getTopCoreKnowledgePoints(int topN) {
        List<CoreKnowledgePoint> corePoints = new ArrayList<>();
        
        // 计算每个知识点的度中心性（总边数：入边+出边）
        for (KnowledgePoint point : graph.getAllKnowledgePoints()) {
            int centrality = graph.getTotalDegree(point.getId());
            corePoints.add(new CoreKnowledgePoint(point, centrality));
        }
        
        // 按中心性从高到低排序
        corePoints.sort((a, b) -> Integer.compare(b.getCentrality(), a.getCentrality()));
        
        // 返回前N个
        int size = Math.min(topN, corePoints.size());
        return corePoints.subList(0, size);
    }

    /**
     * 获取所有知识点的中心性信息
     * @return 所有知识点的中心性列表
     */
    public List<CoreKnowledgePoint> getAllCentrality() {
        List<CoreKnowledgePoint> corePoints = new ArrayList<>();
        
        for (KnowledgePoint point : graph.getAllKnowledgePoints()) {
            int centrality = graph.getTotalDegree(point.getId());
            corePoints.add(new CoreKnowledgePoint(point, centrality));
        }
        
        // 按中心性从高到低排序
        corePoints.sort((a, b) -> Integer.compare(b.getCentrality(), a.getCentrality()));
        
        return corePoints;
    }
}


