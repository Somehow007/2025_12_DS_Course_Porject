package io.somehow.ds.entity;

/**
 * 知识点实体类
 * 表示数据结构课程中的一个知识点
 */
public class KnowledgePoint {
    /**
     * 唯一标识符
     */
    private String id;

    /**
     * 知识点名称
     */
    private String name;

    /**
     * 知识点描述
     */
    private String description;

    /**
     * 难度等级（1-5星）
     */
    private int difficulty;

    /**
     * 构造函数
     *
     * @param id 知识点ID
     * @param name 知识点名称
     * @param description 知识点描述
     * @param difficulty 难度等级（1-5）
     */
    public KnowledgePoint(String id, String name, String description, int difficulty) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.difficulty = difficulty;
    }

    // Getter和Setter方法
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(int difficulty) {
        this.difficulty = difficulty;
    }

    @Override
    public String toString() {
        return String.format("知识点[ID: %s, 名称: %s, 描述: %s, 难度: %d星]", 
                id, name, description, difficulty);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        KnowledgePoint that = (KnowledgePoint) obj;
        return id != null ? id.equals(that.id) : that.id == null;
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}


