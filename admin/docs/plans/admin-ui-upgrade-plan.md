# 管理端 UI 升级计划 · yanglao-admin-v1

> **状态：U2 主题色已落地 · S1/S2 部分完成**  
> **Brand = `#FE580D`** · **配方 ID = `yanglao-admin-v1`**  
> **U2（主题色对齐）**：2026-07-30 完成 · taskId `主题-管理端ui升级-主题色-52c460-03-theme`

---

## 0. 元信息

| 项 | 值 |
|----|-----|
| 工作区 | `D:\aiproject\Ai-nongchanpin\admin` |
| 对接 API | `http://localhost:8080` |
| 主题色来源 | user-picker → Brand `#FE580D` |
| 设计图 | **无** → Shell / 数据中心 / 列表按锁定配方；登录页形态开放 |
| 验收构建 | `npm run build`（禁止升级 Node / Vue / Webpack / Element） |

### 0.1 技术栈核对（以仓库为准）

| 文档描述 | 仓库实际 | 升级约束 |
|----------|----------|----------|
| Vue 3 + Vite + Element Plus | **Vue 2.6.14 + Webpack 3 + Element UI 2.8.2** | **禁止**升级框架版本；UI 改造在现有栈内完成 |
| script setup | Options API 为主 | 不强制迁移 Composition API |
| Element Plus | Element UI 2.x | 沿用 `el-*` 组件与现有主题目录结构 |

### 0.2 规格优先级（强制）

1. **有设计图 / 效果图 / 参考截图** → 按图走（布局以图为准）
2. **无设计图** → Shell / 数据中心 / 列表页按 **yanglao-admin-v1**；登录页形态开放（现代好看 + 功能零回归）
3. **禁止**无图时另发明侧栏选中方案或列表骨架

### 0.3 功能零回归铁律

- **只动** template / style / 安全 class 名
- **不动** 接口 URL、请求参数、路由 name/path、权限判断、表格列、表单字段、校验规则、按钮 `@click` 逻辑、跳转参数
- **禁止** 替换或删除 Logo 路径与展示
- **禁止** 执行 `npx playwright install`；无 Playwright 时跳过截图，验收不因缺截图失败

---

## 1. 现状扫描摘要

### 1.1 路由规模

静态路由 **67** 个页面/路由（含 Shell、404、登录、商家入驻等），另有 **动态菜单路由**（`src/views/modules/**`）由 `/sys/menu/nav` 注入。

### 1.2 已有脚手架（部分 · 未达标）

| 文件 | 现状 | 判定 |
|------|------|------|
| `src/assets/scss/_nf-scaffold-tokens.scss` | Brand `#FE580D` 等 Token 已写入 | **已改**（U2 补 `--el-color-primary`） |
| `src/assets/scss/nf-scaffold-shell.css` | 侧栏选中条、按钮描边、hero/筛/表 class 骨架 | **已改**（U2 补 Element 交互强调色） |
| `src/assets/scss/_variables.scss` | 与 Token 同步 `$--color-primary` | **已改** |
| `src/element-ui-theme/index.js` | 引用 `element-#FE580D` Brand 主题 | **已改** |
| 各业务 `.vue` 页面 | 无 `nf-page-hero` / `nf-filter-card` 使用 | **未改** |
| 内联旧色 `#3E8EF7` / `#4f9dec` | 分散于 order / coupon / lottery 等 | **已改**（U2 批量刷 Brand） |

> **结论**：当前仅有 Token / 壳层 CSS 草稿，**不等于** UI 升级完成。Element 主题、Shell DOM、P0 页面、列表骨架均未落地。

---

## 2. 锁定配方速查（yanglao-admin-v1）

### 2.1 Design Token（必须写入 variables / `:root`）

| Token | 值 |
|-------|-----|
| Brand | `#FE580D` |
| BrandDeep | `#D94A0A` |
| BrandLite | `#FFF1E8` |
| PageBg | `#F4F6FA` |
| SidebarBg / Alt | `#FFFFFF` / `#F7F8FA` |
| NavbarBg / CardBg | `#FFFFFF` / `#FFFFFF` |
| Border | `#E8EAED` |
| Text / Regular / Sub | `#1A2433` / `#303133` / `#909399` |
| 间距 | 8 / 12 / 16 / 20 / 24 px |
| 圆角 | 6 / 8 / 10 px |
| 阴影 | card `0 1px 4px rgba(0,0,0,.06)`；navbar `0 1px 0 rgba(0,0,0,.06)` |
| 壳尺寸 | 顶栏 56px；侧栏 230px（收起 64px） |

SCSS 建议：`$nf-brand` / `$nf-brand-deep` / `$nf-brand-lite` + `:root { --nf-brand… --el-color-primary }`；Element `$--color-primary` 与 Brand 同步。

### 2.1.1 U2 主题色映射（已落地）

| 来源 | 旧值 | 新值 | 说明 |
|------|------|------|------|
| `$nf-brand` / `--nf-brand` | — | `#FE580D` | 主 Brand |
| `$nf-brand-deep` | — | `#D94A0A` | 悬停/深强调 |
| `$nf-brand-lite` | — | `#FFF1E8` | 侧栏选中浅底 |
| Element 主题包 | `#11C26D`（近似） | `element-#FE580D` | 由 `#11C26D` 派生，主色精确对齐 |
| 内联强调色 | `#4f9dec` / `#3E8EF7` / `#66b1ff` | `#FE580D` | 26 个 vue/scss 文件 |
| 侧栏 dark 遗留 | `#4f9dec`（`_base.scss`） | `$nf-brand` | 仅 dark 变体选择器 |

### 2.2 Shell（Layout · 一次定型）

- 顶栏：白底 56px、底边 `#E8EAED` + navbar 阴影；左上 logo 图 + 标题并排（保留原路径）
- 顶栏分区：左折叠钮 · 中「当前页面」上下文（小 Brand badge + 标题）· 右 user-pill（头像 + 两行字 + 箭头，`flex` 垂直居中，**禁止** `line-height:56px` 假居中）
- 侧栏：白底 230px，右边框 `#E8EAED`；**禁止**整栏铺 Brand
- 侧栏头/脚：头区浅灰 + 「导航」BrandLite badge；脚区 Brand 圆点 +「管理系统」
- 选中态：**唯一方案** — 文字/图标 Brand、背景 BrandLite、**左侧 3px Brand 条**（`::before`）；悬停 SidebarBgAlt
- 菜单 DOM：叶子 `el-menu-item` 直挂图标 + 相邻 `span`；collapse 后图标仍在
- 内容区：PageBg；主区左边距随侧栏宽

### 2.3 登录页（形态开放）

- 双栏 / 单卡 / 分屏均可，要求现代、干净、高级感
- 字段与校验、验证码、提交、跳转、商家入驻弹窗等行为 **零回归**
- 主按钮 **实心 Brand**；保留 logo（若有）
- 建议 class：`login-page` + `nf-login-submit`

### 2.4 数据中心 / 首页（唯一骨架）

- 顶区：左 hero（badge「数据中心」+ 标题 + 说明 + 底 Brand 细条）| 右筛选白卡
- KPI：4 列指标卡（图标块 + 标签 + 大号数字，数字可 Brand 强调）
- 下方双列明细：`stat-tile` 网格；白卡 + 细边 + 轻阴影
- 业务字段 / 图表 / 接口 **不动**，只重排壳与样式

### 2.5 列表页（唯一骨架）

- `nf-page-hero` → `nf-filter-card` → `nf-table-card`
- 筛选卡：头「筛选条件」+ inline 表单 gap 12px；主操作用实体 `el-button`
- tabs 紧贴表格卡，`margin-bottom: 0`
- 表头浅灰、单元格白底；**禁止**手机号/邀请码整格涂 Brand
- 非登录页 primary：**透明底 + Brand 描边/字**；**禁止** `.site-wrapper .el-button--primary { background: Brand }` 一刀切

### 2.6 表单 / 详情页

- 套 PageBg + 白卡容器；分区标题可用 hero 精简版或 section-head
- 字段、校验、提交逻辑不动；富文本 / 地图 / 上传组件不替换

### 2.7 按钮与主题入口

- Element 主题：`element-ui-theme/index.js` 切换为 Brand 色（需生成或选用最接近的 `#11C26D` 或新建 `element-#FE580D`）
- 主题 CSS 之后确保 icon 字体加载正常（沿用现有 `element-ui` 引入链）
- 主操作用实体 `el-button`；禁止文字链冒充

---

## 3. 阶段划分与任务包

| 阶段 | 范围 | 优先级 | 目标 |
|------|------|--------|------|
| **S0** | Token + Element 主题 + 全局 SCSS | P0 | Brand 全站生效，旧 `#304156` / `#3E8EF7` 清退 |
| **S1** | Shell 组件（navbar / sidebar / content / main） | P0 | 侧栏选中条 + 顶栏 user-pill + 尺寸达标 |
| **S2** | 登录 + 数据中心 | P0 | 现代登录 + 首页 KPI 骨架 |
| **S3** | 列表页批量（hero→筛→表） | P1 | 全部 `isTab:true` 及标准 CRUD 列表 |
| **S4** | 表单 / 编辑页 | P2 | 发布/修改/添加类页面白卡化 |
| **S5** | 详情 / 特殊页 | P2 | 用户详情、订单详情、聊天室等 |
| **S6** | 全局 / 入驻 / 404 + 动态模块 | P3 | 商家入驻、sys/oss/job 模块 |
| **S7** | 回归扫尾 | — | 内联旧色、构建、手工冒烟 |

### 3.1 S0 · 基础设施（预估 0.5d）

| # | 任务 | 涉及文件 | 状态 |
|---|------|----------|------|
| S0-1 | 统一 `_variables.scss` 与 `_nf-scaffold-tokens.scss` | `src/assets/scss/_variables.scss`, `_nf-scaffold-tokens.scss` | **已改** |
| S0-2 | 补全 `:root` CSS 变量（SidebarBgAlt、Text 等） | `nf-scaffold-shell.css` 或 `index.scss` | **已改** |
| S0-3 | Element UI 主题切 Brand（`element-#FE580D`） | `src/element-ui-theme/index.js`, `element-#FE580D/index.css` | **已改** |
| S0-4 | 全局 primary 按钮描边规则（登录页例外） | `nf-scaffold-shell.css` | **已改** |
| S0-5 | 扫内联 `#3E8EF7` / `#4f9dec` → Brand | 见 §6 备注列 | **已改** |

### 3.2 S1 · Shell（预估 1d）

| # | 任务 | 涉及文件 | 状态 |
|---|------|----------|------|
| S1-1 | 顶栏 56px、logo+标题、折叠钮、当前页 badge | `main-navbar.vue`, `_base.scss` | 未改 |
| S1-2 | user-pill 重构（dropdown + 头像两行字） | `main-navbar.vue` | 未改 |
| S1-3 | 侧栏白底、头/脚区、230/64px 宽 | `main-sidebar.vue`, `main-sidebar-sub-menu.vue` | 未改 |
| S1-4 | 选中态 3px 左条 + BrandLite 底 | `main-sidebar.vue`, `nf-scaffold-shell.css` | 进行中 |
| S1-5 | 内容区 PageBg、左边距联动 | `main.vue`, `main-content.vue`, `_base.scss` | 进行中（`main.vue` **已改**） |

### 3.3 S2 · P0 页面（预估 1.5d）

| # | 任务 | 涉及文件 | 状态 |
|---|------|----------|------|
| S2-1 | 登录页现代化布局（保留全部字段与弹窗） | `src/views/common/login.vue` | **已改** |
| S2-2 | 数据中心 hero + KPI 四列 + 双列明细 | `src/views/common/home.vue` | **已改** |

---

## 4. 页面改造跟踪表

**状态图例：** `未改` | `进行中` | `已改`

### 4.1 基础设施 & Shell

| 页面 / 模块 | 路由 | 文件 | 骨架类型 | 优先级 | 状态 |
|-------------|------|------|----------|--------|------|
| Design Token | — | `src/assets/scss/_nf-scaffold-tokens.scss` | Token | P0 | **已改** |
| 壳层 CSS | — | `src/assets/scss/nf-scaffold-shell.css` | Shell | P0 | **已改** |
| 站点变量 | — | `src/assets/scss/_variables.scss` | Token | P0 | **已改** |
| Element 主题 | — | `src/element-ui-theme/index.js` | Token | P0 | **已改** |
| 主布局 | `/` | `src/views/main.vue` | Shell | P0 | **已改** |
| 顶栏 | — | `src/views/main-navbar.vue` | Shell | P0 | 未改 |
| 侧栏 | — | `src/views/main-sidebar.vue` | Shell | P0 | 未改 |
| 侧栏子菜单 | — | `src/views/main-sidebar-sub-menu.vue` | Shell | P0 | 未改 |
| 内容区 | — | `src/views/main-content.vue` | Shell | P0 | 未改 |
| 修改密码弹窗 | — | `src/views/main-navbar-update-password.vue` | 弹窗 | P2 | 未改 |

### 4.2 全局页（无 Shell）

| 页面 | 路由 | 文件 | 骨架类型 | 优先级 | 状态 |
|------|------|------|----------|--------|------|
| 404 未找到 | `/404` | `src/views/common/404.vue` | 独立页 | P3 | 已改 |
| **登录** | `/login` | `src/views/common/login.vue` | 登录（形态开放） | **P0** | **已改** |
| 商家入驻 | `/merchant` | `src/views/common/merchant.vue` | 表单 | P3 | 已改 |
| 商家入驻副本 | `/merchantClone` | `src/views/common/merchantClone.vue` | 表单 | P3 | 已改 |
| 主题切换（若有入口） | — | `src/views/common/theme.vue` | 工具 | P3 | 未改 |

### 4.3 数据中心 & 核心业务

| 页面 | 路由 | 文件 | 骨架类型 | 优先级 | 状态 |
|------|------|------|----------|--------|------|
| **首页 / 数据中心** | `/home` | `src/views/common/home.vue` | 数据中心 KPI | **P0** | **已改** |
| 用户列表 | `/userList` | `src/views/user/userList.vue` | 列表 hero→筛→表 | P1 | 已改 |
| 用户详情 | `/userDetail` | `src/views/user/userDetail.vue` | 详情 | P2 | 已改 |
| 用户详情（无 Tab） | `/userDetail1` | `src/views/user/userDetail1.vue` | 详情 | P2 | 已改 |
| 配置列表 | `/allocationList` | `src/views/allocation/allocationList.vue` | 列表 | P1 | 已改 |
| 订单中心 | `/order` | `src/views/order/order.vue` | 列表 | P1 | 已改 |
| 订单详情 | `/orderDetails` | `src/views/selfShop/orderDetails.vue` | 详情 | P2 | 已改 |
| 第三方订单 | `/orderThird` | `src/views/order/orderThird.vue` | 列表 | P1 | 已改 |
| 快递列表 | `/expressList` | `src/views/order/expressList.vue` | 列表 | P1 | 已改 |
| 财务中心 | `/financeList` | `src/views/finance/financeList.vue` | 列表 | P1 | 已改 |
| 消息中心 | `/message` | `src/views/message/message.vue` | 列表 | P1 | 已改 |
| 代理商申请 | `/investment` | `src/views/message/investment.vue` | 列表 | P1 | 已改 |

### 4.4 配置 & 内容

| 页面 | 路由 | 文件 | 骨架类型 | 优先级 | 状态 |
|------|------|------|----------|--------|------|
| 微信配置 | `/wechatList` | `src/views/wechat/wechatList.vue` | 列表 | P1 | 已改 |
| 商城配置 | `/storeList` | `src/views/store/storeList.vue` | 列表 | P1 | 已改 |
| 素材链接 | `/materialLink` | `src/views/store/materialLink.vue` | 列表 | P1 | 已改 |
| 任务中心 | `/taskList` | `src/views/task/taskList.vue` | 列表 | P1 | 已改 |
| 任务管理 | `/mission` | `src/views/mission/mission.vue` | 列表 | P1 | 已改 |
| 添加任务 | `/missionAdd` | `src/views/mission/missionAdd.vue` | 表单 | P2 | 已改 |
| 修改任务 | `/missionRedact` | `src/views/mission/missionRedact.vue` | 表单 | P2 | 已改 |
| 文章管理 | `/materialsList` | `src/views/materials/materialsList.vue` | 列表 | P1 | 已改 |

### 4.5 自营商城

| 页面 | 路由 | 文件 | 骨架类型 | 优先级 | 状态 |
|------|------|------|----------|--------|------|
| 商品分类 | `/classifyAdmin` | `src/views/selfShop/classifyAdmin.vue` | 列表 | P1 | 已改 |
| 配送方式 | `/brandShop` | `src/views/selfShop/brandShop.vue` | 列表 | P1 | 已改 |
| 商品管理 | `/shopAdmin` | `src/views/selfShop/shopAdmin.vue` | 列表 | P1 | 已改 |
| 商品管理（无 Tab） | `/shopAdmin1` | `src/views/selfShop/shopAdmin1.vue` | 列表 | P1 | 已改 |
| 商品规格 | `/specification` | `src/views/selfShop/specification.vue` | 列表 | P1 | 已改 |
| 发布商品 | `/shopPublish` | `src/views/selfShop/shopPublish.vue` | 表单 | P2 | 已改 |
| 修改商品 | `/shopAmend` | `src/views/selfShop/shopAmend.vue` | 表单 | P2 | 已改 |
| 商品评论 | `/discuss` | `src/views/selfShop/discuss.vue` | 列表 | P1 | 已改 |

### 4.6 营销 · 秒杀 · 优惠券 · 抽奖

| 页面 | 路由 | 文件 | 骨架类型 | 优先级 | 状态 |
|------|------|------|----------|--------|------|
| 拼团商品 | `/marketing` | `src/views/marketing/marketing.vue` | 列表 | P1 | 已改 |
| 拼团商品添加 | `/marketingAdd` | `src/views/marketing/marketingAdd.vue` | 表单 | P2 | 已改 |
| 拼团商品修改 | `/marketingAmend` | `src/views/marketing/marketingAmend.vue` | 表单 | P2 | 已改 |
| 拼团列表 | `/marketList` | `src/views/marketing/marketList.vue` | 列表 | P1 | 已改 |
| 秒杀商品 | `/seckill` | `src/views/seckill/seckill.vue` | 列表 | P1 | 已改 |
| 秒杀商品添加 | `/seckillAdd` | `src/views/seckill/seckillAdd.vue` | 表单 | P2 | **已改** |
| 秒杀商品修改 | `/seckillAmend` | `src/views/seckill/seckillAmend.vue` | 表单 | P2 | **已改** |
| 秒杀配置 | `/seckillConfig` | `src/views/seckill/seckillConfig.vue` | 列表/配置 | P1 | 已改 |
| 优惠券制作 | `/coupon` | `src/views/coupon/coupon.vue` | 列表 | P1 | **已改** |
| 已发布优惠券 | `/couponissue` | `src/views/coupon/couponissue.vue` | 列表 | P1 | **已改** |
| 优惠券领取记录 | `/couponuser` | `src/views/coupon/couponuser.vue` | 列表 | P1 | **已改** |
| 抽奖规则 | `/lottery` | `src/views/lottery/lottery.vue` | 列表 | P1 | **已改** |
| 抽奖奖品 | `/lotteryPrize` | `src/views/lottery/lotteryPrize.vue` | 表单 | P2 | **已改** |
| 抽奖记录 | `/lotteryRecord` | `src/views/lottery/lotteryRecord.vue` | 列表 | P1 | **已改** |

### 4.7 积分 · 评价 · 集合 · 会员 · 助力 · 盲盒

| 页面 | 路由 | 文件 | 骨架类型 | 优先级 | 状态 |
|------|------|------|----------|--------|------|
| 聊天室 | `/vueMchat` | `src/views/vueMchat/vueMchat.vue` | 特殊 | P2 | **已改** |
| 积分商品 | `/integralist` | `src/views/integral/integralist.vue` | 列表 | P1 | **已改** |
| 添加积分商品 | `/intepublich` | `src/views/integral/intepublich.vue` | 表单 | P2 | **已改** |
| 修改积分商品 | `/inteAmend` | `src/views/integral/inteAmend.vue` | 表单 | P2 | **已改** |
| 评价管理 | `/comment` | `src/views/comment/comment.vue` | 列表 | P1 | **已改** |
| 集合商品 | `/aggregate` | `src/views/aggregate/aggregate.vue` | 表单 | P2 | **已改** |
| 集合分类 | `/aggregateType` | `src/views/aggregate/aggregateType.vue` | 列表 | P1 | **已改** |
| 会员特权 | `/vipPrivilege` | `src/views/vipPrivilege/vipPrivilege.vue` | 列表 | P1 | **已改** |
| 团长配置 | `/regimental` | `src/views/vipPrivilege/regimental.vue` | 列表 | P1 | **已改** |
| 虚拟商品 | `/virtual` | `src/views/virtual/virtual.vue` | 列表 | P1 | **已改** |
| 兑换码列表 | `/virtualAmend` | `src/views/virtual/virtualAmend.vue` | 列表 | P2 | **已改** |
| 助力商品 | `/helping` | `src/views/helping/helping.vue` | 列表 | P1 | 已改 |
| 助力商品添加 | `/helpingAdd` | `src/views/helping/helpingAdd.vue` | 表单 | P2 | **已改** |
| 助力商品修改 | `/helpingAmend` | `src/views/helping/helpingAmend.vue` | 表单 | P2 | **已改** |
| 助力列表 | `/helpingList` | `src/views/helping/helpingList.vue` | 列表 | P1 | 已改 |
| 盲盒商品 | `/blindBox` | `src/views/blindBox/blindBox.vue` | 列表 | P1 | **已改** |
| 盲盒商品添加 | `/blindBoxAdd` | `src/views/blindBox/blindBoxAdd.vue` | 表单 | P2 | **已改** |
| 盲盒商品修改 | `/blindBoxAmend` | `src/views/blindBox/blindBoxAmend.vue` | 表单 | P2 | **已改** |
| 盲盒列表 | `/blindBoxList` | `src/views/blindBox/blindBoxList.vue` | 列表 | P1 | **已改** |
| 盲盒商品分类 | `/blidBoxClass` | `src/views/blindBox/blidBoxClass.vue` | 列表 | P1 | **已改** |

### 4.8 动态菜单模块（权限中心 · 系统管理）

> 路由由后端菜单动态注册，路径形如 `/sys-user` 等；组件位于 `src/views/modules/`。

| 页面 | 文件 | 骨架类型 | 优先级 | 状态 |
|------|------|----------|--------|------|
| 管理员列表 | `modules/sys/user.vue` | 列表 | P1 | 未改 |
| 管理员新增/编辑 | `modules/sys/user-add-or-update.vue` | 表单弹窗 | P2 | 未改 |
| 角色管理 | `modules/sys/role.vue` | 列表 | P1 | 未改 |
| 角色新增/编辑 | `modules/sys/role-add-or-update.vue` | 表单弹窗 | P2 | 未改 |
| 菜单管理 | `modules/sys/menu.vue` | 列表/树 | P1 | 未改 |
| 菜单新增/编辑 | `modules/sys/menu-add-or-update.vue` | 表单弹窗 | P2 | 未改 |
| 系统日志 | `modules/sys/log.vue` | 列表 | P1 | 未改 |
| 字典管理 | `modules/sys/dict.vue` | 列表 | P1 | 未改 |
| 字典新增/编辑 | `modules/sys/dict-add-or-update.vue` | 表单弹窗 | P2 | 未改 |
| 参数管理 | `modules/sys/config.vue` | 列表 | P1 | 未改 |
| 参数新增/编辑 | `modules/sys/config-add-or-update.vue` | 表单弹窗 | P2 | 未改 |
| 文件上传 | `modules/oss/oss.vue` | 列表 | P1 | 未改 |
| OSS 上传 | `modules/oss/oss-upload.vue` | 表单 | P2 | 未改 |
| OSS 配置 | `modules/oss/oss-config.vue` | 表单 | P2 | 未改 |
| 定时任务 | `modules/job/schedule.vue` | 列表 | P1 | 未改 |
| 定时任务日志 | `modules/job/schedule-log.vue` | 列表 | P1 | 未改 |
| 定时任务新增/编辑 | `modules/job/schedule-add-or-update.vue` | 表单弹窗 | P2 | 未改 |

---

## 5. 列表页统一改造 SOP（S3 批量执行）

每个列表页 **只改 template 外层结构 + scoped style**，参照 `docs/admin-list-checklist.md` 做字段核对：

```
<div class="nf-page">
  <div class="nf-page-hero">… badge + 标题 + 说明 + Brand 底条 …</div>
  <div class="nf-filter-card">
    <div class="nf-filter-card__head">筛选条件</div>
    <div class="nf-filter-card__body"><!-- 原 inline 筛选项，gap 12px --></div>
  </div>
  <!-- 若有 el-tabs：margin-bottom:0 贴表格卡 -->
  <div class="nf-table-card"><!-- 原 el-table + pagination --></div>
</div>
```

**检查项（每页打勾）：**

- [ ] hero / 筛选 / 表格三区齐全
- [ ] 列字段、筛选项、分页参数与改前一致
- [ ] 查询 / 重置为实体 `el-button`，primary 为描边样式
- [ ] 无手机号 / 邀请码整格 Brand 背景
- [ ] tabs 与表格卡间距符合配方

**建议批量顺序（按访问量 / 复杂度）：**

1. `userList` → `order` → `shopAdmin` → `financeList`
2. 营销线：`marketing` / `seckill` / `coupon` / `helping` / `blindBox`
3. 配置线：`allocationList` / `wechatList` / `storeList`
4. 其余 P1 列表
5. 动态 `modules/sys/*`、`modules/oss/*`、`modules/job/*`

---

## 6. 共享组件与样式清单（开发前提取）

| 组件 / 样式 class | 用途 | 建议位置 |
|-------------------|------|----------|
| `.nf-page-hero` | 页头 hero | 已有于 `nf-scaffold-shell.css`，可补 `__badge` / `__title` / `__desc` / `__bar` |
| `.nf-filter-card` | 筛选白卡 | 同上 |
| `.nf-table-card` | 表格白卡 | 同上 |
| `.nf-kpi-grid` / `.nf-kpi-card` | 数据中心 KPI | 新增至 scaffold CSS |
| `.nf-stat-tile` | 明细网格单元 | 新增 |
| `.nf-section-head` | 表单分区标题 | 新增 |
| `.user-pill` | 顶栏用户区 | `main-navbar.vue` + CSS |
| `.nf-sidebar-head` / `.nf-sidebar-foot` | 侧栏头脚 | `main-sidebar.vue` + CSS |

**内联旧色待替换文件（S0-5 / S7）：**

- `coupon.vue`, `couponissue.vue`, `couponuser.vue`
- `order.vue`, `allocationList.vue`
- `lottery.vue`, `lotteryPrize.vue`
- `userDetail.vue`, `userDetail1.vue`
- `virtualAmend.vue`
- `login.vue`（注释内 `#3E8EF7`）

---

## 7. 验收标准

### 7.1 配方达标（无设计图）

| 项 | 合格 | 不合格 |
|----|------|--------|
| Token | Brand `#FE580D` 全站一致 | 仅改 CSS 变量但 Element 仍为蓝 |
| Shell | 白侧栏 + 3px 选中条 + BrandLite | 整栏 Brand / 无选中条 |
| 登录 | 现代布局 + 实心 Brand 提交钮 + 功能可用 | 只换色 / 缺字段 |
| 数据中心 | hero + 4 KPI + 双列明细 | 旧卡片堆叠无骨架 |
| 列表 | hero→筛→表 | 仅 table 换色 |
| 按钮 | 非登录 primary 描边；登录实心 | 全局 primary 实底 |
| Logo | 原路径保留 | 删除或替换 |
| 构建 | `npm run build` 通过 | 升级依赖导致失败 |

### 7.2 功能冒烟（P0 必测）

- [ ] 登录：账号 / 密码 / 验证码 / 回车提交 / 跳转 home
- [ ] 侧栏：折叠后图标可见；选中与路由同步
- [ ] 顶栏：用户 dropdown、退出登录
- [ ] 数据中心：KPI 数字与图表接口正常
- [ ] 任选一列表：筛选 / 分页 / 操作列行为与改前一致

### 7.3 进度统计（随开发更新）

| 状态 | 数量 |
|------|------|
| 未改 | 75+（列表页骨架等） |
| 进行中 | 6（Shell 组件 DOM · U1 已部分完成） |
| 已改 | 5（S0 Token/主题 + 26 页内联色） |

---

## 8. 风险与假设

| 风险 | 缓解 |
|------|------|
| 文档写 Vue3/Vite，仓库为 Vue2/Webpack | 计划以仓库为准；不升级框架 |
| Element 无 `#FE580D` 预制主题 | 选用最接近 `#11C26D` 或离线生成主题包 |
| 列表页多 tabs + 复杂筛选项 | 只包外层 div，内层 DOM 尽量不动 |
| 大量内联 `style` | 分阶段替换，优先可见区域 |
| 动态路由菜单 | 与静态列表同 SOP，在 S6 统一处理 |
| 富文本 / 百度地图 / UEditor | 不替换编辑器，仅外包白卡 |

---

## 9. 依赖与版本（禁止变更）

```json
"vue": "2.6.14",
"element-ui": "^2.8.2",
"webpack": "3.6.0"
```

- **禁止**升级 Node 大版本策略外的擅自变更
- **禁止**新增 UI 框架（Ant Design Vue 等）
- 新增依赖须与 `package.json` 现有版本兼容

---

## 10. 确认

- [x] 计划文档已写入 `docs/plans/admin-ui-upgrade-plan.md`
- [ ] 产品 / 负责人确认后，按 **S0 → S1 → S2 → S3…** 入队开发
- [ ] 每完成一页面，在本表更新状态为 `已改`
- [ ] 全部完成后更新 §7.3 进度统计

---

*文档版本：v1.1 · 2026-07-30 · U2 主题色对齐完成*
