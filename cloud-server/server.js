#!/usr/bin/env node
/**
 * 拼夕夕跨端联动配套云服务端 (零外部依赖，原生 Node.js 直接运行)
 * 对应 APK 内预置域名: https://pxx.syal.site
 *
 * 功能一览：
 * 1. GET  /api/v1/health               -> 供 Android APK 自动探测服务在线状态
 * 2. POST /api/v1/rooms                -> APK 生成夕口令时自动注册/同步拼单房间
 * 3. GET  /api/v1/rooms/:code          -> APK 实时轮询跨端好友帮砍/应约记录
 * 4. POST /api/v1/rooms/:code/assist   -> 网页端或另一台手机 APK 提交“帮砍一刀”
 * 5. GET  / 及 GET /k/:code            -> 1:1 拼夕夕风格 H5 网页（支持直接粘贴剪贴板夕口令、网页帮砍、一键唤醒手机 APP 及网页端民俗反转惊吓）
 */

const http = require('http');
const fs = require('fs');
const path = require('path');

const PORT = Number(process.env.PORT || 3000);
const DATA_FILE = path.join(__dirname, 'rooms_store.json');

// 内存 + 本地 JSON 轻量持久化房间表
let rooms = new Map();
try {
  if (fs.existsSync(DATA_FILE)) {
    const raw = JSON.parse(fs.readFileSync(DATA_FILE, 'utf8'));
    Object.entries(raw).forEach(([k, v]) => rooms.set(k, v));
  }
} catch (_) {}

function persistRooms() {
  try {
    const obj = Object.fromEntries(rooms.entries());
    fs.writeFileSync(DATA_FILE, JSON.stringify(obj, null, 2), 'utf8');
  } catch (_) {}
}

const FOLKLORE_NOTES = [
  '网页跨端应声 · 替号主分担半柱香',
  '来自 pxx.syal.site · 已替发起人按手印作保',
  '子时借运成团 · 今晚门外喊名切勿回头',
  '幸福里7栋B2冷柜代取人已过户'
];

function ensureRoom(code, patch = {}) {
  const cleanCode = String(code || '4404AA').toUpperCase().replace(/[^A-Z0-9]/g, '').slice(0, 6) || '4404AA';
  const existing = rooms.get(cleanCode) || {
    roomCode: cleanCode,
    inviterTail: patch.inviterTail || '4404',
    sceneType: patch.sceneType || 'SLASH',
    itemTitle: patch.itemTitle || '500元现金免单',
    anomalyStage: Number(patch.anomalyStage || 1),
    createdAt: Date.now(),
    assists: []
  };
  if (patch.inviterTail) existing.inviterTail = String(patch.inviterTail).slice(0, 12);
  if (patch.sceneType) existing.sceneType = String(patch.sceneType).slice(0, 16);
  if (patch.itemTitle) existing.itemTitle = String(patch.itemTitle).slice(0, 32);
  if (patch.anomalyStage !== undefined) existing.anomalyStage = Number(patch.anomalyStage);
  rooms.set(cleanCode, existing);
  persistRooms();
  return existing;
}

function sendJson(res, status, payload) {
  res.writeHead(status, {
    'Content-Type': 'application/json; charset=utf-8',
    'Access-Control-Allow-Origin': '*',
    'Access-Control-Allow-Methods': 'GET,POST,OPTIONS',
    'Access-Control-Allow-Headers': 'Content-Type'
  });
  res.end(JSON.stringify(payload));
}

function readJsonBody(req) {
  return new Promise((resolve) => {
    let buf = '';
    req.on('data', (chunk) => {
      buf += chunk;
      if (buf.length > 32 * 1024) req.destroy();
    });
    req.on('end', () => {
      try {
        resolve(buf ? JSON.parse(buf) : {});
      } catch (_) {
        resolve({});
      }
    });
  });
}

function renderWebHtml(initialCode = '') {
  const room = initialCode ? rooms.get(initialCode.toUpperCase()) : null;
  const titleText = room ? room.itemTitle : '500元现金免单（仅差最后0.01元）';
  const inviterText = room ? room.inviterTail : '4404';

  return `<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="UTF-8" />
<meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1,user-scalable=no" />
<title>拼夕夕 - 帮好友砍一刀</title>
<style>
  * { box-sizing: border-box; margin: 0; padding: 0; font-family: -apple-system, BlinkMacSystemFont, "PingFang SC", "Microsoft YaHei", sans-serif; }
  body { background: linear-gradient(180deg, #E02E24 0%, #9E140D 100%); min-height: 100vh; color: #151516; padding: 18px 14px 40px; transition: background 0.5s ease; }
  body.eerie { background: linear-gradient(180deg, #3A0807 0%, #090A0A 100%); }
  .top-tag { text-align: center; color: #FFE082; font-size: 12px; font-weight: 700; letter-spacing: 0.5px; margin-bottom: 12px; }
  .card { max-width: 430px; margin: 0 auto; background: #FFFBF2; border: 2px solid #FFD54F; border-radius: 16px; padding: 18px 16px; box-shadow: 0 10px 28px rgba(0,0,0,0.28); }
  .badge { display: inline-block; background: #FFEBEE; color: #E02E24; font-size: 12px; font-weight: 800; padding: 3px 10px; border-radius: 99px; }
  h1 { font-size: 19px; font-weight: 900; color: #1A1A1A; margin: 10px 0 6px; }
  .price-row { color: #E02E24; font-size: 32px; font-weight: 900; margin: 6px 0; }
  .price-row span { font-size: 14px; }
  .bar-bg { width: 100%; height: 12px; background: #FFCDD2; border-radius: 99px; overflow: hidden; margin: 8px 0 6px; }
  .bar-fill { width: 99.4%; height: 100%; background: linear-gradient(90deg, #FF6A00, #E02E24); }
  .sub { font-size: 12px; color: #757575; margin-bottom: 14px; }
  .field { width: 100%; border: 1px solid #DCDCDC; border-radius: 8px; padding: 10px; font-size: 13px; margin-bottom: 10px; background: #FFFFFF; }
  .btn-main { width: 100%; border: none; border-radius: 99px; height: 48px; background: linear-gradient(90deg, #FF3D2E, #D51B12); color: #FFD54F; font-size: 16px; font-weight: 900; cursor: pointer; margin-bottom: 10px; }
  .btn-app { display: block; text-align: center; text-decoration: none; width: 100%; border-radius: 99px; line-height: 44px; background: #FFD54F; color: #6B100A; font-size: 14px; font-weight: 800; }
  .list-box { max-width: 430px; margin: 14px auto 0; background: rgba(0,0,0,0.24); border: 1px solid rgba(255,213,79,0.3); border-radius: 14px; padding: 14px; color: #FFF; }
  .list-title { color: #FFD54F; font-size: 13px; font-weight: 800; margin-bottom: 8px; }
  .row { display: flex; justify-content: space-between; padding: 7px 0; border-bottom: 1px solid rgba(255,255,255,0.1); font-size: 12.5px; }
  .scare-mask { position: fixed; inset: 0; background: #060708; display: none; align-items: center; justify-content: center; flex-direction: column; z-index: 99; color: #E5DDD5; text-align: center; padding: 24px; }
  .peephole { width: 250px; height: 250px; border-radius: 50%; border: 16px solid #1C1814; background: radial-gradient(circle, #CFCBC0 0%, #6F6D66 58%, #090909 100%); position: relative; transform: scale(1.16); margin-bottom: 18px; }
  .eye { width: 54px; height: 54px; border-radius: 50%; background: #F0ECE1; position: absolute; top: 84px; display: flex; align-items: center; justify-content: center; border: 4px solid #1A1212; }
  .eye.left { left: 42px; } .eye.right { right: 42px; }
  .pupil { width: 30px; height: 30px; border-radius: 50%; background: #070707; box-shadow: 0 0 0 3px #6E100E; }
  .mouth { width: 46px; height: 34px; border-radius: 50%; background: #120707; position: absolute; bottom: 38px; left: 86px; }
</style>
</head>
<body>
  <div class="top-tag">拼夕夕跨端口令中心 · pxx.syal.site</div>
  <div class="card">
    <span class="badge" id="inviterBadge">来自尾号 ${inviterText} 的拼单邀请</span>
    <h1 id="itemTitle">${titleText}</h1>
    <div class="price-row"><span id="remainPrefix">仅差最后 </span><strong id="remainNum">0.01</strong><span> 元</span></div>
    <div class="bar-bg"><div class="bar-fill"></div></div>
    <div class="sub" id="statusTip">支持直接粘贴好友发来的整段【夕口令】，点击下方按钮实时联动好友手机APP</div>

    <textarea id="tokenInput" class="field" rows="2" placeholder="在此粘贴好友发来的整段夕口令（含 ￥PXX-...￥），若已通过链接打开可留空">${initialCode ? '房间码 #' + initialCode : ''}</textarea>
    <input id="aliasInput" class="field" placeholder="输入您的称呼（如：对门邻居 / 老同学）" value="" />

    <button class="btn-main" id="assistBtn" onclick="submitAssist()">帮好友砍一刀（实时同步至APP）</button>
    <a class="btn-app" id="openAppLink" href="${initialCode ? 'pxx://share/' + initialCode : 'pxx://share/4404AA'}">已安装拼夕夕APP？点击直接唤醒</a>
  </div>

  <div class="list-box">
    <div class="list-title">实时跨端应声记录</div>
    <div id="assistList"><div class="row"><span>7栋502王姨 · 买菜顺手帮点</span><strong style="color:#FFD54F">-0.09元</strong></div></div>
  </div>

  <div class="scare-mask" id="scareMask" onclick="closeScare()">
    <div class="peephole">
      <div class="eye left"><div class="pupil"></div></div>
      <div class="eye right"><div class="pupil"></div></div>
      <div class="mouth"></div>
    </div>
    <div style="font-size:16px;font-weight:800;">别人的买命尾款你也敢替他应？</div>
    <div style="font-size:12px;color:#9E9E9E;margin-top:6px;">已实时推送至发起人拼夕夕APP · 今晚23:00后听到敲门请勿应声</div>
  </div>

<script>
  let currentCode = "${initialCode.toUpperCase()}";

  function extractCode(str) {
    const m1 = str.match(/￥PXX-([A-Z0-9]{6})-/i);
    if (m1) return m1[1].toUpperCase();
    const m2 = str.match(/\\/k\\/([A-Z0-9]{6})/i);
    if (m2) return m2[1].toUpperCase();
    const m3 = str.match(/#([A-Z0-9]{6})/i);
    if (m3) return m3[1].toUpperCase();
    return currentCode || "4404AA";
  }

  async function loadRoom(code) {
    if (!code) return;
    try {
      const r = await fetch('/api/v1/rooms/' + code);
      const data = await r.json();
      if (data.ok && data.room) {
        document.getElementById('inviterBadge').textContent = '来自尾号 ' + data.room.inviterTail + ' · 房间 #' + data.room.roomCode;
        document.getElementById('itemTitle').textContent = data.room.itemTitle;
        document.getElementById('openAppLink').href = 'pxx://share/' + data.room.roomCode;
        renderList(data.room.assists || []);
      }
    } catch (_) {}
  }

  function renderList(list) {
    const box = document.getElementById('assistList');
    if (!list.length) return;
    box.innerHTML = list.map(a =>
      '<div class="row"><span>' + a.helperAlias + ' · ' + a.folkloreNote + '</span><strong style="color:#FFD54F">' + a.cutText + '</strong></div>'
    ).join('');
  }

  async function submitAssist() {
    const raw = document.getElementById('tokenInput').value;
    const code = extractCode(raw);
    currentCode = code;
    const alias = document.getElementById('aliasInput').value.trim() || '网页热心好友';
    const r = await fetch('/api/v1/rooms/' + code + '/assist', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ helperAlias: alias })
    });
    const data = await r.json();
    if (data.ok && data.room) {
      document.body.classList.add('eerie');
      document.getElementById('remainNum').textContent = '0.00001';
      document.getElementById('statusTip').textContent = '您已替尾号 ' + data.room.inviterTail + ' 应下最后一刀，结果已实时同步至对方手机！';
      renderList(data.room.assists || []);
      setTimeout(() => {
        document.getElementById('scareMask').style.display = 'flex';
        setTimeout(closeScare, 1300);
      }, 420);
    }
  }

  function closeScare() {
    document.getElementById('scareMask').style.display = 'none';
  }

  if (currentCode) loadRoom(currentCode);
</script>
</body>
</html>`;
}

const server = http.createServer(async (req, res) => {
  const urlObj = new URL(req.url, `http://${req.headers.host || 'localhost'}`);
  const pathname = urlObj.pathname;

  if (req.method === 'OPTIONS') {
    return sendJson(res, 200, { ok: true });
  }

  // 1. 健康探测
  if (pathname === '/api/v1/health' && req.method === 'GET') {
    return sendJson(res, 200, { ok: true, service: 'pxx-folklore-sync', roomsCount: rooms.size });
  }

  // 2. 创建或同步房间
  if (pathname === '/api/v1/rooms' && req.method === 'POST') {
    const body = await readJsonBody(req);
    const room = ensureRoom(body.roomCode, body);
    return sendJson(res, 200, { ok: true, room });
  }

  // 3. 查询房间快照
  const roomGetMatch = pathname.match(/^\/api\/v1\/rooms\/([A-Za-z0-9]{4,10})$/);
  if (roomGetMatch && req.method === 'GET') {
    const room = ensureRoom(roomGetMatch[1]);
    return sendJson(res, 200, { ok: true, room });
  }

  // 4. 网页或好友APP提交帮砍一刀
  const assistMatch = pathname.match(/^\/api\/v1\/rooms\/([A-Za-z0-9]{4,10})\/assist$/);
  if (assistMatch && req.method === 'POST') {
    const body = await readJsonBody(req);
    const room = ensureRoom(assistMatch[1]);
    const helperAlias = String(body.helperAlias || '同城匿名好友').slice(0, 16);
    const note = FOLKLORE_NOTES[room.assists.length % FOLKLORE_NOTES.length];
    const now = new Date();
    const timeText = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`;
    const event = {
      helperAlias,
      cutText: room.assists.length >= 1 ? '-0.0001元' : '-0.009元',
      folkloreNote: note,
      timeText
    };
    room.assists.unshift(event);
    room.assists = room.assists.slice(0, 30);
    persistRooms();
    return sendJson(res, 200, { ok: true, room });
  }

  // 5. 分享落地页 /k/:code 或首页 /
  const webShareMatch = pathname.match(/^\/k\/([A-Za-z0-9]{4,10})$/);
  if (req.method === 'GET' && (pathname === '/' || webShareMatch)) {
    const code = webShareMatch ? webShareMatch[1] : '';
    if (code) ensureRoom(code);
    res.writeHead(200, { 'Content-Type': 'text/html; charset=utf-8' });
    return res.end(renderWebHtml(code));
  }

  sendJson(res, 404, { ok: false, error: 'not_found' });
});

server.listen(PORT, '0.0.0.0', () => {
  console.log(`[拼夕夕云联动服务] 已启动，监听端口 ${PORT} -> 请将 https://pxx.syal.site 反向代理至 http://127.0.0.1:${PORT}`);
});
