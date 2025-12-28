package io.somehow.ds.persistence;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.somehow.ds.entity.KnowledgePoint;
import io.somehow.ds.entity.Relationship;
import io.somehow.ds.entity.RelationshipType;
import io.somehow.ds.graph.KnowledgeGraph;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * 数据持久化类
 * 使用JSON格式保存和加载知识图谱数据
 */
public class DataPersistence {
    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    /**
     * 数据模型类，用于JSON序列化
     */
    private static class GraphData {

        private List<KnowledgePointData> knowledgePoints;
        private List<RelationshipData> relationships;

        public GraphData() {
            this.knowledgePoints = new ArrayList<>();
            this.relationships = new ArrayList<>();
        }

        public List<KnowledgePointData> getKnowledgePoints() {
            return knowledgePoints;
        }

        public void setKnowledgePoints(List<KnowledgePointData> knowledgePoints) {
            this.knowledgePoints = knowledgePoints;
        }

        public List<RelationshipData> getRelationships() {
            return relationships;
        }

        public void setRelationships(List<RelationshipData> relationships) {
            this.relationships = relationships;
        }
    }

    /**
     * 知识点数据模型
     */
    private static class KnowledgePointData {

        private String id;
        private String name;
        private String description;
        private int difficulty;

        public KnowledgePointData() {}

        public KnowledgePointData(KnowledgePoint point) {
            this.id = point.getId();
            this.name = point.getName();
            this.description = point.getDescription();
            this.difficulty = point.getDifficulty();
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public int getDifficulty() { return difficulty; }
        public void setDifficulty(int difficulty) { this.difficulty = difficulty; }
    }

    /**
     * 关系数据模型
     */
    private static class RelationshipData {
        private String sourceId;
        private String targetId;
        private String type;
        private int weight;

        public RelationshipData() {}

        public RelationshipData(Relationship rel) {
            this.sourceId = rel.getSourceId();
            this.targetId = rel.getTargetId();
            this.type = rel.getType().name();
            this.weight = rel.getWeight();
        }

        public String getSourceId() { return sourceId; }
        public void setSourceId(String sourceId) { this.sourceId = sourceId; }
        public String getTargetId() { return targetId; }
        public void setTargetId(String targetId) { this.targetId = targetId; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public int getWeight() { return weight; }
        public void setWeight(int weight) { this.weight = weight; }
    }

    /**
     * 保存知识图谱到文件
     *
     * @param graph 知识图谱
     * @param filePath 文件路径
     * @return 是否保存成功
     */
    public static boolean saveToFile(KnowledgeGraph graph, String filePath) {
        try {
            GraphData data = new GraphData();
            
            // 转换知识点
            Collection<KnowledgePoint> points = graph.getAllKnowledgePoints();
            for (KnowledgePoint point : points) {
                data.getKnowledgePoints().add(new KnowledgePointData(point));
            }
            
            // 转换关系
            // 遍历所有知识点的邻接表来获取所有关系
            for (KnowledgePoint point : points) {
                String sourceId = point.getId();
                List<KnowledgeGraph.Edge> edges = graph.getAdjacencyList().get(sourceId);
                if (edges != null) {
                    for (KnowledgeGraph.Edge edge : edges) {
                        RelationshipData relData = new RelationshipData();
                        relData.setSourceId(sourceId);
                        relData.setTargetId(edge.getTargetId());
                        relData.setType(edge.getType().name());
                        relData.setWeight(edge.getWeight());
                        data.getRelationships().add(relData);
                    }
                }
            }
            
            // 写入JSON文件
            try (Writer writer = new OutputStreamWriter(
                    new FileOutputStream(filePath), StandardCharsets.UTF_8)) {
                gson.toJson(data, writer);
            }
            
            return true;
        } catch (IOException e) {
            System.err.println("保存文件失败: " + e.getMessage());
            return false;
        }
    }

    /**
     * 从文件加载知识图谱
     *
     * @param filePath 文件路径
     * @return 知识图谱对象，如果加载失败则返回null
     */
    public static KnowledgeGraph loadFromFile(String filePath) {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                return null;
            }
            
            // 读取JSON文件
            String json;
            try (Reader reader = new InputStreamReader(
                    new FileInputStream(file), StandardCharsets.UTF_8)) {
                StringBuilder sb = new StringBuilder();
                char[] buffer = new char[1024];
                int len;
                while ((len = reader.read(buffer)) != -1) {
                    sb.append(buffer, 0, len);
                }
                json = sb.toString();
            }
            
            // 解析JSON
            GraphData data = gson.fromJson(json, GraphData.class);
            if (data == null) {
                return null;
            }
            
            // 构建知识图谱
            KnowledgeGraph graph = new KnowledgeGraph();
            
            // 添加知识点
            if (data.getKnowledgePoints() != null) {
                for (KnowledgePointData pointData : data.getKnowledgePoints()) {
                    KnowledgePoint point = new KnowledgePoint(
                        pointData.getId(),
                        pointData.getName(),
                        pointData.getDescription(),
                        pointData.getDifficulty()
                    );
                    graph.addKnowledgePoint(point);
                }
            }
            
            // 添加关系
            int relationshipCount = 0;
            int failedCount = 0;
            if (data.getRelationships() != null) {
                for (RelationshipData relData : data.getRelationships()) {
                    try {
                        RelationshipType type = RelationshipType.valueOf(relData.getType());
                        Relationship rel = new Relationship(
                            relData.getSourceId(),
                            relData.getTargetId(),
                            type,
                            relData.getWeight()
                        );
                        if (graph.addRelationship(rel)) {
                            relationshipCount++;
                        } else {
                            failedCount++;
                            System.err.println("警告：关系添加失败 " + relData.getSourceId() + " -> " + relData.getTargetId() + "（可能已存在）");
                        }
                    } catch (Exception e) {
                        failedCount++;
                        System.err.println("警告：关系解析失败 " + relData.getSourceId() + " -> " + relData.getTargetId() + ": " + e.getMessage());
                    }
                }
            }
            
            // 验证加载的数据
            if (graph.getAllKnowledgePoints().isEmpty()) {
                System.err.println("警告：加载的数据中没有知识点，可能文件格式错误");
                return null;
            }
            
            System.out.println("数据加载成功：知识点 " + graph.getAllKnowledgePoints().size() + " 个，关系 " + relationshipCount + " 个");
            if (failedCount > 0) {
                System.out.println("警告：有 " + failedCount + " 个关系加载失败");
            }
            
            return graph;
        } catch (IOException e) {
            System.err.println("加载文件失败: " + e.getMessage());
            return null;
        } catch (Exception e) {
            System.err.println("解析文件失败: " + e.getMessage());
            return null;
        }
    }
}

