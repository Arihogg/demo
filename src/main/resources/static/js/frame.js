/* FRAME 帧评 · 轻量交互
   原则：没有 JS 时页面、筛选表单和链接依然可用；这里只做渐进增强。 */
(() => {
    'use strict';

    // 给根元素打标记：移动端筛选折叠等样式只在 JS 可用时才启用。
    document.documentElement.classList.add('js');

    const header = document.querySelector('.site-header');
    const menuToggle = document.querySelector('.menu-toggle');
    const siteNav = document.getElementById('site-nav');

    // ---------- 移动端主导航 ----------
    if (menuToggle && siteNav) {
        const setNavOpen = (open) => {
            siteNav.classList.toggle('is-open', open);
            menuToggle.setAttribute('aria-expanded', String(open));
            menuToggle.setAttribute('aria-label', open ? '关闭导航菜单' : '打开导航菜单');
            document.body.classList.toggle('nav-open', open);
        };
        menuToggle.addEventListener('click', () => setNavOpen(!siteNav.classList.contains('is-open')));
        siteNav.querySelectorAll('a').forEach((link) => link.addEventListener('click', () => setNavOpen(false)));
        document.addEventListener('keydown', (event) => {
            if (event.key === 'Escape' && siteNav.classList.contains('is-open')) {
                setNavOpen(false);
                menuToggle.focus();
            }
        });
        window.addEventListener('resize', () => {
            if (window.innerWidth > 960) setNavOpen(false);
        });
    }

    // ---------- 顶部滚动阴影 ----------
    if (header) {
        const syncHeader = () => header.classList.toggle('is-scrolled', window.scrollY > 8);
        syncHeader();
        window.addEventListener('scroll', syncHeader, { passive: true });
    }

    // ---------- 手机 / 平板：筛选面板开合 ----------
    const filterToggle = document.querySelector('.filter-mobile-toggle');
    const filterPanel = document.querySelector('.filter-panel');
    if (filterToggle && filterPanel) {
        filterToggle.addEventListener('click', () => {
            const open = filterPanel.classList.toggle('is-open');
            filterToggle.setAttribute('aria-expanded', String(open));
        });
    }

    // ---------- 游戏库表单 ----------
    const form = document.getElementById('catalog-form');
    if (form) {
        // 提交前临时禁用空字段，URL 会更干净：/games?genre=rpg，而不是一堆空参数。
        form.addEventListener('submit', () => {
            const emptied = [];
            form.querySelectorAll('input, select').forEach((field) => {
                if (field.type === 'hidden' || field.disabled) return;
                const value = (field.value || '').trim();
                if (!value) {
                    field.disabled = true;
                    emptied.push(field);
                }
            });
            // 即使页面正在跳转，也把表单恢复原状（浏览器后退时 bfcache 会保留 DOM）。
            window.setTimeout(() => emptied.forEach((field) => { field.disabled = false; }), 0);
        });

        // 排序单独自动提交；侧栏条件仍由“应用筛选”统一提交，方便一次选择多个条件。
        const sortSelect = document.getElementById('sort-select');
        if (sortSelect) {
            sortSelect.addEventListener('change', () => {
                if (typeof form.requestSubmit === 'function') form.requestSubmit();
                else form.submit();
            });
        }
    }
})();
