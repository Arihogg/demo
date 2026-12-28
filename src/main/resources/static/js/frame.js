/* ==========================================================================
   FRAME 帧评 · 站点外壳与异步导航
   --------------------------------------------------------------------------
   它做三件事：
     1. 维护固定页头、移动端菜单、进度条、无障碍播报；
     2. 拦截站内链接和 GET 表单，用 fetch 取回下一张完整 HTML，只替换 <main>；
     3. 把地址同步进 History API，让浏览器前进 / 后退也能无刷新工作。

   为什么音乐不会断？
     播放器在 <aside id="frame-player"> 里，位于 <main> 之外，替换 main 不会碰到它。
   ========================================================================== */
(() => {
    'use strict';

    const root = document.documentElement;
    root.classList.add('js');
    const reducedMotion = window.matchMedia('(prefers-reduced-motion: reduce)');
    const PREFETCH_TTL = 15000;
    const MAX_PREFETCH = 8;

    let headerEl = null;
    let menuToggle = null;
    let siteNav = null;
    let navOpen = false;
    let progressEl = null;
    let announcerEl = null;
    let toastEl = null;
    let toastTimer = 0;

    let currentPageKey = location.pathname + location.search;
    let navSequence = 0;
    let navController = null;
    const prefetched = new Map();
    const prefetching = new Map();
    const hoverTimers = new WeakMap();

    function pageKey(url) {
        return url.pathname + url.search;
    }

    function isReducedMotion() {
        return reducedMotion.matches;
    }

    function isNavigable(url) {
        if (url.origin !== location.origin) return false;
        if (url.pathname.startsWith('/api/')) return false;
        // 静态资源（.jpg / .mp3 / .css 等）不参与异步页面导航；游戏 slug 里不含点号。
        return !/\.[a-z0-9]{2,5}$/i.test(url.pathname);
    }

    function jumpTo(y) {
        const previous = root.style.scrollBehavior;
        root.style.scrollBehavior = 'auto';
        window.scrollTo(0, y);
        root.style.scrollBehavior = previous;
    }

    function findFragmentTarget(hash) {
        if (!hash || hash === '#') return null;
        try {
            return document.getElementById(decodeURIComponent(hash.slice(1)));
        } catch (error) {
            return null;
        }
    }

    function saveScrollState() {
        try {
            history.replaceState(Object.assign({}, history.state || {}, { scrollY: window.scrollY }), '', location.href);
        } catch (error) {
            // 个别浏览器在文件协议等场景会限制 replaceState；忽略即可，不影响普通导航。
        }
    }

    function ensureShellUi() {
        progressEl = document.createElement('div');
        progressEl.className = 'route-progress';
        progressEl.id = 'route-progress';
        progressEl.setAttribute('aria-hidden', 'true');
        document.body.appendChild(progressEl);

        announcerEl = document.createElement('div');
        announcerEl.className = 'sr-only';
        announcerEl.id = 'page-announcer';
        announcerEl.setAttribute('aria-live', 'polite');
        announcerEl.setAttribute('aria-atomic', 'true');
        document.body.appendChild(announcerEl);

        toastEl = document.createElement('div');
        toastEl.className = 'frame-toast';
        toastEl.id = 'frame-toast';
        toastEl.setAttribute('role', 'status');
        document.body.appendChild(toastEl);
    }

    function showToast(message) {
        if (!toastEl) return;
        toastEl.textContent = message;
        toastEl.classList.add('is-visible');
        window.clearTimeout(toastTimer);
        toastTimer = window.setTimeout(() => toastEl.classList.remove('is-visible'), 4200);
    }

    function setRouting(active) {
        document.body.classList.toggle('is-routing', active);
        const main = document.getElementById('main');
        if (main) {
            if (active) main.setAttribute('aria-busy', 'true');
            else main.removeAttribute('aria-busy');
        }
    }

    function setActiveNav(url) {
        const key = url.pathname === '/' ? 'home' : url.pathname.startsWith('/games') ? 'games' : '';
        document.querySelectorAll('.site-nav > a[data-nav]').forEach((link) => {
            const active = link.dataset.nav === key;
            link.classList.toggle('is-active', active);
            if (active) link.setAttribute('aria-current', 'page');
            else link.removeAttribute('aria-current');
        });
    }

    function syncHeaderSearch(url) {
        const keyword = url.pathname === '/games' ? (url.searchParams.get('keyword') || '') : '';
        const desktopInput = document.getElementById('header-keyword');
        const mobileInput = document.getElementById('mobile-keyword');
        if (desktopInput) desktopInput.value = keyword;
        if (mobileInput) mobileInput.value = keyword;
    }

    // ---------- 移动端导航 ----------
    function setNavOpen(open, returnFocus) {
        if (!menuToggle || !siteNav) return;
        navOpen = open;
        siteNav.classList.toggle('is-open', open);
        menuToggle.setAttribute('aria-expanded', String(open));
        menuToggle.setAttribute('aria-label', open ? '关闭导航菜单' : '打开导航菜单');
        document.body.classList.toggle('nav-open', open);
        if (!open && returnFocus) menuToggle.focus();
    }

    function closeNav() {
        if (navOpen) setNavOpen(false);
    }

    function initHeader() {
        headerEl = document.querySelector('.site-header');
        menuToggle = document.querySelector('.menu-toggle');
        siteNav = document.getElementById('site-nav');

        if (menuToggle && siteNav) {
            menuToggle.addEventListener('click', () => setNavOpen(!navOpen));
            siteNav.querySelectorAll('a').forEach((link) => {
                link.addEventListener('click', () => closeNav());
            });
            window.addEventListener('resize', () => {
                if (window.innerWidth > 960 && navOpen) setNavOpen(false);
            });
        }

        if (headerEl) {
            const syncHeader = () => headerEl.classList.toggle('is-scrolled', window.scrollY > 8);
            syncHeader();
            window.addEventListener('scroll', syncHeader, { passive: true });
        }
    }

    // ---------- 新 <main> 里的页面级交互（每次替换内容后重新绑定） ----------
    function initPageContent() {
        const filterToggle = document.querySelector('.filter-mobile-toggle');
        const filterPanel = document.querySelector('.filter-panel');
        if (filterToggle && filterPanel) {
            filterToggle.addEventListener('click', () => {
                const open = filterPanel.classList.toggle('is-open');
                filterToggle.setAttribute('aria-expanded', String(open));
            });
        }

        const catalogForm = document.getElementById('catalog-form');
        const sortSelect = catalogForm ? catalogForm.querySelector('#sort-select') : null;
        if (catalogForm && sortSelect) {
            // 排序改变后自动提交；真正的 GET 请求交给全局 submit 拦截器处理。
            sortSelect.addEventListener('change', () => {
                if (typeof catalogForm.requestSubmit === 'function') catalogForm.requestSubmit();
                else catalogForm.dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
            });
        }
    }

    // ---------- 同源预取：鼠标停留 / 键盘聚焦在链接上时，提前取回下一张页面 ----------
    function takePrefetched(key) {
        const cached = prefetched.get(key);
        if (!cached) return null;
        prefetched.delete(key);
        return Date.now() - cached.ts <= PREFETCH_TTL ? cached.html : null;
    }

    function trimPrefetchCache() {
        while (prefetched.size > MAX_PREFETCH) {
            const oldestKey = prefetched.keys().next().value;
            prefetched.delete(oldestKey);
        }
    }

    function prefetch(url) {
        const key = pageKey(url);
        const cached = prefetched.get(key);
        if ((cached && Date.now() - cached.ts <= PREFETCH_TTL) || prefetching.has(key)) return;
        if (navigator.connection && navigator.connection.saveData) return;

        const promise = fetch(url.href, {
            credentials: 'same-origin',
            headers: { 'X-Frame-Request': 'prefetch' }
        })
            .then(async (response) => {
                const type = response.headers.get('content-type') || '';
                if (!type.toLowerCase().includes('text/html')) return;
                prefetched.set(key, { html: await response.text(), ts: Date.now() });
                trimPrefetchCache();
            })
            .catch(() => {})
            .finally(() => prefetching.delete(key));
        prefetching.set(key, promise);
    }

    function schedulePrefetch(event) {
        if (navigator.connection && navigator.connection.saveData) return;
        const link = event.target instanceof Element ? event.target.closest('a[href]') : null;
        if (!link || link.hasAttribute('download')) return;
        const target = link.getAttribute('target');
        if (target && target !== '_self') return;

        let url;
        try {
            url = new URL(link.href, location.href);
        } catch (error) {
            return;
        }
        if (url.origin !== location.origin || !isNavigable(url) || pageKey(url) === currentPageKey) return;

        const previous = hoverTimers.get(link);
        if (previous) window.clearTimeout(previous);
        hoverTimers.set(link, window.setTimeout(() => {
            hoverTimers.delete(link);
            prefetch(url);
        }, 90));
    }

    // ---------- 把 GET 表单转成干净的 URL，再走同一套异步导航 ----------
    function buildFormUrl(form) {
        const url = new URL(form.getAttribute('action') || location.pathname, location.href);
        url.search = '';
        url.hash = '';
        const data = new FormData(form);
        for (const [name, raw] of data.entries()) {
            if (typeof raw !== 'string') continue;
            const value = raw.trim();
            if (!value) continue;
            if (name === 'sort' && value === 'recommended') continue;
            if (name === 'size' && value === '12') continue;
            url.searchParams.set(name, value);
        }
        return url;
    }

    // ---------- 真正的页面替换 ----------
    function syncMeta(nextDoc) {
        const pairs = [
            ['meta[name="description"]', 'content'],
            ['meta[property="og:title"]', 'content'],
            ['meta[property="og:description"]', 'content']
        ];
        pairs.forEach(([selector, attribute]) => {
            const next = nextDoc.querySelector(selector);
            const current = document.head.querySelector(selector);
            if (next && current) current.setAttribute(attribute, next.getAttribute(attribute) || '');
        });
    }

    function commitPage(nextDoc, nextMain, url, options) {
        const oldMain = document.getElementById('main');
        const importedMain = document.importNode(nextMain, true);
        if (!oldMain) throw new Error('当前页面缺少 #main');

        oldMain.replaceWith(importedMain);
        document.title = nextDoc.title || document.title;
        syncMeta(nextDoc);

        const keepRouting = document.body.classList.contains('is-routing');
        document.body.className = nextDoc.body.className;
        if (keepRouting) document.body.classList.add('is-routing');
        if (navOpen) setNavOpen(false);

        currentPageKey = pageKey(url);
        setActiveNav(url);
        syncHeaderSearch(url);
        initPageContent();

        if (options.push) {
            history.pushState({ scrollY: 0, frame: true }, '', url.href);
        }

        // 焦点进入新的主内容；tabindex=-1 让它能被程序聚焦，但不会出现在 Tab 顺序里。
        importedMain.setAttribute('tabindex', '-1');
        try {
            importedMain.focus({ preventScroll: true });
        } catch (error) {
            // 某些旧浏览器不支持 focus options，忽略即可。
        }

        if (url.hash) {
            const target = findFragmentTarget(url.hash);
            if (target) {
                target.scrollIntoView({
                    behavior: options.push && !isReducedMotion() ? 'smooth' : 'auto',
                    block: 'start'
                });
            } else {
                jumpTo(0);
            }
        } else {
            jumpTo(typeof options.restoreScroll === 'number' ? options.restoreScroll : 0);
        }

        if (announcerEl) announcerEl.textContent = '已打开：' + document.title;
        document.dispatchEvent(new CustomEvent('frame:navigated', {
            detail: { url: url.href, title: document.title }
        }));
    }

    async function navigate(url, options = {}) {
        const push = Boolean(options.push);
        const source = options.source || 'link';

        if (push) saveScrollState();

        const sequence = ++navSequence;
        if (navController) navController.abort();
        navController = new AbortController();
        setRouting(true);

        let html = null;
        if (source === 'link') html = takePrefetched(pageKey(url));

        try {
            if (html === null) {
                const response = await fetch(url.href, {
                    credentials: 'same-origin',
                    signal: navController.signal,
                    headers: { 'X-Frame-Request': 'async' }
                });
                const type = (response.headers.get('content-type') || '').toLowerCase();
                if (!type.includes('text/html')) throw new Error('返回内容不是 HTML 页面');
                html = await response.text();
            }
            if (sequence !== navSequence) return;

            const nextDoc = new DOMParser().parseFromString(html, 'text/html');
            const nextMain = nextDoc.getElementById('main');
            if (!nextMain) throw new Error('下一张页面缺少 #main 结构');

            closeNav();
            const apply = () => commitPage(nextDoc, nextMain, url, options);

            // View Transitions API：支持时让主内容做一次克制的淡入，页头 / 播放器保持不动。
            if (document.startViewTransition && !isReducedMotion()) {
                let applied = false;
                try {
                    const transition = document.startViewTransition(() => {
                        apply();
                        applied = true;
                    });
                    if (transition && transition.finished && typeof transition.finished.catch === 'function') {
                        transition.finished.catch(() => {});
                    }
                } catch (error) {
                    if (!applied) apply();
                }
            } else {
                apply();
            }
        } catch (error) {
            if (error.name === 'AbortError' || sequence !== navSequence) return;
            console.error('[FRAME] 异步导航失败：', error);
            if (push || options.fromHistory) {
                // 异步失败时退回浏览器原生导航；这是保障页面可用的最后一道保险。
                window.location.href = url.href;
            } else {
                showToast('这一页暂时没打开，再试一次？');
            }
        } finally {
            if (sequence === navSequence) {
                setRouting(false);
                navController = null;
            }
        }
    }

    function onPopState(event) {
        const url = new URL(location.href);
        const savedScroll = event.state && typeof event.state.scrollY === 'number' ? event.state.scrollY : 0;

        // 同一张页面的锚点前进 / 后退：只滚动，不重新取页面。
        if (pageKey(url) === currentPageKey) {
            if (url.hash) {
                const target = findFragmentTarget(url.hash);
                if (target) target.scrollIntoView({ behavior: 'auto', block: 'start' });
                else jumpTo(savedScroll);
            } else {
                jumpTo(savedScroll);
            }
            setActiveNav(url);
            return;
        }

        navigate(url, {
            push: false,
            fromHistory: true,
            restoreScroll: url.hash ? 0 : savedScroll,
            focus: true,
            source: 'history'
        });
    }

    function onDocumentClick(event) {
        if (event.defaultPrevented || event.button !== 0 || event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) {
            return;
        }
        const link = event.target instanceof Element ? event.target.closest('a[href]') : null;
        if (!link) return;
        if (link.hasAttribute('download')) return;
        const target = link.getAttribute('target');
        if (target && target !== '_self') return;
        const raw = link.getAttribute('href');
        if (!raw || /^(javascript|mailto|tel):/i.test(raw)) return;

        let url;
        try {
            url = new URL(link.href, location.href);
        } catch (error) {
            return;
        }
        if (url.origin !== location.origin || !isNavigable(url)) return;

        // 同一张页面 + 相同的 query：只是在页内跳锚点，或回到顶部。
        if (pageKey(url) === currentPageKey) {
            if (url.hash) {
                if (url.hash !== location.hash) saveScrollState();
                return; // 交给浏览器原生锚点滚动
            }
            event.preventDefault();
            closeNav();
            jumpTo(0);
            return;
        }

        event.preventDefault();
        closeNav();
        navigate(url, { push: true, focus: true, source: 'link' });
    }

    function onDocumentSubmit(event) {
        const form = event.target;
        if (!(form instanceof HTMLFormElement) || event.defaultPrevented) return;
        if (form.classList.contains('comment-like') && form.dataset.selfLike === 'true') {
            event.preventDefault();
            window.alert('不能给自己点赞');
            return;
        }
        const method = (form.getAttribute('method') || 'get').toLowerCase();
        if (method !== 'get') return;
        const target = form.getAttribute('target');
        if (target && target !== '_self') return;

        event.preventDefault();
        closeNav();
        navigate(buildFormUrl(form), { push: true, focus: true, source: 'form' });
    }

    function initShell() {
        ensureShellUi();
        initHeader();
        initPageContent();
        setActiveNav(new URL(location.href));
        syncHeaderSearch(new URL(location.href));
        saveScrollState();

        document.addEventListener('click', onDocumentClick);
        document.addEventListener('submit', onDocumentSubmit);
        document.addEventListener('pointerover', schedulePrefetch, { passive: true });
        document.addEventListener('focusin', schedulePrefetch);
        document.addEventListener('keydown', (event) => {
            if (event.key === 'Escape' && navOpen) setNavOpen(false, true);
        });
        window.addEventListener('popstate', onPopState);
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', initShell, { once: true });
    } else {
        initShell();
    }
})();
