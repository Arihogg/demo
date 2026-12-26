package com.example.demo.dto;

import com.example.demo.model.EditorialCollection;

import java.util.ArrayList;
import java.util.List;

/** 首页编辑片单的展示对象。 */
public class CollectionView {
    private EditorialCollection collection;
    private List<CollectionEntry> entries = new ArrayList<>();

    public EditorialCollection getCollection() { return collection; }
    public void setCollection(EditorialCollection collection) { this.collection = collection; }
    public List<CollectionEntry> getEntries() { return entries; }
    public void setEntries(List<CollectionEntry> entries) { this.entries = entries; }
}
