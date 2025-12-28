package io.somehow.ds.entity;

/**
 * 关系实体类
 * 表示知识点之间的关系（依赖或关联）
 */
public class Relationship {

    /**
     * 源知识点ID
     */
    private String sourceId;

    /**
     * 目标知识点ID
     */
    private String targetId;

    /**
     * 关系类型（依赖/关联）
     */
    private RelationshipType type;

    /**
     * 难度权重（1-10，值越小难度越低）
     */
    private int weight;

    /**
     * 构造函数
     *
     * @param sourceId 源知识点ID
     * @param targetId 目标知识点ID
     * @param type 关系类型
     * @param weight 难度权重（1-10）
     */
    public Relationship(String sourceId, String targetId, RelationshipType type, int weight) {
        this.sourceId = sourceId;
        this.targetId = targetId;
        this.type = type;
        this.weight = weight;
    }

    // Getter和Setter方法
    public String getSourceId() {
        return sourceId;
    }

    public void setSourceId(String sourceId) {
        this.sourceId = sourceId;
    }

    public String getTargetId() {
        return targetId;
    }

    public void setTargetId(String targetId) {
        this.targetId = targetId;
    }

    public RelationshipType getType() {
        return type;
    }

    public void setType(RelationshipType type) {
        this.type = type;
    }

    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }

    @Override
    public String toString() {
        return String.format("关系[源: %s -> 目标: %s, 类型: %s, 权重: %d]", 
                sourceId, targetId, type, weight);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Relationship that = (Relationship) obj;
        if (sourceId != null ? !sourceId.equals(that.sourceId) : that.sourceId != null) 
            return false;
        return targetId != null ? targetId.equals(that.targetId) : that.targetId == null;
    }

    @Override
    public int hashCode() {
        int result = sourceId != null ? sourceId.hashCode() : 0;
        result = 31 * result + (targetId != null ? targetId.hashCode() : 0);
        return result;
    }
}

