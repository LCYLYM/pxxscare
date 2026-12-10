// 拼夕夕静态 GitHub Pages 网页端核心引擎（与 Android APK 共享无服务端纯口令状态链协议 v2）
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
      if (raw) return JSON.parse(raw);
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
      chatHistories: {}
    };
  }

  let state = loadState();
  let ui = {
    tab: "HOME",
    sub: null, // { type, id }
    cat: "推荐",
    tenthTick: 35977,
    lastWheelMsg: "",
    detailMediaTab: 0,
    photoZoomed: false,
    groceryTab: "今日爆款",
    videoIdx: 0,
    detectedToken: null,
    shareModal: null,
    cameraModal: false,
    lockerPhotoModal: false,
    receiptModal: false,
    pendingReceipt: null,
    toast: ""
  };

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
    return String(v == null ? "" : v).replace(/[&<>"'`]/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;", "`": "&#96;" }[c]));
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

  // =========================================================================
  // 1. Web Audio API 原生合成音效（清脆金币叮当 / 民间打更空心木梆 / 安全限幅突脸低频音）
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
      gain.gain.setValueAtTime(0.18, now + i * 0.08);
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
      gain.gain.setValueAtTime(0.32, now + offset);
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
    [58, 311.1, 442].forEach((freq, idx) => {
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.type = idx === 0 ? "sawtooth" : "sine";
      osc.frequency.setValueAtTime(freq, now);
      osc.frequency.linearRampToValueAtTime(freq * 0.86, now + 0.58);
      gain.gain.setValueAtTime(idx === 0 ? 0.34 : 0.18, now);
      gain.gain.exponentialRampToValueAtTime(0.001, now + 0.60);
      osc.connect(gain).connect(ctx.destination);
      osc.start(now);
      osc.stop(now + 0.62);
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
      s: payload.anomalyStage || 1,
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
        anomalyStage: Math.max(0, Math.min(4, parseInt(obj.s, 10) || 1)),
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
  // 3. 突脸渲染与轻提示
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
    let svgInner = "";
    if (type === "COLD_LOCKER_LEADER") {
      svgInner = `
        <rect width="360" height="420" fill="#0B1311"/>
        <polygon points="40,420 115,240 245,240 320,420" fill="#8F1612"/>
        <g transform="rotate(24 185 180)">
          <ellipse cx="185" cy="175" rx="82" ry="102" fill="#BDC4BE"/>
          <ellipse cx="152" cy="158" rx="22" ry="15" fill="#070808"/>
          <ellipse cx="218" cy="164" rx="22" ry="15" fill="#070808"/>
          <path d="M150,218 Q186,248 225,220" stroke="#3A0A0A" stroke-width="10" fill="none"/>
        </g>`;
    } else if (type === "MIRROR_DELAY_FACE" || type === "CHARGER_SHELL_SHADOW") {
      svgInner = `
        <rect x="24" y="24" width="312" height="372" rx="18" fill="#151C21"/>
        <ellipse cx="180" cy="195" rx="88" ry="114" fill="#C9C5BA"/>
        <circle cx="144" cy="174" r="24" fill="#FFFFFF"/><circle cx="144" cy="166" r="5.5" fill="#000"/>
        <circle cx="216" cy="174" r="24" fill="#FFFFFF"/><circle cx="216" cy="166" r="5.5" fill="#000"/>
        <path d="M122,232 Q180,295 238,232 Q180,262 122,232 Z" fill="#120707"/>
        <line x1="180" y1="180" x2="36" y2="55" stroke="rgba(255,255,255,0.55)" stroke-width="2.5"/>
        <line x1="180" y1="180" x2="322" y2="95" stroke="rgba(255,255,255,0.5)" stroke-width="2"/>`;
    } else if (type === "ORCHARD_HUAI_EYE") {
      svgInner = `
        <circle cx="180" cy="200" r="150" fill="#5A0D0A"/>
        <ellipse cx="180" cy="200" rx="105" ry="54" fill="#E8E2D5"/>
        <circle cx="180" cy="200" r="42" fill="#5A100E"/>
        <circle cx="180" cy="200" r="21" fill="#060606"/>`;
    } else {
      svgInner = `
        <circle cx="180" cy="200" r="158" fill="#161918" stroke="#1E1A16" stroke-width="22"/>
        <ellipse cx="180" cy="205" rx="98" ry="125" fill="#D2CFC4"/>
        <circle cx="140" cy="186" r="32" fill="#EAE6DC" stroke="#1A1414" stroke-width="5"/>
        <circle cx="143" cy="186" r="19" fill="#080808"/><circle cx="143" cy="186" r="6" fill="#7A1111"/>
        <circle cx="222" cy="189" r="27" fill="#EAE6DC" stroke="#1A1414" stroke-width="5"/>
        <circle cx="219" cy="189" r="16" fill="#080808"/>
        <ellipse cx="180" cy="256" rx="28" ry="22" fill="#140909"/>`;
    }
    host.innerHTML = `
      <div class="jumpscare-layer" id="jsOverlay">
        <svg viewBox="0 0 360 420" width="320" height="370">${svgInner}</svg>
        <div style="color:#E8DED8;font-size:15.5px;font-weight:800;padding:0 22px;text-align:center;">${whisper}</div>
      </div>`;
    const clear = () => { host.innerHTML = ""; };
    host.firstElementChild.onclick = clear;
    setTimeout(clear, 780);
  }

  // =========================================================================
  // 4. SVG 商品主图海报与买家实拍晒图渲染（零 Emoji，1:1 对应 Android 海报）
  // =========================================================================
  function renderPosterSvg(p, stage) {
    if (p.posterType === "CHARGER_48V") {
      const led = stage >= 2 ? "#E02E24" : "#39E655";
      const tag = stage >= 3 ? "03:44" : "48V";
      const foot = stage >= 3 ? "拔断电源后若红灯仍亮请勿触碰外壳" : p.posterFooter;
      const ghost = stage >= 2 ? `<circle cx="100" cy="98" r="11" fill="rgba(255,255,255,0.12)"/><rect x="86" y="108" width="28" height="22" rx="7" fill="rgba(255,255,255,0.1)"/>` : "";
      return `<svg viewBox="0 0 200 200" width="100%" height="100%">
        <defs><linearGradient id="g48" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#0A1424"/><stop offset="0.55" stop-color="#123458"/><stop offset="1" stop-color="#0A1C36"/></linearGradient></defs>
        <rect width="200" height="200" fill="url(#g48)"/>
        <text x="10" y="24" fill="#FFF" font-size="14" font-weight="900">${p.posterHeadline}</text>
        <rect x="10" y="30" width="118" height="15" rx="7" fill="#FF6A00"/>
        <text x="16" y="41" fill="#FFF" font-size="8.5" font-weight="700">${p.posterSubPill}</text>
        <text x="10" y="55" fill="#B3E5FC" font-size="8">智能充电 稳定输出 接口通用 充满自停</text>
        <ellipse cx="100" cy="146" rx="82" ry="18" fill="rgba(40,132,232,0.35)"/>
        <rect x="36" y="76" width="128" height="66" rx="12" fill="#1B1E23" stroke="#2D333B"/>
        <text x="48" y="96" fill="#FF3D32" font-size="11" font-weight="900">${tag}</text>
        <circle cx="138" cy="91" r="4.5" fill="${led}"/>
        ${ghost}
        <rect x="48" y="122" width="42" height="9" rx="2" fill="#E6D13A"/>
        <rect x="112" y="122" width="38" height="9" rx="2" fill="#E6D13A"/>
        <circle cx="102" cy="163" r="13" fill="#333840" stroke="#90CAF9" stroke-width="2"/>
        <circle cx="136" cy="163" r="13" fill="#D63835" stroke="#90CAF9" stroke-width="2"/>
        <circle cx="170" cy="163" r="13" fill="#3958B8" stroke="#90CAF9" stroke-width="2"/>
        <rect y="182" width="200" height="18" fill="#0D47A1"/>
        <text x="8" y="194" fill="#FFF" font-size="8">${foot}</text>
      </svg>`;
    }
    if (p.posterType === "CAT_SHAMPOO") {
      const pupil = stage >= 3 ? "#E02E24" : "#111111";
      const foot = stage >= 3 ? "关灯后请摘下瓶盖" : "改善发丝光泽";
      return `<svg viewBox="0 0 200 200" width="100%" height="100%">
        <rect width="200" height="200" fill="#E4F0F2"/>
        <text x="114" y="22" fill="#1D2226" font-size="12.5" font-weight="900">罗小黑联名款</text>
        <rect x="10" y="34" width="72" height="44" rx="6" fill="#FFF" stroke="#E0E0E0"/>
        <rect x="20" y="39" width="52" height="13" rx="3" fill="#E02E24"/>
        <text x="27" y="49" fill="#FFF" font-size="8" font-weight="700">买2瓶赠</text>
        <text x="16" y="68" fill="#444" font-size="7.5">${stage >= 3 ? "镜前凝视盖" : "价值59元套头"}</text>
        <circle cx="26" cy="104" r="14" fill="#B71C1C"/><text x="18" y="107" fill="#FFF" font-size="7.5" font-weight="700">留香</text>
        <circle cx="58" cy="104" r="14" fill="#FFF" stroke="#E02E24" stroke-width="1.5"/><text x="50" y="107" fill="#E02E24" font-size="7.5" font-weight="700">新品</text>
        ${[126, 166].map((cx) => `
          <rect x="${cx - 16}" y="72" width="32" height="84" rx="14" fill="#1A1C1E"/>
          <polygon points="${cx - 13},52 ${cx - 8},35 ${cx - 2},46" fill="#181A1C"/>
          <polygon points="${cx + 13},52 ${cx + 8},35 ${cx + 2},46" fill="#181A1C"/>
          <circle cx="${cx}" cy="58" r="15" fill="#181A1C"/>
          <circle cx="${cx - 6}" cy="58" r="5.5" fill="#FFF"/><circle cx="${cx - 7}" cy="58" r="3" fill="${pupil}"/>
          <circle cx="${cx + 6}" cy="58" r="5.5" fill="#FFF"/><circle cx="${cx + 5}" cy="58" r="3" fill="${pupil}"/>
          <circle cx="${cx}" cy="112" r="7" fill="#8BC34A"/>
        `).join("")}
        <rect y="176" width="200" height="24" fill="#7CB342"/>
        <text x="10" y="192" fill="#1B330E" font-size="9.5" font-weight="900">专注30年</text>
        <rect x="96" y="180" width="96" height="16" rx="8" fill="#DCE775"/>
        <text x="106" y="191" fill="#212121" font-size="8.5" font-weight="800">${foot}</text>
      </svg>`;
    }
    const dark = p.posterType === "FOLD_PHONE";
    const bg = dark ? "#271C40" : "#F3EFE8";
    let centerGraphic = `<rect x="44" y="76" width="112" height="58" rx="12" fill="#5D534A"/>`;
    if (p.posterType === "WOOD_MIRROR") {
      centerGraphic = `<rect x="64" y="54" width="72" height="106" rx="6" fill="#8D5B38"/><rect x="70" y="60" width="60" height="94" fill="#C4D7E2"/><circle cx="100" cy="96" r="11" fill="rgba(22,26,30,${stage >= 1 ? 0.58 : 0.18})"/><rect x="86" y="108" width="28" height="42" rx="8" fill="rgba(22,26,30,${stage >= 1 ? 0.58 : 0.18})"/>`;
    } else if (p.posterType === "RED_STRING_COIN") {
      centerGraphic = `<circle cx="100" cy="104" r="42" fill="none" stroke="${stage >= 2 ? "#6B110D" : "#C61C18"}" stroke-width="11"/><circle cx="100" cy="140" r="21" fill="#C59B38"/><rect x="94" y="134" width="12" height="12" fill="#2B1B18"/>`;
    } else if (p.posterType === "WIRELESS_DOORBELL") {
      centerGraphic = `<rect x="44" y="68" width="62" height="84" rx="14" fill="#FFF"/><circle cx="75" cy="110" r="14" fill="none" stroke="${stage >= 2 ? "#E02E24" : "#29B6F6"}" stroke-width="4"/><rect x="120" y="84" width="36" height="64" rx="10" fill="#F7F9FA"/><circle cx="138" cy="116" r="5" fill="${stage >= 2 ? "#E02E24" : "#B0BEC5"}"/>`;
    } else if (p.posterType === "DOOR_SEAL_STRIP") {
      const fingers = stage >= 2 ? [96, 108, 120, 132].map((fx) => `<ellipse cx="${fx}" cy="133" rx="4" ry="8" fill="#DBD3C9"/>`).join("") : "";
      centerGraphic = `<rect x="30" y="106" width="140" height="22" rx="6" fill="#6D5D53"/>${fingers}`;
    }
    return `<svg viewBox="0 0 200 200" width="100%" height="100%">
      <rect width="200" height="200" fill="${bg}"/>
      <text x="10" y="23" fill="${dark ? "#FFF" : "#1A1A1A"}" font-size="13" font-weight="900">${p.posterHeadline}</text>
      <rect x="10" y="29" width="122" height="15" rx="4" fill="${dark ? "#FFD54F" : "#E02E24"}"/>
      <text x="15" y="40" fill="${dark ? "#1A1A1A" : "#FFF"}" font-size="8.5" font-weight="700">${p.posterSubPill}</text>
      <rect x="152" y="10" width="38" height="22" rx="6" fill="#E02E24"/>
      <text x="162" y="24" fill="#FFF" font-size="8.5" font-weight="800">热销</text>
      ${centerGraphic}
      <rect y="180" width="200" height="20" fill="rgba(26,32,38,0.9)"/>
      <text x="8" y="193" fill="#FFF" font-size="8.5">${p.posterFooter}</text>
    </svg>`;
  }

  function renderBuyerRawPhotoSvg(p, zoomed) {
    const tf = zoomed ? `transform="scale(2.35) translate(-56, -42)"` : "";
    let scene = "";
    if (p.posterType === "WOOD_MIRROR" || p.posterType === "CAT_SHAMPOO") {
      scene = `<rect x="50" y="28" width="100" height="144" rx="6" fill="#5D3D26"/><rect x="56" y="34" width="88" height="132" fill="#28333A"/>
        <circle cx="104" cy="76" r="12" fill="#B8B4A8"/><circle cx="100" cy="75" r="2.6" fill="#090909"/><circle cx="108" cy="76" r="2.6" fill="#090909"/>
        <rect x="86" y="90" width="36" height="64" fill="#14181B"/>
        <rect x="134" y="128" width="24" height="40" rx="5" fill="#E0E0E0"/>`;
    } else if (p.posterType === "DOOR_SEAL_STRIP") {
      scene = `<rect width="200" height="124" fill="#3E322B"/><rect y="124" width="200" height="8" fill="#141210"/><rect y="132" width="200" height="68" fill="#544941"/>
        <rect y="118" width="108" height="12" fill="#7D7268"/>
        ${[128, 139, 150, 161].map((x) => `<ellipse cx="${x}" cy="129" rx="4" ry="7" fill="#DAD5CA"/>`).join("")}`;
    } else {
      scene = `<rect x="38" y="64" width="124" height="74" rx="14" fill="#14171A"/><circle cx="138" cy="80" r="5" fill="#E02E24"/>
        <circle cx="90" cy="108" r="15" fill="rgba(255,255,255,0.18)"/>
        <circle cx="106" cy="94" r="13" fill="rgba(210,206,194,0.58)"/>
        <circle cx="102" cy="92" r="3" fill="#070707"/><circle cx="110" cy="92" r="3" fill="#070707"/>`;
    }
    return `<svg viewBox="0 0 200 200" width="100%" height="100%" style="background:#16181B"><g ${tf}>${scene}</g></svg>`;
  }

  // =========================================================================
  // 5. 计时器与页面渲染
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
  // 6. 视图组装与事件绑定
  // =========================================================================
  function renderHome(stage) {
    const prods = ui.cat === "推荐" || ui.cat === "12.12提前优惠"
      ? DATA.products
      : DATA.products.filter((p) => p.category === ui.cat);
    const list = prods.length ? prods : DATA.products;

    return `
      <div class="top-sticky">
        <div class="search-bar" data-act="open-search">
          <span>${stage >= 3 ? "幸福里7栋未取件名单" : "台铃电动车充电器"}</span>
          <button class="search-cam-btn" data-act="open-cam" title="拍照搜同款">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#9C9C9C" stroke-width="2"><path d="M23 19a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4l2-3h6l2 3h4a2 2 0 0 1 2 2z"/><circle cx="12" cy="13" r="4"/></svg>
          </button>
        </div>
        <div class="cat-tabs">
          ${DATA.categories.map((c) => `
            <div class="cat-tab ${c === ui.cat ? "active" : ""} ${c === "12.12提前优惠" ? "promo" : ""}" data-cat="${c}">
              ${stage >= 4 && c === "12.12提前优惠" ? "子时清仓专场" : c}
            </div>
          `).join("")}
        </div>
      </div>

      <div class="main-scroll">
        <div class="quick-grid">
          <div class="quick-item" data-act="open-promo" data-val="限时秒杀">
            <div class="quick-icon-box">
              <svg width="42" height="42" viewBox="0 0 44 44"><circle cx="10" cy="10" r="7" fill="#FF4B3A"/><circle cx="34" cy="10" r="7" fill="#FF4B3A"/><circle cx="22" cy="24" r="17" fill="#E02E24"/><text x="14" y="30" fill="#FFF" font-size="16" font-weight="900">秒</text></svg>
            </div>
            <span>限时秒杀</span>
          </div>
          <div class="quick-item" data-act="open-recharge">
            <div class="quick-icon-box">
              <svg width="42" height="42" viewBox="0 0 44 44"><rect x="8" y="4" width="28" height="36" rx="6" fill="#2896FF"/><rect x="11" y="8" width="22" height="23" rx="3" fill="#7CC4FF"/><circle cx="22" cy="35.5" r="2" fill="#FFF"/><text x="14.5" y="25" fill="#FFF" font-size="14.5" font-weight="900">充</text></svg>
            </div>
            <span>充值中心</span>
          </div>
          <div class="quick-item" data-act="open-orchard">
            <div class="quick-icon-box">
              <svg width="44" height="44" viewBox="0 0 46 46"><polygon points="20,26 26,26 28,40 18,40" fill="#8D5524"/><circle cx="15" cy="21" r="10" fill="#39B54A"/><circle cx="31" cy="21" r="10" fill="#39B54A"/><circle cx="23" cy="15" r="12" fill="#56D165"/><rect x="30" y="2" width="15" height="14" rx="4" fill="#E02E24"/><text x="33" y="12" fill="#FFF" font-size="9.5" font-weight="800">${stage >= 4 ? "熟" : "领"}</text></svg>
            </div>
            <span>${stage >= 3 ? "老宅果园" : "夕夕果园"}</span>
          </div>
          <div class="quick-item" data-act="open-promo" data-val="9块9特卖">
            <div class="quick-icon-box" style="background:#FFF3E0;border:1.5px solid #FF8A50;border-radius:10px;color:#E02E24;font-weight:900;font-size:12px;line-height:1.1;text-align:center;">打破<br/>底价</div>
            <span>9块9特卖</span>
          </div>
          <div class="quick-item" data-act="open-slash">
            <div class="quick-icon-box">
              <div style="display:grid;grid-template-columns:19px 19px;gap:2px;">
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
            <div class="strip-sub" style="color:#25A839;">${stage >= 3 ? "B2夜提" : "明天自提"}</div>
          </div>
          <div class="strip-thumbs">
            ${[["16.99", "#C61C18"], ["21.99", "#222326"], ["29.49", "#777A80"], ["59.49", "#3C473B"]].map(([pr, col]) => `
              <div class="mini-prod">
                <div class="mini-thumb"><div style="width:30px;height:34px;border-radius:5px;background:${col};"></div></div>
                <div class="mini-price">¥${pr}</div>
              </div>
            `).join("")}
          </div>
        </div>

        <div class="promo-strip" data-act="open-promo" data-val="百亿补贴">
          <div class="strip-left">
            <div class="strip-tag-pink">疯狂<br/>12.12</div>
            <div class="strip-title">百亿补贴</div>
            <div class="strip-sub" style="color:#C08A3E;">${stage >= 3 ? "旧物置换" : "官方补贴"}</div>
          </div>
          <div class="strip-thumbs">
            ${[["12.1", "#81B9E8"], ["23.6", "#1C1D1F"], ["54.4", "#2A2C30"], ["13999", "#533E7A"]].map(([pr, col]) => `
              <div class="mini-prod">
                <div class="mini-thumb"><div style="width:30px;height:34px;border-radius:5px;background:${col};"></div></div>
                <div class="mini-price">¥${pr}</div>
              </div>
            `).join("")}
          </div>
        </div>

        <div class="waterfall">
          ${list.map((p, idx) => `
            <div class="prod-card" data-prod="${p.id}">
              <div class="poster-box">${renderPosterSvg(p, stage)}</div>
              <div class="prod-body">
                <div class="prod-title-row">
                  ${p.isBrand ? `<span class="brand-tag">${stage >= 4 ? "遗物" : "品牌"}</span>` : ""}
                  <span class="prod-title">${stage >= 3 ? p.anomalyTitle : p.normalTitle}</span>
                </div>
                <div class="flash-pill">
                  <span class="flash-left">${p.discountLabel}</span>
                  <span class="flash-timer" data-flash-timer="1">${formatTimer(idx % 3)}</span>
                </div>
                <div class="prod-price-row">
                  <span class="last-60">${stage >= 3 ? "子时截单" : "最后60分钟"}</span>
                  <span class="yen">¥</span>
                  <span class="price-big">${p.priceText}</span>
                  <span class="sold-txt">${stage >= 2 ? p.anomalySoldText : p.soldCountText}</span>
                </div>
              </div>
            </div>
          `).join("")}
        </div>
      </div>
    `;
  }

  function renderSlash(stage) {
    const cuts = state.slashCount + state.savedTokenAssists.length;
    const remMap = ["0.50", "0.10", "0.01", "0.001", "0.0001"];
    const rem = cuts < remMap.length ? remMap[cuts] : "0.00001";
    const pct = cuts === 0 ? "99.90" : cuts === 1 ? "99.98" : cuts === 2 ? "99.99" : "99.999";
    const helpers = [
      ...state.savedTokenAssists.map((a) => ({ name: `口令好友「${esc(a.helperAlias)}」`, loc: `刚刚 · ${esc(a.folkloreNote)}`, cut: esc(a.cutText), eerie: true })),
      ...DATA.slashHelpers.slice(0, Math.min(DATA.slashHelpers.length, state.slashCount + 1))
    ];
    return `
      <div class="sub-header red">
        <button class="icon-btn" data-act="back">返回</button>
        <span style="font-weight:900;">${stage >= 3 ? "砍价借运 · 房间#" + state.roomCode : "砍价免费拿 · 现金直提"}</span>
        <button class="icon-btn" data-act="share-slash" style="color:#FFD54F;">发口令</button>
      </div>
      <div class="main-scroll" style="background:linear-gradient(180deg,${stage >= 3 ? "#6B0F0B,#250605" : "#E02E24,#B5160E"});padding:14px;">
        <div style="background:#FFFBF2;border:2px solid #FFD54F;border-radius:16px;padding:16px;text-align:center;">
          <span style="background:#FFEBEE;color:#E02E24;font-size:11.5px;font-weight:800;padding:3px 12px;border-radius:99px;">
            ${state.slashCount >= 4 ? "今晚子时替身免单契（已按手印锁单）" : "500.00元现金大红包（满额打款零钱）"}
          </span>
          <div style="font-size:13px;color:#444;margin-top:12px;">已砍 499.9+ 元，仅差最后</div>
          <div style="color:#E02E24;font-size:34px;font-weight:900;margin:4px 0;">${rem}<span style="font-size:15px;"> 元</span></div>
          <div style="height:12px;background:#FFCDD2;border-radius:99px;overflow:hidden;margin:8px 0 5px;">
            <div style="width:99.5%;height:100%;background:#E02E24;"></div>
          </div>
          <div style="font-size:11px;color:#777;margin-bottom:10px;">当前进度 ${pct}%，老规矩留一分尾子需活人应声</div>
          ${ui.lastWheelMsg ? `<div style="background:#FFF3E0;color:#B71C1C;font-size:12px;font-weight:700;padding:8px;border-radius:8px;margin-bottom:12px;">${ui.lastWheelMsg}</div>` : ""}
          <button class="btn-pill btn-red" data-act="do-slash" style="color:#FFD54F;margin-bottom:8px;">
            ${state.slashCount === 0 ? "免费砍第一刀（必得大额暴击）" : state.slashCount < 4 ? "再砍一刀 冲刺免单提现" : `按红手印继续强砍尾款（已砍${state.slashCount}刀）`}
          </button>
          <button class="btn-pill btn-gold" data-act="share-slash">复制夕口令拉朋友帮砍（内嵌状态链·免服务器）</button>
        </div>

        <div style="margin-top:12px;background:rgba(0,0,0,0.25);border:1px solid rgba(255,213,79,0.35);border-radius:14px;padding:14px;color:#FFF;">
          <div style="color:#FFD54F;font-size:14px;font-weight:800;margin-bottom:8px;">好友助力记录（共 ${helpers.length} 人应声）</div>
          ${helpers.map((h) => `
            <div style="display:flex;justify-content:space-between;align-items:center;padding:8px 0;border-bottom:1px solid rgba(255,255,255,0.12);">
              <div>
                <div style="font-size:13.5px;font-weight:700;color:${h.eerie ? "#FFCDD2" : "#FFF"};">${h.name}</div>
                <div style="font-size:11.5px;color:rgba(255,255,255,0.75);">${h.loc}</div>
              </div>
              <strong style="color:#FFD54F;font-size:13px;">${h.cut}</strong>
            </div>
          `).join("")}
        </div>
      </div>
    `;
  }

  function renderOrchard(stage) {
    const night = state.orchardWaterCount >= 3 || stage >= 2;
    const sky = night ? "linear-gradient(180deg,#141B17,#262419)" : "linear-gradient(180deg,#7FD8FF,#D8F5C8)";
    const feeds = night
      ? ["7栋502王姨 收到果园寄来的纸箱：箱底全是湿黄泥和纸钱灰，没敢往屋里搬", "品种变更记录：您种在幸福里7栋地基下的老歪脖槐已扎穿三楼水管，枝头挂满红布条", "402租客 连续三天断浇，昨晚树上第四颗红果裂开，里面嵌着他的证件照"]
      : ["邻居 [7栋502王姨] 刚刚浇水 3 次，距离一箱红富士成熟还差 1.2%", "好友 [二姨] 来您的果园借走了 5g 晨露"];
    return `
      <div class="main-scroll" style="background:#F5F5F3;">
        <div style="height:335px;background:${sky};position:relative;color:#FFF;">
          <div style="display:flex;justify-content:space-between;align-items:center;padding:10px 12px;">
            <button class="icon-btn" data-act="back" style="color:${night ? "#FFF" : "#1B351B"};">返回</button>
            <span style="background:rgba(0,0,0,0.42);padding:4px 10px;border-radius:99px;font-size:11.5px;font-weight:700;">
              ${night ? "品种：幸福里7栋地基老歪脖槐（已挂红布条）" : "品种：洛川脆甜红富士（成熟度 98.6%）"}
            </span>
            <button class="icon-btn" data-act="share-orchard" style="color:${night ? "#FFD54F" : "#1B351B"};">合种</button>
          </div>
          <svg viewBox="0 0 360 240" width="100%" height="230">
            <ellipse cx="180" cy="220" rx="230" ry="55" fill="${night ? "#2B271D" : "#7CCB5C"}"/>
            <polygon points="160,105 200,105 ${night ? 226 : 210},195 144,195" fill="${night ? "#2A1D19" : "#7B4B27"}"/>
            ${night ? `<path d="M180,190 Q130,218 105,240 M180,190 Q180,220 185,240 M180,190 Q235,218 260,240" stroke="#180F0D" stroke-width="6" fill="none"/>` : ""}
            <circle cx="132" cy="92" r="48" fill="${night ? "#1F3824" : "#39B54A"}"/>
            <circle cx="228" cy="94" r="48" fill="${night ? "#1F3824" : "#39B54A"}"/>
            <circle cx="180" cy="68" r="56" fill="${night ? "#29462E" : "#52CC62"}"/>
            ${night ? `<line x1="120" y1="112" x2="115" y2="152" stroke="#C61A15" stroke-width="5"/><line x1="236" y1="112" x2="240" y2="154" stroke="#C61A15" stroke-width="5"/>` : ""}
            <circle cx="142" cy="78" r="11" fill="#D6241E"/><circle cx="195" cy="60" r="11" fill="#D6241E"/><circle cx="216" cy="92" r="11" fill="#D6241E"/>
            <circle cx="172" cy="102" r="12" fill="#D6241E"/>
            ${night ? `<line x1="172" y1="93" x2="172" y2="111" stroke="#F5F0E1" stroke-width="2.5"/>` : ""}
          </svg>
          ${state.orchardWaterCount >= 2 || stage >= 1 ? `
            <button data-act="orchard-fruit" style="position:absolute;left:50%;top:155px;transform:translateX(-50%);background:rgba(127,16,12,0.88);color:#FFF;border:1px solid #FFD54F;border-radius:99px;padding:5px 12px;font-size:11.5px;font-weight:700;cursor:pointer;">
              第4颗红果裂开了 · 点击凑近看看
            </button>` : ""}
          <div style="position:absolute;left:14px;right:14px;bottom:10px;display:flex;justify-content:space-between;align-items:center;">
            <span style="background:rgba(0,0,0,0.45);padding:6px 10px;border-radius:8px;font-size:12px;">剩余水滴：${state.orchardGrams}g（已浇${state.orchardWaterCount}次）</span>
            <button data-act="water-tree" style="border:none;border-radius:99px;padding:11px 18px;background:${night ? "#8B1813" : "#1E88E5"};color:#FFF;font-weight:800;font-size:13px;cursor:pointer;">
              ${night ? "浇一瓢子时生水 (-10g)" : "浇水 10g（加速成熟）"}
            </button>
          </div>
        </div>

        <div style="padding:12px;">
          <div style="background:#FFF;border-radius:12px;padding:12px;margin-bottom:10px;">
            <div style="font-size:14px;font-weight:800;margin-bottom:6px;">${night ? "同栋果园异动记录" : "果园邻居动态"}</div>
            ${feeds.map((f) => `<div style="font-size:12px;color:${night ? "#6E1612" : "#555"};line-height:1.55;margin:3px 0;">· ${f}</div>`).join("")}
          </div>
          ${DATA.orchardTasks.map((t) => `
            <div style="background:#FFF;border-radius:10px;padding:10px 12px;margin-bottom:8px;display:flex;justify-content:space-between;align-items:center;">
              <div style="padding-right:8px;">
                <div style="font-size:13px;font-weight:600;">${night ? t.eerie : t.normal}</div>
                <div style="font-size:11.5px;color:#39B54A;">奖励 +${t.grams}g 水滴</div>
              </div>
              <button data-task="${t.id}" ${state.completedTasks[t.id] ? "disabled" : ""} style="border:none;border-radius:99px;padding:7px 14px;background:${state.completedTasks[t.id] ? "#BDBDBD" : "#39B54A"};color:#FFF;font-size:12px;font-weight:700;cursor:pointer;flex-shrink:0;">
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
      <div style="background:${eerie ? "#1E3524" : "#25A839"};color:#FFF;padding-bottom:10px;">
        <div style="display:flex;justify-content:space-between;align-items:center;padding:10px 12px;">
          <button class="icon-btn" data-act="back">返回</button>
          <span style="font-size:16.5px;font-weight:900;">夕夕买菜 · 次日16点自提</span>
          <button class="icon-btn" data-act="share-grocery">凑单</button>
        </div>
        <div style="margin:0 12px;background:#FFF;color:#151516;border-radius:10px;padding:10px;display:flex;justify-content:space-between;align-items:center;">
          <div>
            <div style="font-size:13px;font-weight:800;">自提点：幸福里7栋地下B2消防门旁3号冷柜</div>
            <div style="font-size:11.5px;color:${state.groceryDistance <= 3 ? "#E02E24" : "#666"};margin-top:2px;">
              ${state.groceryDistance === 0 ? "团长：李秀兰 · 距您 0 米（冷柜已贴近您门外）" : `团长：李秀兰 · 距您 ${state.groceryDistance} 米`}
            </div>
          </div>
          <button data-act="open-locker-photo" style="border:1px solid #25A839;background:#E8F5E9;color:#25A839;border-radius:6px;padding:5px 8px;font-size:11px;font-weight:700;cursor:pointer;flex-shrink:0;">冷柜实景图</button>
        </div>
      </div>

      <div style="display:flex;gap:8px;overflow-x:auto;background:#FFF;padding:8px 12px;">
        ${DATA.groceryTabs.map((t) => `
          <span data-gtab="${t}" style="white-space:nowrap;padding:5px 13px;border-radius:99px;font-size:12.5px;cursor:pointer;background:${ui.groceryTab === t ? (t.includes("23:00") ? "#E02E24" : "#25A839") : "#F2F2F2"};color:${ui.groceryTab === t ? "#FFF" : "#333"};font-weight:${ui.groceryTab === t ? 700 : 400};">${t}</span>
        `).join("")}
      </div>

      <div class="main-scroll" style="padding:10px;">
        ${items.map((it) => `
          <div style="background:#FFF;border-radius:10px;padding:12px;margin-bottom:8px;">
            <div style="display:flex;justify-content:space-between;align-items:flex-start;gap:10px;">
              <div>
                <span style="background:#E02E24;color:#FFF;font-size:9px;font-weight:700;padding:1px 5px;border-radius:3px;">${it.tag}</span>
                <div style="font-size:14px;font-weight:800;margin-top:4px;">${eerie ? it.anomalyName : it.normalName}</div>
                <div style="font-size:11.5px;color:#999;margin-top:2px;">${it.spec}</div>
                <div style="margin-top:6px;"><strong style="color:#E02E24;font-size:17px;">¥${it.price}</strong> <s style="color:#999;font-size:11px;">¥${it.orig}</s></div>
              </div>
              <button data-gadd="${it.id}" style="border:none;border-radius:99px;background:#E02E24;color:#FFF;padding:6px 12px;font-size:12px;font-weight:700;cursor:pointer;flex-shrink:0;">
                加入菜篮${state.groceryCart[it.id] ? ` (${state.groceryCart[it.id]})` : ""}
              </button>
            </div>
            <div style="margin-top:8px;background:${eerie ? "#FFF3F0" : "#F7F8F7"};color:${eerie ? "#8A1C17" : "#555"};font-size:11.5px;padding:6px 8px;border-radius:6px;line-height:1.45;">
              ${eerie ? it.anomalyNote : it.note}
            </div>
          </div>
        `).join("")}
      </div>

      <div style="background:#FFF;border-top:1px solid #EBEBEB;padding:9px 14px;display:flex;justify-content:space-between;align-items:center;">
        <div>
          <div>合计 <strong style="color:#E02E24;font-size:20px;">¥${totalSum.toFixed(2)}</strong></div>
          <div style="font-size:11px;color:#999;">已选 ${totalCnt} 件 · 存入B2车库3号柜</div>
        </div>
        <button data-act="grocery-submit" style="border:none;border-radius:99px;background:#E02E24;color:#FFF;padding:11px 18px;font-size:13.5px;font-weight:800;cursor:pointer;">
          立即锁单自提
        </button>
      </div>
    `;
  }

  function renderDetail(prodId, stage) {
    const p = DATA.products.find((x) => x.id === prodId) || DATA.products[0];
    const skus = stage >= 1 ? [...p.skuOptions, p.anomalySkuOption] : p.skuOptions;
    return `
      <div class="sub-header">
        <button class="icon-btn" data-act="back">返回</button>
        <div style="display:flex;gap:16px;font-size:14px;">
          <span data-mtype="0" style="cursor:pointer;color:${ui.detailMediaTab === 0 ? "#E02E24" : "#222"};font-weight:${ui.detailMediaTab === 0 ? 800 : 400};">商品主图</span>
          <span data-mtype="1" style="cursor:pointer;color:${ui.detailMediaTab === 1 ? "#E02E24" : "#222"};font-weight:${ui.detailMediaTab === 1 ? 800 : 400};">买家晒图(1)</span>
        </div>
        <button class="icon-btn" data-act="share-prod" data-val="${p.id}" style="color:#E02E24;">夕口令</button>
      </div>
      <div class="main-scroll">
        ${ui.detailMediaTab === 0 ? `
          <div class="poster-box">
            ${renderPosterSvg(p, stage)}
            <span data-mtype="1" style="position:absolute;right:10px;bottom:10px;background:rgba(0,0,0,0.72);color:#FFF;font-size:11px;padding:5px 10px;border-radius:99px;cursor:pointer;">点此看买家实拍晒图 &gt;</span>
          </div>
        ` : `
          <div style="background:#121315;">
            <div class="poster-box" data-act="zoom-buyer-photo" data-scare="${p.jumpscare}" style="cursor:zoom-in;">
              ${renderBuyerRawPhotoSvg(p, ui.photoZoomed)}
              <span style="position:absolute;right:10px;bottom:10px;background:rgba(0,0,0,0.8);color:#FFF;font-size:11px;padding:5px 11px;border-radius:99px;">
                ${ui.photoZoomed ? "正在放大凝视细节..." : "点击放大 2.4x 看原图细节"}
              </span>
            </div>
            <div style="color:#D0D0D0;font-size:12px;padding:8px 12px;">买家原帖配文：「${p.buyerRawCaption}」</div>
          </div>
        `}

        <div style="background:linear-gradient(90deg,#E02E24,#FF512F);color:#FFF;padding:10px 12px;display:flex;justify-content:space-between;align-items:center;">
          <div>拼单价 ¥<strong style="font-size:26px;">${p.priceText}</strong> <s style="opacity:0.75;font-size:12px;">¥${p.originalPriceText}</s></div>
          <div style="text-align:right;font-size:11.5px;"><strong>${p.discountLabel}</strong><br/>距结束 <span data-flash-timer="1">${formatTimer(1)}</span></div>
        </div>

        <div style="background:#FFF;padding:12px;margin-bottom:8px;">
          <div style="font-size:15.5px;font-weight:800;line-height:1.35;">${stage >= 2 ? p.anomalyTitle : p.normalTitle}</div>
          <div style="font-size:12px;color:#999;margin:10px 0 6px;">款式规格：</div>
          ${skus.map((s, i) => `
            <div style="padding:7px 10px;margin:4px 0;border-radius:6px;font-size:12.5px;background:${i === 0 ? "#FFF2F1" : "#F6F6F6"};color:${s === p.anomalySkuOption || i === 0 ? "#E02E24" : "#222"};border:1px solid ${i === 0 ? "#E02E24" : "transparent"};">${s}</div>
          `).join("")}
        </div>

        <div style="background:#FFF;padding:12px;margin-bottom:8px;display:flex;justify-content:space-between;align-items:center;">
          <div>
            <div style="font-size:13.5px;font-weight:700;">${p.partner}</div>
            <div style="font-size:11.5px;color:#E02E24;">还差 1 人拼成 · 0.2秒极速匹配</div>
          </div>
          <button data-act="quick-match" data-val="${p.partner}" style="border:none;border-radius:6px;background:#E02E24;color:#FFF;padding:8px 14px;font-size:13px;font-weight:700;cursor:pointer;">去拼单</button>
        </div>

        <div style="background:#FFF;padding:12px 12px 20px;">
          <div style="display:flex;justify-content:space-between;margin-bottom:10px;">
            <strong style="font-size:14px;">商品评价（好评率 99.4%）</strong>
            <span data-mtype="1" style="font-size:11.5px;color:#E02E24;cursor:pointer;">点上方【买家晒图】验看原图</span>
          </div>
          ${p.reviews.map((r) => `
            <div style="margin-bottom:10px;">
              <div style="font-size:12px;color:#999;">${r.user} · ${r.spec}</div>
              <div style="font-size:13.5px;margin-top:4px;line-height:1.45;">${r.normal}</div>
              ${r.append ? `<div style="font-size:13px;color:#B71C1C;font-weight:600;margin-top:6px;line-height:1.45;">${r.append}</div>` : ""}
              ${r.replies && r.replies.length ? `
                <div style="background:#F7F7F8;border-radius:8px;padding:10px;margin-top:8px;">
                  <div style="font-size:11px;color:#666;font-weight:700;margin-bottom:6px;">晒图评论区热评</div>
                  ${r.replies.map((rep) => `
                    <div style="margin-bottom:7px;">
                      <div style="display:flex;justify-content:space-between;font-size:11.5px;">
                        <strong style="color:${rep.lateNight ? "#E02E24" : "#444"};">${rep.author}${rep.lateNight ? " · 03:44回复" : ""}</strong>
                        <span style="color:#999;">赞 ${rep.likes}</span>
                      </div>
                      <div style="font-size:12.5px;color:${rep.lateNight ? "#6E110D" : "#262626"};line-height:1.42;">${rep.text}</div>
                    </div>
                  `).join("")}
                </div>
              ` : ""}
            </div>
          `).join("")}
        </div>
      </div>
      <div style="display:flex;height:52px;background:#FFF;border-top:1px solid #EBEBEB;">
        <div data-act="open-thread" data-val="thread_charger" style="width:64px;display:flex;flex-direction:column;align-items:center;justify-content:center;font-size:11.5px;cursor:pointer;"><strong>客服</strong><span style="color:#25A839;font-size:9.5px;">在线</span></div>
        <div data-act="share-prod" data-val="${p.id}" style="width:68px;display:flex;flex-direction:column;align-items:center;justify-content:center;font-size:11.5px;cursor:pointer;"><strong>夕口令</strong><span style="color:#FF6A00;font-size:9.5px;">拉友拼</span></div>
        <div data-act="quick-match" data-val="${p.partner}" style="flex:1;background:#F5ABA7;color:#FFF;display:flex;flex-direction:column;align-items:center;justify-content:center;cursor:pointer;font-size:12px;"><strong>¥${p.originalPriceText}</strong><span>单独购买</span></div>
        <div data-act="quick-match" data-val="${p.partner}" style="flex:1.25;background:#E02E24;color:#FFF;display:flex;flex-direction:column;align-items:center;justify-content:center;cursor:pointer;font-size:12.5px;"><strong>¥${p.priceText}</strong><span>${stage >= 3 ? "按手印成团" : "发起拼单"}</span></div>
      </div>
    `;
  }

  function renderVideo(stage) {
    const v = DATA.videos[ui.videoIdx % DATA.videos.length];
    const eerie = stage >= 1;
    const coms = eerie ? v.eerieCom : v.normalCom;
    return `
      <div class="main-scroll" style="background:#0E1012;color:#FFF;position:relative;display:flex;flex-direction:column;justify-content:space-between;padding:14px;">
        <div style="display:flex;justify-content:space-between;align-items:center;">
          <span style="background:rgba(0,0,0,0.65);border:1px solid #FFD54F;color:#FFD54F;padding:5px 12px;border-radius:99px;font-size:11.5px;font-weight:700;">
            ${eerie ? "领现金卡在 19.999元 · 夜间监控回放" : "刷视频领20元：已攒 19.99 元"}
          </span>
          <button data-act="next-video" style="border:none;border-radius:99px;background:#E02E24;color:#FFF;padding:7px 14px;font-size:12px;font-weight:700;cursor:pointer;">下一条监控</button>
        </div>

        <div style="margin:auto 0;text-align:center;padding:24px 0;">
          <svg viewBox="0 0 280 200" width="260" height="185" style="border:1px solid #263238;border-radius:10px;background:#121817;">
            <text x="12" y="20" fill="#66BB6A" font-size="9.5">CAM-0${ui.videoIdx + 1} · 03:44:04</text>
            <rect x="86" y="34" width="108" height="134" rx="6" fill="#3E2C1E"/>
            <rect x="94" y="42" width="92" height="118" fill="#1D2926"/>
            <circle cx="144" cy="84" r="14" fill="#BDC4BE"/>
            <rect x="124" y="100" width="40" height="54" fill="#111615"/>
          </svg>
        </div>

        <div>
          <div style="font-size:15px;font-weight:800;">${v.author}</div>
          <div style="font-size:13px;color:#EAEAEA;margin-top:4px;line-height:1.45;">${eerie ? v.eerie : v.normal}</div>
          <div style="background:rgba(255,255,255,0.14);border-radius:8px;padding:9px;margin-top:10px;">
            ${coms.map((c) => `<div style="font-size:11.5px;color:${eerie ? "#FFCDD2" : "#FFF9C4"};line-height:1.45;margin:3px 0;">${c}</div>`).join("")}
          </div>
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
            <div data-act="open-thread" data-val="${t.id}" style="background:#FFF;padding:12px 14px;border-bottom:1px solid #EBEBEB;display:flex;align-items:center;gap:12px;cursor:pointer;">
              <div style="width:46px;height:46px;border-radius:10px;background:${t.color};color:#FFF;display:flex;align-items:center;justify-content:center;font-size:18px;font-weight:900;flex-shrink:0;">${t.title[0]}</div>
              <div style="flex:1;overflow:hidden;">
                <div style="display:flex;justify-content:space-between;align-items:center;">
                  <div><strong style="font-size:15px;">${t.title}</strong> <span style="background:#FFF2F1;color:#E02E24;font-size:9.5px;font-weight:700;padding:1px 4px;border-radius:3px;">${t.role}</span></div>
                  <span style="font-size:11px;color:#999;">${last.time}</span>
                </div>
                <div style="display:flex;justify-content:space-between;align-items:center;margin-top:4px;">
                  <span style="font-size:12.5px;color:#666;white-space:nowrap;overflow:hidden;text-overflow:ellipsis;">${last.text}</span>
                  ${unread ? `<span style="background:#E02E24;color:#FFF;font-size:10px;font-weight:700;padding:1px 6px;border-radius:99px;margin-left:6px;">${unread}</span>` : ""}
                </div>
              </div>
            </div>
          `;
        }).join("")}
      </div>
    `;
  }

  function renderChatDetail(threadId) {
    const t = DATA.chatThreads.find((x) => x.id === threadId) || DATA.chatThreads[0];
    const msgs = state.chatHistories[t.id] || t.messages;
    return `
      <div class="sub-header">
        <button class="icon-btn" data-act="back">返回</button>
        <strong style="font-size:15.5px;">${t.title}</strong>
        <span style="font-size:11px;color:#25A839;">在线</span>
      </div>
      <div class="main-scroll" style="padding:12px;">
        ${msgs.map((m) => `
          <div style="margin-bottom:10px;text-align:${m.self ? "right" : "left"};">
            <div style="font-size:10.5px;color:#999;margin-bottom:2px;">${m.sender} · ${m.time}</div>
            <div style="display:inline-block;max-width:86%;text-align:left;padding:9px 12px;border-radius:10px;font-size:13.5px;line-height:1.45;background:${m.self ? "#E02E24" : (m.alert ? "#FFF0EE" : "#FFF")};color:${m.self ? "#FFF" : (m.alert ? "#7D110C" : "#151516")};border:${m.alert ? "1px solid #E02E24" : "none"};">
              ${m.text}
            </div>
          </div>
        `).join("")}
      </div>
      <div style="background:#FFF;padding:10px 12px;border-top:1px solid #EBEBEB;">
        <div style="font-size:11px;color:#999;margin-bottom:6px;">点击向对方发送追问：</div>
        ${t.prompts.map((p, idx) => `
          <div data-prompt="${idx}" data-tid="${t.id}" style="background:#FFF5F4;border:1px solid #FFCDD2;color:#E02E24;font-size:12.5px;font-weight:600;padding:8px 11px;border-radius:8px;margin-bottom:6px;cursor:pointer;">${p.q}</div>
        `).join("")}
      </div>
    `;
  }

  function renderProfile(stage) {
    return `
      <div class="main-scroll" style="padding-bottom:20px;">
        <div style="background:#FFF;padding:16px;display:flex;justify-content:space-between;align-items:center;margin-bottom:8px;">
          <div style="display:flex;align-items:center;gap:12px;">
            <div style="width:52px;height:52px;border-radius:50%;background:#FFEBEE;border:1.5px solid #E02E24;color:#E02E24;display:flex;align-items:center;justify-content:center;font-weight:900;font-size:18px;">${state.deviceTail.slice(-2)}</div>
            <div>
              <div style="font-size:17px;font-weight:900;">138****${state.deviceTail}</div>
              <div style="font-size:12px;color:${stage >= 2 ? "#E02E24" : "#999"};">${stage >= 2 ? "收货地址：幸福里7栋 · 房门未反锁" : "省钱月卡生效中 · 本月已省 142.00 元"}</div>
            </div>
          </div>
          <button data-act="share-slash" style="border:none;border-radius:99px;background:#FFF2F1;color:#E02E24;padding:6px 12px;font-size:12px;font-weight:700;cursor:pointer;">夕口令</button>
        </div>

        <div style="background:#FFF;padding:14px;margin-bottom:8px;">
          <div style="font-size:14.5px;font-weight:800;margin-bottom:8px;">我的订单（夜派轨迹）</div>
          ${DATA.orders.map((o) => `
            <div style="background:#F8F8F8;border-radius:8px;padding:10px;margin-bottom:8px;">
              <div style="display:flex;justify-content:space-between;font-size:12px;"><span style="color:#888;">${o.shop}</span><strong style="color:#E02E24;">${o.status}</strong></div>
              <div style="font-size:13.5px;font-weight:700;margin:3px 0;">${o.title}</div>
              <div style="font-size:12px;color:${stage >= 1 ? "#8A1C17" : "#555"};line-height:1.45;">${(stage >= 1 ? o.eerieTrace : o.normalTrace)[0]}</div>
            </div>
          `).join("")}
        </div>

        <div style="background:#FFF;padding:14px;margin-bottom:8px;">
          <div style="display:flex;justify-content:space-between;align-items:center;">
            <strong style="font-size:14.5px;">纯口令跨端互通（APP &lt;-&gt; GitHub Pages）</strong>
            <span style="color:#25A839;font-size:12px;font-weight:700;">免服务端直连</span>
          </div>
          <div style="font-size:11.5px;color:#888;margin:6px 0 10px;line-height:1.45;">
            所有进度与帮砍人名直接整合在【夕口令】编码内。在下方粘贴手机APP发来的口令，或生成网页口令复制回手机APP，即可双向无缝触发联动。
          </div>
          <div style="display:flex;gap:8px;">
            <button class="btn-pill btn-red" data-act="share-slash" style="padding:10px;font-size:12.5px;">生成/粘贴夕口令</button>
            <a href="pxx://share?pxx=${encodeSharePayload({ roomCode: state.roomCode, inviterTail: state.deviceTail, sceneType: "SLASH", itemTitle: "500元现金免单", cutCount: state.slashCount + 1, anomalyStage: stage, helperChain: state.savedTokenAssists })}" class="btn-pill btn-gold" style="padding:10px;font-size:12.5px;text-decoration:none;">唤醒安卓APP</a>
          </div>
        </div>

        <div style="background:#FFF;padding:14px;">
          <div style="font-size:14px;font-weight:800;margin-bottom:10px;">体验控制（当前侵蚀度 ${state.anomalyPoints}/100 · 阶段 ${stage}）</div>
          <label style="display:flex;justify-content:space-between;padding:7px 0;font-size:13px;">
            <span>突发高能突脸镜头（猫眼/红马甲/镜面）</span>
            <input type="checkbox" id="chkScare" ${state.jumpscareEnabled ? "checked" : ""} />
          </label>
          <label style="display:flex;justify-content:space-between;padding:7px 0;font-size:13px;">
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
              <div style="color:#E02E24;font-size:12px;margin-top:4px;">房间 #${t.roomCode} · 内嵌 ${(t.helperChain || []).length} 条接力应声记录</div>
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
              <strong style="color:#E02E24;font-size:15.5px;">夕口令跨端分享 · ${ui.shareModal.label}</strong>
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

    if (ui.pendingReceipt) {
      html += `
        <div class="modal-backdrop">
          <div class="modal-card">
            <strong style="color:#E02E24;font-size:15px;">复制失败，请手动复制回执口令</strong>
            <div style="font-size:11.5px;color:#777;margin:6px 0 8px;">全选下方文字发给好友即可，无需网络与服务端。</div>
            <textarea readonly rows="7" onclick="this.select()" style="width:100%;border:1px solid #CCC;border-radius:8px;padding:8px;font-size:12px;word-break:break-all;">${esc(ui.pendingReceipt)}</textarea>
            <button class="btn-pill btn-red" data-act="close-pending-receipt" style="margin-top:10px;padding:9px;">我已复制好</button>
          </div>
        </div>`;
    }

    if (ui.cameraModal) {
      html += `
        <div class="modal-backdrop">
          <div class="modal-card" style="background:#141618;color:#FFF;text-align:center;">
            <div style="font-weight:800;margin-bottom:10px;">夕夕拍照购 · 实时识物</div>
            <div style="height:175px;background:#0A0D0C;border:1px solid #E02E24;border-radius:10px;display:flex;align-items:center;justify-content:center;padding:14px;color:#FFCDD2;font-size:12.5px;line-height:1.5;margin-bottom:12px;">
              已框选您右后方 0.4 米处立姿人形物<br/>匹配商品：《幸福里402未签收拼单替身》 ¥0.01
            </div>
            <div style="display:flex;gap:8px;">
              <button class="btn-pill" data-act="close-cam" style="background:#333639;color:#FFF;padding:10px;">关闭镜头</button>
              <button class="btn-pill btn-red" data-act="cam-scare" style="padding:10px;">对焦搜同款</button>
            </div>
          </div>
        </div>`;
    }

    if (ui.lockerPhotoModal) {
      html += `
        <div class="modal-backdrop">
          <div class="modal-card" style="background:#171A18;color:#FFF;">
            <div style="font-weight:800;font-size:14px;margin-bottom:8px;">自提点引导图：幸福里7栋地下B2拐角</div>
            <svg viewBox="0 0 300 180" width="100%" height="180" style="background:#0E1512;border-radius:8px;">
              <rect x="85" y="12" width="125" height="6" fill="#D4C97E"/>
              <rect x="20" y="0" width="46" height="180" fill="#282F2C"/>
              <rect x="78" y="88" width="132" height="66" rx="5" fill="#CFD8DC"/>
              <ellipse cx="126" cy="83" rx="9" ry="4" fill="#111"/><ellipse cx="144" cy="83" rx="9" ry="4" fill="#111"/>
              <rect x="224" y="72" width="38" height="58" rx="5" fill="#9E1915"/>
              <circle cx="243" cy="58" r="14" fill="#141414"/>
            </svg>
            <div style="font-size:11.5px;color:#B0BEC5;margin:8px 0 10px;line-height:1.45;">出电梯左转消防通道旁即见3号冰柜。若夜间看到穿红马甲人员背对冰柜站立，请勿搭话。</div>
            <div style="display:flex;gap:8px;">
              <button class="btn-pill" data-act="close-locker" style="background:#37474F;color:#FFF;padding:9px;">知道了</button>
              <button class="btn-pill btn-red" data-act="locker-scare" style="padding:9px;">放大看墙角红马甲</button>
            </div>
          </div>
        </div>`;
    }

    if (ui.receiptModal) {
      html += `
        <div class="modal-backdrop">
          <div class="modal-card" style="background:#F6F3EB;border-radius:6px;">
            <div style="font-weight:900;font-size:14px;margin-bottom:8px;">=== 夕夕买菜 · 热敏自提凭条 ===</div>
            <div style="font-size:12.5px;line-height:1.55;font-weight:600;">
              自提编号：#44-${state.deviceTail}<br/>存放柜号：幸福里7栋B2拐角 3号冷柜<br/>开放时段：明日 16:00 - 16:04
            </div>
            <hr style="margin:10px 0;border:none;border-top:1px dashed #BBB;"/>
            <div style="font-size:11.5px;color:#5D1916;line-height:1.5;">
              1. 3号柜顶上摆着的那双黑布鞋非赠品，拿菜时切勿碰歪鞋尖朝向。<br/>
              2. 若袋底垫有绿纸印【天地通宝】找零券，请留回冰柜内，切勿揣入衣兜。<br/>
              3. 过了16:04若听见背后有人喊您尾号 ${state.deviceTail}，头也别回直接走步梯上楼。
            </div>
            <button class="btn-pill btn-dark" data-act="close-receipt" style="margin-top:12px;padding:10px;">收好凭条</button>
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
      else if (ui.sub.type === "CHAT_DETAIL") bodyHtml = renderChatDetail(ui.sub.id);
      else if (ui.sub.type === "RECHARGE") {
        bodyHtml = `
          <div class="sub-header"><button class="icon-btn" data-act="back">返回</button><strong>充值中心</strong><span></span></div>
          <div class="main-scroll" style="padding:14px;">
            <div style="background:#FFF;border-radius:12px;padding:14px;">
              <div style="font-size:12px;color:#999;">当前绑定户号：138****${state.deviceTail}</div>
              ${(stage >= 2 ? [["续缴1晚门禁阳火", "¥0.01"], ["替402室代缴电费", "¥4.04"]] : [["10元话费", "¥9.85"], ["50元话费", "¥49.20"]]).map(([t, pr]) => `
                <div data-act="recharge-item" data-val="${t}" style="border:1px solid #E02E24;border-radius:8px;padding:12px;margin-top:10px;display:flex;justify-content:space-between;cursor:pointer;"><strong>${t}</strong><strong style="color:#E02E24;">${pr}</strong></div>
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
      ${ui.toast ? `<div class="toast-bar">${ui.toast}</div>` : ""}
      ${bodyHtml}
      ${renderBottomNav(stage)}
      ${renderModals()}
      <div id="jumpscareHost"></div>
    `;
    bindEvents();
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
      el.onclick = () => { ui.detailMediaTab = 0; ui.photoZoomed = false; ui.sub = { type: "DETAIL", id: el.dataset.prod }; render(); };
    });
    shell.querySelectorAll("[data-mtype]").forEach((el) => {
      el.onclick = () => { ui.detailMediaTab = Number(el.dataset.mtype); ui.photoZoomed = false; render(); };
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
    shell.querySelectorAll("[data-prompt]").forEach((el) => {
      el.onclick = () => {
        const tid = el.dataset.tid;
        const t = DATA.chatThreads.find((x) => x.id === tid);
        const p = t.prompts[Number(el.dataset.prompt)];
        const hist = (state.chatHistories[tid] || [...t.messages]);
        hist.push({ self: true, sender: "我", time: "刚刚", text: p.q });
        state.chatHistories[tid] = hist;
        const stageBefore = getStage();
        addAnomaly(7);
        render();
        setTimeout(() => {
          playFolkloreKnock();
          const useEerie = stageBefore >= 1;
          hist.push({ self: false, sender: t.title, time: useEerie ? "03:44" : "刚刚", text: useEerie ? p.eerie : p.normal, alert: useEerie });
          saveState();
          render();
          if (useEerie && p.scare) {
            setTimeout(() => triggerJumpscare(p.scare, "别问了，他就在门外听着呢"), 750);
          }
        }, 520);
      };
    });

    const chkScare = document.getElementById("chkScare");
    if (chkScare) chkScare.onchange = () => { state.jumpscareEnabled = chkScare.checked; saveState(); };
    const chkSound = document.getElementById("chkSound");
    if (chkSound) chkSound.onchange = () => { state.soundEnabled = chkSound.checked; saveState(); };

    shell.querySelectorAll("[data-act]").forEach((el) => {
      el.onclick = (ev) => {
        ev.stopPropagation();
        const act = el.dataset.act;
        if (act === "back") { ui.sub = null; render(); }
        else if (act === "open-slash") { ui.sub = { type: "SLASH" }; render(); }
        else if (act === "open-orchard") { ui.sub = { type: "ORCHARD" }; render(); }
        else if (act === "open-recharge") { ui.sub = { type: "RECHARGE" }; render(); }
        else if (act === "open-promo") { ui.cat = "推荐"; showToast(`已进入【${el.dataset.val}】限时锁单专场`); render(); }
        else if (act === "open-search") { openShare("SLASH", "500元现金免单"); }
        else if (act === "open-cam") { ui.cameraModal = true; render(); }
        else if (act === "close-cam") { ui.cameraModal = false; render(); }
        else if (act === "cam-scare") { ui.cameraModal = false; render(); triggerJumpscare("PEEPHOLE_FACE", "别拿镜头往肩膀后头扫，被扫上就算你拍下了"); }
        else if (act === "open-grocery") {
          state.groceryDistance = state.groceryDistance === 18 ? 9 : state.groceryDistance === 9 ? 3 : 0;
          saveState();
          ui.sub = { type: "GROCERY" };
          render();
        }
        else if (act === "open-locker-photo") { ui.lockerPhotoModal = true; render(); }
        else if (act === "close-locker") { ui.lockerPhotoModal = false; render(); }
        else if (act === "locker-scare") { ui.lockerPhotoModal = false; render(); triggerJumpscare("COLD_LOCKER_LEADER", "过了四点零四分，谁让你往冰柜后面看的？"); }
        else if (act === "grocery-submit") {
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
            ui.lastWheelMsg = state.slashCount === 3 ? "抽中【红绳压岁铜钱碎片】，砍掉 0.009 元" : "抽中【替身草人纸样 x1】，对门空置房已自动应单";
            render();
          }
        }
        else if (act === "water-tree") {
          if (state.orchardGrams < 10) return showToast("水滴不足10g，请先完成下方领水任务");
          state.orchardGrams -= 10;
          state.orchardWaterCount += 1;
          if (state.orchardWaterCount <= 2) playCoinDing(); else playFolkloreKnock();
          addAnomaly(8);
          render();
        }
        else if (act === "orchard-fruit") {
          addAnomaly(8);
          triggerJumpscare("ORCHARD_HUAI_EYE", "树根扎进你屋地板底下了，别摘红布条系着的果子");
        }
        else if (act === "zoom-buyer-photo") {
          ui.photoZoomed = !ui.photoZoomed;
          render();
          if (ui.photoZoomed) {
            const sc = el.dataset.scare;
            setTimeout(() => {
              if (ui.photoZoomed) {
                ui.photoZoomed = false;
                addAnomaly(8);
                render();
                triggerJumpscare(sc, "你在看晒图里的反光，反光里的人也在看你");
              }
            }, 1250);
          }
        }
        else if (act === "quick-match") {
          playFolkloreKnock();
          addAnomaly(6);
          showToast(`0.18秒极速成团！已与【${el.dataset.val}】锁单成功`);
        }
        else if (act === "next-video") { ui.videoIdx = (ui.videoIdx + 1) % DATA.videos.length; addAnomaly(4); render(); }
        else if (act === "open-thread") {
          const tid = el.dataset.val;
          state.readThreads[tid] = true;
          saveState();
          ui.sub = { type: "CHAT_DETAIL", id: tid };
          render();
        }
        else if (act === "recharge-item") { addAnomaly(6); showToast(`已提交【${el.dataset.val}】，凌晨03:44生效`); }
        else if (act === "share-slash") openShare("SLASH", "500元现金免单");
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
            state.slashCount = Math.max(state.slashCount, 0);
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
            const ackPayload = { ...t, cutCount: t.cutCount + 1, anomalyStage: Math.max(t.anomalyStage, getStage()) + 1, isAckReceipt: true, helperAlias: alias, helperChain: chain };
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
            setTimeout(() => triggerJumpscare("PEEPHOLE_FACE", "别人的买命尾款你也敢替他应？回执已经签上你名字了"), 450);
          }
        }
        else if (act === "reset-all") {
          localStorage.removeItem(STORAGE_KEY);
          state = loadState();
          ui.sub = null;
          ui.tab = "HOME";
          ui.lastWheelMsg = "";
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
