# 拼夕夕 (PinXiXi) — Android 客户端 + 纯静态网页端双端工程

本项目包含 **Android 原生客户端 (Kotlin + Jetpack Compose)** 与 **1:1 同款纯静态网页端 (`/web`)**，采用**纯夕口令内嵌状态链 (`Stateless Token-Embedded Sync v2`)** 实现跨端联动，无需部署任何后端服务器或数据库。

## 1. 目录结构

- `app/`：Android 原生客户端源码（Jetpack Compose、程序化合成音效引擎、剪贴板自动识别与 `pxx.syal.site` 深度链接唤醒）。
- `web/`：零依赖高性能纯静态网页端源码，已内置 `CNAME` (`pxx.syal.site`)、`.nojekyll` 与 `404.html`，与 APP 拥有完全一致的商城界面、十款中式民俗商品放大检视、砍一刀借运免单、夕夕果园、夕夕买菜、夕夕视频、聊天会话与个人中心伪装还原。
- `.github/workflows/android-release.yml`：推送 `main`（仅 APP 相关改动）或打 `v*` 标签时自动编译签名 APK 并发布到 **Releases**；PR 只编译校验不发布。
- `.github/workflows/github-pages.yml`：自动将 `web/` 目录部署到 **GitHub Pages**。

## 2. 纯口令跨端联动原理（零服务器）

所有拼单上下文（房间码、发起人尾号、场景类型、商品 ID、累计刀数、民俗异变阶段、完整帮砍人接力名单）均经过 UTF-8 URL-Safe Base64 压缩编码，同时嵌入：

1. **剪贴板夕口令**：`￥PXX-<6位房间码>-<状态载荷>￥`
2. **静态网页直达链接**：`https://pxx.syal.site/?pxx=<状态载荷>`

好友无论是在手机打开 `拼夕夕` APP（前台自动识别剪贴板弹出帮砍窗），还是在微信/浏览器直接点开 `https://pxx.syal.site/?pxx=...` 静态网页（或粘贴夕口令），都能无服务端完整还原当前进度与助力接力榜；好友点击帮砍后生成的**回执/接力夕口令**发回给发起人或下一个朋友，即可持续叠加跨端人数与民俗异变深度。

## 3. GitHub 自动构建 APK 与 GitHub Pages 部署步骤

1. **下载自动打包的 APK**：
   - 推送到 `main` 后 GitHub Actions 自动运行 `Build Android APK & Publish Release`（只改 `web/` 或文档时不会触发，节省时间）。
   - 构建完成后进入仓库 **Releases** 页面（滚动更新的 `latest`，或对应 `v*` 版本），下载 `pinxixi-release.apk` 安装。
   - 建议在 `Settings -> Secrets and variables -> Actions` 配置固定签名密钥 `KEYSTORE_BASE64`、`STORE_PASSWORD`、`KEY_PASSWORD`（密钥别名需为 `upload`）。未配置时每次构建会临时生成签名，手机上需先卸载旧版才能装新版。
     生成方式：`keytool -genkeypair -keystore my-upload-key.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000`，再 `base64 -i my-upload-key.jks` 得到 `KEYSTORE_BASE64`。

2. **启用 GitHub Pages (`pxx.syal.site`)**：
   - 在 GitHub 仓库 `Settings -> Pages -> Build and deployment` 中，将 **Source** 选择为 **GitHub Actions**。
   - 在同一页面 **Custom domain** 填入 `pxx.syal.site` 并保存（用 Actions 部署时 `web/CNAME` 文件不会自动生效，必须在这里填）。
   - 在 `syal.site` 的 DNS 服务商处添加：主机记录 `pxx`，类型 `CNAME`，记录值 `lcylym.github.io`（若用 Cloudflare，先设为「仅 DNS」灰色云朵）。
   - DNS 生效、证书签发后勾选 `Enforce HTTPS`，即可通过 `https://pxx.syal.site` 访问网页端并与 APP 跨端联动。
