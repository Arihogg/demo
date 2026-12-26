package com.example.demo.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/** 单个评分来源的一条记录，例如 Metacritic 的 PC 版 94 分。 */
public class Score {
    private Long id;
    private Long gameId;
    private String sourceCode;
    private BigDecimal score;
    private Integer scale;
    private Integer reviewCount;
    private String platformLabel;
    private String sourceUrl;
    private LocalDate scoreDate;

    /** 页面展示值：Metacritic 保持百分制整数，IGN 显示为十分制的一位小数。 */
    public String getScoreText() {
        if (score == null) {
            return "—";
        }
        if ("IGN".equals(sourceCode)) {
            return score.divide(BigDecimal.TEN, 1, RoundingMode.HALF_UP).toPlainString();
        }
        return score.setScale(0, RoundingMode.HALF_UP).toPlainString();
    }

    public String getSourceName() {
        return "IGN".equals(sourceCode) ? "IGN" : "Metacritic";
    }

    public String getScaleText() {
        return "IGN".equals(sourceCode) ? "10" : "100";
    }

    public boolean isIgn() {
        return "IGN".equals(sourceCode);
    }

    /** 去掉一位小数，让 “10.0” 变成适合徽章显示的 “10”；保留 “9.4”。 */
    public String getCompactText() {
        String text = getScoreText();
        return text.endsWith(".0") ? text.substring(0, text.length() - 2) : text;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getGameId() { return gameId; }
    public void setGameId(Long gameId) { this.gameId = gameId; }
    public String getSourceCode() { return sourceCode; }
    public void setSourceCode(String sourceCode) { this.sourceCode = sourceCode; }
    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }
    public Integer getScale() { return scale; }
    public void setScale(Integer scale) { this.scale = scale; }
    public Integer getReviewCount() { return reviewCount; }
    public void setReviewCount(Integer reviewCount) { this.reviewCount = reviewCount; }
    public String getPlatformLabel() { return platformLabel; }
    public void setPlatformLabel(String platformLabel) { this.platformLabel = platformLabel; }
    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }
    public LocalDate getScoreDate() { return scoreDate; }
    public void setScoreDate(LocalDate scoreDate) { this.scoreDate = scoreDate; }
}
