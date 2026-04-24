# Report Management System

基于 Spring Boot 3.4.x 的报告管理系统。

## 功能特性
1. **模板管理**：维护报告模板信息（支持 Word 模板和 PDF 生成）。
2. **报告订阅**：用户可以订阅模板并在后续通过定时任务等方式生成报告。
3. **报告生成**：
    - **Word报告**：使用 `com.deepoove:poi-tl` 基于 Word 模板动态生成。
    - **PDF报告**：使用 `com.github.librepdf:openpdf` 进行动态 PDF 生成。
4. **历史记录**：保存所有的报告生成记录。

## 技术栈
- Java 17+
- Spring Boot 3.4.1
- Spring Data JPA
- MySQL 数据库
- poi-tl (Word 模板引擎)
- OpenPDF (PDF 生成)

## 快速开始

1. **配置数据库**
   在 `src/main/resources/application.yml` 中配置你的 MySQL 连接信息：
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/report_system?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai
       username: root
       password: password
   ```

2. **创建必要的数据目录**
   在项目根目录下或 `application.yml` 配置的路径创建模板和输出文件夹：
   ```bash
   mkdir -p data/templates data/outputs
   ```

3. **运行应用**
   ```bash
   mvn spring-boot:run
   ```

## API 端点
- **模板管理**: `/api/reports/templates` (GET, POST, DELETE)
- **报告订阅**: `/api/reports/subscriptions` (GET, POST, DELETE)
- **生成Word报告**: `/api/reports/generate/word/{templateId}` (POST)
- **生成PDF报告**: `/api/reports/generate/pdf/{templateId}` (POST)
- **报告生成历史**: `/api/reports/history/template/{templateId}` (GET)
