# AI 智能问答模块使用说明

## 一、环境准备

### 1. 安装 Ollama

**Windows 系统：**
1. 访问 [Ollama 官网](https://ollama.ai/) 下载安装包
2. 运行安装程序，按照提示完成安装
3. 安装完成后，Ollama 会自动启动服务（默认端口：11434）

### 2. 下载 DeepSeek-R1 模型

打开命令行（PowerShell 或 CMD），执行：

```bash
ollama pull deepseek-r1:1.5b
```

**注意：**
- 模型大小约 1-2GB，下载时间取决于网络速度
- 确保有足够的磁盘空间
- 下载完成后可以通过以下命令验证：

```bash
ollama list
```

应该能看到 `deepseek-r1:1.5b` 在列表中

### 3. 启动 Ollama 服务

如果 Ollama 没有自动启动，手动运行：

```bash
ollama serve
```

服务启动后，访问 http://localhost:11434 应该能看到响应

## 二、后端配置

### 1. 配置文件

已在 `backend/src/main/resources/application.yml` 中配置：

```yaml
spring:
  ai:
    ollama:
      base-url: http://localhost:11434
      chat:
        model: deepseek-r1:1.5b
        options:
          temperature: 0.7
          top-p: 0.9
```

### 2. 启动后端服务

```bash
cd backend
mvn clean spring-boot:run
```

或者使用 IDE 直接运行 `ResearchManagementApplication.java`

### 3. 验证 AI 服务

访问 Swagger UI：http://localhost:8080/swagger-ui.html

测试接口：
- `POST /api/teacher/ai/ask` - 智能问答
- `GET /api/teacher/ai/search` - 搜索文档

## 三、前端配置

### 1. 启动前端服务

```bash
cd frontend
npm install  # 如果还未安装依赖
npm run dev
```

### 2. 访问智能问答

1. 使用教师账号登录系统
2. 点击左侧菜单"智能问答"
3. 在聊天界面输入问题或点击快捷问题

## 四、功能特性

### 1. 支持的问题类型

**项目相关：**
- "有哪些项目？"
- "项目进度如何？"
- "项目经费使用情况？"
- "项目成员有哪些？"

**文档相关：**
- "上传了哪些文档？"
- "有哪些报告文档？"
- "查找关于 XX 的文档"

**通用问题：**
- 任何与科研管理系统相关的问题
- AI 会基于上下文和自身知识回答

### 2. RAG 检索增强

系统会自动：
1. 识别问题类型
2. 从数据库检索相关项目和文档信息
3. 将检索结果作为上下文提供给 AI
4. AI 基于上下文生成准确答案

## 五、常见问题

### Q1: 启动后端时报错 "Connection refused to http://localhost:11434"

**解决方案：**
- 确保 Ollama 服务已启动：`ollama serve`
- 检查端口 11434 是否被占用
- 确认模型已下载：`ollama list`

### Q2: AI 回答很慢或超时

**解决方案：**
- DeepSeek-R1 1.5b 是轻量级模型，通常响应较快
- 如果仍然很慢，检查服务器性能
- 确保没有其他占用大量 CPU/内存的程序

### Q3: 回答质量不高

**优化建议：**
1. 确保数据库中有项目和文档数据
2. 问题描述尽量清晰具体
3. 可以调整模型参数（temperature, top-p）
4. 考虑使用更大的模型（如 deepseek-r1:7b）

### Q4: 前端显示"获取回答失败"

**排查步骤：**
1. 检查后端服务是否正常运行
2. 查看浏览器控制台错误信息
3. 查看后端日志：`logs/application.log`
4. 确认已登录且为教师角色

## 六、性能优化建议

### 1. 模型选择

- **deepseek-r1:1.5b** (当前)：轻量级，响应快，适合简单问答
- **deepseek-r1:7b**：中等规模，回答质量更好
- **qwen2.5:7b**：通用性强，适合复杂问题

切换模型只需修改配置文件中的 `model` 字段

### 2. 硬件要求

**最低配置：**
- CPU: 4 核
- 内存：8GB
- 磁盘：10GB 可用空间

**推荐配置：**
- CPU: 8 核
- 内存：16GB
- 磁盘：20GB 可用空间
- GPU: 可选（有 GPU 会显著提升推理速度）

## 七、后续扩展

### 1. 文档内容提取（待实现）

目前系统检索的是文档标题和基础信息，后续可以：
- 添加 PDF 内容解析
- 添加 Word 文档解析
- 提取文本内容存储到 content 字段
- 实现全文检索

### 2. 向量数据库（待实现）

- 集成 Chroma 或 Milvus
- 文档向量化存储
- 语义相似度搜索
- 提高检索精度

### 3. 对话历史（待实现）

- 保存聊天记录
- 支持多轮对话
- 上下文记忆

## 八、技术栈

- **后端框架**：Spring Boot 3.2.0
- **AI 框架**：Spring AI 1.0.0-M4
- **大模型**：Ollama + DeepSeek-R1 1.5b
- **前端框架**：Vue 3 + Element Plus
- **通信协议**：RESTful API

## 九、联系方式

如有问题，请查看系统日志或联系开发团队。
