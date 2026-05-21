## 问题分析
目前LangChain4j-demo项目的ModelConfig.java文件中，只加载了`rag/terms-of-service.txt`文件到向量存储中，没有加载新的`Average-health-indicators.md`健康指标文档。

## 解决方案
修改`ModelConfig.java`文件中的`commandLineRunner`方法，添加对新健康指标文档的加载：

1. **修改位置**：`e:\AAABianChen\XiangMu\smart-home-web\LangChain4j-demo\src\main\java\com\hip\langchain4jdemo\config\ModelConfig.java`

2. **修改内容**：
   - 在现有代码基础上，添加对`rag/Average-health-indicators.md`文件的加载
   - 使用相同的文档解析和分割逻辑
   - 将解析后的文本片段也存储到向量数据库中

3. **预期效果**：
   - 系统启动时会同时加载两个RAG文档
   - 健康指标相关的查询能够从新文档中检索信息
   - 保持原有的terms-of-service.txt文件加载功能