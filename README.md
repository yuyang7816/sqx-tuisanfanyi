<div align="center">

# **省钱兄JAVA推三返一商城全套开源系统（JAVA+Uni-app+Vue2）**

**服务端 · 管理端 · 用户端**

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
[![JDK](https://img.shields.io/badge/JDK-1.8-orange.svg)](docs/服务端-运行教程.md)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.2.4-6DB33F.svg)](docs/服务端-运行教程.md)
[![Vue](https://img.shields.io/badge/Vue-2.6-42b883.svg)](docs/管理端-运行教程.md)
[![uni-app](https://img.shields.io/badge/uni--app-用户端-2b9939.svg)](docs/用户端-运行教程.md)

八年沉淀，分批次开源由 AI 辅助开发的系统源码。  
开源为生态，服务才是根基。欢迎各位开发者一同交流。

</div>

---
⭐ 如果觉得项目不错，请点击右上角 Star 收藏支持！您的 Star 是我们持续开源迭代的最大动力！

## **1. 项目简介**

**省钱兄推三返一商城全套开源系统**是一套自营电商 + 裂变营销系统，采用前后端分离架构，服务端、管理端、用户端全套代码开源。

核心玩法：**用户购买参与活动的商品并确认收货后，可发起推广；成功邀请满 N 人（默认 3）购买同款并确认收货，系统向发起人返还一次「商品基础价」到钱包。每个活动单只返一次，退款可作废进度并追回已发返现。**

服务端基于 **Spring Boot 2.2.4**（**Java 8**）构建，负责接口、数据库，以及支付、短信、对象存储等外部能力。  
管理端基于 **Vue 2 + Element UI** 开发，供运营人员在电脑浏览器中使用。  
用户端基于 **uni-app** 开发，覆盖手机网页和微信小程序。

本仓库为服务端、管理端、用户端全套源码。


- **官方网站开源计划**：[https://www.xiansqx.com](https://www.xiansqx.com)
- **开源计划**：[https://opensource.xiansqx.cn](https://opensource.xiansqx.cn)
- **官方文档**：[功能说明与运行教程](docs/服务端-运行教程.md)
- **Gitee 仓库**：[https://gitee.com/maxiaodong1996/sqx-tuisanfanyi.git](https://gitee.com/maxiaodong1996/sqx-tuisanfanyi.git)
- **GitHub 仓库**：[https://github.com/yuyang7816/sqx-tuisanfanyi.git](https://github.com/yuyang7816/sqx-tuisanfanyi.git)

## **2. 开源说明**

> **【省钱兄科技｜开源计划启动】**
>
> 八年沉淀，我们将分批次开源全套由 AI 辅助开发的系统源码。  
> 本项目采用 **Apache 2.0** 许可协议，源码供学习、技术研究、商业使用、二次开发与参考使用。  
> **开源为生态，服务才是根基；** 欢迎各位开发者一同交流。

## **3. 快速开始**

建议顺序：**先服务端，再管理端，最后用户端。** 管理端和用户端都要等服务端已经启动，才能登录和加载数据。

### **3.1 服务端**

安装 JDK 8、Maven、MySQL 5.7/8.0、Redis。新建数据库 `tsfy`，导入 [`db/tsfy.sql`](db/tsfy.sql)（**仅表结构，无业务数据**），再启动服务端。  
详细步骤见 [服务端运行教程](docs/服务端-运行教程.md)。

### **3.2 管理端**

安装 Node.js 18（不要用 19+），在 `admin` 里执行安装并启动。  
详细步骤见 [管理端运行教程](docs/管理端-运行教程.md)。

### **3.3 用户端**

用 HBuilderX 打开 `user`，运行到浏览器。  
详细步骤见 [用户端运行教程](docs/用户端-运行教程.md)。

开源包里的 SQL **不含演示账号和菜单数据**。首次使用需自行插入管理员，并维护 `sys_menu` / 角色关联，否则管理端登录后左侧菜单为空。短信、微信、支付宝、OSS 等密钥已从开源包中去掉，对应功能需要自行申请。申请入口写在 [用户端功能说明](docs/用户端-功能说明.md) 末尾。

## **4. 文档**

| 想做的事 | 打开哪一份 |
|---|---|
| 把服务端跑起来 | [服务端运行教程](docs/服务端-运行教程.md) |
| 看服务端能做什么 | [服务端功能说明](docs/服务端-功能说明.md) |
| 把管理端跑起来 | [管理端运行教程](docs/管理端-运行教程.md) |
| 看管理端能做什么 | [管理端功能说明](docs/管理端-功能说明.md) |
| 把用户端跑起来 | [用户端运行教程](docs/用户端-运行教程.md) |
| 看用户端能做什么 | [用户端功能说明](docs/用户端-功能说明.md) |

## **5. 目录结构**

仓库根目录只放三端代码、数据库脚本、说明和协议。编译出来的 `target`、`dist`、`unpackage`、`node_modules` 是运行时生成的，不需要改。

### **5.1 仓库根目录**

| 路径 | 是什么 |
|---|---|
| `server` | **服务端**。接口、支付、短信、推三返一业务都在这里 |
| `admin` | **管理端**。运营人员在电脑浏览器里打开的后台 |
| `user` | **用户端**。买家用的手机应用，也能在电脑浏览器里看 |
| `db` | 数据库脚本。`tsfy.sql` 为仅结构导出 |
| `docs` | 三端的功能说明和运行教程 |
| `LICENSE` | Apache License 2.0 全文 |

### **5.2 服务端 `server`**

| 路径 | 是什么 |
|---|---|
| `src/main/java/com/maxd/SpringDataJpaExampleApplication.java` | 启动入口。成功时打印「推三返一启动成功」 |
| `src/main/java/com/maxd/modules/tsfy` | **推三返一**核心：配置、活动单、邀请、返现、定时任务 |
| `src/main/java/com/maxd/controller` | 商品、订单、购物车、优惠券、支付、用户、统计等接口 |
| `src/main/java/com/maxd/service` | 业务实现 |
| `src/main/resources/application.yml` | 端口 `8316`、路径 `/sqx_fast`、Redis、环境切换 |
| `src/main/resources/application-dev.yml` | 开发库连接（库名 `tsfy`） |
| `src/main/resources/application-prod.yml` | 生产库连接 |

### **5.3 管理端 `admin`**

| 路径 | 是什么 |
|---|---|
| `src/views/tsfy` | 推三返一配置、活动单、邀请明细、返现流水 |
| `src/views/selfShop` | 商品分类、规格、发布、修改、评论 |
| `src/views/order` | 订单中心、快递 |
| `src/views/coupon` | 优惠券制作、发布、领取记录 |
| `src/views/user` | 用户列表、详情 |
| `src/views/finance` | 财务中心 |
| `src/views/store` | 商城配置、素材 |
| `src/views/common` | 登录、首页（含推三返一看板） |
| `src/router` | 页面路由 |
| `config/api.js` | 开发 / 生产服务端地址（唯一维护入口） |
| `config/index.js` | 开发端口 `8009`、代理 |

### **5.4 用户端 `user`**

| 路径 | 是什么 |
|---|---|
| `pages` | 底部四个主入口：首页、分类、购物车、我的 |
| `zysc/index` | 商品列表、详情、搜索、活动 |
| `zysc/member` | 订单、地址、支付、优惠券等会员相关页 |
| `package/pages/tsfy` | **推三返一**收益与活动单页 |
| `components/order-promotion-qrcode.vue` | 推广二维码 / 小程序码 |
| `common/config.js` | 接口地址 |
| `pages.json` | 有哪些页面、底部导航怎么排 |
| `manifest.json` | 应用名称「推三返一」、微信小程序 AppId 等 |

## **6. 核心特性与技术栈**

### **6.1 核心特性**

· **自营商城**：分类、商品、购物车、下单、物流、评价  
· **推三返一裂变**：参与商品可发起推广，满 N 人签收返一次商品基础价  
· **优惠券、钱包、提现**  
· **微信 / 支付宝支付**  
· **后台可配开关、达标人数、延迟到账、退款追回**  
· **管理端看板、活动单、邀请明细、返现流水**  
· **服务端统一处理登录、订单和支付结果**

每项怎么用，见 [用户端功能说明](docs/用户端-功能说明.md)、[管理端功能说明](docs/管理端-功能说明.md)、[服务端功能说明](docs/服务端-功能说明.md)。

版本以仓库里的配置文件为准。没写死版本号的，按运行教程安装对应大版本即可。

### **6.2 服务端**

| 类别 | 技术 | 版本 | 用来做什么 |
|---|---|---|---|
| 语言 | **Java** | **1.8** | 整个服务端。不能换成 11 或 17 |
| 框架 | **Spring Boot** | **2.2.4** | 提供网页接口，端口 `8316`，路径 `/sqx_fast` |
| 构建 | **Maven** | 3.6 及以上 | 下载依赖、编译、启动 |
| 数据库 | **MySQL** | 5.7 / 8.0 | 业务数据。库名 `tsfy`，脚本是 `db/tsfy.sql` |
| 数据库访问 | **Spring Data JPA** | 随 Boot | 读写表；`ddl-auto: update` |
| 连接池 | **HikariCP** | 随 Boot | 管理数据库连接 |
| 缓存 | **Redis** | 5.0 及以上 | 当前配置为开启，需先启动 |
| 接口文档 | **Swagger**（springfox） | 2.8.0 | 浏览器打开 `swagger-ui.html` |
| JSON | **Fastjson** | 随项目 | 接口数据格式 |
| 登录验证码 | **Kaptcha** | 0.0.9 | 管理端登录页上的图片验证码 |
| 对象存储 | **阿里云 OSS SDK** | 3.4.0 | 可选。未配 OSS 时走本地磁盘 |
| 支付 | 微信支付 SDK、支付宝 SDK | 随项目 | 下单、退款。密钥要自己申请 |
| 短信 | 阿里云 / 腾讯云短信 | 随项目 | 验证码。密钥要自己申请 |

### **6.3 管理端**

| 类别 | 技术 | 版本 | 用来做什么 |
|---|---|---|---|
| 运行环境 | **Node.js** | **18**（`<19`） | 安装依赖、启动开发网站 |
| 页面框架 | **Vue** | 2.6.14 | 后台每一个页面 |
| 构建 | **Webpack** | 3.6 | 开发时热更新，默认端口 `8009` |
| 界面组件 | **Element UI** | 2.8 | 表格、表单、弹窗、菜单 |
| 页面跳转 | **Vue Router** | 3.0 | 登录页、首页和各业务页的地址 |
| 状态 | **Vuex** | 3.0 | 记住是否已登录等 |
| 请求 | **Axios** | 0.17 | 把操作发给服务端 |
| 打包 | **Gulp** | 4 | 生产构建 |

### **6.4 用户端**

| 类别 | 技术 | 版本 | 用来做什么 |
|---|---|---|---|
| 框架 | **uni-app** | 用 HBuilderX 打开 | 同一套页面可运行到浏览器、微信小程序 |
| 开发工具 | **HBuilderX** | 正式版 | 编译并运行到 Chrome 或微信开发者工具 |
| 浏览器预览 | H5 | 以控制台为准 | 电脑上看用户端 |
| 微信小程序 | 微信开发者工具 | 可选 | 要自己的小程序 AppId 才能真机预览 |

## **7. 开源协议**

<div align="center">

本仓库使用 **Apache License 2.0**

全文见 [LICENSE](LICENSE)

</div>

## **8. 社区与支持**

运行、二次开发或商务合作，可以扫码联系 **省钱兄科技**。

使用过程中如果接口起不来、页面打不开，先按本文 **3. 快速开始** 和 `docs` 里的运行教程排查。地图、短信、微信、支付宝等密钥需要自行申请，申请入口在 [用户端功能说明](docs/用户端-功能说明.md) 末尾。仍解决不了时，再扫下面的码说明你的环境和报错。

当前项目正在测试中，如遇到 BUG，可自行修复或者留言反馈，我们将第一时间进行版本迭代。  
欢迎一起交流学习。开源是把源码开放出来，具体落地、定制和长期维护仍由服务来承接。

<div align="center">

<img src="docs/images/community-qr.jpg" alt="省钱兄科技二维码" width="220" />

**省钱兄科技**

</div>
