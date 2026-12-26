package com.example.demo.model;

import java.time.LocalDate;

/**
 * FRAME RADIO 的一首背景音乐。
 *
 * <p>除了播放需要的音频与封面地址，这里还把 CC BY 4.0 要求的署名信息
 * （artist、licenseCode、licenseUrl、sourceUrl、attribution）一起保存，
 * 由播放器的“音乐版权”面板原样展示，后续换歌或扩展曲库时不会丢署名。</p>
 */
public class MusicTrack {
    private Integer id;
    private String slug;
    private String title;
    private String artist;
    private String vibe;
    private String description;
    private String instruments;
    private String audioUrl;
    private String coverUrl;
    private Integer durationSeconds;
    private Integer bpm;
    private String musicalKey;
    private String licenseCode;
    private String licenseUrl;
    private String sourceUrl;
    private String attribution;
    private LocalDate releasedAt;
    private Integer displayOrder;
    private boolean active;

    /** 把 177 秒格式化成 2:57。 */
    public String getDurationText() {
        int seconds = durationSeconds == null ? 0 : durationSeconds;
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getArtist() { return artist; }
    public void setArtist(String artist) { this.artist = artist; }
    public String getVibe() { return vibe; }
    public void setVibe(String vibe) { this.vibe = vibe; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getInstruments() { return instruments; }
    public void setInstruments(String instruments) { this.instruments = instruments; }
    public String getAudioUrl() { return audioUrl; }
    public void setAudioUrl(String audioUrl) { this.audioUrl = audioUrl; }
    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
    public Integer getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(Integer durationSeconds) { this.durationSeconds = durationSeconds; }
    public Integer getBpm() { return bpm; }
    public void setBpm(Integer bpm) { this.bpm = bpm; }
    public String getMusicalKey() { return musicalKey; }
    public void setMusicalKey(String musicalKey) { this.musicalKey = musicalKey; }
    public String getLicenseCode() { return licenseCode; }
    public void setLicenseCode(String licenseCode) { this.licenseCode = licenseCode; }
    public String getLicenseUrl() { return licenseUrl; }
    public void setLicenseUrl(String licenseUrl) { this.licenseUrl = licenseUrl; }
    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }
    public String getAttribution() { return attribution; }
    public void setAttribution(String attribution) { this.attribution = attribution; }
    public LocalDate getReleasedAt() { return releasedAt; }
    public void setReleasedAt(LocalDate releasedAt) { this.releasedAt = releasedAt; }
    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
