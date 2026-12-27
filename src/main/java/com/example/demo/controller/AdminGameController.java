package com.example.demo.controller;

import com.example.demo.dto.AdminGameForm;
import com.example.demo.model.Game;
import com.example.demo.service.AdminGameService;
import com.example.demo.service.CatalogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** 管理员游戏增删改查。 */
@Controller
@RequestMapping("/admin/games")
public class AdminGameController {
    private final AdminGameService adminGameService;
    private final CatalogService catalogService;

    public AdminGameController(AdminGameService adminGameService, CatalogService catalogService) {
        this.adminGameService = adminGameService;
        this.catalogService = catalogService;
    }

    @GetMapping({"", "/"})
    public String list(Model model) {
        model.addAttribute("games", adminGameService.findAll());
        model.addAttribute("adminSection", "games");
        addPageAttributes(model, "游戏管理");
        return "admin/games";
    }

    @GetMapping("/new")
    public String createPage(Model model) {
        model.addAttribute("gameForm", new AdminGameForm());
        addFormPageAttributes(model, "/admin/games", null);
        return "admin/game-form";
    }

    @GetMapping("/{id}/edit")
    public String editPage(@PathVariable long id, Model model) {
        AdminGameForm form = adminGameService.getForm(id);
        model.addAttribute("gameForm", form);
        addFormPageAttributes(model, "/admin/games/" + id, id);
        return "admin/game-form";
    }

    @PostMapping
    public String create(@ModelAttribute("gameForm") AdminGameForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        form.setId(null);
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", "表单中有格式错误，请检查日期和数字");
            addFormPageAttributes(model, "/admin/games", null);
            return "admin/game-form";
        }
        try {
            adminGameService.save(form);
            redirectAttributes.addFlashAttribute("message", "游戏已新增");
            return "redirect:/admin/games";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", exception.getMessage());
            addFormPageAttributes(model, "/admin/games", null);
            return "admin/game-form";
        }
    }

    @PostMapping("/{id}")
    public String update(@PathVariable long id,
                         @ModelAttribute("gameForm") AdminGameForm form,
                         BindingResult bindingResult,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        form.setId(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", "表单中有格式错误，请检查日期和数字");
            addFormPageAttributes(model, "/admin/games/" + id, id);
            return "admin/game-form";
        }
        try {
            adminGameService.save(form);
            redirectAttributes.addFlashAttribute("message", "游戏已更新");
            return "redirect:/admin/games";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", exception.getMessage());
            addFormPageAttributes(model, "/admin/games/" + id, id);
            return "admin/game-form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable long id, RedirectAttributes redirectAttributes) {
        adminGameService.delete(id);
        redirectAttributes.addFlashAttribute("message", "游戏已删除");
        return "redirect:/admin/games";
    }

    private void addFormPageAttributes(Model model, String formAction, Long gameId) {
        model.addAttribute("options", catalogService.getFilterOptions());
        model.addAttribute("tags", adminGameService.getAllTags());
        model.addAttribute("formAction", formAction);
        model.addAttribute("gameId", gameId);
        model.addAttribute("adminSection", "games");
        addPageAttributes(model, gameId == null ? "新增游戏" : "编辑游戏");
    }

    private static void addPageAttributes(Model model, String title) {
        model.addAttribute("activeNav", "admin");
        model.addAttribute("pageTitle", title + "｜FRAME 帧评");
        model.addAttribute("pageDescription", "FRAME 帧评管理后台：" + title);
    }
}
