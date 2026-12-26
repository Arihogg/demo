package com.example.demo.dto;

/** 已选筛选条件标签。removeQuery 是去掉该项后的链接参数。 */
public class ActiveFilterView {
    private final String key;
    private final String label;
    private final String removeQuery;

    public ActiveFilterView(String key, String label, String removeQuery) {
        this.key = key;
        this.label = label;
        this.removeQuery = removeQuery;
    }

    public String getKey() { return key; }
    public String getLabel() { return label; }
    public String getRemoveQuery() { return removeQuery; }
}
