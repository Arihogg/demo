package com.example.demo.dto;

/** 筛选项：value 提交给后端，label 显示给用户，count 是命中游戏数。 */
public class FilterOption {
    private String value;
    private String label;
    private long count;

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public long getCount() { return count; }
    public void setCount(long count) { this.count = count; }
}
