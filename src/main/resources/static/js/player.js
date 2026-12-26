/* ==========================================================================
   FRAME RADIO · 常驻背景音乐播放器
   --------------------------------------------------------------------------
   它只初始化一次，位于 <main> 之外，所以异步换页不会碰到音频元素。
   播放列表来自 /api/v1/music/tracks（MySQL music_track 表），
   包含完整 CC BY 4.0 署名信息；不依赖第三方脚本或运行时外链。
   ========================================================================== */
(() => {
    'use strict';

    const player = document.getElementById('frame-player');
    if (!player) return;

    const audio = document.getElementById('frame-audio');
    const queue = document.getElementById('player-queue');
    const queueList = document.getElementById('player-track-list');
    const credits = document.getElementById('player-credits');
    const creditsToggle = player.querySelector('[data-player="toggle-credits"]');
    const coverImg = document.getElementById('player-cover-img');
    const titleEl = document.getElementById('player-title');
    const artistEl = document.getElementById('player-artist');
    const statusEl = document.getElementById('player-status-label');
    const currentEl = document.getElementById('player-current');
    const durationEl = document.getElementById('player-duration');
    const seekEl = document.getElementById('player-seek');
    const playBtn = player.querySelector('[data-player="play"]');
    const muteBtn = player.querySelector('[data-player="mute"]');
    const countEl = document.getElementById('player-count');
    const totalEl = document.getElementById('player-track-total');
    const STORAGE_KEY = 'frame-radio-session-v1';
    const DEFAULT_VOLUME = 0.72;

    let tracks = [];
    let loaded = false;
    let loadingPromise = null;
    let index = 0;
    let hasPlayed = false;
    let queueOpen = false;
    let queueTrigger = null;
    let lastSavedAt = 0;
    let closeQueueOnNavigate = true;

    const saved = readSaved();
    if (typeof saved.volume === 'number' && Number.isFinite(saved.volume)) {
        audio.volume = Math.min(1, Math.max(0, saved.volume));
    } else {
        audio.volume = DEFAULT_VOLUME;
    }
    audio.muted = Boolean(saved.muted);
    hasPlayed = Boolean(saved.hasPlayed);

    function readSaved() {
        try {
            return JSON.parse(sessionStorage.getItem(STORAGE_KEY) || 'null') || {};
        } catch (error) {
            return {};
        }
    }

    function saveSaved() {
        if (!loaded) return;
        try {
            sessionStorage.setItem(STORAGE_KEY, JSON.stringify({
                index,
                time: Number.isFinite(audio.currentTime) ? audio.currentTime : 0,
                volume: audio.volume,
                muted: audio.muted,
                hasPlayed
            }));
        } catch (error) {
            // 无痕模式或存储已满时忽略；不影响本次播放。
        }
    }

    function formatTime(seconds) {
        const value = Number.isFinite(seconds) ? Math.max(0, Math.floor(seconds)) : 0;
        return Math.floor(value / 60) + ':' + String(value % 60).padStart(2, '0');
    }

    function el(tag, className, text) {
        const node = document.createElement(tag);
        if (className) node.className = className;
        if (text !== undefined) node.textContent = text;
        return node;
    }

    function syncMute() {
        player.classList.toggle('is-muted', audio.muted);
        if (muteBtn) {
            muteBtn.setAttribute('aria-pressed', String(audio.muted));
            muteBtn.setAttribute('aria-label', audio.muted ? '取消静音' : '静音');
        }
    }

    function syncPlayState() {
        const playing = loaded && !audio.paused && !audio.ended && !audio.error;
        player.classList.toggle('is-playing', playing);

        if (!loaded) {
            player.dataset.state = player.dataset.state === 'error' ? 'error' : 'loading';
        } else if (audio.error) {
            player.dataset.state = 'error';
            if (statusEl) statusEl.textContent = 'ERROR';
        } else if (playing) {
            player.dataset.state = 'playing';
            if (statusEl) statusEl.textContent = 'ON AIR';
        } else if (hasPlayed) {
            player.dataset.state = 'paused';
            if (statusEl) statusEl.textContent = 'PAUSED';
        } else {
            player.dataset.state = 'ready';
            if (statusEl) statusEl.textContent = 'READY';
        }

        if (playBtn) {
            playBtn.setAttribute('aria-pressed', String(playing));
            playBtn.setAttribute('aria-label', playing ? '暂停背景音乐' : '播放背景音乐');
        }
        if ('mediaSession' in navigator) {
            try {
                navigator.mediaSession.playbackState = playing ? 'playing' : 'paused';
            } catch (error) {
                // 忽略旧浏览器对 playbackState 的限制。
            }
        }
    }

    function updateSeekVisual(percent) {
        if (seekEl) seekEl.style.setProperty('--seek-progress', Math.max(0, Math.min(100, percent)) + '%');
    }

    function updateProgress() {
        if (!loaded) return;
        const track = tracks[index];
        const duration = Number.isFinite(audio.duration) && audio.duration > 0
            ? audio.duration : (track ? track.durationSeconds : 0);
        const current = Number.isFinite(audio.currentTime) ? audio.currentTime : 0;
        const safeDuration = duration > 0 ? duration : 1;

        if (currentEl) currentEl.textContent = formatTime(current);
        if (durationEl) durationEl.textContent = formatTime(duration);
        if (seekEl) {
            seekEl.max = String(safeDuration);
            seekEl.value = String(Math.min(current, safeDuration));
            seekEl.setAttribute('aria-valuetext', formatTime(current) + ' / ' + formatTime(duration));
        }
        updateSeekVisual(current / safeDuration * 100);
    }

    function renderActiveTrack() {
        queueList.querySelectorAll('.queue-track').forEach((item, itemIndex) => {
            const active = itemIndex === index;
            item.classList.toggle('is-active', active);
            const button = item.querySelector('.queue-track-main');
            if (button) {
                if (active) button.setAttribute('aria-current', 'true');
                else button.removeAttribute('aria-current');
            }
        });
    }

    function updateMediaMetadata(track) {
        if (!('mediaSession' in navigator) || typeof MediaMetadata === 'undefined') return;
        try {
            const coverUrl = new URL(track.coverUrl, location.origin).href;
            navigator.mediaSession.metadata = new MediaMetadata({
                title: track.title,
                artist: track.artist,
                album: 'FRAME RADIO · CC BY 4.0',
                artwork: [{ src: coverUrl, sizes: '1000x1000', type: 'image/jpeg' }]
            });
        } catch (error) {
            // 系统媒体面板不支持时不影响网页内播放。
        }
    }

    function initMediaSession() {
        if (!('mediaSession' in navigator)) return;
        const handlers = [
            ['play', () => { playAudio(); }],
            ['pause', () => { audio.pause(); }],
            ['previoustrack', () => { previousTrack(); }],
            ['nexttrack', () => { nextTrack(); }],
            ['seekto', (details) => { if (details && typeof details.seekTime === 'number') audio.currentTime = details.seekTime; }]
        ];
        handlers.forEach(([name, handler]) => {
            try {
                navigator.mediaSession.setActionHandler(name, handler);
            } catch (error) {
                // 某些浏览器不支持部分 action，逐个忽略即可。
            }
        });
    }

    function setTrack(nextIndex, options = {}) {
        if (!loaded || !tracks.length) return;
        const autoplay = Boolean(options.autoplay);
        const restoreTime = Number(options.restoreTime) || 0;

        index = ((nextIndex % tracks.length) + tracks.length) % tracks.length;
        const track = tracks[index];
        player.dataset.track = track.slug;

        titleEl.textContent = track.title;
        artistEl.textContent = track.artist + ' · ' + track.vibe;
        coverImg.src = track.coverUrl;
        durationEl.textContent = track.durationText;
        player.dataset.trackIndex = String(index);
        renderActiveTrack();
        updateMediaMetadata(track);

        // 切换 src 前先暂停旧曲；loadedmetadata 到达后再修正实际时长 / 恢复进度。
        audio.pause();
        player.classList.remove('is-buffering', 'is-playing');
        const onMetadata = () => {
            const duration = Number.isFinite(audio.duration) && audio.duration > 0 ? audio.duration : track.durationSeconds;
            if (durationEl) durationEl.textContent = formatTime(duration);
            if (seekEl) seekEl.max = String(Math.max(1, duration));
            if (restoreTime > 0) {
                try {
                    audio.currentTime = Math.min(restoreTime, Math.max(0, duration - 0.2));
                } catch (error) {
                    // 个别流媒体或格式可能不允许寻址，从头播放即可。
                }
            }
            updateProgress();
        };
        audio.addEventListener('loadedmetadata', onMetadata, { once: true });
        audio.src = track.audioUrl;
        audio.load();
        if (seekEl) seekEl.value = '0';
        if (currentEl) currentEl.textContent = '0:00';
        updateSeekVisual(0);

        if (autoplay) {
            hasPlayed = true;
            playAudio();
        } else {
            syncPlayState();
            saveSaved();
        }
    }

    async function loadPlaylist() {
        if (loaded) return true;
        if (loadingPromise) return loadingPromise;

        player.dataset.state = 'loading';
        if (statusEl) statusEl.textContent = 'TUNING';
        if (titleEl) titleEl.textContent = '正在调频…';
        if (artistEl) artistEl.textContent = 'FreeVibeVault · CC BY 4.0';

        loadingPromise = fetch('/api/v1/music/tracks', {
            credentials: 'same-origin',
            headers: { Accept: 'application/json' }
        })
            .then((response) => {
                if (!response.ok) throw new Error('HTTP ' + response.status);
                return response.json();
            })
            .then((payload) => {
                if (!payload || payload.success !== true || !Array.isArray(payload.data) || payload.data.length === 0) {
                    throw new Error('播放列表为空');
                }
                tracks = payload.data;
                loaded = true;
                const padded = String(tracks.length).padStart(2, '0');
                if (countEl) countEl.textContent = padded;
                if (totalEl) totalEl.textContent = padded + ' TRACKS';
                renderQueue();
                renderCredits();
                initMediaSession();

                let restoreIndex = Number.isInteger(saved.index) ? saved.index : 0;
                if (restoreIndex < 0 || restoreIndex >= tracks.length) restoreIndex = 0;
                const restoreTime = typeof saved.time === 'number' ? saved.time : 0;
                setTrack(restoreIndex, { autoplay: false, restoreTime });
                syncMute();
                return true;
            })
            .catch((error) => {
                console.error('[FRAME RADIO] 加载播放列表失败：', error);
                loaded = false;
                player.dataset.state = 'error';
                if (statusEl) statusEl.textContent = 'OFFLINE';
                if (titleEl) titleEl.textContent = '电台暂时离线';
                if (artistEl) artistEl.textContent = '点一下播放键，重新连接';
                return false;
            })
            .finally(() => {
                loadingPromise = null;
            });
        return loadingPromise;
    }

    async function playAudio() {
        if (!loaded) {
            const ok = await loadPlaylist();
            if (!ok) return false;
        }
        try {
            hasPlayed = true;
            await audio.play();
            return true;
        } catch (error) {
            if (error && error.name !== 'AbortError' && error.name !== 'NotAllowedError') {
                console.error('[FRAME RADIO] 播放失败：', error);
            }
            syncPlayState();
            return false;
        }
    }

    async function togglePlay() {
        if (!loaded) {
            const ok = await loadPlaylist();
            if (!ok) return;
        }
        if (audio.paused || audio.ended) {
            if (audio.ended) audio.currentTime = 0;
            await playAudio();
        } else {
            audio.pause();
        }
    }

    async function nextTrack() {
        const wasPlaying = loaded && !audio.paused && !audio.ended;
        if (!loaded) {
            const ok = await loadPlaylist();
            if (!ok) return;
            setTrack(index + 1, { autoplay: false });
            return;
        }
        setTrack(index + 1, { autoplay: wasPlaying });
    }

    async function previousTrack() {
        const wasPlaying = loaded && !audio.paused && !audio.ended;
        if (!loaded) {
            const ok = await loadPlaylist();
            if (!ok) return;
            setTrack(index - 1, { autoplay: false });
            return;
        }
        // 播放超过 3 秒时，按“上一首”先回到本曲开头；这是大多数播放器的直觉。
        if (!audio.ended && audio.currentTime > 3) {
            try {
                audio.currentTime = 0;
            } catch (error) {
                // 忽略不可寻址格式。
            }
            updateProgress();
            return;
        }
        setTrack(index - 1, { autoplay: wasPlaying || audio.ended });
    }

    // ---------- 播放队列与版权面板 ----------
    function renderQueue() {
        if (!queueList) return;
        queueList.textContent = '';
        tracks.forEach((track, i) => {
            const item = el('li', 'queue-track');
            item.dataset.queueIndex = String(i);

            const main = el('button', 'queue-track-main');
            main.type = 'button';
            main.setAttribute('aria-label', '播放 ' + track.title + ' — ' + track.artist);

            const cover = document.createElement('img');
            cover.src = track.coverUrl;
            cover.alt = '';
            cover.width = 48;
            cover.height = 48;
            cover.loading = 'lazy';

            const meta = el('span', 'queue-track-meta');
            meta.append(el('strong', 'queue-track-title', track.title));
            meta.append(el('small', 'queue-track-sub', track.artist + ' · ' + track.vibe));

            const time = el('span', 'queue-track-time', track.durationText);
            const indicator = el('span', 'queue-track-indicator');
            indicator.setAttribute('aria-hidden', 'true');

            main.append(cover, meta, time, indicator);
            main.addEventListener('click', () => {
                setTrack(i, { autoplay: true });
            });

            const source = el('a', 'queue-track-source');
            source.href = track.sourceUrl;
            source.target = '_blank';
            source.rel = 'noopener noreferrer';
            source.setAttribute('aria-label', '打开 ' + track.title + ' 的原始发布页');
            const arrow = el('span', 'queue-track-source-arrow', '↗');
            arrow.setAttribute('aria-hidden', 'true');
            source.append(arrow);

            item.append(main, source);
            queueList.append(item);
        });
        renderActiveTrack();
    }

    function renderCredits() {
        if (!credits) return;
        credits.textContent = '';
        tracks.forEach((track) => {
            const row = el('div', 'player-credit-row');
            const head = el('div', 'player-credit-row-head');
            head.append(el('strong', '', track.title), el('span', '', track.artist + ' · ' + track.releasedAt));
            const text = el('p', '', track.attribution);
            const links = el('div', 'player-credit-links');
            const source = el('a', '', '原始发布页 ↗');
            source.href = track.sourceUrl;
            source.target = '_blank';
            source.rel = 'noopener noreferrer';
            const license = el('a', '', track.licenseCode + ' ↗');
            license.href = track.licenseUrl;
            license.target = '_blank';
            license.rel = 'noopener noreferrer';
            links.append(source, license);
            row.append(head, text, links);
            credits.append(row);
        });
    }

    function setQueueOpen(open, trigger) {
        if (!queue) return;
        if (queueOpen === open) return;
        queueOpen = open;
        queue.hidden = !open;
        player.classList.toggle('is-queue-open', open);
        player.querySelectorAll('[data-player="toggle-queue"]').forEach((button) => {
            button.setAttribute('aria-expanded', String(open));
        });
        if (open) {
            queueTrigger = trigger || document.activeElement;
        } else if (queueTrigger && document.contains(queueTrigger)) {
            queueTrigger.focus({ preventScroll: true });
            queueTrigger = null;
        }
    }

    function toggleCredits(button) {
        if (!credits || !button) return;
        const open = credits.hidden;
        credits.hidden = !open;
        button.setAttribute('aria-expanded', String(open));
    }

    // ---------- 事件绑定：只执行一次，换页不重建 ----------
    player.addEventListener('click', (event) => {
        const button = event.target instanceof Element ? event.target.closest('[data-player]') : null;
        if (!button) return;
        switch (button.dataset.player) {
            case 'play':
                togglePlay();
                break;
            case 'prev':
                previousTrack();
                break;
            case 'next':
                nextTrack();
                break;
            case 'mute':
                audio.muted = !audio.muted;
                syncMute();
                saveSaved();
                break;
            case 'toggle-queue':
                setQueueOpen(!queueOpen, button);
                break;
            case 'close-queue':
                setQueueOpen(false);
                break;
            case 'toggle-credits':
                toggleCredits(button);
                break;
            default:
                break;
        }
    });

    audio.addEventListener('play', () => {
        hasPlayed = true;
        syncPlayState();
        saveSaved();
    });
    audio.addEventListener('playing', () => {
        player.classList.remove('is-buffering');
        hasPlayed = true;
        syncPlayState();
    });
    audio.addEventListener('pause', () => {
        syncPlayState();
        saveSaved();
    });
    audio.addEventListener('waiting', () => {
        if (loaded && !audio.paused) player.classList.add('is-buffering');
    });
    audio.addEventListener('canplay', () => player.classList.remove('is-buffering'));
    audio.addEventListener('ended', () => {
        if (loaded) setTrack(index + 1, { autoplay: true });
    });
    audio.addEventListener('error', () => {
        if (!loaded || !audio.src) return;
        player.dataset.state = 'error';
        if (statusEl) statusEl.textContent = 'ERROR';
        if (titleEl) titleEl.textContent = '这一首暂时播不了';
        if (artistEl) artistEl.textContent = '点下一首，换一段旋律';
        player.classList.remove('is-playing');
    });
    audio.addEventListener('durationchange', () => {
        if (loaded && Number.isFinite(audio.duration) && audio.duration > 0) {
            if (durationEl) durationEl.textContent = formatTime(audio.duration);
            if (seekEl) seekEl.max = String(audio.duration);
        }
    });
    audio.addEventListener('timeupdate', () => {
        updateProgress();
        const now = Date.now();
        if (now - lastSavedAt > 1000) {
            lastSavedAt = now;
            saveSaved();
        }
    });

    if (seekEl) {
        seekEl.addEventListener('input', () => {
            if (!loaded) return;
            const target = Number(seekEl.value);
            if (!Number.isFinite(target)) return;
            try {
                audio.currentTime = target;
            } catch (error) {
                // 忽略不可寻址格式。
            }
            if (currentEl) currentEl.textContent = formatTime(target);
            updateProgress();
        });
    }

    // 点击播放器外部时收起队列；Escape 关闭队列，焦点回到打开它的按钮。
    document.addEventListener('click', (event) => {
        if (queueOpen && !player.contains(event.target)) setQueueOpen(false);
    });
    document.addEventListener('keydown', (event) => {
        if (event.key === 'Escape' && queueOpen) setQueueOpen(false);
    });
    document.addEventListener('frame:navigated', () => {
        if (queueOpen && closeQueueOnNavigate) setQueueOpen(false);
    });
    document.addEventListener('visibilitychange', () => {
        if (document.visibilityState === 'hidden') saveSaved();
    });
    window.addEventListener('pagehide', saveSaved);

    syncMute();
    loadPlaylist();
})();
