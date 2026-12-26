package com.example.demo.dto;

import com.example.demo.model.Genre;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 首页所有数据一次装进模型，模板不用回调 Service。 */
public class HomeViewModel {
    private List<GameView> featured = new ArrayList<>();
    private List<GameView> topRated = new ArrayList<>();
    private List<GameView> latest = new ArrayList<>();
    private List<CollectionView> collections = new ArrayList<>();
    private List<Genre> genres = new ArrayList<>();
    private CatalogStats stats;

    public GameView getHero() {
        return featured.isEmpty() ? null : featured.get(0);
    }

    public List<GameView> getSpotlight() {
        return featured.size() <= 1 ? Collections.emptyList() : featured.subList(1, featured.size());
    }

    public List<GameView> getFeatured() { return featured; }
    public void setFeatured(List<GameView> featured) { this.featured = featured; }
    public List<GameView> getTopRated() { return topRated; }
    public void setTopRated(List<GameView> topRated) { this.topRated = topRated; }
    public List<GameView> getLatest() { return latest; }
    public void setLatest(List<GameView> latest) { this.latest = latest; }
    public List<CollectionView> getCollections() { return collections; }
    public void setCollections(List<CollectionView> collections) { this.collections = collections; }
    public List<Genre> getGenres() { return genres; }
    public void setGenres(List<Genre> genres) { this.genres = genres; }
    public CatalogStats getStats() { return stats; }
    public void setStats(CatalogStats stats) { this.stats = stats; }
}
