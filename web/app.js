// 拼夕夕静态 GitHub Pages 网页端核心引擎 v2（全量真实 AI 图像资产 + 1:1 Android 双端对齐 + 无服务端纯口令状态链协议 v2）
(function () {
  const STORAGE_KEY = "pxx_web_state_v2";
  const DATA = window.PXX_DATA;

  function randomCode() {
    const chars = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ";
    let s = "";
    for (let i = 0; i < 6; i++) s += chars[Math.floor(Math.random() * chars.length)];
    return s;
  }

  function loadState() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (raw) {
        const parsed = JSON.parse(raw);
        return {
          anomalyPoints: Number(parsed.anomalyPoints) || 0,
          slashCount: Number(parsed.slashCount) || 0,
          orchardWaterCount: Number(parsed.orchardWaterCount) || 0,
          orchardGrams: typeof parsed.orchardGrams === "number" ? parsed.orchardGrams : 60,
          completedTasks: parsed.completedTasks || {},
          groceryDistance: typeof parsed.groceryDistance === "number" ? parsed.groceryDistance : 18,
          groceryCart: parsed.groceryCart || {},
          soundEnabled: parsed.soundEnabled !== false,
          jumpscareEnabled: parsed.jumpscareEnabled !== false,
          deviceTail: parsed.deviceTail || String(Math.floor(1000 + Math.random() * 8999)),
          roomCode: parsed.roomCode || randomCode(),
          savedTokenAssists: Array.isArray(parsed.savedTokenAssists) ? parsed.savedTokenAssists : [],
          readThreads: parsed.readThreads || {},
          chatHistories: parsed.chatHistories || {},
          likedVideos: parsed.likedVideos || {}
        };
      }
    } catch (_) {}
    return {
      anomalyPoints: 0,
      slashCount: 0,
      orchardWaterCount: 0,
      orchardGrams: 60,
      completedTasks: {},
      groceryDistance: 18,
      groceryCart: {},
      soundEnabled: true,
      jumpscareEnabled: true,
      deviceTail: String(Math.floor(1000 + Math.random() * 8999)),
      roomCode: randomCode(),
      savedTokenAssists: [],
      readThreads: {},
      chatHistories: {},
      likedVideos: {}
    };
  }

  let state = loadState();
  let ui = {
    tab: "HOME",
    sub: null, // { type, id, extra }
    cat: "推荐",
    tenthTick: 35977,
    tickerIdx: 0,
    lastWheelMsg: "",
    detailMediaTab: 0,
    photoZoomed: false,
    stareMutated: false,
    groceryTab: "今日爆款",
    videoIdx: 0,
    videoCommentsOpen: true,
    searchQuery: "",
    chatTypingThread: "",
    chatContextProdId: "",
    orchardRippling: false,
    lockerZoomed: false,
    detectedToken: null,
    shareModal: null,
    cameraModal: false,
    lockerPhotoModal: false,
    receiptModal: false,
    matchedModalProd: null,
    pendingReceipt: null,
    toast: ""
  };

  let stareTimer = null;
  let buyerZoomTimer = null;
  let lockerZoomTimer = null;

  function saveState() {
    try { localStorage.setItem(STORAGE_KEY, JSON.stringify(state)); } catch (_) {}
  }

  function getStage() {
    const p = state.anomalyPoints;
    if (p >= 76) return 4;
    if (p >= 48) return 3;
    if (p >= 22) return 2;
    if (p >= 9) return 1;
    return 0;
  }

  const STAGE_FLOOR = [0, 9, 22, 48, 76];

  function raiseToStage(stage) {
    const floor = STAGE_FLOOR[Math.max(0, Math.min(4, stage | 0))];
    if (state.anomalyPoints < floor) state.anomalyPoints = floor;
    saveState();
  }

  function esc(v) {
    return String(v == null ? "" : v).replace(/[&<>"'`]/g, (c) => ({
      "&": "&amp;",
      "<": "&lt;",
      ">": "&gt;",
      '"': "&quot;",
      "'": "&#39;",
      "`": "&#96;"
    }[c]));
  }

  function mergeAssists(incoming, existing) {
    const seen = new Set();
    return [...incoming, ...existing].filter((a) => {
      const k = `${a.helperAlias}_${a.cutText}`;
      if (seen.has(k)) return false;
      seen.add(k);
      return true;
    }).slice(0, 15);
  }

  function legacyCopy(text) {
    try {
      const ta = document.createElement("textarea");
      ta.value = text;
      ta.setAttribute("readonly", "");
      ta.style.cssText = "position:fixed;top:0;left:0;opacity:0;";
      document.body.appendChild(ta);
      ta.select();
      ta.setSelectionRange(0, text.length);
      const ok = document.execCommand("copy");
      document.body.removeChild(ta);
      return ok;
    } catch (_) {
      return false;
    }
  }

  function copyText(text) {
    if (navigator.clipboard && window.isSecureContext) {
      return navigator.clipboard.writeText(text).then(() => true, () => legacyCopy(text));
    }
    return Promise.resolve(legacyCopy(text));
  }

  function clearUrlToken() {
    if (/[?#&]pxx=|[?&]k=/.test(location.search + location.hash) && history.replaceState) {
      history.replaceState(null, "", location.pathname);
    }
  }

  function addAnomaly(delta) {
    state.anomalyPoints = Math.max(0, Math.min(100, state.anomalyPoints + delta));
    saveState();
  }

  // 标签页切出标题异变（日常伪装与细思极恐细节）
  document.addEventListener("visibilitychange", () => {
    if (document.hidden && getStage() >= 1) {
      document.title = `【待签收】幸福里7栋快件已放您门外地垫（尾号${state.deviceTail}）`;
    } else {
      document.title = "拼夕夕 - 多实惠 多乐趣";
    }
  });

  // =========================================================================
  // 1. Web Audio API 原生合成音效（清脆金币叮当 / 民间打更空心木梆 / 安全限幅低频惊吓音）
  // =========================================================================
  let audioCtx = null;
  function getAudio() {
    if (!state.soundEnabled) return null;
    if (!audioCtx) {
      const Ctx = window.AudioContext || window.webkitAudioContext;
      if (Ctx) audioCtx = new Ctx();
    }
    if (audioCtx && audioCtx.state === "suspended") audioCtx.resume();
    return audioCtx;
  }

  function playCoinDing() {
    const ctx = getAudio();
    if (!ctx) return;
    const now = ctx.currentTime;
    [1046.5, 1318.5].forEach((freq, i) => {
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.frequency.value = freq;
      gain.gain.setValueAtTime(0.16, now + i * 0.08);
      gain.gain.exponentialRampToValueAtTime(0.001, now + i * 0.08 + 0.16);
      osc.connect(gain).connect(ctx.destination);
      osc.start(now + i * 0.08);
      osc.stop(now + i * 0.08 + 0.17);
    });
  }

  function playFolkloreKnock() {
    if (navigator.vibrate) navigator.vibrate([35, 80, 55]);
    const ctx = getAudio();
    if (!ctx) return;
    const now = ctx.currentTime;
    [0.01, 0.27, 0.40].forEach((offset) => {
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.type = "triangle";
      osc.frequency.setValueAtTime(210, now + offset);
      osc.frequency.exponentialRampToValueAtTime(115, now + offset + 0.09);
      gain.gain.setValueAtTime(0.30, now + offset);
      gain.gain.exponentialRampToValueAtTime(0.001, now + offset + 0.10);
      osc.connect(gain).connect(ctx.destination);
      osc.start(now + offset);
      osc.stop(now + offset + 0.11);
    });
  }

  function playJumpscareSting() {
    if (navigator.vibrate) navigator.vibrate([90, 40, 140]);
    const ctx = getAudio();
    if (!ctx) return;
    const now = ctx.currentTime;
    [58, 293.6, 415.3].forEach((freq, idx) => {
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.type = idx === 0 ? "sawtooth" : "sine";
      osc.frequency.setValueAtTime(freq, now);
      osc.frequency.linearRampToValueAtTime(freq * 0.85, now + 0.68);
      gain.gain.setValueAtTime(idx === 0 ? 0.30 : 0.16, now);
      gain.gain.exponentialRampToValueAtTime(0.001, now + 0.70);
      osc.connect(gain).connect(ctx.destination);
      osc.start(now);
      osc.stop(now + 0.72);
    });
  }

  // =========================================================================
  // 2. 与 Android PxxCloudSyncClient.kt 100% 互通的 UTF-8 Base64URL 纯口令编解码器
  // =========================================================================
  function utf8ToB64Url(str) {
    const bytes = new TextEncoder().encode(str);
    let bin = "";
    bytes.forEach((b) => (bin += String.fromCharCode(b)));
    return btoa(bin).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/, "");
  }

  function b64UrlToUtf8(b64) {
    let std = b64.replace(/-/g, "+").replace(/_/g, "/");
    while (std.length % 4) std += "=";
    const bin = atob(std);
    const bytes = new Uint8Array(bin.length);
    for (let i = 0; i < bin.length; i++) bytes[i] = bin.charCodeAt(i);
    return new TextDecoder().decode(bytes);
  }

  function encodeSharePayload(payload) {
    const l = (payload.helperChain || []).slice(0, 8).map((ev) =>
      `${(ev.helperAlias || "同城好友").replace(/\|/g, "")}|${ev.cutText || "-0.009元"}|${(ev.folkloreNote || "跨端应声").replace(/\|/g, "")}`
    );
    const obj = {
      v: 2,
      r: payload.roomCode,
      u: payload.inviterTail,
      t: payload.sceneType,
      i: (payload.itemTitle || "500元现金免单").slice(0, 20),
      c: payload.cutCount || 1,
      s: typeof payload.anomalyStage === "number" ? Math.max(0, Math.min(4, payload.anomalyStage)) : 1,
      a: payload.isAckReceipt ? 1 : 0
    };
    if (payload.productId) obj.p = payload.productId;
    if (payload.helperAlias) obj.h = payload.helperAlias.slice(0, 12);
    if (l.length) obj.l = l;
    return utf8ToB64Url(JSON.stringify(obj));
  }

  function buildShareText(payload) {
    const b64 = encodeSharePayload(payload);
    const base = /^https?:$/.test(location.protocol) ? location.origin + location.pathname.replace(/[^/]*$/, "") : "https://pxx.syal.site/";
    const link = `${base}?pxx=${b64}`;
    if (payload.isAckReceipt) {
      return `【拼夕夕】${payload.helperAlias || "同城好友"}已帮尾号${payload.inviterTail}应下一刀（累计${(payload.helperChain || []).length}人应声），复制整段文字打开拼夕夕APP或点开 ${link} 查收助力回执 ￥PXX-${payload.roomCode}-${b64}￥`;
    }
    return `【拼夕夕】尾号${payload.inviterTail}的好友正在拼《${payload.itemTitle}》，仅差最后0.01元！复制整段话打开拼夕夕APP，或直接点开网页 ${link} 帮TA砍一刀 ￥PXX-${payload.roomCode}-${b64}￥`;
  }

  function parseShareToken(raw) {
    if (!raw) return null;
    let code = "4404AA";
    let b64 = "";
    const m1 = raw.match(/￥PXX-([A-Z0-9]{6})-([A-Za-z0-9_-]+)￥/);
    if (m1) {
      code = m1[1];
      b64 = m1[2];
    } else {
      const m2 = raw.match(/[?#&]pxx=([A-Za-z0-9_-]+)/);
      if (m2) b64 = m2[1];
    }
    if (!b64) {
      const m3 = raw.match(/[?&]k=([A-Za-z0-9]{4,8})/);
      if (m3) return { roomCode: m3[1].toUpperCase(), inviterTail: "4404", sceneType: "SLASH", itemTitle: "500元现金免单", cutCount: 2, anomalyStage: 1, isAckReceipt: false, helperChain: [] };
      return null;
    }
    try {
      const obj = JSON.parse(b64UrlToUtf8(b64));
      const chain = (obj.l || []).map((row) => {
        const parts = String(row).split("|");
        return { helperAlias: (parts[0] || "同城好友").slice(0, 12), cutText: (parts[1] || "-0.009元").slice(0, 12), folkloreNote: (parts[2] || "口令跨端应声").slice(0, 30) };
      });
      if (obj.a === 1 && obj.h && !chain.some((x) => x.helperAlias === obj.h)) {
        chain.unshift({ helperAlias: obj.h, cutText: "-0.009元", folkloreNote: "回执口令已应约 · 替号主分担半柱香" });
      }
      const room = String(obj.r || code).toUpperCase();
      const tail = String(obj.u || "");
      return {
        roomCode: /^[A-Z0-9]{6}$/.test(room) ? room : code,
        inviterTail: /^\d{4}$/.test(tail) ? tail : "4404",
        sceneType: ["SLASH", "ORCHARD", "GROCERY", "ITEM"].includes(obj.t) ? obj.t : "SLASH",
        itemTitle: String(obj.i || "500元现金免单").slice(0, 20),
        productId: DATA.products.some((x) => x.id === obj.p) ? obj.p : "",
        cutCount: Math.max(1, Math.min(999, parseInt(obj.c, 10) || 1)),
        anomalyStage: Math.max(0, Math.min(4, Number.isNaN(parseInt(obj.s, 10)) ? 1 : parseInt(obj.s, 10))),
        isAckReceipt: obj.a === 1,
        helperAlias: String(obj.h || "").slice(0, 12),
        helperChain: chain,
        rawB64: b64
      };
    } catch (_) {
      return null;
    }
  }

  // =========================================================================
  // 3. 真实摄影级民俗恐怖特写惊吓层与轻提示
  // =========================================================================
  function showToast(msg) {
    ui.toast = msg;
    render();
    setTimeout(() => {
      if (ui.toast === msg) {
        ui.toast = "";
        render();
      }
    }, 2800);
  }

  function triggerJumpscare(type, whisper) {
    if (!state.jumpscareEnabled) {
      playFolkloreKnock();
      showToast(whisper);
      return;
    }
    playJumpscareSting();
    const host = document.getElementById("jumpscareHost");
    if (!host) return;
    const imgSrc = DATA.scareImages[type] || DATA.scareImages.PEEPHOLE_FACE;
    host.innerHTML = `
      <div class="jumpscare-layer" id="jsOverlay">
        <img class="jumpscare-photo" src="${esc(imgSrc)}" alt="异常视觉" />
        <div class="jumpscare-vignette"></div>
        <div class="jumpscare-caption">${esc(whisper)}</div>
      </div>`;
    let cleared = false;
    const clear = () => {
      if (cleared) return;
      cleared = true;
      host.innerHTML = "";
    };
    host.firstElementChild.onclick = clear;
    setTimeout(clear, 1120);
  }

  // =========================================================================
  // 4. 真实 AI 摄影商品主图 + 锐利电商促销叠层 + 3秒凝视残影渗透
  // =========================================================================
  function renderPosterCard(p, stage, isDetailMain = false) {
    const isEerie = stage >= 3 || (isDetailMain && ui.stareMutated);
    const badgeText = isEerie ? p.anomalyBadge : p.posterBadge;
    const footerText = isEerie ? p.anomalyPosterFooter : p.posterFooter;
    const showBleed = isDetailMain && (ui.stareMutated || stage >= 3);
    return `
      <img class="poster-photo ${isEerie ? "eerie-tint" : ""}" src="${esc(p.posterImg)}" alt="${esc(p.posterHeadline)}" loading="lazy" />
      ${isDetailMain ? `<img class="poster-ghost-bleed ${showBleed ? "visible" : ""}" src="${esc(p.buyerImg)}" alt="" />` : ""}
      <div class="poster-top-overlay">
        <div>
          <div class="poster-headline">${esc(p.posterHeadline)}</div>
          <span class="poster-sub-pill">${esc(p.posterSubPill)}</span>
        </div>
        <span class="poster-corner-badge ${isEerie ? "eerie" : ""}">${esc(badgeText)}</span>
      </div>
      <div class="poster-bottom-bar ${isEerie ? "eerie" : ""}">${esc(footerText)}</div>
    `;
  }

  function scheduleDetailStareTimer() {
    if (stareTimer) {
      clearTimeout(stareTimer);
      stareTimer = null;
    }
    if (ui.sub && ui.sub.type === "DETAIL" && ui.detailMediaTab === 0 && !ui.stareMutated) {
      stareTimer = setTimeout(() => {
        if (ui.sub && ui.sub.type === "DETAIL" && ui.detailMediaTab === 0) {
          ui.stareMutated = true;
          const bleedEl = document.querySelector(".poster-ghost-bleed");
          if (bleedEl) bleedEl.classList.add("visible");
          const prod = DATA.products.find((x) => x.id === ui.sub.id) || DATA.products[0];
          const photoEl = document.querySelector(".poster-photo");
          if (photoEl) photoEl.classList.add("eerie-tint");
          const badgeEl = document.querySelector(".poster-corner-badge");
          if (badgeEl && prod) {
            badgeEl.classList.add("eerie");
            badgeEl.textContent = prod.anomalyBadge;
          }
          const barEl = document.querySelector(".poster-bottom-bar");
          if (barEl && prod) {
            barEl.classList.add("eerie");
            barEl.textContent = prod.anomalyPosterFooter;
          }
        }
      }, 3100);
    }
  }

  // =========================================================================
  // 5. 毫秒倒计时与实时拼单飘条驱动
  // =========================================================================
  function formatTimer(offset = 0) {
    const stage = getStage();
    const raw = Math.max(0, ui.tenthTick + offset);
    if (stage >= 4 && Math.floor(raw / 10) % 9 === 0) return "03:44:04.4";
    const t = raw % 10;
    const s = Math.floor(raw / 10) % 60;
    const m = Math.floor(raw / 600) % 60;
    const h = Math.floor(raw / 36000);
    const pad = (n) => String(n).padStart(2, "0");
    return `${pad(h)}:${pad(m)}:${pad(s)}.${t}`;
  }

  setInterval(() => {
    ui.tenthTick = ui.tenthTick > 12 ? ui.tenthTick - 1 : 35999;
    document.querySelectorAll("[data-flash-timer]").forEach((el, idx) => {
      el.textContent = formatTimer(idx % 3);
    });
  }, 100);

  setInterval(() => {
    ui.tickerIdx = (ui.tickerIdx + 1) % 4;
    const el = document.getElementById("liveTickerText");
    if (el) {
      const pool = getStage() >= 2 ? DATA.liveTickerEerie : DATA.liveTickerNormal;
      el.textContent = pool[ui.tickerIdx % pool.length];
    }
  }, 5200);

  function totalUnread() {
    return DATA.chatThreads.reduce((acc, t) => acc + (state.readThreads[t.id] ? 0 : t.unread), 0);
  }

  function openShare(sceneType, itemTitle, productId = "") {
    const payload = {
      roomCode: state.roomCode,
      inviterTail: state.deviceTail,
      sceneType,
      itemTitle,
      productId,
      cutCount: Math.max(1, state.slashCount + state.savedTokenAssists.length),
      anomalyStage: getStage(),
      helperChain: state.savedTokenAssists
    };
    ui.shareModal = { label: itemTitle, text: buildShareText(payload), b64: encodeSharePayload(payload) };
    render();
  }

  // =========================================================================
  // 6. 全页面视图组装
  // =========================================================================
  function renderHome(stage) {
    const prods = ui.cat === "推荐" || ui.cat === "12.12提前优惠"
      ? DATA.products
      : DATA.products.filter((p) => p.category === ui.cat);
    const list = prods.length ? prods : DATA.products;
    const tickerPool = stage >= 2 ? DATA.liveTickerEerie : DATA.liveTickerNormal;

    return `
      <div class="top-sticky">
        <div class="search-bar" data-act="open-search">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="#9C9C9C" stroke-width="2.2"><circle cx="11" cy="11" r="7"/><line x1="16.5" y1="16.5" x2="21" y2="21"/></svg>
          <span>${stage >= 3 ? "幸福里7栋未取件名单" : "台铃电动车充电器"}</span>
          <button class="search-cam-btn" data-act="open-cam" title="拍照搜同款">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#888" stroke-width="2"><path d="M23 19a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4l2-3h6l2 3h4a2 2 0 0 1 2 2z"/><circle cx="12" cy="13" r="4"/></svg>
          </button>
        </div>
        <div class="cat-tabs">
          ${DATA.categories.map((c) => `
            <div class="cat-tab ${c === ui.cat ? "active" : ""} ${c === "12.12提前优惠" ? "promo" : ""}" data-cat="${esc(c)}">
              ${stage >= 4 && c === "12.12提前优惠" ? "子时清仓专场" : esc(c)}
            </div>
          `).join("")}
        </div>
      </div>

      <div class="main-scroll">
        <div class="live-ticker-bar ${stage >= 2 ? "eerie" : ""}" data-act="open-slash" style="cursor:pointer;">
          <div style="overflow:hidden;white-space:nowrap;text-overflow:ellipsis;">
            <span class="ticker-dot"></span>
            <span id="liveTickerText">${esc(tickerPool[ui.tickerIdx % tickerPool.length])}</span>
          </div>
          <span style="color:${stage >= 2 ? "#FFD54F" : "#E02E24"};font-weight:700;flex-shrink:0;margin-left:8px;">去看看 &gt;</span>
        </div>

        <div class="quick-grid">
          <div class="quick-item" data-act="open-promo" data-val="FLASH_SALE">
            <div class="quick-icon-box">
              <svg width="44" height="44" viewBox="0 0 44 44">
                <defs><linearGradient id="qAlarm" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#FF6352"/><stop offset="1" stop-color="#E02E24"/></linearGradient></defs>
                <circle cx="10" cy="10" r="6.8" fill="#FF4B3A"/><circle cx="34" cy="10" r="6.8" fill="#FF4B3A"/>
                <line x1="13" y1="36" x2="9" y2="41" stroke="#C62828" stroke-width="2.6" stroke-linecap="round"/>
                <line x1="31" y1="36" x2="35" y2="41" stroke="#C62828" stroke-width="2.6" stroke-linecap="round"/>
                <circle cx="22" cy="24" r="16.5" fill="url(#qAlarm)"/>
                <text x="13.5" y="30" fill="#FFF" font-size="16.5" font-weight="900">秒</text>
              </svg>
            </div>
            <span>限时秒杀</span>
          </div>
          <div class="quick-item" data-act="open-recharge">
            <div class="quick-icon-box">
              <svg width="44" height="44" viewBox="0 0 44 44">
                <defs><linearGradient id="qRec" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#47ABFF"/><stop offset="1" stop-color="#1E88E5"/></linearGradient></defs>
                <rect x="8" y="4" width="28" height="36" rx="6.5" fill="url(#qRec)"/>
                <rect x="11" y="8" width="22" height="22" rx="3" fill="#82C8FF"/>
                <circle cx="22" cy="35.5" r="2" fill="#FFF"/>
                <text x="14.5" y="24.5" fill="#FFF" font-size="14.5" font-weight="900">充</text>
              </svg>
            </div>
            <span>充值中心</span>
          </div>
          <div class="quick-item" data-act="open-orchard">
            <div class="quick-icon-box">
              <svg width="46" height="46" viewBox="0 0 46 46">
                <polygon points="20,26 26,26 28.5,40 17.5,40" fill="${stage >= 3 ? "#4A2525" : "#8D5524"}"/>
                <circle cx="15" cy="21" r="10" fill="${stage >= 3 ? "#236630" : "#39B54A"}"/>
                <circle cx="31" cy="21" r="10" fill="${stage >= 3 ? "#236630" : "#39B54A"}"/>
                <circle cx="23" cy="14.5" r="12" fill="${stage >= 3 ? "#338340" : "#56D165"}"/>
                ${stage >= 2 ? `<circle cx="19" cy="17" r="2.3" fill="#E02E24"/><circle cx="27" cy="20" r="2.3" fill="#E02E24"/>` : ""}
                <rect x="30" y="2" width="15" height="14" rx="4" fill="#E02E24"/>
                <text x="33" y="12" fill="#FFF" font-size="9.5" font-weight="800">${stage >= 4 ? "熟" : "领"}</text>
              </svg>
            </div>
            <span>${stage >= 3 ? "老宅果园" : "夕夕果园"}</span>
          </div>
          <div class="quick-item" data-act="open-promo" data-val="NINE_NINE">
            <div class="quick-icon-box" style="background:linear-gradient(180deg,#FFF5E4,#FFE0B2);border:1.5px solid #FF8A50;border-radius:11px;color:#E02E24;font-weight:900;font-size:12px;line-height:1.12;text-align:center;">打破<br/>底价</div>
            <span>9块9特卖</span>
          </div>
          <div class="quick-item" data-act="open-slash">
            <div class="quick-icon-box">
              <div style="display:grid;grid-template-columns:19px 19px;gap:2.5px;">
                <span style="background:#E02E24;color:#FFF;border-radius:50%;font-size:8px;font-weight:800;line-height:19px;text-align:center;">5折</span>
                <span style="background:#FFEEF2;color:#E61E50;border-radius:4px;font-size:10px;font-weight:900;line-height:19px;text-align:center;">${stage >= 3 ? "替" : "免"}</span>
                <span style="background:#D84315;color:#FFF;border-radius:50%;font-size:9px;font-weight:800;line-height:19px;text-align:center;">砍</span>
                <span style="background:#FFB300;color:#FFF;border-radius:4px;font-size:9px;font-weight:800;line-height:19px;text-align:center;">券</span>
              </div>
            </div>
            <span>砍价免费拿</span>
          </div>
        </div>

        <div class="promo-strip" data-act="open-grocery">
          <div class="strip-left">
            <div class="strip-tag-warm">低至<br/>8折</div>
            <div class="strip-title">夕夕买菜</div>
            <div class="strip-sub" style="color:#25A839;">
              <svg width="10" height="10" viewBox="0 0 12 12"><polygon points="7,0 2,7 6,7 4,12 10,5 6,5" fill="#25A839"/></svg>
              <span>${stage >= 3 ? "B2夜提" : "明天自提"}</span>
            </div>
          </div>
          <div class="strip-thumbs">
            ${DATA.promoStrips.grocery.map((it) => `
              <div class="mini-prod">
                <div class="mini-thumb"><img src="${esc(it.img)}" alt="${esc(it.label)}" loading="lazy" /></div>
                <div class="mini-price">¥${esc(it.price)}</div>
              </div>
            `).join("")}
          </div>
        </div>

        <div class="promo-strip" data-act="open-promo" data-val="SUBSIDY">
          <div class="strip-left">
            <div class="strip-tag-pink">疯狂<br/>12.12</div>
            <div class="strip-title">百亿补贴</div>
            <div class="strip-sub" style="color:#C08A3E;">
              <svg width="10" height="10" viewBox="0 0 12 12"><polygon points="6,0 11,2.5 9.5,8.5 6,12 2.5,8.5 1,2.5" fill="#C08A3E"/></svg>
              <span>${stage >= 3 ? "旧物置换" : "官方补贴"}</span>
            </div>
          </div>
          <div class="strip-thumbs">
            ${DATA.promoStrips.subsidy.map((it) => `
              <div class="mini-prod">
                <div class="mini-thumb"><img src="${esc(it.img)}" alt="${esc(it.label)}" loading="lazy" /></div>
                <div class="mini-price">¥${esc(it.price)}</div>
              </div>
            `).join("")}
          </div>
        </div>

        <div class="waterfall">
          ${list.map((p, idx) => `
            <div class="prod-card" data-prod="${esc(p.id)}">
              <div class="poster-box">${renderPosterCard(p, stage, false)}</div>
              <div class="prod-body">
                <div class="prod-title-row">
                  ${p.isBrand ? `<span class="brand-tag">${stage >= 4 ? "遗物" : "品牌"}</span>` : ""}
                  <span class="prod-title">${esc(stage >= 3 ? p.anomalyTitle : p.normalTitle)}</span>
                </div>
                <div class="flash-pill">
                  <span class="flash-left">${esc(p.discountLabel)}</span>
                  <span class="flash-timer" data-flash-timer="1">${formatTimer(idx % 3)}</span>
                </div>
                <div class="prod-price-row">
                  <span class="last-60">${stage >= 3 ? "子时截单" : "最后60分钟"}</span>
                  <span class="yen">¥</span>
                  <span class="price-big">${esc(p.priceText)}</span>
                  <span class="sold-txt">${esc(stage >= 2 ? p.anomalySoldText : p.soldCountText)}</span>
                </div>
              </div>
            </div>
          `).join("")}
        </div>
      </div>
    `;
  }

  function renderPromoChannel(channelKey, stage) {
    const metaMap = {
      FLASH_SALE: { title: "限时秒杀", sub: "整点开抢 · 拍下锁单不退", bg: "#E02E24" },
      NINE_NINE: { title: "9块9特卖", sub: "打破底价 · 老宅清仓旧货", bg: "#D84315" },
      SUBSIDY: { title: "百亿补贴", sub: "官方补贴 · 假一赔十", bg: "#231934" }
    };
    const meta = metaMap[channelKey] || metaMap.FLASH_SALE;
    const items = channelKey === "NINE_NINE"
      ? DATA.products.filter((p) => parseFloat(p.priceText) <= 30)
      : channelKey === "SUBSIDY"
        ? DATA.products.filter((p) => p.isBrand || p.category === "数码")
        : DATA.products;

    return `
      <div class="sub-header" style="background:${meta.bg};color:#FFF;border-bottom:none;">
        <button class="icon-btn" data-act="back">返回</button>
        <div style="text-align:center;">
          <div style="font-size:16.5px;font-weight:900;">${esc(meta.title)}</div>
          <div style="font-size:10.5px;color:#FFE082;">${esc(meta.sub)} · 剩余 <span data-flash-timer="1">${formatTimer(2)}</span></div>
        </div>
        <button class="icon-btn" data-act="share-promo" data-val="${esc(meta.title)}" style="color:#FFD54F;">口令</button>
      </div>
      <div class="main-scroll" style="padding:10px;">
        ${items.map((p, idx) => {
          const pct = Math.min(99, 82 + ((idx * 5) % 17));
          return `
            <div data-prod="${esc(p.id)}" style="background:#FFF;border-radius:10px;padding:10px;margin-bottom:8px;display:flex;gap:10px;align-items:center;cursor:pointer;">
              <div style="width:94px;height:94px;border-radius:7px;overflow:hidden;position:relative;flex-shrink:0;">
                <img src="${esc(p.posterImg)}" alt="${esc(p.posterHeadline)}" style="width:100%;height:100%;object-fit:cover;display:block;" />
                <span style="position:absolute;left:0;top:0;background:#E02E24;color:#FFF;font-size:9px;font-weight:700;padding:1.5px 5px;border-bottom-right-radius:6px;">${esc(p.discountLabel)}</span>
              </div>
              <div style="flex:1;overflow:hidden;">
                <div style="font-size:13.5px;font-weight:700;line-height:1.35;display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden;">
                  ${esc(stage >= 2 ? p.anomalyTitle : p.normalTitle)}
                </div>
                <div style="margin-top:6px;display:flex;align-items:center;gap:6px;">
                  <div style="flex:1;height:11px;background:#FFEBEE;border-radius:99px;overflow:hidden;">
                    <div style="width:${pct}%;height:100%;background:linear-gradient(90deg,#FF6A00,#E02E24);"></div>
                  </div>
                  <span style="font-size:10.5px;color:#E02E24;font-weight:700;flex-shrink:0;">${stage >= 2 ? esc(p.anomalySoldText) : `已抢${pct}%`}</span>
                </div>
                <div style="margin-top:8px;display:flex;justify-content:space-between;align-items:center;">
                  <div>
                    <span style="color:#E02E24;font-size:12px;font-weight:800;">¥</span>
                    <strong style="color:#E02E24;font-size:19px;font-weight:900;">${esc(p.priceText)}</strong>
                    <s style="color:#999;font-size:11px;margin-left:3px;">¥${esc(p.originalPriceText)}</s>
                  </div>
                  <span style="background:#E02E24;color:#FFF;font-size:12px;font-weight:800;padding:5px 12px;border-radius:6px;">${stage >= 3 ? "应单" : "马上抢"}</span>
                </div>
              </div>
            </div>
          `;
        }).join("")}
      </div>
    `;
  }

  function renderSearch(stage) {
    const q = ui.searchQuery.trim().toLowerCase();
    const matched = !q
      ? DATA.products
      : DATA.products.filter((p) =>
          p.normalTitle.toLowerCase().includes(q) ||
          p.anomalyTitle.toLowerCase().includes(q) ||
          p.posterHeadline.toLowerCase().includes(q) ||
          q.includes("402") ||
          q.includes("幸福里")
        );
    const list = matched.length ? matched : DATA.products;
    const forceEerie = stage >= 1 || q.includes("幸福里") || q.includes("402") || q.includes("红布条");

    return `
      <div class="sub-header" style="gap:8px;">
        <button class="icon-btn" data-act="back" style="flex-shrink:0;">返回</button>
        <input id="searchInputBox" value="${esc(ui.searchQuery)}" placeholder="搜商品或幸福里门牌号（如：402 / 李秀兰）" style="flex:1;height:36px;border:1px solid #E0E0E0;background:#F5F5F5;border-radius:8px;padding:0 10px;font-size:13px;outline:none;" />
        <button class="icon-btn" data-act="run-search" style="color:#E02E24;flex-shrink:0;">搜索</button>
      </div>
      <div style="background:#FFF;padding:8px 12px 10px;border-bottom:1px solid #EBEBEB;display:flex;gap:7px;flex-wrap:wrap;">
        ${DATA.hotSearchTags.map((tag) => `
          <span data-stag="${esc(tag)}" style="background:${tag.includes("402") || tag === "红布条" ? "#FFF2F1" : "#F3F3F3"};color:${tag.includes("402") || tag === "红布条" ? "#E02E24" : "#333"};font-size:12px;padding:5px 11px;border-radius:99px;cursor:pointer;">${esc(tag)}</span>
        `).join("")}
      </div>
      <div class="main-scroll" style="padding:10px;">
        ${list.map((p) => `
          <div data-prod="${esc(p.id)}" style="background:#FFF;border-radius:9px;padding:9px;margin-bottom:8px;display:flex;gap:10px;align-items:center;cursor:pointer;">
            <img src="${esc(p.posterImg)}" alt="" style="width:64px;height:64px;border-radius:6px;object-fit:cover;flex-shrink:0;" />
            <div style="flex:1;overflow:hidden;">
              <div style="font-size:13.5px;font-weight:700;line-height:1.35;color:#151516;">${esc(forceEerie ? p.anomalyTitle : p.normalTitle)}</div>
              <div style="font-size:12px;color:#E02E24;font-weight:800;margin-top:5px;">拼单价 ¥${esc(p.priceText)} · <span style="font-weight:500;color:#888;">${esc(forceEerie ? p.anomalySoldText : p.soldCountText)}</span></div>
            </div>
          </div>
        `).join("")}
      </div>
    `;
  }

  function renderSlash(stage) {
    const cuts = state.slashCount + state.savedTokenAssists.length;
    const remMap = ["0.50", "0.10", "0.01", "0.001", "0.0001"];
    const rem = cuts < remMap.length ? remMap[cuts] : "0.00001";
    const pct = cuts === 0 ? "99.90" : cuts === 1 ? "99.98" : cuts === 2 ? "99.99" : "99.999";
    const isEerieRitual = state.slashCount >= 3 || stage >= 3;
    const bannerSrc = isEerieRitual ? DATA.sceneImages.slashEerie : DATA.sceneImages.slashNormal;

    const helpers = [
      ...state.savedTokenAssists.map((a) => ({ name: `口令好友「${esc(a.helperAlias)}」`, loc: `刚刚 · ${esc(a.folkloreNote)}`, cut: esc(a.cutText), eerie: true })),
      ...DATA.slashHelpers.slice(0, Math.min(DATA.slashHelpers.length, state.slashCount + 1))
    ];

    return `
      <div class="sub-header red">
        <button class="icon-btn" data-act="back">返回</button>
        <span style="font-weight:900;">${isEerieRitual ? "砍价借运 · 房间#" + state.roomCode : "砍价免费拿 · 现金直提"}</span>
        <button class="icon-btn" data-act="share-slash" style="color:#FFD54F;">发口令</button>
      </div>
      <div class="main-scroll" style="background:linear-gradient(180deg,${isEerieRitual ? "#540C09,#1E0505" : "#E02E24,#B5160E"});padding:14px;">
        <div style="background:#FFFBF2;border:2px solid #FFD54F;border-radius:16px;overflow:hidden;text-align:center;">
          <div style="width:100%;aspect-ratio:16/9;position:relative;overflow:hidden;background:#2A0806;">
            <img src="${esc(bannerSrc)}" alt="免单主视觉" style="width:100%;height:100%;object-fit:cover;display:block;" />
            <div style="position:absolute;inset:0;background:linear-gradient(180deg,rgba(0,0,0,0.32),transparent 45%,rgba(255,251,242,0.96) 100%);"></div>
            <span style="position:absolute;top:10px;left:50%;transform:translateX(-50%);background:rgba(122,12,8,0.88);border:1px solid #FFD54F;color:#FFD54F;font-size:11px;font-weight:800;padding:3px 12px;border-radius:99px;white-space:nowrap;">
              ${state.slashCount >= 5 ? "今晚子时替身免单契（已按手印锁单）" : isEerieRitual ? "500.00元买路零钱（差一分尾子压箱底）" : "500.00元现金大红包（满额直接打款零钱）"}
            </span>
          </div>

          <div style="padding:4px 16px 16px;">
            <div style="font-size:13px;color:#444;">已砍 499.${cuts === 0 ? "50" : "99"}+ 元，仅差最后</div>
            <div style="color:#E02E24;font-size:34px;font-weight:900;margin:2px 0;font-variant-numeric:tabular-nums;">${rem}<span style="font-size:15px;"> 元</span></div>
            <div style="height:12px;background:#FFCDD2;border-radius:99px;overflow:hidden;margin:8px 0 5px;">
              <div style="width:99.6%;height:100%;background:linear-gradient(90deg,#FF6A00,#E02E24);"></div>
            </div>
            <div style="font-size:11px;color:${isEerieRitual ? "#8E1610" : "#777"};margin-bottom:10px;">当前进度 ${pct}%，老规矩留一分尾子需活人应声</div>
            ${ui.lastWheelMsg ? `<div style="background:#FFF3E0;border:1px solid #FFE0B2;color:#B71C1C;font-size:12px;font-weight:700;padding:8px;border-radius:8px;margin-bottom:12px;">${esc(ui.lastWheelMsg)}</div>` : ""}
            <button class="btn-pill btn-red" data-act="do-slash" style="color:#FFD54F;margin-bottom:8px;">
              ${state.slashCount === 0 ? "免费砍第一刀（必得大额暴击）" : state.slashCount < 4 ? "再砍一刀 冲刺免单提现" : `按红手印继续强砍尾款（已砍${state.slashCount}刀）`}
            </button>
            <button class="btn-pill btn-gold" data-act="share-slash">复制夕口令拉朋友帮砍（内嵌状态链·免服务器）</button>
          </div>
        </div>

        <div style="margin-top:12px;background:rgba(0,0,0,0.28);border:1px solid rgba(255,213,79,0.35);border-radius:14px;padding:14px;color:#FFF;">
          <div style="color:#FFD54F;font-size:14px;font-weight:800;margin-bottom:8px;">好友助力记录（共 ${helpers.length} 人应声）</div>
          ${helpers.map((h) => `
            <div style="display:flex;justify-content:space-between;align-items:center;padding:8px 0;border-bottom:1px solid rgba(255,255,255,0.12);">
              <div style="padding-right:8px;">
                <div style="font-size:13.5px;font-weight:700;color:${h.eerie ? "#FFCDD2" : "#FFF"};">${h.name}</div>
                <div style="font-size:11.5px;color:rgba(255,255,255,0.75);line-height:1.4;">${h.loc}</div>
              </div>
              <strong style="color:#FFD54F;font-size:12.5px;flex-shrink:0;">${h.cut}</strong>
            </div>
          `).join("")}
        </div>
      </div>
    `;
  }

  function renderOrchard(stage) {
    const night = state.orchardWaterCount >= 3 || stage >= 2;
    const bgImg = night ? DATA.sceneImages.orchardNight : DATA.sceneImages.orchardDay;
    const feeds = night
      ? [
          "7栋502王姨 收到果园寄来的纸箱：箱底全是湿黄泥和纸钱灰，没敢往屋里搬",
          "品种变更记录：您种在幸福里7栋地基下的老歪脖槐已扎穿三楼水管，枝头挂满红布条",
          "402租客 连续三天断浇，昨晚树上第四颗红果裂开，里面嵌着他的证件照"
        ]
      : [
          "邻居 [7栋502王姨] 刚刚浇水 3 次，距离一箱红富士成熟还差 1.2%",
          "好友 [二姨] 来您的果园借走了 5g 晨露",
          "果园播报：今日已有 12,480 位用户免费收到包邮十斤洛川苹果"
        ];

    return `
      <div class="main-scroll" style="background:#F5F5F3;">
        <div class="orchard-stage">
          <img class="orchard-bg-img" src="${esc(bgImg)}" alt="果园实景" />
          <div class="orchard-scrim"></div>

          <div style="position:relative;z-index:3;display:flex;justify-content:space-between;align-items:center;padding:10px 12px;">
            <button class="icon-btn" data-act="back" style="background:rgba(0,0,0,0.38);color:#FFF;border-radius:99px;padding:4px 10px;">返回</button>
            <span style="background:rgba(0,0,0,0.56);padding:4px 11px;border-radius:99px;font-size:11px;font-weight:700;border:1px solid rgba(255,255,255,0.2);">
              ${night ? "品种：幸福里7栋地基老歪脖槐（已挂红布条）" : `品种：洛川脆甜红富士（成熟度 98.${Math.min(9, state.orchardWaterCount + 4)}%）`}
            </span>
            <button class="icon-btn" data-act="share-orchard" style="background:rgba(0,0,0,0.38);color:#FFD54F;border-radius:99px;padding:4px 10px;">合种</button>
          </div>

          ${ui.orchardRippling ? `<div class="water-ripple"></div>` : ""}

          ${state.orchardWaterCount >= 2 || stage >= 1 ? `
            <button class="fruit-hotspot-btn" data-act="orchard-fruit">
              第4颗红果裂开了 · 点击凑近看看
            </button>` : ""}

          <div style="position:absolute;left:12px;right:12px;bottom:12px;z-index:3;display:flex;justify-content:space-between;align-items:center;">
            <span style="background:rgba(0,0,0,0.62);padding:7px 11px;border-radius:10px;font-size:12px;font-weight:600;">
              ${night ? `剩余生水：${state.orchardGrams}g（已浇${state.orchardWaterCount}次）` : `剩余水滴：${state.orchardGrams}g（每次10g）`}
            </span>
            <button data-act="water-tree" style="border:none;border-radius:99px;padding:11px 18px;background:${night ? "#8B1813" : "#1E88E5"};color:#FFF;font-weight:800;font-size:13px;cursor:pointer;box-shadow:0 4px 12px rgba(0,0,0,0.35);">
              ${night ? "浇一瓢子时生水 (-10g)" : "浇水 10g（加速成熟）"}
            </button>
          </div>
        </div>

        <div style="padding:12px;">
          <div style="background:#FFF;border-radius:12px;padding:12px;margin-bottom:10px;">
            <div style="font-size:14px;font-weight:800;margin-bottom:6px;">${night ? "同栋果园异动记录" : "果园邻居动态"}</div>
            ${feeds.map((f) => `<div style="font-size:12px;color:${night ? "#6E1612" : "#555"};line-height:1.55;margin:3px 0;">· ${esc(f)}</div>`).join("")}
          </div>
          <div style="font-size:13.5px;font-weight:800;margin:4px 4px 8px;color:#222;">${night ? "子时养槐领水任务" : "做任务免费领水滴"}</div>
          ${DATA.orchardTasks.map((t) => `
            <div style="background:#FFF;border-radius:10px;padding:10px 12px;margin-bottom:8px;display:flex;justify-content:space-between;align-items:center;">
              <div style="padding-right:8px;">
                <div style="font-size:13px;font-weight:600;line-height:1.4;">${esc(night ? t.eerie : t.normal)}</div>
                <div style="font-size:11.5px;color:#39B54A;margin-top:2px;">奖励 +${t.grams}g 水滴</div>
              </div>
              <button data-task="${esc(t.id)}" ${state.completedTasks[t.id] ? "disabled" : ""} style="border:none;border-radius:99px;padding:7px 14px;background:${state.completedTasks[t.id] ? "#BDBDBD" : "#39B54A"};color:#FFF;font-size:12px;font-weight:700;cursor:pointer;flex-shrink:0;">
                ${state.completedTasks[t.id] ? "已应允" : "领水滴"}
              </button>
            </div>
          `).join("")}
        </div>
      </div>
    `;
  }

  function renderGrocery(stage) {
    const eerie = stage >= 2 || ui.groceryTab === "23:00尾货清仓";
    const items = ui.groceryTab === "今日爆款" ? DATA.groceryItems : DATA.groceryItems.filter((x) => x.tab === ui.groceryTab);
    let totalCnt = 0, totalSum = 0;
    Object.entries(state.groceryCart).forEach(([id, c]) => {
      const it = DATA.groceryItems.find((g) => g.id === id);
      if (it && c > 0) { totalCnt += c; totalSum += it.price * c; }
    });

    return `
      <div style="background:${eerie ? "#1E3524" : "#25A839"};color:#FFF;padding-bottom:10px;flex-shrink:0;">
        <div style="display:flex;justify-content:space-between;align-items:center;padding:10px 12px;">
          <button class="icon-btn" data-act="back">返回</button>
          <span style="font-size:16.5px;font-weight:900;">夕夕买菜 · 次日16点自提</span>
          <button class="icon-btn" data-act="share-grocery">凑单</button>
        </div>
        <div style="margin:0 12px;background:#FFF;color:#151516;border-radius:10px;padding:10px;display:flex;justify-content:space-between;align-items:center;">
          <div style="padding-right:8px;">
            <div style="font-size:13px;font-weight:800;">自提点：幸福里7栋地下B2消防门旁3号冷柜</div>
            <div style="font-size:11.5px;color:${state.groceryDistance <= 3 ? "#E02E24" : "#666"};margin-top:2px;">
              ${state.groceryDistance === 0 ? "团长：李秀兰 · 距您 0 米（冷柜已贴近您门外）" : `团长：李秀兰 · 距您 ${state.groceryDistance} 米 · 满0.01元免配送费`}
            </div>
          </div>
          <button data-act="open-locker-photo" style="border:1px solid #25A839;background:#E8F5E9;color:#25A839;border-radius:6px;padding:5px 8px;font-size:11px;font-weight:700;cursor:pointer;flex-shrink:0;">冷柜实景图</button>
        </div>
      </div>

      <div style="display:flex;gap:8px;overflow-x:auto;background:#FFF;padding:8px 12px;flex-shrink:0;border-bottom:1px solid #F0F0F0;">
        ${DATA.groceryTabs.map((t) => `
          <span data-gtab="${esc(t)}" style="white-space:nowrap;padding:5px 13px;border-radius:99px;font-size:12.5px;cursor:pointer;background:${ui.groceryTab === t ? (t.includes("23:00") ? "#E02E24" : "#25A839") : "#F2F2F2"};color:${ui.groceryTab === t ? "#FFF" : "#333"};font-weight:${ui.groceryTab === t ? 700 : 400};">${esc(t)}</span>
        `).join("")}
      </div>

      <div class="main-scroll" style="padding:10px;">
        ${items.map((it) => {
          const qty = state.groceryCart[it.id] || 0;
          return `
            <div style="background:#FFF;border-radius:10px;padding:11px;margin-bottom:8px;">
              <div style="display:flex;gap:10px;align-items:center;">
                <div style="width:76px;height:76px;border-radius:8px;overflow:hidden;position:relative;flex-shrink:0;background:#F4F4F4;">
                  <img src="${esc(it.img)}" alt="${esc(it.normalName)}" style="width:100%;height:100%;object-fit:cover;display:block;" loading="lazy" />
                  <span style="position:absolute;left:0;top:0;background:#E02E24;color:#FFF;font-size:8.5px;font-weight:700;padding:1.5px 4.5px;border-bottom-right-radius:6px;">${esc(it.tag)}</span>
                </div>
                <div style="flex:1;overflow:hidden;">
                  <div style="font-size:14px;font-weight:800;line-height:1.32;">${esc(eerie ? it.anomalyName : it.normalName)}</div>
                  <div style="font-size:11.5px;color:#999;margin-top:2px;">${esc(it.spec)}</div>
                  <div style="margin-top:7px;display:flex;justify-content:space-between;align-items:center;">
                    <div>
                      <strong style="color:#E02E24;font-size:17px;">¥${it.price}</strong>
                      <s style="color:#999;font-size:11px;margin-left:3px;">¥${esc(it.orig)}</s>
                    </div>
                    <div style="display:flex;align-items:center;gap:6px;">
                      ${qty > 0 ? `
                        <button data-grem="${esc(it.id)}" style="width:26px;height:26px;border-radius:50%;border:1px solid #E02E24;background:#FFF;color:#E02E24;font-weight:800;cursor:pointer;">-</button>
                        <strong style="font-size:13px;min-width:14px;text-align:center;">${qty}</strong>
                      ` : ""}
                      <button data-gadd="${esc(it.id)}" style="border:none;border-radius:99px;background:#E02E24;color:#FFF;padding:5px 11px;font-size:12px;font-weight:700;cursor:pointer;">
                        ${qty > 0 ? "+1" : "加入菜篮"}
                      </button>
                    </div>
                  </div>
                </div>
              </div>
              <div style="margin-top:8px;background:${eerie ? "#FFF3F0" : "#F7F8F7"};color:${eerie ? "#8A1C17" : "#555"};font-size:11.5px;padding:6px 8px;border-radius:6px;line-height:1.45;">
                ${esc(eerie ? it.anomalyNote : it.note)}
              </div>
            </div>
          `;
        }).join("")}
      </div>

      <div style="background:#FFF;border-top:1px solid #EBEBEB;padding:9px 14px;display:flex;justify-content:space-between;align-items:center;flex-shrink:0;">
        <div>
          <div>合计 <strong style="color:#E02E24;font-size:20px;font-variant-numeric:tabular-nums;">¥${totalSum.toFixed(2)}</strong></div>
          <div style="font-size:11px;color:#999;">${totalCnt === 0 ? "选1件即可预约明日16:00自提" : `已选 ${totalCnt} 件 · 存入B2车库3号柜`}</div>
        </div>
        <button data-act="grocery-submit" style="border:none;border-radius:99px;background:#E02E24;color:#FFF;padding:11px 18px;font-size:13.5px;font-weight:800;cursor:pointer;">
          ${totalCnt === 0 ? "一键凑单自提" : `立即锁单自提(${totalCnt})`}
        </button>
      </div>
    `;
  }

  function renderDetail(prodId, stage) {
    const p = DATA.products.find((x) => x.id === prodId) || DATA.products[0];
    const skus = stage >= 1 ? [...p.skuOptions, p.anomalySkuOption] : p.skuOptions;
    const selSku = ui.selectedSku || 0;

    return `
      <div class="sub-header">
        <button class="icon-btn" data-act="back">返回</button>
        <div style="display:flex;gap:16px;font-size:14px;">
          <span data-mtype="0" style="cursor:pointer;color:${ui.detailMediaTab === 0 ? "#E02E24" : "#222"};font-weight:${ui.detailMediaTab === 0 ? 800 : 400};border-bottom:2px solid ${ui.detailMediaTab === 0 ? "#E02E24" : "transparent"};padding-bottom:2px;">商品主图</span>
          <span data-mtype="1" style="cursor:pointer;color:${ui.detailMediaTab === 1 ? "#E02E24" : "#222"};font-weight:${ui.detailMediaTab === 1 ? 800 : 400};border-bottom:2px solid ${ui.detailMediaTab === 1 ? "#E02E24" : "transparent"};padding-bottom:2px;">买家晒图(1)</span>
        </div>
        <button class="icon-btn" data-act="share-prod" data-val="${esc(p.id)}" style="color:#E02E24;">夕口令</button>
      </div>
      <div class="main-scroll">
        ${ui.detailMediaTab === 0 ? `
          <div class="poster-box">
            ${renderPosterCard(p, stage, true)}
            <span data-mtype="1" style="position:absolute;right:10px;bottom:32px;background:rgba(0,0,0,0.75);color:#FFF;font-size:11px;font-weight:700;padding:5px 11px;border-radius:99px;cursor:pointer;border:1px solid rgba(255,255,255,0.28);">点此看买家实拍晒图 &gt;</span>
          </div>
        ` : `
          <div style="background:#121315;">
            <div class="buyer-photo-stage ${ui.photoZoomed ? "zoomed" : ""}" data-act="zoom-buyer-photo" data-prod-id="${esc(p.id)}">
              <img class="buyer-raw-img ${ui.photoZoomed ? "zoomed" : ""}" src="${esc(p.buyerImg)}" alt="买家实拍原图" style="transform-origin:${esc(p.zoomOrigin)};" />
              <span style="position:absolute;right:10px;bottom:10px;background:rgba(0,0,0,0.82);color:#FFF;font-size:11px;font-weight:700;padding:5px 11px;border-radius:99px;border:1px solid rgba(255,255,255,0.22);">
                ${ui.photoZoomed ? "正在放大 2.4x 凝视异常细节..." : "点击放大 2.4x 查验原图细节"}
              </span>
            </div>
            <div style="color:#D8D8D8;font-size:12px;padding:9px 12px;line-height:1.45;">买家原帖配文：「${esc(p.buyerRawCaption)}」</div>
          </div>
        `}

        <div style="background:linear-gradient(90deg,#E02E24,#FF512F);color:#FFF;padding:10px 12px;display:flex;justify-content:space-between;align-items:center;">
          <div>拼单价 ¥<strong style="font-size:26px;">${esc(p.priceText)}</strong> <s style="opacity:0.75;font-size:12px;">¥${esc(p.originalPriceText)}</s></div>
          <div style="text-align:right;font-size:11.5px;"><strong>${esc(p.discountLabel)}</strong><br/>距结束 <span data-flash-timer="1">${formatTimer(1)}</span></div>
        </div>

        <div style="background:#FFF;padding:12px;margin-bottom:8px;">
          <div style="font-size:15.5px;font-weight:800;line-height:1.38;">${esc(stage >= 2 ? p.anomalyTitle : p.normalTitle)}</div>
          <div style="font-size:12px;color:#999;margin:10px 0 6px;">选择款式规格：</div>
          ${skus.map((s, i) => {
            const active = i === selSku;
            const isEerieSku = s === p.anomalySkuOption;
            return `
              <div data-sku-idx="${i}" style="padding:8px 10px;margin:4px 0;border-radius:6px;font-size:12.5px;cursor:pointer;background:${active ? "#FFF2F1" : "#F6F6F6"};color:${isEerieSku || active ? "#E02E24" : "#222"};font-weight:${active ? 700 : 400};border:1px solid ${active ? "#E02E24" : "transparent"};">${esc(s)}</div>
            `;
          }).join("")}
        </div>

        <div style="background:#FFF;padding:12px;margin-bottom:8px;">
          <div style="font-size:12.5px;font-weight:700;color:#333;margin-bottom:8px;">2人在拼单，可直接参与（0.18秒极速成团）</div>
          <div style="display:flex;justify-content:space-between;align-items:center;">
            <div>
              <div style="font-size:13.5px;font-weight:700;">${esc(p.partner)}</div>
              <div style="font-size:11.5px;color:#E02E24;">还差 1 人拼成 · 剩余 <span data-flash-timer="1">${formatTimer(2)}</span></div>
            </div>
            <button data-act="quick-match" data-prod-id="${esc(p.id)}" style="border:none;border-radius:6px;background:#E02E24;color:#FFF;padding:8px 14px;font-size:13px;font-weight:700;cursor:pointer;">去拼单</button>
          </div>
        </div>

        <div style="background:#FFF;padding:12px 12px 20px;">
          <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:10px;">
            <strong style="font-size:14px;">商品评价（好评率 99.4%）</strong>
            <span data-mtype="1" style="font-size:11.5px;color:#E02E24;font-weight:700;cursor:pointer;">点上方【买家晒图】验看原图 &gt;</span>
          </div>
          ${p.reviews.map((r, rIdx) => `
            <div style="padding-top:${rIdx > 0 ? "10px" : "0"};border-top:${rIdx > 0 ? "1px solid #EBEBEB" : "none"};margin-bottom:10px;">
              <div style="font-size:12px;color:#999;">${esc(r.user)} · ${esc(r.spec)}</div>
              <div style="font-size:13.5px;margin-top:4px;line-height:1.45;">${esc(r.normal)}</div>
              ${r.append ? `<div style="font-size:13px;color:#B71C1C;font-weight:600;margin-top:6px;line-height:1.45;">${esc(r.append)}</div>` : ""}
              ${r.replies && r.replies.length ? `
                <div style="background:#F7F7F8;border-radius:8px;padding:10px;margin-top:8px;">
                  <div style="font-size:11px;color:#666;font-weight:700;margin-bottom:6px;">晒图评论区（共 ${r.replies.length * 19} 条回复）</div>
                  ${r.replies.map((rep) => `
                    <div style="margin-bottom:7px;">
                      <div style="display:flex;justify-content:space-between;font-size:11.5px;">
                        <strong style="color:${rep.lateNight ? "#E02E24" : "#444"};">${esc(rep.author)}${rep.lateNight ? " · 03:44回复" : ""}</strong>
                        <span style="color:#999;">赞 ${esc(rep.likes)}</span>
                      </div>
                      <div style="font-size:12.5px;color:${rep.lateNight ? "#6E110D" : "#262626"};line-height:1.45;">${esc(rep.text)}</div>
                    </div>
                  `).join("")}
                </div>
              ` : ""}
            </div>
          `).join("")}
        </div>
      </div>
      <div style="display:flex;height:54px;background:#FFF;border-top:1px solid #EBEBEB;flex-shrink:0;">
        <div data-act="open-prod-chat" data-prod-id="${esc(p.id)}" style="width:62px;display:flex;flex-direction:column;align-items:center;justify-content:center;font-size:11.5px;cursor:pointer;"><strong>客服</strong><span style="color:#25A839;font-size:9.5px;">在线</span></div>
        <div data-act="share-prod" data-val="${esc(p.id)}" style="width:66px;display:flex;flex-direction:column;align-items:center;justify-content:center;font-size:11.5px;cursor:pointer;"><strong>夕口令</strong><span style="color:#FF6A00;font-size:9.5px;">拉友拼</span></div>
        <div data-act="quick-match" data-prod-id="${esc(p.id)}" style="flex:1;background:#F5ABA7;color:#FFF;display:flex;flex-direction:column;align-items:center;justify-content:center;cursor:pointer;font-size:12px;"><strong>¥${esc(p.originalPriceText)}</strong><span>单独购买</span></div>
        <div data-act="quick-match" data-prod-id="${esc(p.id)}" style="flex:1.25;background:#E02E24;color:#FFF;display:flex;flex-direction:column;align-items:center;justify-content:center;cursor:pointer;font-size:12.5px;"><strong>¥${esc(p.priceText)}</strong><span>${stage >= 3 ? "按手印成团" : "发起拼单"}</span></div>
      </div>
    `;
  }

  function renderVideo(stage) {
    const v = DATA.videos[ui.videoIdx % DATA.videos.length];
    const eerie = stage >= 1;
    const coms = eerie ? v.eerieCom : v.normalCom;
    const liked = !!state.likedVideos[v.id];

    return `
      <div class="video-stage">
        <img class="video-bg-img" src="${esc(v.img)}" alt="${esc(v.author)}" />
        <div class="video-scanlines"></div>
        <div class="video-scrim"></div>

        <div style="position:relative;z-index:3;display:flex;justify-content:space-between;align-items:center;padding:12px 14px;">
          <span style="background:rgba(0,0,0,0.68);border:1px solid #FFD54F;color:#FFD54F;padding:5px 11px;border-radius:99px;font-size:11px;font-weight:700;">
            ${eerie ? "领现金卡在 19.999元 · 夜间监控回放" : "刷视频领20元：已攒 19.99 元"}
          </span>
          <span style="background:rgba(0,0,0,0.58);color:#A5D6A7;padding:4px 9px;border-radius:6px;font-size:10.5px;font-family:monospace;">
            <span style="display:inline-block;width:6px;height:6px;border-radius:50%;background:#66BB6A;margin-right:5px;vertical-align:middle;"></span>${esc(v.camCode)}
          </span>
        </div>

        <div style="position:absolute;right:12px;top:44%;transform:translateY(-50%);z-index:4;display:flex;flex-direction:column;gap:12px;align-items:center;">
          <button data-act="like-video" data-val="${esc(v.id)}" style="border:1px solid ${liked ? "#E02E24" : "rgba(255,255,255,0.28)"};border-radius:99px;background:${liked ? "rgba(224,46,36,0.88)" : "rgba(0,0,0,0.6)"};color:#FFF;padding:7px 11px;font-size:11px;font-weight:700;cursor:pointer;">
            ${liked ? "已赞" : "赞"} ${esc(v.likes)}
          </button>
          <button data-act="toggle-vcom" style="border:1px solid rgba(255,255,255,0.25);border-radius:99px;background:rgba(0,0,0,0.6);color:#FFF;padding:7px 11px;font-size:11px;font-weight:700;cursor:pointer;">
            评 ${esc(v.comments)}
          </button>
          <button data-act="share-video" data-val="${esc(v.author)}" style="border:1px solid rgba(255,213,79,0.5);border-radius:99px;background:rgba(0,0,0,0.6);color:#FFD54F;padding:7px 11px;font-size:11px;font-weight:700;cursor:pointer;">
            发口令
          </button>
          <button data-act="next-video" style="border:none;border-radius:99px;background:#E02E24;color:#FFF;padding:8px 13px;font-size:11.5px;font-weight:800;cursor:pointer;box-shadow:0 4px 12px rgba(0,0,0,0.4);">
            下一条
          </button>
        </div>

        <div style="position:relative;z-index:3;padding:16px 84px 16px 14px;">
          <div style="font-size:15.5px;font-weight:800;">${esc(v.author)}</div>
          <div style="font-size:13px;color:#F0F0F0;margin-top:4px;line-height:1.45;">${esc(eerie ? v.eerie : v.normal)}</div>
          ${ui.videoCommentsOpen ? `
            <div style="background:rgba(16,18,20,0.72);backdrop-filter:blur(4px);border:1px solid rgba(255,255,255,0.14);border-radius:9px;padding:9px 10px;margin-top:10px;">
              ${coms.map((c) => `<div style="font-size:11.5px;color:${eerie ? "#FFCDD2" : "#FFF9C4"};line-height:1.48;margin:3px 0;">${esc(c)}</div>`).join("")}
            </div>
          ` : ""}
        </div>
      </div>
    `;
  }

  function renderChatList() {
    return `
      <div class="sub-header" style="justify-content:center;"><strong style="font-size:17px;">聊天</strong></div>
      <div class="main-scroll">
        ${DATA.chatThreads.map((t) => {
          const hist = state.chatHistories[t.id] || t.messages;
          const last = hist[hist.length - 1];
          const unread = state.readThreads[t.id] ? 0 : t.unread;
          return `
            <div data-act="open-thread" data-val="${esc(t.id)}" style="background:#FFF;padding:12px 14px;border-bottom:1px solid #EBEBEB;display:flex;align-items:center;gap:12px;cursor:pointer;">
              <img src="${esc(t.avatar)}" alt="${esc(t.title)}" style="width:46px;height:46px;border-radius:10px;object-fit:cover;flex-shrink:0;border:1px solid #EEE;" />
              <div style="flex:1;overflow:hidden;">
                <div style="display:flex;justify-content:space-between;align-items:center;">
                  <div><strong style="font-size:15px;">${esc(t.title)}</strong> <span style="background:#FFF2F1;color:#E02E24;font-size:9.5px;font-weight:700;padding:1px 4.5px;border-radius:3px;">${esc(t.role)}</span></div>
                  <span style="font-size:11px;color:#999;">${esc(last.time)}</span>
                </div>
                <div style="display:flex;justify-content:space-between;align-items:center;margin-top:4px;">
                  <span style="font-size:12.5px;color:#666;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">${esc(last.text)}</span>
                  ${unread ? `<span style="background:#E02E24;color:#FFF;font-size:10px;font-weight:700;padding:1px 6px;border-radius:99px;margin-left:6px;">${unread}</span>` : ""}
                </div>
              </div>
            </div>
          `;
        }).join("")}
      </div>
    `;
  }

  function renderChatDetail(threadId, stage) {
    const t = DATA.chatThreads.find((x) => x.id === threadId) || DATA.chatThreads[0];
    const msgs = state.chatHistories[t.id] || t.messages;
    const ctxProd = ui.chatContextProdId ? DATA.products.find((p) => p.id === ui.chatContextProdId) : null;
    const isTyping = ui.chatTypingThread === t.id;

    return `
      <div class="sub-header">
        <button class="icon-btn" data-act="back">返回</button>
        <div style="text-align:center;">
          <strong style="font-size:15px;">${esc(t.title)}</strong>
          <div style="font-size:10.5px;color:${isTyping ? "#E02E24" : "#25A839"};">${isTyping ? "对方正在输入..." : `${esc(t.role)} · 在线`}</div>
        </div>
        <span style="width:36px;"></span>
      </div>

      <div class="main-scroll" id="chatMsgScroll" style="padding:12px;">
        ${ctxProd ? `
          <div style="background:#FFF;border:1px solid #FFE0DE;border-radius:10px;padding:9px;margin-bottom:12px;display:flex;gap:10px;align-items:center;">
            <img src="${esc(ctxProd.posterImg)}" alt="" style="width:48px;height:48px;border-radius:6px;object-fit:cover;flex-shrink:0;" />
            <div style="flex:1;overflow:hidden;">
              <div style="font-size:12.5px;font-weight:700;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">${esc(stage >= 2 ? ctxProd.anomalyTitle : ctxProd.normalTitle)}</div>
              <div style="font-size:12px;color:#E02E24;font-weight:800;margin-top:2px;">¥${esc(ctxProd.priceText)}</div>
            </div>
            <button data-act="send-prod-card" data-tid="${esc(t.id)}" style="border:1px solid #E02E24;background:#FFF2F1;color:#E02E24;border-radius:99px;padding:4px 9px;font-size:11px;font-weight:700;cursor:pointer;flex-shrink:0;">发商品</button>
          </div>
        ` : ""}

        ${msgs.map((m) => `
          <div style="margin-bottom:11px;display:flex;flex-direction:column;align-items:${m.self ? "flex-end" : "flex-start"};">
            <div style="font-size:10.5px;color:#999;margin-bottom:3px;">${esc(m.sender)} · ${esc(m.time)}</div>
            <div style="display:flex;gap:8px;align-items:flex-start;max-width:88%;flex-direction:${m.self ? "row-reverse" : "row"};">
              ${!m.self ? `<img src="${esc(t.avatar)}" alt="" style="width:32px;height:32px;border-radius:8px;object-fit:cover;flex-shrink:0;" />` : ""}
              <div style="text-align:left;padding:9px 12px;border-radius:10px;font-size:13.5px;line-height:1.45;background:${m.self ? "#E02E24" : (m.alert ? "#FFF0EE" : "#FFF")};color:${m.self ? "#FFF" : (m.alert ? "#7D110C" : "#151516")};border:${m.alert ? "1px solid #E02E24" : "none"};">
                ${esc(m.text)}
              </div>
            </div>
          </div>
        `).join("")}
      </div>

      <div style="background:#FFF;padding:10px 12px;border-top:1px solid #EBEBEB;flex-shrink:0;">
        <div style="font-size:11px;color:#999;margin-bottom:6px;">点击快捷追问，或直接输入问题：</div>
        ${t.prompts.map((p, idx) => `
          <div data-prompt="${idx}" data-tid="${esc(t.id)}" style="background:#FFF5F4;border:1px solid #FFCDD2;color:#E02E24;font-size:12px;font-weight:600;padding:7px 10px;border-radius:8px;margin-bottom:6px;cursor:pointer;">${esc(p.q)}</div>
        `).join("")}
        <div style="display:flex;gap:8px;margin-top:6px;">
          <input id="chatFreeInput" placeholder="输入想问客服/团长的话..." style="flex:1;height:36px;border:1px solid #DDD;border-radius:18px;padding:0 12px;font-size:12.5px;outline:none;" />
          <button data-act="send-free-chat" data-tid="${esc(t.id)}" style="border:none;border-radius:18px;background:#E02E24;color:#FFF;padding:0 15px;font-size:12.5px;font-weight:700;cursor:pointer;">发送</button>
        </div>
      </div>
    `;
  }

  function renderOrderLogistics(orderId, stage) {
    const ord = DATA.orders.find((o) => o.id === orderId) || DATA.orders[0];
    const traces = stage >= 1 ? [...ord.eerieTrace, ...ord.normalTrace] : ord.normalTrace;

    return `
      <div class="sub-header">
        <button class="icon-btn" data-act="back">返回</button>
        <strong style="font-size:16px;">订单夜派轨迹</strong>
        <button class="icon-btn" data-act="open-thread" data-val="thread_grocery_leader" style="color:#E02E24;font-size:13px;">催派件</button>
      </div>
      <div class="main-scroll" style="padding:12px;">
        <div style="background:#FFF;border-radius:12px;padding:12px;margin-bottom:10px;display:flex;gap:10px;align-items:center;">
          <img src="${esc(ord.thumb)}" alt="" style="width:62px;height:62px;border-radius:8px;object-fit:cover;flex-shrink:0;" />
          <div style="flex:1;overflow:hidden;">
            <div style="font-size:12px;color:#E02E24;font-weight:800;">${esc(ord.shop)} · ${esc(ord.status)}</div>
            <div style="font-size:13.5px;font-weight:700;margin-top:3px;">${esc(ord.title)}</div>
            <div style="font-size:11.5px;color:#888;margin-top:2px;">承运人：${esc(ord.courier)} · 实付 ${esc(ord.paid)}</div>
          </div>
        </div>

        <div style="background:#FFF;border-radius:12px;padding:14px;">
          <div style="font-size:13.5px;font-weight:800;margin-bottom:12px;">实时派送节点（尾号 ${esc(state.deviceTail)}）</div>
          ${traces.map((line, idx) => `
            <div style="display:flex;gap:10px;padding-bottom:14px;position:relative;">
              <div style="display:flex;flex-direction:column;align-items:center;flex-shrink:0;padding-top:4px;">
                <span style="width:10px;height:10px;border-radius:50%;background:${idx === 0 ? "#E02E24" : "#CCC"};"></span>
                ${idx < traces.length - 1 ? `<span style="width:1.5px;flex:1;background:#E5E5E5;margin-top:4px;"></span>` : ""}
              </div>
              <div style="font-size:12.5px;line-height:1.5;color:${idx === 0 ? (stage >= 1 ? "#8A1C17" : "#E02E24") : "#555"};font-weight:${idx === 0 ? 700 : 400};">
                ${esc(line)}
              </div>
            </div>
          `).join("")}
        </div>
      </div>
    `;
  }

  function renderProfile(stage) {
    return `
      <div class="main-scroll" style="padding-bottom:20px;">
        <div style="background:#FFF;padding:16px;display:flex;justify-content:space-between;align-items:center;margin-bottom:8px;">
          <div style="display:flex;align-items:center;gap:12px;">
            <div style="width:52px;height:52px;border-radius:50%;background:#FFEBEE;border:1.5px solid #E02E24;color:#E02E24;display:flex;align-items:center;justify-content:center;font-weight:900;font-size:18px;">${esc(state.deviceTail.slice(-2))}</div>
            <div>
              <div style="font-size:17px;font-weight:900;">138****${esc(state.deviceTail)}</div>
              <div style="font-size:12px;color:${stage >= 2 ? "#E02E24" : "#999"};">${stage >= 2 ? "收货地址：幸福里7栋 · 房门未反锁" : "省钱月卡生效中 · 本月已省 142.00 元"}</div>
            </div>
          </div>
          <button data-act="share-slash" style="border:none;border-radius:99px;background:#FFF2F1;color:#E02E24;padding:6px 12px;font-size:12px;font-weight:700;cursor:pointer;">夕口令</button>
        </div>

        <div style="background:#FFF;padding:14px;margin-bottom:8px;">
          <div style="font-size:14.5px;font-weight:800;margin-bottom:8px;">我的订单（点击查看实时夜派轨迹）</div>
          ${DATA.orders.map((o) => `
            <div data-act="open-order" data-val="${esc(o.id)}" style="background:#F8F8F8;border-radius:9px;padding:10px;margin-bottom:8px;display:flex;gap:10px;align-items:center;cursor:pointer;">
              <img src="${esc(o.thumb)}" alt="" style="width:52px;height:52px;border-radius:7px;object-fit:cover;flex-shrink:0;" />
              <div style="flex:1;overflow:hidden;">
                <div style="display:flex;justify-content:space-between;font-size:11.5px;"><span style="color:#888;">${esc(o.shop)}</span><strong style="color:#E02E24;">${esc(o.status)} &gt;</strong></div>
                <div style="font-size:13.5px;font-weight:700;margin:3px 0;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">${esc(o.title)}</div>
                <div style="font-size:11.5px;color:${stage >= 1 ? "#8A1C17" : "#555"};line-height:1.4;display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden;">${esc((stage >= 1 ? o.eerieTrace : o.normalTrace)[0])}</div>
              </div>
            </div>
          `).join("")}
        </div>

        <div style="background:#FFF;padding:14px;margin-bottom:8px;">
          <div style="display:flex;justify-content:space-between;align-items:center;">
            <strong style="font-size:14.5px;">纯口令跨端互通（APP &lt;-&gt; GitHub Pages）</strong>
            <span style="color:#25A839;font-size:12px;font-weight:700;">免服务端直连</span>
          </div>
          <div style="font-size:11.5px;color:#888;margin:6px 0 10px;line-height:1.45;">
            全部进度与帮砍人名直接压入【夕口令】编码内。粘贴手机APP发来的口令，或生成网页口令复制回手机APP，即可双向无缝触发联动。当前房间：#${esc(state.roomCode)}
          </div>
          <div style="display:flex;gap:8px;">
            <button class="btn-pill btn-red" data-act="share-slash" style="padding:10px;font-size:12.5px;">生成/粘贴夕口令</button>
            <a href="pxx://share?pxx=${encodeSharePayload({ roomCode: state.roomCode, inviterTail: state.deviceTail, sceneType: "SLASH", itemTitle: "500元现金免单", cutCount: state.slashCount + 1, anomalyStage: stage, helperChain: state.savedTokenAssists })}" class="btn-pill btn-gold" style="padding:10px;font-size:12.5px;text-decoration:none;">唤醒安卓APP</a>
          </div>
        </div>

        <div style="background:#FFF;padding:14px;">
          <div style="font-size:14px;font-weight:800;margin-bottom:10px;">体验控制（当前侵蚀度 ${state.anomalyPoints}/100 · 阶段 ${stage}）</div>
          <label style="display:flex;justify-content:space-between;padding:7px 0;font-size:13px;cursor:pointer;">
            <span>突发高能突脸镜头（猫眼/红马甲/镜面/门缝）</span>
            <input type="checkbox" id="chkScare" ${state.jumpscareEnabled ? "checked" : ""} />
          </label>
          <label style="display:flex;justify-content:space-between;padding:7px 0;font-size:13px;cursor:pointer;">
            <span>民俗梆子与环境音效</span>
            <input type="checkbox" id="chkSound" ${state.soundEnabled ? "checked" : ""} />
          </label>
          <button class="btn-pill btn-dark" data-act="reset-all" style="margin-top:10px;font-size:12.5px;">
            一键恢复100%正常拼夕夕日常伪装（发给朋友前点此）
          </button>
        </div>
      </div>
    `;
  }

  function renderBottomNav(stage) {
    if (ui.sub) return "";
    const unread = totalUnread();
    return `
      <div class="bottom-nav">
        <div class="nav-item ${ui.tab === "HOME" ? "active" : ""}" data-tab="HOME">
          <svg width="22" height="22" viewBox="0 0 24 24"><path d="M12 3L22 11V21H15V14H9V21H2V11L12 3Z" fill="${ui.tab === "HOME" ? "#E02E24" : "none"}" stroke="${ui.tab === "HOME" ? "#E02E24" : "#666"}" stroke-width="1.8"/></svg>
          <span>首页</span>
        </div>
        <div class="nav-item ${ui.tab === "VIDEO" ? "active" : ""}" data-tab="VIDEO">
          <span class="nav-badge">3</span>
          <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="${ui.tab === "VIDEO" ? "#E02E24" : "#666"}" stroke-width="1.8"><rect x="3" y="4" width="18" height="16" rx="3"/><polygon points="10,8.5 16,12 10,15.5" fill="${ui.tab === "VIDEO" ? "#E02E24" : "#666"}"/></svg>
          <span>夕夕视频</span>
        </div>
        <div class="nav-item" data-act="open-slash">
          <span class="nav-1212">${stage >= 4 ? "03:44" : "12.12"}</span>
          <span>${stage >= 3 ? "点我应单" : "点我领券"}</span>
        </div>
        <div class="nav-item ${ui.tab === "CHAT" ? "active" : ""}" data-tab="CHAT">
          ${unread > 0 ? `<span class="nav-badge">${unread}</span>` : ""}
          <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="${ui.tab === "CHAT" ? "#E02E24" : "#666"}" stroke-width="1.8"><ellipse cx="12" cy="12" rx="9" ry="7.5"/><circle cx="8.5" cy="12" r="1" fill="#666"/><circle cx="12" cy="12" r="1" fill="#666"/><circle cx="15.5" cy="12" r="1" fill="#666"/></svg>
          <span>聊天</span>
        </div>
        <div class="nav-item ${ui.tab === "PROFILE" ? "active" : ""}" data-tab="PROFILE">
          <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="${ui.tab === "PROFILE" ? "#E02E24" : "#666"}" stroke-width="1.8"><circle cx="12" cy="12" r="9"/><circle cx="9" cy="11" r="1.2" fill="${stage >= 3 ? "#E02E24" : "#666"}"/><circle cx="15" cy="11" r="1.2" fill="${stage >= 3 ? "#E02E24" : "#666"}"/></svg>
          <span>个人中心</span>
        </div>
      </div>
    `;
  }

  function renderModals() {
    let html = "";
    if (ui.detectedToken) {
      const t = ui.detectedToken;
      html += `
        <div class="modal-backdrop">
          <div class="modal-card modal-red" style="text-align:center;">
            <span style="background:rgba(0,0,0,0.25);color:#FFD54F;font-size:11px;font-weight:700;padding:3px 10px;border-radius:99px;">
              ${t.isAckReceipt && t.roomCode === state.roomCode ? "已识别好友回执夕口令" : t.isAckReceipt ? "已识别接力夕口令（可继续帮砍）" : "已识别跨端拼夕夕口令"}
            </span>
            <div style="font-size:19px;font-weight:900;margin:12px 0 8px;">
              ${t.isAckReceipt ? `好友「${esc(t.helperAlias || "同城拼友")}」已替您应下一刀` : `尾号 ${esc(t.inviterTail)} 邀您帮砍一刀`}
            </div>
            <div style="background:#FFF;color:#222;border-radius:10px;padding:12px;margin-bottom:12px;">
              <div style="font-weight:800;font-size:13.5px;">拼单项目：${esc(t.itemTitle)}</div>
              <div style="color:#E02E24;font-size:12px;margin-top:4px;">房间 #${esc(t.roomCode)} · 内嵌 ${(t.helperChain || []).length} 条接力应声记录</div>
              ${!(t.isAckReceipt && t.roomCode === state.roomCode) ? `<input id="helperNameInput" placeholder="输入您的称呼（如：阿杰 / 对门邻居）" style="width:100%;margin-top:8px;padding:8px;border:1px solid #DDD;border-radius:6px;font-size:12.5px;" />` : ""}
            </div>
            <button class="btn-pill btn-gold" data-act="confirm-token" style="margin-bottom:8px;">
              ${t.isAckReceipt && t.roomCode === state.roomCode ? "立即合并回执入账" : "帮TA砍一刀（生成回执口令）"}
            </button>
            <div data-act="close-token" style="font-size:12px;opacity:0.78;cursor:pointer;padding:4px;">暂不帮砍</div>
          </div>
        </div>`;
    }

    if (ui.shareModal) {
      html += `
        <div class="modal-backdrop">
          <div class="modal-card">
            <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px;">
              <strong style="color:#E02E24;font-size:15.5px;">夕口令跨端分享 · ${esc(ui.shareModal.label)}</strong>
              <span style="background:#E8F5E9;color:#2E7D32;font-size:10.5px;font-weight:700;padding:2px 6px;border-radius:4px;">免服务端状态链</span>
            </div>
            <div style="background:#F7F7F7;border:1px solid #E0E0E0;border-radius:8px;padding:10px;font-size:12px;line-height:1.45;word-break:break-all;max-height:150px;overflow-y:auto;margin-bottom:10px;">${esc(ui.shareModal.text)}</div>
            <button class="btn-pill btn-red" data-act="copy-share" style="margin-bottom:12px;padding:10px;">一键复制夕口令（可发给APP或网页好友）</button>
            <div style="border-top:1px solid #EBEBEB;padding-top:10px;">
              <div style="font-size:12px;font-weight:700;margin-bottom:6px;">收到朋友发来的口令？粘贴在下方直接识别：</div>
              <textarea id="pasteTokenBox" rows="2" placeholder="粘贴包含 ￥PXX-...￥ 或 ?pxx= 的整段口令" style="width:100%;border:1px solid #CCC;border-radius:8px;padding:8px;font-size:12px;margin-bottom:8px;"></textarea>
              <div style="display:flex;gap:8px;">
                <button class="btn-pill" data-act="close-share" style="background:#EEE;color:#444;padding:9px;">关闭</button>
                <button class="btn-pill" data-act="parse-pasted" style="background:#FF6A00;color:#FFF;padding:9px;">识别口令帮砍</button>
              </div>
            </div>
          </div>
        </div>`;
    }

    if (ui.matchedModalProd) {
      const mp = ui.matchedModalProd;
      html += `
        <div class="modal-backdrop">
          <div class="modal-card" style="text-align:center;">
            <strong style="color:#E02E24;font-size:16px;">拼单极速匹配成功（耗时 0.18秒）</strong>
            <div style="display:flex;gap:10px;align-items:center;background:#F9F9F9;border-radius:10px;padding:10px;margin:10px 0;text-align:left;">
              <img src="${esc(mp.posterImg)}" alt="" style="width:54px;height:54px;border-radius:6px;object-fit:cover;flex-shrink:0;" />
              <div>
                <div style="font-size:13px;font-weight:800;">拼团对象：${esc(mp.partner)}</div>
                <div style="font-size:11.5px;color:#E02E24;margin-top:2px;">收货核验尾号：${esc(state.deviceTail)}（免密先用后付）</div>
              </div>
            </div>
            <div style="font-size:12px;color:#333;line-height:1.55;text-align:left;margin-bottom:12px;">
              温馨提示：两人成团订单一旦匹配不可中途撤单。若今晚凌晨听见门口放包裹声，请等脚步声下完楼梯再开门。
            </div>
            <div style="display:flex;gap:8px;">
              <button class="btn-pill" data-act="close-matched" style="background:#EEE;color:#333;padding:10px;font-size:12.5px;">知道了</button>
              <button class="btn-pill btn-red" data-act="share-matched" data-val="${esc(mp.id)}" style="padding:10px;font-size:12.5px;">发夕口令拉朋友顶替</button>
            </div>
          </div>
        </div>`;
    }

    if (ui.pendingReceipt) {
      html += `
        <div class="modal-backdrop">
          <div class="modal-card">
            <strong style="color:#E02E24;font-size:15px;">请手动复制回执口令</strong>
            <div style="font-size:11.5px;color:#777;margin:6px 0 8px;">全选下方文字发给好友即可，无需网络与服务端。</div>
            <textarea id="manualReceiptBox" readonly rows="6" style="width:100%;border:1px solid #CCC;border-radius:8px;padding:8px;font-size:12px;word-break:break-all;">${esc(ui.pendingReceipt)}</textarea>
            <button class="btn-pill btn-red" data-act="close-pending-receipt" style="margin-top:10px;padding:9px;">我已复制好</button>
          </div>
        </div>`;
    }

    if (ui.cameraModal) {
      html += `
        <div class="modal-backdrop">
          <div class="modal-card" style="background:#141618;color:#FFF;text-align:center;">
            <div style="font-weight:800;font-size:15px;margin-bottom:10px;">夕夕拍照购 · 实时识物</div>
            <div class="cam-viewfinder">
              <img src="${esc(DATA.sceneImages.cameraScan)}" alt="实时镜头画面" />
              <div class="cam-target-box"></div>
              <div class="cam-laser"></div>
              <div style="position:absolute;left:8px;right:8px;bottom:8px;background:rgba(10,12,14,0.84);border:1px solid rgba(224,46,36,0.6);border-radius:8px;padding:7px 10px;color:#FFCDD2;font-size:11.5px;line-height:1.45;">
                已框选您右后方 0.4 米处立姿人形物（匹配度 99.4%）<br/>同款商品：《幸福里402未签收拼单替身》 ¥0.01
              </div>
            </div>
            <div style="display:flex;gap:8px;">
              <button class="btn-pill" data-act="close-cam" style="background:#333639;color:#FFF;padding:10px;font-size:13px;">关闭镜头</button>
              <button class="btn-pill btn-red" data-act="cam-scare" style="padding:10px;font-size:13px;">对焦搜同款</button>
            </div>
          </div>
        </div>`;
    }

    if (ui.lockerPhotoModal) {
      html += `
        <div class="modal-backdrop">
          <div class="modal-card" style="background:#171A18;color:#FFF;">
            <div style="font-weight:800;font-size:14px;margin-bottom:8px;">自提点引导图：幸福里7栋地下B2拐角</div>
            <div class="locker-photo-frame">
              <img class="${ui.lockerZoomed ? "zoomed" : ""}" src="${esc(DATA.sceneImages.b2Locker)}" alt="B2冷柜实景引导图" />
              <span style="position:absolute;left:8px;top:8px;background:rgba(0,0,0,0.65);color:#A5D6A7;font-size:10px;padding:2px 7px;border-radius:4px;">B2-07 消防门旁 · 3号冷柜</span>
            </div>
            <div style="font-size:11.5px;color:#CFD8DC;margin:9px 0 11px;line-height:1.48;">
              取件指引：出电梯左转消防通道旁即见3号冰柜（柜盖上黑布鞋请勿挪动）。若夜间看到穿红马甲人员背对冰柜站立，请自行取袋切勿搭话。
            </div>
            <div style="display:flex;gap:8px;">
              <button class="btn-pill" data-act="close-locker" style="background:#37474F;color:#FFF;padding:9px;font-size:12.5px;">知道了</button>
              <button class="btn-pill btn-red" data-act="locker-scare" style="padding:9px;font-size:12.5px;">${ui.lockerZoomed ? "正在拉近墙角..." : "放大看墙角红马甲"}</button>
            </div>
          </div>
        </div>`;
    }

    if (ui.receiptModal) {
      html += `
        <div class="modal-backdrop">
          <div class="modal-card" style="background:#F6F3EB;border-radius:6px;border-top:4px dashed #D0CBC0;border-bottom:4px dashed #D0CBC0;">
            <div style="font-weight:900;font-size:14px;margin-bottom:8px;text-align:center;">=== 夕夕买菜 · 热敏自提凭条 ===</div>
            <div style="font-size:12.5px;line-height:1.6;font-weight:700;color:#1E1E1E;">
              自提编号：#44-${esc(state.deviceTail)}<br/>存放柜号：幸福里7栋B2拐角 3号冷柜<br/>开放时段：明日 16:00 - 16:04
            </div>
            <div style="margin:10px 0;border-top:1px dashed #B8B2A6;"></div>
            <div style="font-size:11.5px;color:#5D1916;line-height:1.55;">
              1. 3号柜顶上摆着的那双黑布鞋非赠品，拿菜时切勿碰歪鞋尖朝向。<br/>
              2. 若袋底垫有绿纸印【天地通宝】找零券，请留回冰柜内，切勿揣入衣兜带回家。<br/>
              3. 过了16:04若听见背后有人喊您手机号后四位 ${esc(state.deviceTail)}，头也别回直接走步梯上楼。
            </div>
            <button class="btn-pill btn-dark" data-act="close-receipt" style="margin-top:12px;padding:10px;font-size:13px;">收好凭条（已同步至我的订单）</button>
          </div>
        </div>`;
    }
    return html;
  }

  function render() {
    const stage = getStage();
    const shell = document.getElementById("appShell");
    if (!shell) return;
    shell.className = `app-shell ${stage >= 4 ? "stage-4" : ""}`;

    let bodyHtml = "";
    if (ui.sub) {
      if (ui.sub.type === "SLASH") bodyHtml = renderSlash(stage);
      else if (ui.sub.type === "ORCHARD") bodyHtml = renderOrchard(stage);
      else if (ui.sub.type === "GROCERY") bodyHtml = renderGrocery(stage);
      else if (ui.sub.type === "DETAIL") bodyHtml = renderDetail(ui.sub.id, stage);
      else if (ui.sub.type === "PROMO") bodyHtml = renderPromoChannel(ui.sub.id, stage);
      else if (ui.sub.type === "SEARCH") bodyHtml = renderSearch(stage);
      else if (ui.sub.type === "CHAT_DETAIL") bodyHtml = renderChatDetail(ui.sub.id, stage);
      else if (ui.sub.type === "ORDER_DETAIL") bodyHtml = renderOrderLogistics(ui.sub.id, stage);
      else if (ui.sub.type === "RECHARGE") {
        const tiers = stage >= 2
          ? [["续缴1晚门禁阳火", "售价 ¥0.01"], ["替402室代缴电费", "售价 ¥4.04"], ["买断子时敲门免打扰", "仅限生辰抵扣"]]
          : [["10元话费快充", "售价 ¥9.85"], ["50元话费联充", "售价 ¥49.20"], ["100元月底慢充", "售价 ¥96.50"]];
        bodyHtml = `
          <div class="sub-header"><button class="icon-btn" data-act="back">返回</button><strong>充值中心</strong><span style="width:36px;"></span></div>
          <div class="main-scroll" style="padding:14px;">
            <div style="background:#FFF;border-radius:12px;padding:14px;">
              <div style="font-size:12px;color:#999;">${stage >= 2 ? "当前绑定户号（幸福里7栋在册）" : "默认充值号码（自动识别本机）"}</div>
              <div style="font-size:18px;font-weight:900;margin:6px 0 12px;">138****${esc(state.deviceTail)}</div>
              ${tiers.map(([t, pr]) => `
                <div data-act="recharge-item" data-val="${esc(t)}" style="border:1px solid #E02E24;border-radius:8px;padding:12px;margin-top:10px;display:flex;justify-content:space-between;align-items:center;cursor:pointer;">
                  <strong>${esc(t)}</strong>
                  <strong style="color:#E02E24;font-size:13.5px;">${esc(pr)}</strong>
                </div>
              `).join("")}
            </div>
          </div>`;
      } else {
        bodyHtml = renderHome(stage);
      }
    } else {
      if (ui.tab === "VIDEO") bodyHtml = renderVideo(stage);
      else if (ui.tab === "CHAT") bodyHtml = renderChatList();
      else if (ui.tab === "PROFILE") bodyHtml = renderProfile(stage);
      else bodyHtml = renderHome(stage);
    }

    shell.innerHTML = `
      ${ui.toast ? `<div class="toast-bar">${esc(ui.toast)}</div>` : ""}
      ${bodyHtml}
      ${renderBottomNav(stage)}
      ${renderModals()}
      <div id="jumpscareHost"></div>
    `;
    bindEvents();
    scheduleDetailStareTimer();
  }

  function appendChatAndReply(tid, userQuestion, normalAns, eerieAns, scareType) {
    const t = DATA.chatThreads.find((x) => x.id === tid);
    if (!t || !userQuestion.trim()) return;
    const hist = [...(state.chatHistories[tid] || t.messages)];
    hist.push({ self: true, sender: "我", time: "刚刚", text: userQuestion.trim() });
    state.chatHistories[tid] = hist;
    const stageBefore = getStage();
    addAnomaly(7);
    ui.chatTypingThread = tid;
    render();
    const scroller = document.getElementById("chatMsgScroll");
    if (scroller) scroller.scrollTop = scroller.scrollHeight;

    setTimeout(() => {
      ui.chatTypingThread = "";
      playFolkloreKnock();
      const useEerie = stageBefore >= 1;
      hist.push({
        self: false,
        sender: t.title,
        time: useEerie ? "03:44" : "刚刚",
        text: useEerie ? eerieAns : normalAns,
        alert: useEerie
      });
      state.chatHistories[tid] = hist;
      saveState();
      render();
      const sc2 = document.getElementById("chatMsgScroll");
      if (sc2) sc2.scrollTop = sc2.scrollHeight;
      if (useEerie && scareType) {
        setTimeout(() => triggerJumpscare(scareType, "别问了，他就在门外听着呢"), 780);
      }
    }, 640);
  }

  function bindEvents() {
    const shell = document.getElementById("appShell");

    shell.querySelectorAll("[data-cat]").forEach((el) => {
      el.onclick = () => { ui.cat = el.dataset.cat; render(); };
    });
    shell.querySelectorAll("[data-tab]").forEach((el) => {
      el.onclick = () => { ui.tab = el.dataset.tab; ui.sub = null; render(); };
    });
    shell.querySelectorAll("[data-prod]").forEach((el) => {
      el.onclick = () => {
        ui.detailMediaTab = 0;
        ui.photoZoomed = false;
        ui.stareMutated = false;
        ui.selectedSku = 0;
        ui.sub = { type: "DETAIL", id: el.dataset.prod };
        render();
      };
    });
    shell.querySelectorAll("[data-sku-idx]").forEach((el) => {
      el.onclick = () => { ui.selectedSku = Number(el.dataset.skuIdx); render(); };
    });
    shell.querySelectorAll("[data-mtype]").forEach((el) => {
      el.onclick = (ev) => {
        ev.stopPropagation();
        if (buyerZoomTimer) { clearTimeout(buyerZoomTimer); buyerZoomTimer = null; }
        ui.detailMediaTab = Number(el.dataset.mtype);
        ui.photoZoomed = false;
        render();
      };
    });
    shell.querySelectorAll("[data-gtab]").forEach((el) => {
      el.onclick = () => { ui.groceryTab = el.dataset.gtab; render(); };
    });
    shell.querySelectorAll("[data-gadd]").forEach((el) => {
      el.onclick = () => {
        playCoinDing();
        const id = el.dataset.gadd;
        state.groceryCart[id] = (state.groceryCart[id] || 0) + 1;
        saveState();
        render();
      };
    });
    shell.querySelectorAll("[data-grem]").forEach((el) => {
      el.onclick = () => {
        const id = el.dataset.grem;
        const cur = state.groceryCart[id] || 0;
        if (cur <= 1) delete state.groceryCart[id];
        else state.groceryCart[id] = cur - 1;
        saveState();
        render();
      };
    });
    shell.querySelectorAll("[data-task]").forEach((el) => {
      el.onclick = () => {
        const t = DATA.orchardTasks.find((x) => x.id === el.dataset.task);
        if (!t || state.completedTasks[t.id]) return;
        playCoinDing();
        state.completedTasks[t.id] = true;
        state.orchardGrams += t.grams;
        addAnomaly(6);
        render();
      };
    });
    shell.querySelectorAll("[data-stag]").forEach((el) => {
      el.onclick = () => {
        const tag = el.dataset.stag;
        ui.searchQuery = tag;
        if (tag === "李秀兰") {
          ui.sub = { type: "GROCERY" };
        }
        render();
      };
    });
    shell.querySelectorAll("[data-prompt]").forEach((el) => {
      el.onclick = () => {
        const tid = el.dataset.tid;
        const t = DATA.chatThreads.find((x) => x.id === tid);
        const p = t.prompts[Number(el.dataset.prompt)];
        appendChatAndReply(tid, p.q, p.normal, p.eerie, p.scare);
      };
    });

    const searchInput = document.getElementById("searchInputBox");
    if (searchInput) {
      searchInput.oninput = () => { ui.searchQuery = searchInput.value; };
      searchInput.onkeydown = (e) => { if (e.key === "Enter") render(); };
    }

    const freeChatInput = document.getElementById("chatFreeInput");
    if (freeChatInput) {
      freeChatInput.onkeydown = (e) => {
        if (e.key === "Enter" && freeChatInput.value.trim()) {
          const btn = shell.querySelector('[data-act="send-free-chat"]');
          if (btn) btn.click();
        }
      };
    }

    const manualReceiptBox = document.getElementById("manualReceiptBox");
    if (manualReceiptBox) {
      manualReceiptBox.onclick = () => manualReceiptBox.select();
    }

    const chkScare = document.getElementById("chkScare");
    if (chkScare) chkScare.onchange = () => { state.jumpscareEnabled = chkScare.checked; saveState(); };
    const chkSound = document.getElementById("chkSound");
    if (chkSound) chkSound.onchange = () => { state.soundEnabled = chkSound.checked; saveState(); };

    shell.querySelectorAll("[data-act]").forEach((el) => {
      el.onclick = (ev) => {
        ev.stopPropagation();
        const act = el.dataset.act;
        if (act === "back") {
          if (buyerZoomTimer) { clearTimeout(buyerZoomTimer); buyerZoomTimer = null; }
          ui.sub = null;
          render();
        }
        else if (act === "open-slash") { ui.sub = { type: "SLASH" }; render(); }
        else if (act === "open-orchard") { ui.sub = { type: "ORCHARD" }; render(); }
        else if (act === "open-recharge") { ui.sub = { type: "RECHARGE" }; render(); }
        else if (act === "open-promo") { ui.sub = { type: "PROMO", id: el.dataset.val }; render(); }
        else if (act === "open-search") { ui.sub = { type: "SEARCH" }; render(); }
        else if (act === "run-search") { render(); }
        else if (act === "open-order") { ui.sub = { type: "ORDER_DETAIL", id: el.dataset.val }; render(); }
        else if (act === "open-cam") { ui.cameraModal = true; render(); }
        else if (act === "close-cam") { ui.cameraModal = false; render(); }
        else if (act === "cam-scare") {
          ui.cameraModal = false;
          addAnomaly(8);
          render();
          triggerJumpscare("PEEPHOLE_FACE", "别拿镜头往肩膀后头扫，被扫上就算你拍下了");
        }
        else if (act === "open-grocery") {
          state.groceryDistance = state.groceryDistance === 18 ? 9 : state.groceryDistance === 9 ? 3 : 0;
          saveState();
          ui.sub = { type: "GROCERY" };
          render();
        }
        else if (act === "open-locker-photo") { ui.lockerZoomed = false; ui.lockerPhotoModal = true; render(); }
        else if (act === "close-locker") {
          if (lockerZoomTimer) { clearTimeout(lockerZoomTimer); lockerZoomTimer = null; }
          ui.lockerZoomed = false;
          ui.lockerPhotoModal = false;
          render();
        }
        else if (act === "locker-scare") {
          if (ui.lockerZoomed) return;
          ui.lockerZoomed = true;
          render();
          lockerZoomTimer = setTimeout(() => {
            ui.lockerZoomed = false;
            ui.lockerPhotoModal = false;
            addAnomaly(9);
            render();
            triggerJumpscare("COLD_LOCKER_LEADER", "过了四点零四分，谁让你往冰柜后面看的？");
          }, 980);
        }
        else if (act === "grocery-submit") {
          if (Object.keys(state.groceryCart).length === 0) {
            state.groceryCart[DATA.groceryItems[0].id] = 1;
          }
          playFolkloreKnock();
          state.groceryCart = {};
          state.groceryDistance = 0;
          addAnomaly(12);
          ui.receiptModal = true;
          render();
        }
        else if (act === "close-receipt") { ui.receiptModal = false; render(); }
        else if (act === "close-pending-receipt") { ui.pendingReceipt = null; render(); }
        else if (act === "do-slash") {
          state.slashCount += 1;
          addAnomaly(state.slashCount >= 3 ? 9 : 5);
          if (state.slashCount <= 2) {
            playCoinDing();
            ui.lastWheelMsg = state.slashCount === 1 ? "暴击砍掉 0.40 元！仅差最后 0.10 元" : "好运连连砍掉 0.09 元！仅差 0.01 元";
            render();
          } else if (state.slashCount === 5) {
            playFolkloreKnock();
            ui.lastWheelMsg = "正在连接门外附近设备...";
            render();
            setTimeout(() => {
              triggerJumpscare("PEEPHOLE_FACE", "差一分钱也是买命钱，谁让你一直点的？");
              ui.lastWheelMsg = "网络开小差啦亲~ 仅差 0.00001 元，快复制夕口令找朋友替您应一刀吧";
              render();
            }, 560);
          } else {
            playFolkloreKnock();
            ui.lastWheelMsg = state.slashCount === 3
              ? "抽中【红绳压口铜钱碎片】，砍掉 0.009 元"
              : state.slashCount === 4
                ? "抽中【替身草人纸样 x1】，对门空置房已自动应单"
                : "尾款不足 0.000001 元，已登记您今晚子时生辰作保（不可撤回）";
            render();
          }
        }
        else if (act === "water-tree") {
          if (state.orchardGrams < 10) return showToast("水滴不足10g，请先完成下方领水任务");
          state.orchardGrams -= 10;
          state.orchardWaterCount += 1;
          ui.orchardRippling = true;
          if (state.orchardWaterCount <= 2) playCoinDing(); else playFolkloreKnock();
          addAnomaly(8);
          render();
          if (state.orchardWaterCount === 3) {
            showToast("果树品种已更新：幸福里7栋地基老歪脖槐（已挂红布条）");
          }
          setTimeout(() => { ui.orchardRippling = false; render(); }, 760);
        }
        else if (act === "orchard-fruit") {
          addAnomaly(8);
          triggerJumpscare("ORCHARD_HUAI_EYE", "树根扎进你屋地板底下了，别摘红布条系着的果子");
        }
        else if (act === "zoom-buyer-photo") {
          const prod = DATA.products.find((x) => x.id === el.dataset.prodId) || DATA.products[0];
          if (buyerZoomTimer) { clearTimeout(buyerZoomTimer); buyerZoomTimer = null; }
          ui.photoZoomed = !ui.photoZoomed;
          render();
          if (ui.photoZoomed) {
            buyerZoomTimer = setTimeout(() => {
              if (ui.photoZoomed) {
                ui.photoZoomed = false;
                addAnomaly(8);
                render();
                triggerJumpscare(prod.jumpscare, prod.scareWhisper || "你在看晒图里的反光，反光里的人也在看你");
              }
            }, 1600);
          }
        }
        else if (act === "quick-match") {
          const prod = DATA.products.find((x) => x.id === el.dataset.prodId) || DATA.products[0];
          playFolkloreKnock();
          addAnomaly(6);
          ui.matchedModalProd = prod;
          render();
        }
        else if (act === "close-matched") { ui.matchedModalProd = null; render(); }
        else if (act === "share-matched") {
          const prod = DATA.products.find((x) => x.id === el.dataset.val) || DATA.products[0];
          ui.matchedModalProd = null;
          openShare("ITEM", prod.posterHeadline, prod.id);
        }
        else if (act === "next-video") { ui.videoIdx = (ui.videoIdx + 1) % DATA.videos.length; addAnomaly(4); render(); }
        else if (act === "like-video") {
          const vid = el.dataset.val;
          state.likedVideos[vid] = !state.likedVideos[vid];
          playCoinDing();
          saveState();
          render();
        }
        else if (act === "toggle-vcom") { ui.videoCommentsOpen = !ui.videoCommentsOpen; render(); }
        else if (act === "share-video") { openShare("SLASH", `${el.dataset.val}同款免单`); }
        else if (act === "open-prod-chat") {
          const prod = DATA.products.find((x) => x.id === el.dataset.prodId) || DATA.products[0];
          const tid = prod.chatThreadId || "thread_charger";
          state.readThreads[tid] = true;
          saveState();
          ui.chatContextProdId = prod.id;
          ui.sub = { type: "CHAT_DETAIL", id: tid };
          render();
        }
        else if (act === "open-thread") {
          const tid = el.dataset.val;
          state.readThreads[tid] = true;
          saveState();
          ui.chatContextProdId = "";
          ui.sub = { type: "CHAT_DETAIL", id: tid };
          render();
        }
        else if (act === "send-prod-card") {
          const tid = el.dataset.tid;
          const prod = DATA.products.find((x) => x.id === ui.chatContextProdId) || DATA.products[0];
          appendChatAndReply(
            tid,
            `咨询商品：《${prod.posterHeadline}》 ¥${prod.priceText}`,
            "亲亲，这款商品现在拼单享限时补贴价，今天拍下今晚就能安排同城出库哦。",
            `亲亲，您看的这件《${prod.posterHeadline}》正好有一件幸福里同单元未签收的现成包裹，今晚03:44直接给您转放门口地垫哈。`,
            prod.jumpscare
          );
        }
        else if (act === "send-free-chat") {
          const tid = el.dataset.tid;
          const inp = document.getElementById("chatFreeInput");
          if (!inp || !inp.value.trim()) return;
          const t = DATA.chatThreads.find((x) => x.id === tid) || DATA.chatThreads[0];
          const qText = inp.value.trim();
          inp.value = "";
          appendChatAndReply(tid, qText, t.autoFallbackNormal, t.autoFallbackEerie, qText.includes("谁") || qText.includes("退") ? "PEEPHOLE_FACE" : null);
        }
        else if (act === "recharge-item") { addAnomaly(6); showToast(`已为 138****${state.deviceTail} 提交【${el.dataset.val}】，凌晨03:44生效`); }
        else if (act === "share-slash") openShare("SLASH", "500元现金免单");
        else if (act === "share-promo") openShare("SLASH", el.dataset.val || "限时秒杀专场");
        else if (act === "share-orchard") openShare("ORCHARD", "老宅果树合种");
        else if (act === "share-grocery") openShare("GROCERY", "幸福里B2冷柜次日自提");
        else if (act === "share-prod") {
          const p = DATA.products.find((x) => x.id === el.dataset.val) || DATA.products[0];
          openShare("ITEM", p.posterHeadline, p.id);
        }
        else if (act === "close-share") { ui.shareModal = null; render(); }
        else if (act === "copy-share") {
          const txt = ui.shareModal.text;
          copyText(txt).then((ok) => {
            if (ok) {
              ui.shareModal = null;
              showToast("夕口令已复制！发给朋友打开网页或拼夕夕APP即可跨端联动");
            } else {
              ui.pendingReceipt = txt;
              render();
            }
          });
        }
        else if (act === "parse-pasted") {
          const box = document.getElementById("pasteTokenBox");
          const raw = box ? box.value.trim() : "";
          const parsed = parseShareToken(raw);
          ui.shareModal = null;
          if (parsed) { ui.detectedToken = parsed; render(); }
          else showToast("未识别到有效夕口令，请确认包含 ￥PXX-...￥");
        }
        else if (act === "close-token") { ui.detectedToken = null; clearUrlToken(); render(); }
        else if (act === "confirm-token") {
          const t = ui.detectedToken;
          const isOwnRoomReceipt = t.isAckReceipt && t.roomCode === state.roomCode;
          const inp = document.getElementById("helperNameInput");
          const alias = (inp && inp.value.trim()) || `网页好友${state.deviceTail.slice(-2)}`;
          ui.detectedToken = null;
          clearUrlToken();
          if (isOwnRoomReceipt) {
            state.savedTokenAssists = mergeAssists(t.helperChain || [], state.savedTokenAssists);
            addAnomaly(8);
            raiseToStage(t.anomalyStage);
            playFolkloreKnock();
            ui.sub = { type: "SLASH" };
            render();
            showToast(`已从回执口令合并 ${(t.helperChain || []).length || 1} 条好友应声记录！`);
          } else {
            const evObj = { helperAlias: alias, cutText: t.cutCount >= 2 ? "-0.0001元" : "-0.009元", folkloreNote: "网页口令应声 · 已替号主按手印作保" };
            const chain = mergeAssists([evObj], t.helperChain || []).slice(0, 8);
            addAnomaly(10);
            raiseToStage(t.anomalyStage);
            const ackPayload = { ...t, cutCount: t.cutCount + 1, anomalyStage: Math.min(4, Math.max(t.anomalyStage, getStage()) + 1), isAckReceipt: true, helperAlias: alias, helperChain: chain };
            const ackText = buildShareText(ackPayload);
            ui.sub = t.productId ? { type: "DETAIL", id: t.productId } : { type: "SLASH" };
            render();
            copyText(ackText).then((ok) => {
              if (ok) {
                showToast("帮砍成功！回执夕口令已自动复制，发回给好友即可在APP或网页入账");
              } else {
                ui.pendingReceipt = ackText;
                render();
              }
            });
            setTimeout(() => triggerJumpscare("PEEPHOLE_FACE", "别人的买命尾款你也敢替他应？回执已经签上你名字了"), 480);
          }
        }
        else if (act === "reset-all") {
          try { localStorage.removeItem(STORAGE_KEY); } catch (_) {}
          state = loadState();
          ui.sub = null;
          ui.tab = "HOME";
          ui.lastWheelMsg = "";
          ui.stareMutated = false;
          clearUrlToken();
          showToast("已恢复100%正常拼夕夕伪装状态，可放心发给朋友体验");
        }
      };
    });
  }

  // 启动时自动检查 URL 参数 (?pxx= 或 #pxx=) 是否带有好友分享口令
  const initParsed = parseShareToken(location.search + "&" + location.hash);
  if (initParsed) {
    ui.detectedToken = initParsed;
  }

  render();
})();
