package com.example.demo.service;

import com.example.demo.dto.AdminGameForm;
import com.example.demo.mapper.AdminGameMapper;
import com.example.demo.mapper.GameMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class AdminGameServiceTest {
    @Mock
    private AdminGameMapper adminGameMapper;
    @Mock
    private GameMapper gameMapper;
    @InjectMocks
    private AdminGameService adminGameService;

    @Test
    void rejectsInvalidSlug() {
        AdminGameForm form = validForm();
        form.setSlug("Bad Slug!");
        assertThrows(IllegalArgumentException.class, () -> adminGameService.save(form));
    }

    @Test
    void requiresAtLeastOneGenre() {
        AdminGameForm form = validForm();
        form.setGenreSlugs(List.of());
        assertThrows(IllegalArgumentException.class, () -> adminGameService.save(form));
    }

    @Test
    void rejectsInvalidScore() {
        AdminGameForm form = validForm();
        form.setMcScore(101);
        assertThrows(IllegalArgumentException.class, () -> adminGameService.save(form));
    }

    @Test
    void rejectsInvalidAccentColor() {
        AdminGameForm form = validForm();
        form.setAccentColor("blue");
        assertThrows(IllegalArgumentException.class, () -> adminGameService.save(form));
    }

    private static AdminGameForm validForm() {
        AdminGameForm form = new AdminGameForm();
        form.setSlug("test-game");
        form.setTitle("Test Game");
        form.setTitleZh("测试游戏");
        form.setTagline("测试钩子");
        form.setSummary("测试短简介");
        form.setDescription("测试正文");
        form.setReleaseDate(java.time.LocalDate.of(2026, 1, 1));
        form.setCoverUrl("/images/covers/test.jpg");
        form.setAccentColor("#D8FF3E");
        form.setGenreSlugs(List.of("rpg"));
        form.setMcScore(90);
        form.setIgnScore(90);
        form.setMcSourceUrl("https://example.com/mc");
        form.setIgnSourceUrl("https://example.com/ign");
        return form;
    }
}
