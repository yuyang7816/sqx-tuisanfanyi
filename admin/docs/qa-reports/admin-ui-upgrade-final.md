# 管理端 UI 升级 · 最终质检（admin）

> 完整报告见：  
> - `cursor-automation/projects/nongchanpin-admin/qa-reports/主题-管理端ui升级-主题色-52c460-qa-final.md`  
> - `cursor-automation/projects/nongchanpin-admin/qa-reports/主题-管理端ui升级-主题色-52c460-qa-final.json`

## 结论

**整体：有风险** · P0=0 · P1=4 · P2=5

主链路（Token / Shell / 登录 / 数据中心 / 63 个静态业务页）已按 Brand `#FE580D` 落地，`npm run build` 通过。无登录/Shel/图标/按钮/Logo 类 P0 回归。

剩余缺口：**动态菜单模块 16 页**（`src/views/modules/**`）、`recharge.vue`、`theme.vue` 及计划文档进度滞后。

## 构建验收

```text
npm run build  →  exit 0 · Build complete（约 40s）
```

## 待办（摘要）

- [ ] [P1] admin - 改造 `modules/sys|oss|job` 共 16 页
- [ ] [P1] admin - 改造 `recharge.vue`
- [ ] [P1] admin - 处理 `theme.vue` dark 侧栏冲突
- [ ] [P1] admin - 同步 `docs/plans/admin-ui-upgrade-plan.md`
- [ ] [P2] admin - 手工冒烟 §7.2（登录/折叠/userList/financeList）

## 发布建议

**可发布主业务路径**；管理员进入「系统管理/权限中心」前建议先完成 S6 模块壳层改造，或接受短期视觉不一致。
