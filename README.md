> 📦 **Release 下载提示**：请前往对应的 GitLab 仓库查看或下载 Release（GitHub 端暂不重复上传）👉 [https://gitlab.com/xusu616/ChaoxingSignFaker/-/releases](https://gitlab.com/xusu616/ChaoxingSignFaker/-/releases) （[GitLab 仓库主页](https://gitlab.com/xusu616/ChaoxingSignFaker)）

# ChaoxingSignFaker · rD227 修改版

基于 [aquamarine5/ChaoxingSignFaker](https://github.com/aquamarine5/ChaoxingSignFaker) 修改，原作者为 aquamarine5 / Brainspark。保留原作者版权说明，继续使用 [GNU AGPL v3](LICENSE)

## 手动 enc 实验入口

二维码活动页增加 实验：输入 enc，仅提交本人，可粘贴 32 位十六进制 enc、完整学习通二维码链接或 SIGNIN 内容。完整二维码必须匹配当前活动 ID；输入只在对话框内存中保留，不写入日志或配置。

此入口用于观察服务器是否接受已轮换的旧 enc，不进行扫描流程的客户端 signCode 换码检查。提交复用当前账号现有的表单 POST、人脸、位置和验证码处理，只为本人执行，不展开其他账号；需要人脸或位置的活动须先在修改版本页准备完成。服务器返回 success 后才显示成功，环境异常、会话失效等结果不能直接归因于 enc 过期。原扫描入口保留现有过期检查。

入口尚未进行在线签到测试，旧 enc 的有效期仍待实测。

## 1.20.23 签到码与模块接口更新

更新日期：2026-12-03。

- 增加稳定的 ChaoxingHook 取码接口 v1，配合模块 6.0.0-api102.4 的 手势自动取码 和 签到码自动取码 开关。未启用模块时保留手动输入。
- 当前账号预签到完成后，从页面唯一输入域取码，并调用原客户端真实校验。数字码匹配活动位数，手势匹配九宫格节点；通过后填入页面，仍需用户点击签到。取码不会自动提交其他账号，克隆会话保留手动流程。
- 签到码、二维码提交同步为表单 POST 与预签到页来源，沿用账号独立会话和服务器结果解析。
- SIGNIN 二维码按参数名解析，兼容参数重排，拒绝重复关键参数；仍要求有效 enc 和服务器过期校验。移除二维码响应正文的调试日志。
- 人脸和微信防作弊流程没有强制成功。人脸校验仍由服务器产生 faceEnc，sign() 返回 true 仍表示需要验证码。

Release 使用原发布证书。新增数字码取码、新接口、二维码真实提交及人脸/微信防作弊尚未在线活动实测，不能据构建成功认定签到成功。此次首次构建失败消耗 1.20.22，修正 import 后构建为 1.20.23。


## 1.20.21 签到协议兼容更新

更新日期：2026-12-02。先同步修改版远端 `e101174532764af6e65f39e1372a1c602913354f`，再对照原版 `46fff9ef76c7263b415f70ce301fe67cf13aa91d` 移植签到网络实现。

- 四条客户端会话创建路径统一使用 `ChaoxingHttpCookieJar`，为每个账号保留独立会话，合并登录和网页 Cookie；同名值采用最后响应，空响应保留已有网页状态，重新登录时清除旧网页状态。
- 签到请求使用原版的 `data-xxt.aichaoxing.com` 路由及 `Host` 头；网络 I/O 失败且调用未取消、或路由返回 HTTP 404 时，回退原签到主机。
- 手势签到提交使用表单 POST、原预签到页 Referer 和 `X-Requested-With`；沿用原活动参数、验证码后续流程和真实结果解析。坐标使用固定的小数点格式。
- Release 构建通过，Release Lint 为 0 错误、34 条警告；按项目规范没有运行占位测试。APK 使用原修改版发布证书，版本为 1.20.21，versionCode 为 120030049。

这是客户端协议兼容实验，尚未验证新活动的实际提交结果，不能据此认定环境异常已消除。ChaoxingHook 6.0.0-api102.3 的修改版手势映射限定已核对的旧 1.20.19 APK；新 APK 指纹变化后会保留手动输入，自动取码需要后续模块适配，批量 DEX 查找独立执行。


## 修改内容

- 独立包名 `io.github.rd227.chaoxingsignfaker`，可与原版共存；Provider、权限、外部调用动作和分享深链接均使用独立标识。
- 移除打赏界面、签到后的打赏弹窗和打赏资源。
- 移除友盟 SDK、埋点、作者 Supabase 统计与排行榜、统计图表任务。
- 移除 Sentry 插件、SDK 初始化、上传配置与远程崩溃上报；保留本机错误信息和用户提示。
- 移除 Stackbricks、七牛配置、作者更新域名及原版包名校验。
- 移除作者域名的远程黑名单请求。账号分享使用原版 `http://cdn.aquamarine5.fun/` 格式，兼容原版扫码、粘贴和 `cxsignfaker://import` 导入；同时兼容此前本版的 `rd227cxsignfaker://import` 链接。扫码和粘贴只在本地解析，浏览器打开则会将分享参数发送给原作者网站，网页可用性取决于该网站。
- 无需搭建本项目的后端；账号与签到请求直接访问学习通，地图与定位继续使用百度 SDK。
- 通过 [Android_CN_OAID 4.2.17](https://github.com/gzu-liyujiang/Android_CN_OAID/tree/4.2.17) 的厂商接口读取 OAID，沿用原版 AES 设备码算法；不引入友盟或统计上报，不用 UUID、Android ID、Google AAID 冒充 OAID。该依赖使用 MulanPSL-2.0。只迁移能够确认来自此前 UUID 算法的本人设备码，其他已保存设备码保留。读取失败时不标记为统一设备码；厂商支持、隐私设置及官方客户端实现可能不同，不能保证所有手机与官方学习通一致。此前分享出去的旧设备码，需要机主更新后重新分享、导入。
- 转发代签用户时使用该用户已绑定的设备码，未绑定则不附带设备码；不会把当前机主的设备码附到其他账号上。

## GitHub 更新

应用每次进程冷启动检查一次：

```text
https://api.github.com/repos/rD227/ChaoxingSignFaker/releases/latest
```

只使用正式 Release，草稿和预发布不作为正式更新。没有 Release（HTTP 404）时显示“暂无正式 Release”，不会回退到作者服务。登录页和设置页均可手动检查。

- “稍后再说”：本次不提示，下次冷启动仍检查。
- “忽略此次更新”：保存此 Release 标签，更高版本仍会提示；手动检查可重新显示已忽略版本。
- 点击“浏览器下载更新”，直接通过默认浏览器打开此 Release 的 APK 下载链接，由浏览器下载并交给系统安装器安装；应用不下载 APK，也不请求安装权限。
- 使用 Gradle 默认 APK 名：优先 `app-release.apk`，兼容 `app-release-unsigned.apk`。未签名包需要正式签名后才能安装，建议发布签名的 `app-release.apk`。
- 标签使用与发布 APK 对应的 `v1.19.4` 等数字版本。构建时自动增加 `versionCode` 和 `versionName`；保持自己的签名密钥一致，安装包的签名和版本由系统安装器校验。
- 检查更新使用独立 HTTP 客户端，不携带学习通会话。忽略更新的选择保存在本地 DataStore。

## 本地构建

保留原有构建版本：JDK 21、Android SDK 37、Gradle Wrapper。用 Android Studio 打开本目录，或配置 Android SDK 路径后执行：

```powershell
.\gradlew.bat :app:assembleDebug :app:assembleRelease :app:lintRelease
```

按本项目 `AGENTS.md` 的要求，不运行测试任务。

### 自动递增版本

版本保存于 `app/version.properties`，记录最近一次构建使用的版本。每次实际构建 Debug 或 Release APK/AAB 时，`VERSION_CODE` 加 1，`VERSION_NAME` 的最后一段加 1，例如 `1.19.3 → 1.19.4`。同一次 Gradle 调用同时构建 Debug 和 Release 只递增一次，两个产物及其 `BuildConfig` 使用相同版本。

Android Studio 同步、`help`、`clean` 及 `--dry-run` 不改写版本文件。版本在构建任务开始前写入，因此构建中途失败也会消耗该版本号。单独执行源码编译或 Lint 不递增，除非此次任务同时包含 APK/AAB 的构建任务。

构建完成后，从 APK 的 `output-metadata.json` 读取实际版本来创建 GitHub Release 标签。版本文件应与代码一起提交，其他工作副本和 CI 以仓库中记录的值为起点，不共享本机尚未提交的递增值。

原作者签名文件已移除。Debug 使用本机调试签名。正式 Release 可以在 Android Studio 中签名，或配置以下环境变量：

```text
RELEASE_KEYSTORE_PATH
RELEASE_KEYSTORE_PASSWORD
RELEASE_KEY_ALIAS
RELEASE_KEY_PASSWORD
```

未配置时，Release 输出默认的 `app/build/outputs/apk/release/app-release-unsigned.apk`；配置正式签名后输出 `app-release.apk`。私钥和密码不提交到仓库。

独立包名不能沿用原作者百度地图 Key 的包名/签名绑定。继续使用百度官方地图与定位 SDK，需要在[百度地图开放平台](https://lbsyun.baidu.com/docs/guide?title=android-guide%2Fprepare)为本修改版申请 Android SDK AK，并勾选需要的地图、定位和检索服务，无需自建后端。官方说明非商业用途提供免费服务与配额，商用及超额服务按平台规则处理。

申请时填写包名 `io.github.rd227.chaoxingsignfaker`。当前 `new.jks / key0` 正式签名的 SHA1 是 `57:49:D4:40:FE:63:48:D4:C5:B3:6D:22:37:C3:E3:84:F5:0A:50:94`，Debug 签名需另外登记。签名变更后应重新核对，不可混用原作者的包名或签名信息。

通过 `BAIDU_MAPS_API_KEY` 环境变量，或 Gradle 属性 `BAIDU_MAPS_API_KEY` 注入 AK；属性优先。Android Studio 本机构建可以把 `BAIDU_MAPS_API_KEY=你的AK` 写入用户目录下的 `.gradle/gradle.properties`，不提交到仓库。GitHub Actions 已预留同名 Secret。没有配置 AK 的安装包会明确提示地图服务未配置，不再初始化空 Key 的地图和定位；配置了 AK 仍需验证平台服务权限、包名及签名是否匹配。

支持 Android 8.0 及以上。独立包名不会读取原版的本机账号和照片。官方接口的实际可用性需要在自己的账号上验证。

## 署名与许可证

原作者：aquamarine5（@海蓝色的咕咕鸽）及 Brainspark。修改者：rD227。原作者版权说明和 AGPL-3.0 许可证继续保留。

[开发说明](CONTRIBUTING.md) · [许可证](LICENSE)
