# 智能仓库管理系统

基于 Spring Boot 3 + Vue 3 + ECharts 5 的前后端分离智能仓库管理系统。

## 技术栈

| 层 | 技术 |
|---|---|
| 后端 | Spring Boot 3.2 + MyBatis-Plus + Spring Security + JWT |
| 前端 | Vue 3 + Element Plus + ECharts 5 + Vite |
| 数据库 | MySQL 8 + Redis |

## 功能模块

- 数据大屏：ECharts 出入库趋势图 + 库存 TOP10 + 统计卡片
- 货物管理：货物信息 CRUD + 分类管理
- 库存管理：实时库存 + 低/高库存预警
- 入库管理：申请 → 审批 → 入库 完整流程
- 出库管理：申请 → 审批 → 出库 完整流程
- 盘点管理：创建盘点快照 → 录入实际数量 → 提交更新库存
- 补货管理：申请 → 审批 → 自动入库
- 用户管理：多角色（管理员/员工/财务）
- 操作日志：全操作可审计

## 快速启动

### 1. 初始化数据库
```sql
mysql -u root -p < database/schema.sql
```

### 2. 启动后端
```bash
cd backend
# 配置 application.yml 中的数据库连接
mvn spring-boot:run
```

### 3. 启动前端
```bash
cd frontend
npm install
npm run dev
```

访问：http://localhost:5174

默认账号：admin / admin123

## 响应式支持

- PC：完整侧边栏布局
- 平板：侧边栏自动折叠为图标模式
- 手机：侧边栏收起为抽屉弹出
