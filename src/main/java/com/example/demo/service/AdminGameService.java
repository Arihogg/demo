package com.example.demo.service;

import com.example.demo.dto.AdminGameForm;
import com.example.demo.exception.GameNotFoundException;
import com.example.demo.mapper.AdminGameMapper;
import com.example.demo.mapper.GameMapper;
import com.example.demo.model.CompanyRef;
import com.example.demo.model.CreatorRef;
import com.example.demo.model.Game;
import com.example.demo.model.Genre;
import com.example.demo.model.PlatformRef;
import com.example.demo.model.Score;
import com.example.demo.model.TagRef;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/** 管理后台的游戏新增、编辑、删除与表单装配。 */
@Service
public class AdminGameService {
    private static final Pattern SLUG_PATTERN = Pattern.compile("^[a-z0-9][a-z0-9-]{1,99}$");
    private static final Pattern COLOR_PATTERN = Pattern.compile("^#[0-9A-Fa-f]{6}$");

    private final AdminGameMapper adminGameMapper;
    private final GameMapper gameMapper;

    public AdminGameService(AdminGameMapper adminGameMapper, GameMapper gameMapper) {
        this.adminGameMapper = adminGameMapper;
        this.gameMapper = gameMapper;
    }

    public List<Game> findAll() {
        return adminGameMapper.findAll();
    }

    public List<TagRef> getAllTags() {
        return adminGameMapper.findAllTags();
    }

    public AdminGameForm getForm(long id) {
        Game game = requireGame(id);
        AdminGameForm form = new AdminGameForm();
        fillScalars(form, game);

        List<Long> ids = List.of(id);
        for (Score score : gameMapper.findScoresByGameIds(ids)) {
            if ("METACRITIC".equals(score.getSourceCode())) {
                form.setMcScore(score.getScore() == null ? null : score.getScore().intValue());
                form.setMcReviewCount(score.getReviewCount());
                form.setMcPlatformLabel(score.getPlatformLabel());
                form.setMcSourceUrl(score.getSourceUrl());
                form.setMcScoreDate(score.getScoreDate());
            } else if ("IGN".equals(score.getSourceCode())) {
                form.setIgnScore(score.getScore() == null ? null : score.getScore().intValue());
                form.setIgnReviewCount(score.getReviewCount());
                form.setIgnPlatformLabel(score.getPlatformLabel());
                form.setIgnSourceUrl(score.getSourceUrl());
                form.setIgnScoreDate(score.getScoreDate());
            }
        }

        List<String> genreSlugs = new ArrayList<>();
        for (Genre genre : gameMapper.findGenresByGameIds(ids)) {
            genreSlugs.add(genre.getSlug());
        }
        form.setGenreSlugs(genreSlugs);

        List<String> platformSlugs = new ArrayList<>();
        for (PlatformRef platform : gameMapper.findPlatformsByGameIds(ids)) {
            platformSlugs.add(platform.getSlug());
        }
        form.setPlatformSlugs(platformSlugs);

        List<String> tagSlugs = new ArrayList<>();
        for (TagRef tag : gameMapper.findTagsByGameIds(ids)) {
            tagSlugs.add(tag.getSlug());
        }
        form.setTagSlugs(tagSlugs);

        List<String> developerSlugs = new ArrayList<>();
        List<String> publisherSlugs = new ArrayList<>();
        for (CompanyRef company : gameMapper.findCompaniesByGameIds(ids)) {
            if (CompanyRef.DEVELOPER.equals(company.getRole())) {
                developerSlugs.add(company.getSlug());
            } else if (CompanyRef.PUBLISHER.equals(company.getRole())) {
                publisherSlugs.add(company.getSlug());
            }
        }
        form.setDeveloperSlugs(developerSlugs);
        form.setPublisherSlugs(publisherSlugs);

        List<String> creatorSlugs = new ArrayList<>();
        for (CreatorRef creator : gameMapper.findCreatorsByGameIds(ids)) {
            creatorSlugs.add(creator.getSlug());
        }
        form.setCreatorSlugs(creatorSlugs);
        return form;
    }

    @Transactional
    public long save(AdminGameForm form) {
        validate(form);
        String slug = form.getSlug().trim().toLowerCase(Locale.ROOT);
        form.setSlug(slug);

        Long existingId = adminGameMapper.findIdBySlug(slug);
        if (existingId != null && !existingId.equals(form.getId())) {
            throw new IllegalArgumentException("slug 已存在，请换一个 URL 标识");
        }

        Map<String, String> existingCreatorRoles = new LinkedHashMap<>();
        if (form.getId() != null) {
            requireGame(form.getId());
            for (CreatorRef creator : gameMapper.findCreatorsByGameIds(List.of(form.getId()))) {
                existingCreatorRoles.put(creator.getSlug(), creator.getRoleLabel());
            }
        }

        Game game = toGame(form);
        try {
            if (game.getId() == null) {
                adminGameMapper.insert(game);
            } else {
                adminGameMapper.update(game);
            }
        } catch (DuplicateKeyException exception) {
            throw new IllegalArgumentException("slug 已存在，请换一个 URL 标识");
        }

        long gameId = game.getId();
        saveRelations(gameId, form, existingCreatorRoles);
        saveScores(gameId, form);
        return gameId;
    }

    @Transactional
    public void delete(long id) {
        requireGame(id);
        adminGameMapper.delete(id);
    }

    private void saveRelations(long gameId, AdminGameForm form, Map<String, String> existingCreatorRoles) {
        adminGameMapper.deleteGenres(gameId);
        if (!form.getGenreSlugs().isEmpty()) {
            adminGameMapper.insertGenres(gameId, form.getGenreSlugs());
        }

        adminGameMapper.deletePlatforms(gameId);
        if (!form.getPlatformSlugs().isEmpty()) {
            adminGameMapper.insertPlatforms(gameId, form.getPlatformSlugs());
        }

        adminGameMapper.deleteTags(gameId);
        if (!form.getTagSlugs().isEmpty()) {
            adminGameMapper.insertTags(gameId, form.getTagSlugs());
        }

        adminGameMapper.deleteCompanies(gameId);
        if (!form.getDeveloperSlugs().isEmpty()) {
            adminGameMapper.insertDevelopers(gameId, form.getDeveloperSlugs());
        }
        if (!form.getPublisherSlugs().isEmpty()) {
            adminGameMapper.insertPublishers(gameId, form.getPublisherSlugs());
        }

        adminGameMapper.deleteCreators(gameId);
        int order = 0;
        for (String creatorSlug : form.getCreatorSlugs()) {
            adminGameMapper.insertCreator(gameId, creatorSlug,
                    existingCreatorRoles.getOrDefault(creatorSlug, "主创"), order++);
        }
    }

    private void saveScores(long gameId, AdminGameForm form) {
        adminGameMapper.upsertScore(gameId, "METACRITIC", form.getMcScore(),
                form.getMcReviewCount(), form.getMcPlatformLabel().trim(),
                form.getMcSourceUrl().trim(), form.getMcScoreDate());
        adminGameMapper.upsertScore(gameId, "IGN", form.getIgnScore(),
                form.getIgnReviewCount(), form.getIgnPlatformLabel().trim(),
                form.getIgnSourceUrl().trim(), form.getIgnScoreDate());
    }

    private Game toGame(AdminGameForm form) {
        Game game = new Game();
        game.setId(form.getId());
        game.setSlug(form.getSlug());
        game.setTitle(form.getTitle().trim());
        game.setTitleZh(form.getTitleZh().trim());
        game.setTagline(form.getTagline().trim());
        game.setSummary(form.getSummary().trim());
        game.setDescription(form.getDescription().trim());
        game.setReleaseDate(form.getReleaseDate());
        game.setReleaseYear(form.getReleaseDate().getYear());
        game.setCoverUrl(form.getCoverUrl().trim());
        game.setHeroUrl(trimToNull(form.getHeroUrl()));
        game.setAccentColor(form.getAccentColor().trim());
        game.setAverageHours(form.getAverageHours());
        game.setPopularity(form.getPopularity());
        game.setFeatured(form.isFeatured());
        game.setFeaturedRank(form.isFeatured()
                ? (form.getFeaturedRank() == null ? 255 : form.getFeaturedRank())
                : null);
        return game;
    }

    private void fillScalars(AdminGameForm form, Game game) {
        form.setId(game.getId());
        form.setSlug(game.getSlug());
        form.setTitle(game.getTitle());
        form.setTitleZh(game.getTitleZh());
        form.setTagline(game.getTagline());
        form.setSummary(game.getSummary());
        form.setDescription(game.getDescription());
        form.setReleaseDate(game.getReleaseDate());
        form.setCoverUrl(game.getCoverUrl());
        form.setHeroUrl(game.getHeroUrl());
        form.setAccentColor(game.getAccentColor());
        form.setAverageHours(game.getAverageHours());
        form.setPopularity(game.getPopularity());
        form.setFeatured(game.isFeatured());
        form.setFeaturedRank(game.getFeaturedRank());
    }

    private void validate(AdminGameForm form) {
        form.setSlug(trimToNull(form.getSlug()));
        form.setTitle(trimToNull(form.getTitle()));
        form.setTitleZh(trimToNull(form.getTitleZh()));
        form.setTagline(trimToNull(form.getTagline()));
        form.setSummary(trimToNull(form.getSummary()));
        form.setDescription(trimToNull(form.getDescription()));
        form.setCoverUrl(trimToNull(form.getCoverUrl()));
        form.setHeroUrl(trimToNull(form.getHeroUrl()));
        form.setAccentColor(trimToNull(form.getAccentColor()));
        form.setMcPlatformLabel(trimToNull(form.getMcPlatformLabel()));
        form.setMcSourceUrl(trimToNull(form.getMcSourceUrl()));
        form.setIgnPlatformLabel(trimToNull(form.getIgnPlatformLabel()));
        form.setIgnSourceUrl(trimToNull(form.getIgnSourceUrl()));

        if (form.getSlug() == null || !SLUG_PATTERN.matcher(form.getSlug()).matches()) {
            throw new IllegalArgumentException("slug 只能使用小写字母、数字和短横线，长度为 2–100");
        }
        requireText(form.getTitle(), "英文名", 160);
        requireText(form.getTitleZh(), "中文名", 160);
        requireText(form.getTagline(), "一句话钩子", 240);
        requireText(form.getSummary(), "短简介", 600);
        requireText(form.getDescription(), "简介正文", 60000);
        requireText(form.getCoverUrl(), "封面地址", 255);
        requireText(form.getAccentColor(), "主题强调色", 7);
        if (!COLOR_PATTERN.matcher(form.getAccentColor()).matches()) {
            throw new IllegalArgumentException("主题强调色必须是 #RRGGBB 格式");
        }
        if (form.getReleaseDate() == null) {
            throw new IllegalArgumentException("发售日期不能为空");
        }
        if (form.getAverageHours() == null || form.getAverageHours() < 0 || form.getAverageHours() > 65535) {
            throw new IllegalArgumentException("主线时长必须在 0–65535 小时之间");
        }
        if (form.getPopularity() == null || form.getPopularity() < 0 || form.getPopularity() > 100) {
            throw new IllegalArgumentException("热度必须在 0–100 之间");
        }
        if (form.getFeaturedRank() != null && (form.getFeaturedRank() < 0 || form.getFeaturedRank() > 255)) {
            throw new IllegalArgumentException("焦点顺序必须在 0–255 之间");
        }
        if (form.getHeroUrl() != null && form.getHeroUrl().length() > 255) {
            throw new IllegalArgumentException("头图地址不能超过 255 个字符");
        }
        if (form.getGenreSlugs().isEmpty()) {
            throw new IllegalArgumentException("至少需要选择一个游戏类型");
        }

        validateScore("Metacritic", form.getMcScore(), form.getMcReviewCount(),
                form.getMcPlatformLabel(), form.getMcSourceUrl(), form.getMcScoreDate());
        validateScore("IGN", form.getIgnScore(), form.getIgnReviewCount(),
                form.getIgnPlatformLabel(), form.getIgnSourceUrl(), form.getIgnScoreDate());
    }

    private static void validateScore(String name, Integer score, Integer reviewCount,
                                      String platformLabel, String sourceUrl, LocalDate scoreDate) {
        if (score == null || score < 1 || score > 100) {
            throw new IllegalArgumentException(name + " 分数必须是 1–100（IGN 按百分制填写，90 显示为 9.0）");
        }
        if (reviewCount == null || reviewCount < 1) {
            throw new IllegalArgumentException(name + " 评测数量至少为 1");
        }
        requireText(platformLabel, name + " 评测平台", 40);
        requireText(sourceUrl, name + " 来源链接", 500);
        if (scoreDate == null) {
            throw new IllegalArgumentException(name + " 快照日期不能为空");
        }
    }

    private Game requireGame(long id) {
        Game game = adminGameMapper.findById(id);
        if (game == null) {
            throw new GameNotFoundException("id=" + id);
        }
        return game;
    }

    private static void requireText(String value, String label, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + "不能为空");
        }
        if (value.length() > maxLength) {
            throw new IllegalArgumentException(label + "不能超过 " + maxLength + " 个字符");
        }
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
