# 拼夕夕 (PinXiXi) — 模拟恐怖互动小页面

> **免责声明**
>
> - 本项目是一个**虚构的模拟恐怖互动作品（整活性质）**：界面仿照电商应用，内含"砍一刀""果园""买菜自提"等荒诞民俗惊吓桥段，仅供娱乐与技术演示。
> - 本项目**与拼多多、拼夕夕或任何真实电商平台、公司、品牌没有任何关系**，不提供任何真实的购物、拼团、返现、免单或配送功能；页面中的所有"商品""订单""好友助力"均为程序生成的虚构内容，不会真的扣款、返现或发货。
> - 请勿将本项目用于钓鱼、诈骗、仿冒平台等任何违法用途；自行分发时风险自负。
> - 项目代码与配置中**不包含、也不要求任何真实个人信息**；口令与界面中的"尾号""好友称呼"等均为程序随机生成的虚构数据。

## 技术形态

Android 原生客户端（Kotlin + Jetpack Compose，`app/`）与 1:1 同款纯静态网页端（`web/`），采用**纯口令内嵌状态链（Stateless Token-Embedded Sync v2）**实现跨端联动：

- **零服务端**：所有拼单上下文（房间码、发起人尾号、场景、商品、累计刀数、异变阶段、完整帮砍接力名单）经 UTF-8 Base64URL 压缩编码后直接嵌入口令文本与网页链接，**全部信息只在口令本身传递，完全不经过任何服务器**；`pxx.syal.site` 只是一个纯静态页面，无任何后端接口、无数据库、不收集任何数据。
- 剪贴板夕口令：`￥PXX-<6位房间码>-<状态载荷>￥`
- 静态网页直达链接：`https://pxx.syal.site/?pxx=<状态载荷>`

好友复制口令打开 APP 或直接点开网页链接，即可无服务端还原进度并继续接力。

## GitHub Actions

- `android-release.yml`：推送 `main`（仅 APP 相关改动）或 `v*` 标签时自动编译签名 APK 并发布滚动 `latest` release；PR 仅编译校验不发布。
- `github-pages.yml`：`web/` 改动时自动部署到 GitHub Pages。

### 仓库需要的人工配置（一次性）

1. **Settings → Pages**：Source 选择 **GitHub Actions**；Custom domain 填 `pxx.syal.site` 并保存（用 Actions 部署时 `web/CNAME` 文件不会自动生效）。
2. **DNS**：在 `syal.site` 的 DNS 服务商处添加一条记录：主机记录 `pxx`，类型 `CNAME`，记录值 **`<你的GitHub用户名>.github.io`**（形如 `<username>.github.io`；若用 Cloudflare 请设为"仅 DNS"灰色云朵）。生效、证书签发后回 Pages 页勾选 Enforce HTTPS。
3. **（可选）固定 APK 签名**：在 `Settings → Secrets and variables → Actions` 添加 `KEYSTORE_BASE64`、`STORE_PASSWORD`、`KEY_PASSWORD`（别名需为 `upload`）。不配置时每次构建临时生成签名，手机升级需先卸载旧版。
   生成：`keytool -genkeypair -keystore my-upload-key.jks -alias upload -keyalg RSA -keysize 2048 -validity 10000`，再 `base64 -i my-upload-key.jks` 得到 `KEYSTORE_BASE64`。
