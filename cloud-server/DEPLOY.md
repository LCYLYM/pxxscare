# 拼夕夕跨端联动服务端部署指南 (`https://pxx.syal.site`)

Android APK 内部已原生预置对接 **`https://pxx.syal.site`**：
- **未部署时**：APP 自动走离线双模【夕口令】模式，好友复制包含 `￥PXX-...￥` 的口令打开 APP 依然能自动识别剪贴板并弹窗帮砍。
- **部署本目录服务后（无需重新编译或重新打包 APK）**：现有的 APK 会自动连上 `https://pxx.syal.site`，实现 **APP <-> 网页 H5** 以及 **多台手机 APP 之间** 的实时帮砍同步与跨端民俗惊吓联动。

## 方式一：直接用 Node.js 启动（零依赖，无需 `npm install`）

```bash
node server.js
```
默认监听 `3000` 端口（可通过 `PORT=3000` 环境变量修改）。

## 方式二：Docker 一键启动

```bash
docker build -t pxx-sync-server .
docker run -d --name pxx-sync -p 3000:3000 --restart always pxx-sync-server
```

## Nginx / Caddy 反向代理 HTTPS (`pxx.syal.site`)

若使用 Caddy（自动签发 HTTPS 证书）：
```caddyfile
pxx.syal.site {
    reverse_proxy 127.0.0.1:3000
}
```

若使用 Nginx：
```nginx
server {
    listen 443 ssl http2;
    server_name pxx.syal.site;

    location / {
        proxy_pass http://127.0.0.1:3000;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```
