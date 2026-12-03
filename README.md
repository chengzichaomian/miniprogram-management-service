# Zekun 小程序管理平台（ZekunManagementService）

一套面向企业的**小程序全生命周期管理平台**：从开发者创建小程序、上传包体、提交审核，到审核员审批、版本发布/回滚、下线与体验二维码，形成完整闭环。

技术栈：**Spring Boot 2.7 + MyBatis + MySQL + Redis + MinIO + Vue 3 (Element Plus)**，
采用「接入层（BFF）+ 业务层 + 公共层」三层架构。

---

## 一、这个项目是做什么的

企业在自有 App（宿主应用）中运行一批小程序。平台解决的是**「谁来管这些小程序的出生和迭代」**：

| 能力 | 说明 |
|---|---|
| 小程序管理 | 创建、编辑、删除、停用/启用服务、白名单 |
| 宿主应用管理 | 宿主应用注册、包名(bundleId)管理、宿主与小程序的关联 |
| 版本管理 | 开发版本 → 提交审核 → 审核 → 发布上线 → 下线 → 回滚 |
| 审核管理 | 提审表单、审核通过/驳回、审核记录留痕、审核资源查看 |
| 二维码 | 生成小程序体验/分享二维码，版本切换后自动刷新 |
| 文件存储 | 小程序包与图片上传，支持分片上传、生命周期管理、预签名直传 |
| 账号与权限 | 租户账号自动同步、成员角色（开发者/管理员）、站点归属校验 |
| 审计与合规 | @AuditLog 切面审计、敏感字段脱敏、CSRF 校验、SQL 参数编码 |

---

## 二、展示效果

### 控制台功能地图

```
应用中心 (/page/applist)
└── 应用管理
    ├── 应用首页         小程序卡片列表、创建小程序
    ├── 应用管理         全量小程序表格、进入详情
    │   └── 应用详情     基本信息 / 版本列表 / 成员列表
    ├── 审核管理
    │   ├── 应用审核     待审列表 → 审核详情（通过 / 驳回）
    │   └── 审核记录     历史审核留痕
    └── 配置管理         密钥与平台配置维护

小程序运营中心 (/miniprogram/:appId/management/version)
├── 已上线版本    下线 / 回滚
├── 审核中版本    查看进度
├── 开发版本      上传包体 / 提交审核 / 获取体验二维码
└── 已下线版本    重新上线
```

### 一次典型操作的效果链路

**开发者上传并上线一个新版本：**

1. 在「开发版本」点击上传，选择本地 `.zip` 小程序包
2. 前端表单提交 → 后端校验包大小 / 类型 / zip 炸弹 → 写入对象存储
3. 版本卡片出现，状态为「开发中」
4. 点击「提交审核」，填写版本说明与截图
5. 审核员在「应用审核」看到该申请，点击「通过」
6. 点击「发布」→ 旧版本自动下线、新版本上线
7. 体验二维码指向新版本，用户扫码即可体验

**界面能力要点**

- 中英双语（vue-i18n，`zh.json` / `en.json`）
- 响应式布局与可折叠侧边栏
- 通用表格组件（筛选、分页、状态标签）
- 403 / 404 友好错误页
- 统一错误提示与登录态失效自动跳转

---

## 三、运用场景

### 场景 1：企业 App 内的小程序生态
银行、运营商、政务等行业 App 内嵌大量业务小程序。平台让**业务团队自助上传小程序**，平台侧统一把控审核与上线节奏，避免每次发版都要动主 App。

### 场景 2：小程序外包交付与验收
外包团队交付小程序包 → 平台内提审 → 甲方审核员验收 → 通过后上线。整个过程有**审核记录留痕**，责任可追溯。

### 场景 3：多租户 SaaS
一个平台服务多个企业租户，每个租户拥有自己的小程序与成员。通过**租户隔离 + 站点归属校验**保证数据不串。

### 场景 4：灰度与回滚
线上新版本出问题时，运营可**一键回滚**到上一版本，同时保留所有历史版本与审核记录。

### 场景 5：开放能力对接
`open/*` 系列接口供第三方宿主 App / SDK 调用，例如按 tenantId 拉取已上线小程序列表、校验版本、获取二维码。

---

## 四、工程结构

```
ZekunManagementService
├── pom.xml                     聚合父 POM
├── zekun-common/               公共层：统一响应、审计、上下文、缓存、存储、加解密
├── zekun-server/               业务层：小程序 / 宿主 / 版本 / 审核 / 二维码 / 存储（:9000）
│   └── src/main/
│       ├── java/com/zekun/server/
│       │   ├── api/            inner（内部）· open（开放）· app（SDK）· health
│       │   ├── service/        业务接口与实现
│       │   ├── mapper/         MyBatis Mapper 接口
│       │   ├── filter/         鉴权、租户模式、SDK 鉴权
│       │   └── service/storage 存储策略（MinIO）
│       ├── resources/mapper/   MyBatis XML
│       └── scripts/mysql/      建库建表脚本
├── zekun-app/                  接入层（BFF）:8000 + Vue 3 控制台
│   ├── src/main/java/com/zekun/app/   web 控制器、CSRF、JWT
│   └── src/main/vue/                  Vue 3 + Element Plus 前端
├── config/                     通用配置、K8s 部署清单
├── script/build.sh             一键构建脚本
└── docs/调用时序图.md           完整调用链路时序图
```

### 分层调用关系

```
浏览器 ──► zekun-app :8000（CSRF / 语言 / 鉴权透传）
              │  内网 RestTemplate 转发
              ▼
        zekun-server :9000（JWT 验签 / 租户上下文 / 业务逻辑）
              │
              ├──► MySQL（MyBatis）
              ├──► Redis（会话 / 缓存）
              └──► MinIO（小程序包、图片）
```

> 详细的类级调用时序见 [docs/调用时序图.md](docs/调用时序图.md)。

---

## 五、快速开始

### 环境要求

| 组件 | 版本 |
|---|---|
| JDK | 8 及以上（编译目标 1.8） |
| Maven | 3.6+ |
| Node.js | 16+ |
| MySQL | 5.7+ / 8.0 |
| Redis | 可选 |
| MinIO | 可选（未配置时使用本地临时目录） |

### 1. 初始化数据库

```bash
mysql -u root -p < zekun-server/src/main/scripts/mysql/table_mysql.sql
```

### 2. 修改配置

编辑 `config/common/application.yml` 与 `config/common/application_app.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mariadb://localhost:3306/zekundb_server?...
    username: root
    password: your-password

zekun:
  service:
    zekunServiceName: "http://127.0.0.1:9000"   # BFF 转发到 server 的地址
  upload:
    storage:
      mode: "minio"
      minio:
        endpoint: http://127.0.0.1:9000
        ak: your-access-key
        sk: your-secret-key
        bucketName: zekun
```

> 其余可在 `zekun-server/src/main/resources/zekun.config.properties` 中调整
> 上传包体积、包内文件数、子包大小、文件头白名单等安全阈值。

### 3. 启动后端

```bash
mvn clean package -DskipTests

java -jar zekun-server/target/zekun-server-1.0.0-SNAPSHOT.jar --server.port=9000
java -jar zekun-app/target/zekun-app-1.0.0-SNAPSHOT.jar --server.port=8000
```

### 4. 启动前端

```bash
cd zekun-app/src/main/vue
npm install
npm run serve
```

本地联调时通过环境变量指定后端地址（默认 `http://127.0.0.1:8000`）：

```bash
VUE_APP_PROXY_TARGET=http://127.0.0.1:8000 npm run serve
```

### 5. 一键构建

```bash
bash script/build.sh            # 构建后端 + 前端
bash script/build.sh backend    # 只构建后端
bash script/build.sh frontend   # 只构建前端
```

前端构建产物输出到 `zekun-app/src/main/resources/static/zekun-app`，随 `zekun-app` 一起打包托管。

---

## 六、主要接口

| 模块 | 路径前缀 | 说明 |
|---|---|---|
| 控制台-小程序运营 | `/zekun-cloud/api/web/miniapp-service/v1` | 创建、删除、启停、白名单、版本管理 |
| 控制台-小程序管理 | `/zekun-cloud/api/web/miniapp-manager/v1` | 列表、详情、成员、审核 |
| 控制台-宿主 | `/zekun-cloud/api/web/hostapp-manager/v1` | 宿主应用管理 |
| 控制台-配置 | `/zekun-cloud/api/web/config-management/v1` | 密钥与配置 |
| 内部接口 | `/zekun-cloud/api/inner/*` | 服务间调用（版本、审核、包体） |
| 开放接口 | `/zekun-cloud/api/open/*` | 宿主 SDK 对接 |
| SDK 接口 | `/zekun-cloud/api/app/*` | 小程序运行时上报 |
| 健康检查 | `/zekun-cloud/api/healthcheck` | 存活探针 |

完整接口清单见 [docs/调用时序图.md](docs/调用时序图.md#10-接口清单)。

统一响应体：

```json
{
  "type": "SUCCESS",
  "code": "",
  "message": "",
  "data": {}
}
```

---

## 七、设计要点

- **统一响应与异常**：`ZekunResult` + `ZekunGlobalExceptionHandler`，配合 i18n 返回本地化错误信息
- **审计切面**：`@AuditLog` 注解 + AOP，自动记录操作人、模块、对象与结果
- **鉴权链**：`JwtAuthStrategy` 解析 JWT → 同步租户账号 → 写入 `ZekunContext` → 站点归属校验
- **存储抽象**：`StorageStrategy` 接口 + `StorageContext` 按配置选择实现，当前为 MinIO（S3 兼容）
- **上传安全**：`SafeFileUtils` 逐条目校验压缩包，拦截路径穿越、zip 炸弹、文件数超限与非法子文件类型
- **配置中心**：可选接入 etcd，实现配置集中管理与热更新

---

## 八、许可

仅供学习与个人作品展示使用。
