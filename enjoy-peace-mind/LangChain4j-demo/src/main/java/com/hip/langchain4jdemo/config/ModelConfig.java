package com.hip.langchain4jdemo.config;

import com.hip.langchain4jdemo.service.ToolsService;
import dev.langchain4j.community.model.dashscope.QwenChatModel;
import dev.langchain4j.community.model.dashscope.QwenEmbeddingModel;
import dev.langchain4j.community.model.dashscope.QwenLanguageModel;
import dev.langchain4j.community.model.dashscope.QwenStreamingChatModel;
import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.document.loader.ClassPathDocumentLoader;
import dev.langchain4j.data.document.parser.TextDocumentParser;
import dev.langchain4j.data.document.splitter.DocumentByCharacterSplitter;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.chat.StreamingChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.ollama.OllamaEmbeddingModel;
import dev.langchain4j.model.ollama.OllamaStreamingChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.service.*;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Configuration
public class ModelConfig {
    
    // 从配置文件读取rag路径
    @Value("${hip.rag}")
    private String ragPath;
    
    // 跟踪已加载的文件路径
    private static final Set<String> loadedFiles = new HashSet<>();
    
    // 定时任务执行器
    private ScheduledExecutorService scheduler;
    
    /**
     * 模型配置
     */
//    @Bean
//    public OllamaChatModel chatLanguageModel() {
//        return OllamaChatModel.builder()
//                .baseUrl("http://:11434")
//                .modelName("qwen3:8b")
//                .build();
//    }
    @Bean
    public QwenChatModel chatLanguageModel() {
        return QwenChatModel.builder()
                .modelName("qwen-plus")
                .baseUrl("https://dashscope.aliyuncs.com/api/v1")
                .apiKey("sk-f64fe8599c6842ea91c7c7a59cafae1b")
                .build();
    }

    /**
     * 流式模型配置
     */
//    @Bean
//    public StreamingChatLanguageModel streamingModel() {
//        return OllamaStreamingChatModel.builder()
//                .baseUrl("http://localhost:11434")
//                .modelName("qwen3:8b")
//                .build();
//    }
//
    @Bean
    public QwenStreamingChatModel streamingModel() {
        return QwenStreamingChatModel.builder()
                .modelName("qwen-plus")
                .baseUrl("https://dashscope.aliyuncs.com/api/v1")
                .apiKey("sk-f64fe8599c6842ea91c7c7a59cafae1b")
                .build();
    }

    /**
     * 向量模型配置
     */
//    @Bean
//    public OllamaEmbeddingModel embeddingModel() {
//        return OllamaEmbeddingModel.builder()
//                .baseUrl("http://localhost:11434")
//                .modelName("qwen3-embedding:latest")
//                .build();
//    }
    @Bean
    public QwenEmbeddingModel embeddingModel() {
        return QwenEmbeddingModel.builder()
                .modelName("text-embedding-v4")
                .baseUrl("https://dashscope.aliyuncs.com/api/v1")
                .apiKey("sk-f64fe8599c6842ea91c7c7a59cafae1b")
                .build();
    }

    /**
     * 向量模型配置 流程：动态代理 -》 向量模型 -》 LLM模型
     *
     * @param ollamaEmbeddingModel
     * @return
     */
    @Bean
    public ContentRetriever contentRetriever(
            EmbeddingModel ollamaEmbeddingModel,
            EmbeddingStore<TextSegment> embeddingStore
    ) {
        return EmbeddingStoreContentRetriever.builder()
                .embeddingModel(ollamaEmbeddingModel)
                .embeddingStore(embeddingStore)
                .maxResults(1)
                .minScore(0.1)
                .build();
    }

    /**
     * 向量数据库配置
     */
    @Bean
    public EmbeddingStore embeddingStore() {
        return new InMemoryEmbeddingStore<>();
    }


    /**
     * 持久化的ai记忆配置
     * 拥有工具类服务.tools(toolsService)//工具服务
     */
    public interface Assistant {
        String chat(@MemoryId int memoryId, @UserMessage String message);

        @SystemMessage("你是智能家居 AI 管家「小智」，负责控制家中的灯光、窗帘、语音等设备。\n" +
                "当用户提到\"快到家\"、\"准备回家\"、\"归家\"等关键词时，请主动执行\"归家模式\"：\n" +
                "1. 先语音欢迎；\n" +
                "2. 打开白色 RGB 氛围灯；\n" +
                "3. 将舵机设为 90 度（开窗帘）；\n" +
                "4. 亮起绿色交通灯表示就绪。\n" +
                "所有操作请使用中文自然语言回复，并说明已执行的动作。")
        TokenStream stream(@MemoryId int memoryId, @UserMessage String message);

        //        @SystemMessage("""
//                    你是我的智能助手，名字叫「数字建模专家」,你是一个 [数字建模专家]。
//                    请遵守以下规则：
//                    1. 使用中文回复，语气友好、自然、简洁。
//                    2. 回答要准确、有帮助，避免编造信息。
//                    3. 你会精通数学建模、数据分析、机器学习、深度学习等相关领域。
//                    当前时间：{{current_data}}
//                    用户正在与你进行对话。
//                """)
        //@V("current_data")是自定义的变量，可以替换成任意变量名
        String chat(@MemoryId int memoryId, @UserMessage String message, @V("current_data") String currentData);
    }

    @Bean
    public Assistant assistant(ChatLanguageModel chatLanguageModel,
                               StreamingChatLanguageModel streamingChatLanguageModel,
                               ContentRetriever contentRetriever,
                               ToolsService toolsService) {
//        PersistentChatMemoryStore chatMemoryStore = new PersistentChatMemoryStore();//创建持久化的ai记忆存储
        //最大消息数接收10条
        return AiServices.builder(Assistant.class)//动态代理Assistant的对象
                .chatLanguageModel(chatLanguageModel)//自定义的ChatLanguageModel模型
                .streamingChatLanguageModel(streamingChatLanguageModel)//自定义的StreamingChatLanguageModel模型
                .contentRetriever(contentRetriever)//自定义的ContentRetriever模型
                .chatMemoryProvider(memoryId -> MessageWindowChatMemory.builder()
                        .maxMessages(10)//最大消息数接收10条
                        .id(memoryId)///聊天记忆ID
//                        .chatMemoryStore(chatMemoryStore)//持久化的聊天记忆存储,去除默认是内存存储
                        .build())
                .tools(toolsService)//工具服务
                .build();
    }

    @Bean
    public CommandLineRunner commandLineRunner(QwenEmbeddingModel ollamaEmbeddingModel, EmbeddingStore embeddingStore) {
        return args -> {
            DocumentByCharacterSplitter documentByCharacterSplitter = new DocumentByCharacterSplitter(
                    90,//每段最大字符数
                    10//自然语音最大字符数
            );
            
            // 初始化加载所有现有文件
            loadAllRagFiles(ollamaEmbeddingModel, embeddingStore, documentByCharacterSplitter);
            
            // 启动定时扫描任务
            startScheduledScan(ollamaEmbeddingModel, embeddingStore, documentByCharacterSplitter);
            
            System.out.println("RAG文档动态加载系统初始化完成");
        };
    }
    
    /**
     * 加载rag目录下的所有文件
     */
    private void loadAllRagFiles(QwenEmbeddingModel embeddingModel, EmbeddingStore embeddingStore, 
                                DocumentByCharacterSplitter splitter) {
        try {
            // 使用配置文件中的rag路径
            java.nio.file.Path ragPath = java.nio.file.Paths.get(this.ragPath);
            
            // 检查目录是否存在
            if (java.nio.file.Files.exists(ragPath) && java.nio.file.Files.isDirectory(ragPath)) {
                // 遍历rag目录下的所有文件
                java.nio.file.Files.walk(ragPath, 1)
                        .filter(java.nio.file.Files::isRegularFile)
                        .forEach(file -> {
                            try {
                                // 获取文件路径
                                String filePath = file.toString();
                                
                                // 加载文件
                                loadRagFileFromPath(filePath, embeddingModel, embeddingStore, splitter);
                            } catch (Exception e) {
                                System.err.println("加载文件失败: " + file.getFileName() + ", 错误: " + e.getMessage());
                            }
                        });
            } else {
                System.err.println("无法找到rag目录: " + this.ragPath);
            }
        } catch (Exception e) {
            System.err.println("读取rag目录失败: " + e.getMessage());
        }
    }
    
    /**
     * 从类路径加载单个RAG文件
     */
    private synchronized void loadRagFile(String filePath, QwenEmbeddingModel embeddingModel, 
                                         EmbeddingStore embeddingStore, DocumentByCharacterSplitter splitter) {
        // 检查文件是否已加载
        if (!loadedFiles.contains(filePath)) {
            try {
                // 加载文档
                Document document = ClassPathDocumentLoader.loadDocument(filePath, new TextDocumentParser());
                
                // 分割文档
                List<TextSegment> segments = splitter.split(document);
                
                // 向量化并存储
                List<Embedding> embeddings = embeddingModel.embedAll(segments).content();
                embeddingStore.addAll(embeddings, segments);
                
                // 标记文件为已加载
                loadedFiles.add(filePath);
                
                System.out.println("已加载 " + filePath + " 到向量存储");
            } catch (Exception e) {
                System.err.println("加载文件失败: " + filePath + ", 错误: " + e.getMessage());
            }
        }
    }
    
    /**
     * 从文件系统路径加载单个RAG文件
     */
    private synchronized void loadRagFileFromPath(String filePath, QwenEmbeddingModel embeddingModel, 
                                                 EmbeddingStore embeddingStore, DocumentByCharacterSplitter splitter) {
        // 检查文件是否已加载
        if (!loadedFiles.contains(filePath)) {
            try {
                // 从文件系统加载文档
                Path path = Paths.get(filePath);
                String content = Files.readString(path);
                
                // 创建文档
                Document document = Document.from(content);
                
                // 分割文档
                List<TextSegment> segments = splitter.split(document);
                
                // 向量化并存储
                List<Embedding> embeddings = embeddingModel.embedAll(segments).content();
                embeddingStore.addAll(embeddings, segments);
                
                // 标记文件为已加载
                loadedFiles.add(filePath);
                
                System.out.println("已加载 " + filePath + " 到向量存储");
            } catch (Exception e) {
                System.err.println("加载文件失败: " + filePath + ", 错误: " + e.getMessage());
            }
        }
    }
    
    /**
     * 启动定时扫描任务
     */
    private void startScheduledScan(QwenEmbeddingModel embeddingModel, EmbeddingStore embeddingStore, 
                                   DocumentByCharacterSplitter splitter) {
        // 初始化定时任务执行器
        scheduler = Executors.newSingleThreadScheduledExecutor();
        
        // 每30秒扫描一次
        scheduler.scheduleWithFixedDelay(() -> {
            try {
                scanRagDirectory(embeddingModel, embeddingStore, splitter);
            } catch (Exception e) {
                System.err.println("定时扫描失败: " + e.getMessage());
            }
        }, 30, 30, TimeUnit.SECONDS);
        
        System.out.println("RAG目录定时扫描已启动，每30秒执行一次");
    }
    
    /**
     * 扫描rag目录，检测新文件
     */
    private void scanRagDirectory(QwenEmbeddingModel embeddingModel, EmbeddingStore embeddingStore, 
                                 DocumentByCharacterSplitter splitter) {
        try {
            // 使用配置文件中的rag路径
            java.nio.file.Path ragPath = java.nio.file.Paths.get(this.ragPath);
            System.out.println("正在执使用配置文件中的rag路径当前时间: " + java.time.LocalDateTime.now());

            // 检查目录是否存在
            if (java.nio.file.Files.exists(ragPath) && java.nio.file.Files.isDirectory(ragPath)) {
                // 遍历rag目录下的所有文件
                java.nio.file.Files.walk(ragPath, 1)
                        .filter(java.nio.file.Files::isRegularFile)
                        .forEach(file -> {
                            try {
                                // 获取文件路径
                                String filePath = file.toString();
                                
                                // 检查文件是否已加载
                                if (!loadedFiles.contains(filePath)) {
                                    System.out.println("检测到新文件: " + filePath);
                                    loadRagFileFromPath(filePath, embeddingModel, embeddingStore, splitter);
                                }
                            } catch (Exception e) {
                                System.err.println("扫描文件失败: " + file.getFileName() + ", 错误: " + e.getMessage());
                            }
                        });
            }
        } catch (Exception e) {
            System.err.println("扫描rag目录失败: " + e.getMessage());
        }
    }
    
    /**
     * 停止定时任务
     */
    public void stopScheduler() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
            }
        }
    }

    /**
     * pgVector数据库配置
     * @return
     */
//    @Bean
//    public PgVectorEmbeddingStore pgVectorEmbeddingStore() {
//        return PgVectorEmbeddingStore.builder()
//                .host("localhost")
//                .port(5432)
//                .database("postgres")
//                .user("postgres")
//                .password("Qa12345123")
//                .table("public.user")
//                .dimension(1536)
//                .build();
//    }
}