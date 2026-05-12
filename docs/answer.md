# 高校选课管理系统作业答案

## 一、Java 基础处理工具

核心实现位于：

- `src/main/java/com/example/courseselection/entity/EnrollRecord.java`
- `src/main/java/com/example/courseselection/service/EnrollService.java`

基础处理方法为 `EnrollService#processBasicRecords`，规则如下：

1. 使用 `学生ID + 课程ID` 作为唯一键去重，课程名称不同也视为重复。
2. 按学生 ID 升序排序，学生 ID 相同时按课程 ID 升序排序。
3. 返回处理后的列表，并逐行打印：`学生ID：XXX，课程ID：XXX，课程名称：XXX`。

## 二、SQL 编程题目

SQL 文件位于 `sql/enrollment_queries.sql`。

题目1：

```sql
SELECT
    c.course_id,
    c.course_name,
    COUNT(e.student_id) AS enroll_count
FROM courses c
LEFT JOIN enrollments e ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
ORDER BY enroll_count DESC;
```

题目2：

```sql
SELECT
    c.course_id,
    c.course_name,
    COUNT(e.student_id) AS enroll_count
FROM courses c
JOIN enrollments e ON c.course_id = e.course_id
WHERE c.course_type = '专业课'
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.student_id) > 50
ORDER BY enroll_count ASC;
```

## 三、AI 编程工具及完整提示词

所用 AI 编程工具名称：ChatGPT / Codex。

给 AI 的完整提示词：

```text
请使用 SpringBoot 3.x 完成一个“高校选课管理系统 - 学生选课基础处理工具”的功能升级项目，要求使用 Java 17，严格遵循 Controller → Service → 实体层架构，禁止把业务逻辑写在 Controller 中。

后端功能要求：
1. 实现学生选课记录处理，字段包括 studentId、courseId、courseName、courseType。
2. 在基础功能中，对选课记录按“学生ID + 课程ID”去重，完全一致视为重复记录并移除，课程名称不同也仍然视为重复。
3. 去重后按学生 ID 升序排序，学生 ID 相同时按课程 ID 升序排序。
4. 返回处理后的列表，同时逐行打印格式化信息：学生ID：XXX，课程ID：XXX，课程名称：XXX。
5. 增加选课分类功能，按课程类型“公共课、专业课、选修课”分类存储，支持 CSV 中手动标注课程类型；如果未标注，则按课程名称或课程ID进行简单自动识别。
6. 增加选课检索功能，支持按学生ID、课程ID、课程名称、课程类型四种关键词检索；检索不到时返回“无匹配选课记录”。
7. 性能要求：1000条以上记录检索/排序响应≤1秒，支持单次≥500条批量导入。可以使用内存 Map 做去重存储，排序时使用 Comparator。

页面设计要求：
1. 设计一个简单前端页面，不引入复杂前端框架，可使用 HTML + CSS + JavaScript。
2. 页面包含 CSV 批量导入文本框，用户每行输入一条 CSV 数据，格式为：S000001,C000001,Java程序设计,专业课。
3. 点击导入按钮后提交到 SpringBoot 后端，经去重、排序、分类处理后回显。
4. 页面加载时展示后端写死的样例选课数据。
5. 页面支持按学生ID、课程ID、课程名称、课程类型检索并展示结果。

请生成完整代码，包括 pom.xml、启动类、Controller、Service、实体类、DTO、前端页面 index.html，并附带 SQL 题目答案、核心数据架构分析、并发风险方案、索引设计和 ER 图。
```

## 四、代码来源标注与修改说明

AI 生成部分：

- `pom.xml`
- `CourseSelectionToolApplication.java`
- `EnrollRecord.java`
- `ImportRequest.java`
- `SearchRequest.java`
- `ProcessResult.java`
- `EnrollController.java`
- `EnrollService.java`
- `src/main/resources/static/index.html`
- `sql/enrollment_queries.sql`

自己修改优化部分：

1. 在 `EnrollRecord` 中保留题目要求的三字段构造器和 `toString` 输出格式，同时额外增加 `courseType` 字段，原因是 Spring Boot 升级功能要求支持课程分类。
2. 在 `EnrollService` 中使用 `ConcurrentHashMap` 保存选课记录，使用 `学生ID|课程ID` 作为 key，原因是便于去重并满足 500 条以上批量导入和 1000 条以上检索/排序的性能要求。
3. 在 CSV 解析中允许第四列课程类型为空，并补充自动识别逻辑，原因是适配“支持手动标注或自动识别”的选课场景。
4. 在页面中增加检索区域和按课程类型分组展示，原因是完善前后端衔接和分类展示体验。

## 五、核心数据模型设计

### 1. 学生表 students

| 字段名 | 类型 | 说明 |
| --- | --- | --- |
| student_id | VARCHAR(20) PK | 学生ID |
| student_name | VARCHAR(50) | 学生姓名 |
| gender | VARCHAR(10) | 性别 |
| major | VARCHAR(50) | 专业 |
| grade | VARCHAR(20) | 年级 |
| class_name | VARCHAR(50) | 班级 |
| phone | VARCHAR(20) | 联系电话 |
| status | VARCHAR(20) | 学籍状态 |

### 2. 教师表 teachers

| 字段名 | 类型 | 说明 |
| --- | --- | --- |
| teacher_id | VARCHAR(20) PK | 教师ID |
| teacher_name | VARCHAR(50) | 教师姓名 |
| department | VARCHAR(50) | 所属院系 |
| title | VARCHAR(30) | 职称 |
| phone | VARCHAR(20) | 联系电话 |

### 3. 课程表 courses

| 字段名 | 类型 | 说明 |
| --- | --- | --- |
| course_id | VARCHAR(20) PK | 课程ID |
| course_name | VARCHAR(50) | 课程名称 |
| course_type | VARCHAR(20) | 课程类型 |
| credit | DECIMAL(3,1) | 学分 |
| capacity | INT | 课程容量 |
| selected_count | INT | 已选人数 |
| teacher_id | VARCHAR(20) FK | 授课教师ID |
| semester | VARCHAR(20) | 学期 |

### 4. 选课记录表 enrollments

| 字段名 | 类型 | 说明 |
| --- | --- | --- |
| enrollment_id | BIGINT PK | 选课记录ID |
| student_id | VARCHAR(20) FK | 学生ID |
| course_id | VARCHAR(20) FK | 课程ID |
| enroll_time | DATETIME | 选课时间 |
| status | VARCHAR(20) | 状态：已选/退课 |

表间关联关系：

- 一个学生可以选择多门课程，`students.student_id` 与 `enrollments.student_id` 为一对多。
- 一门课程可以被多个学生选择，`courses.course_id` 与 `enrollments.course_id` 为一对多。
- 一个教师可以教授多门课程，`teachers.teacher_id` 与 `courses.teacher_id` 为一对多。
- 学生与课程通过 `enrollments` 形成多对多关系。

ER 图：

```mermaid
erDiagram
    STUDENTS ||--o{ ENROLLMENTS : selects
    COURSES ||--o{ ENROLLMENTS : contains
    TEACHERS ||--o{ COURSES : teaches

    STUDENTS {
        varchar student_id PK
        varchar student_name
        varchar gender
        varchar major
        varchar grade
        varchar class_name
        varchar phone
        varchar status
    }

    TEACHERS {
        varchar teacher_id PK
        varchar teacher_name
        varchar department
        varchar title
        varchar phone
    }

    COURSES {
        varchar course_id PK
        varchar course_name
        varchar course_type
        decimal credit
        int capacity
        int selected_count
        varchar teacher_id FK
        varchar semester
    }

    ENROLLMENTS {
        bigint enrollment_id PK
        varchar student_id FK
        varchar course_id FK
        datetime enroll_time
        varchar status
    }
```

## 六、并发风险与解决方案

选课高峰期的核心并发问题是“超卖课程容量”：多个学生同时提交同一门课程，系统都判断课程还有余量，最终导致实际选课人数超过 `capacity`。

简单可行方案：

1. 在数据库中对课程更新使用条件更新，例如：

```sql
UPDATE courses
SET selected_count = selected_count + 1
WHERE course_id = ? AND selected_count < capacity;
```

2. 如果受影响行数为 1，说明抢课成功，再插入 `enrollments`。
3. 如果受影响行数为 0，说明课程已满，返回“课程容量已满”。
4. `enrollments` 上增加 `UNIQUE(student_id, course_id)`，防止同一学生重复选同一课程。
5. 整个流程放在一个事务中执行。

该方案实现简单，主要依赖数据库原子更新，适合中小型选课系统。

## 七、索引设计

### enrollments 表

```sql
ALTER TABLE enrollments
ADD CONSTRAINT uk_enroll_student_course UNIQUE (student_id, course_id);
```

类型：唯一索引。

理由：防止同一学生重复选择同一门课程，同时提升按学生和课程查询选课记录的效率。

```sql
CREATE INDEX idx_enroll_course_id ON enrollments(course_id);
```

类型：普通 B+Tree 索引。

理由：统计每门课程选课人数时需要按 `course_id` 分组和连接课程表，该索引可以减少扫描成本。

```sql
CREATE INDEX idx_enroll_student_id ON enrollments(student_id);
```

类型：普通 B+Tree 索引。

理由：学生查看个人课表、退课、检索个人选课记录时会频繁按学生ID查询。

### courses 表

```sql
ALTER TABLE courses
ADD PRIMARY KEY (course_id);
```

类型：主键索引。

理由：课程ID是课程唯一标识，也是和选课记录表连接的核心字段。

```sql
CREATE INDEX idx_courses_type_count ON courses(course_type, selected_count);
```

类型：联合 B+Tree 索引。

理由：统计专业课、公共课等分类课程时常按 `course_type` 过滤，`selected_count` 可辅助容量判断和排序。

```sql
CREATE INDEX idx_courses_teacher_id ON courses(teacher_id);
```

类型：普通 B+Tree 索引。

理由：支持按教师查询其负责课程。
