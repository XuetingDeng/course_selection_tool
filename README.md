# 高校选课管理系统 - 学生选课基础处理工具

这是一个 Spring Boot 3.x 小项目，实现选课记录 CSV 批量导入、去重、排序、分类、检索和页面展示。

## 运行方式

项目使用 Maven 管理依赖：

```bash
mvn spring-boot:run
```

启动后访问：

```text
http://localhost:8080
```

当前环境没有安装 `mvn`，所以我已完成代码和结构，但没有在本机跑起 Spring Boot 服务。

## 核心接口

- `GET /api/enrollments`：查看全部选课记录
- `POST /api/enrollments/import`：导入 CSV 文本
- `POST /api/enrollments/search`：按学生ID、课程ID、课程名称、课程类型检索

CSV 示例：

```text
S000001,C000001,Java程序设计,专业课
S000002,C000003,计算机网络,公共课
```

## 作业说明

完整作业答案、AI 提示词、SQL、数据模型、ER 图、并发风险和索引设计见：

- `docs/answer.md`
