# Spring AI 智能问答接入指南

## 1. 添加依赖

在 `pom.xml` 中添加以下依赖：

```xml
<!-- Spring AI 核心依赖 -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-openai-spring-boot-starter</artifactId>
    <version>1.0.0-M4</version>
</dependency>

<!-- 向量数据库支持（可选） -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-chroma-store-spring-boot-starter</artifactId>
    <version>1.0.0-M4</version>
</dependency>

<!-- 文档解析器 -->
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-pdf-document-reader</artifactId>
    <version>1.0.0-M4</version>
</dependency>
```

## 2. 配置 application.yml

```yaml
spring:
  ai:
    openai:
      api-key: ${OPENAI_API_KEY:your-api-key}
      chat:
        options:
          model: gpt-3.5-turbo
          temperature: 0.7
    vectorstore:
      chroma:
        client:
          host: localhost
          port: 8000
```

## 3. 实现文档内容提取

修改 `DocumentServiceImpl.java` 中的 `uploadDocument` 方法，添加文档内容提取：

```java
// 使用 Spring AI 的文档解析器提取内容
private String extractContent(MultipartFile file) {
    try {
        // 根据文件类型选择不同的解析器
        if (file.getContentType().contains("pdf")) {
            PdfDocumentReader reader = new PdfDocumentReader(file.getInputStream());
            List<Document> documents = reader.get();
            return documents.stream()
                    .map(Document::getContent)
                    .collect(Collectors.joining("\n"));
        } else if (file.getContentType().contains("text")) {
            return new String(file.getBytes(), StandardCharsets.UTF_8);
        }
        // 其他格式...
    } catch (Exception e) {
        log.error("文档内容提取失败", e);
    }
    return null;
}
```

## 4. 实现 RAG 问答

修改 `AiQaServiceImpl.java`：

```java
@Service
public class AiQaServiceImpl implements AiQaService {
    
    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    
    @Override
    public String answerQuestion(String question) {
        // 1. 从向量数据库检索相关文档
        List<Document> relatedDocs = vectorStore.similaritySearch(
            SearchRequest.query(question).withTopK(3)
        );
        
        // 2. 构建包含上下文的提示
        String context = relatedDocs.stream()
            .map(Document::getContent)
            .collect(Collectors.joining("\n\n"));
        
        String prompt = String.format(
            "基于以下文档内容回答问题：\n\n%s\n\n问题：%s",
            context, question
        );
        
        // 3. 调用大模型生成答案
        return chatClient.prompt()
            .user(prompt)
            .call()
            .content();
    }
}
```

## 5. 文档向量化

在文档上传时，同时将内容向量化并存储：

```java
@Service
public class DocumentVectorizationService {
    
    private final VectorStore vectorStore;
    private final EmbeddingModel embeddingModel;
    
    @Transactional
    public void vectorizeDocument(Document doc) {
        // 创建向量文档
        org.springframework.ai.document.Document vectorDoc = 
            new org.springframework.ai.document.Document(
                doc.getId().toString(),
                doc.getContent(),
                Map.of("title", doc.getTitle(), "category", doc.getCategory())
            );
        
        // 存储到向量数据库
        vectorStore.add(List.of(vectorDoc));
    }
}
```

## 6. 测试

访问 Swagger UI: http://localhost:8080/swagger-ui.html
测试 AI 问答接口：`POST /api/teacher/ai/ask`

## 注意事项

1. 确保有足够的 API 配额
2. 考虑文档内容的缓存策略
3. 实现适当的错误处理和降级策略
4. 注意数据隐私和安全

## 后续优化

- 实现文档分块策略，提高检索精度
- 添加对话历史记忆功能
- 支持多轮对话
- 实现答案引用来源标注
- 添加用户反馈机制
