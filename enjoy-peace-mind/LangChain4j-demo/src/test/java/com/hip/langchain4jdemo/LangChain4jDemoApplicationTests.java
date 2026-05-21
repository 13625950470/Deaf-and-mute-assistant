//package com.hip.langchain4jdemo;
//
//import dev.langchain4j.data.document.Document;
//import dev.langchain4j.data.document.loader.ClassPathDocumentLoader;
//import dev.langchain4j.data.document.parser.TextDocumentParser;
//import dev.langchain4j.data.document.splitter.DocumentByCharacterSplitter;
//import dev.langchain4j.data.embedding.Embedding;
//import dev.langchain4j.data.segment.TextSegment;
//import dev.langchain4j.model.ollama.OllamaEmbeddingModel;
//import dev.langchain4j.model.output.Response;
//import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
//import dev.langchain4j.store.embedding.EmbeddingSearchResult;
//import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
//import org.junit.jupiter.api.Test;
//import org.springframework.boot.test.context.SpringBootTest;
//
//import java.util.List;
//
//@SpringBootTest
//class LangChain4jDemoApplicationTests {
//
//    /**
//     * 测试向量数据库的使用
//     */
//    @Test
//    void contextLoads() {
//        InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
//
//        OllamaEmbeddingModel ollamaEmbeddingModel = OllamaEmbeddingModel.builder()
//                .baseUrl("http://localhost:11434")
//                .modelName("dengcao/Qwen3-Embedding-8B:Q8_0")
//                .build();
//
//        //利用向量模型进行文本向量化，然后存储到向量到向量数据库
//        TextSegment segment = TextSegment.from("""
//                预定航班：
//                - 通过我们的网站或移动应用预订航班；
//                - 预定时需要全额支付费用；
//                - 确保个人信息（姓名，ID 等）准确性，因为跟可能会生产 25 的费用；
//                """);
//
//        Embedding content = ollamaEmbeddingModel.embed(segment).content();
//        //存入到向量数据库
//        embeddingStore.add(content, segment);
//
//
//        //利用向量话模型进行向量化，然后存储到向量到向量数据库
//        TextSegment segment1 = TextSegment.from("""
//                取消航班：
//                - 最晚在航班起飞前 48 小时内取消；
//                - 取消费用：经济舱 75 美元，公务舱 125 美元；
//                - 退款将在 7 个工作日内到账；
//                """);
//
//        Embedding content1 = ollamaEmbeddingModel.embed(segment1).content();
//        //存入到向量数据库
//        embeddingStore.add(content1, segment1);
//
//        //需要查询的数据向量化
//        Embedding content2 = ollamaEmbeddingModel.embed("航班取消需要多少钱？").content();
//
//        //构建查询条件
//        EmbeddingSearchRequest request = EmbeddingSearchRequest.builder()
//                .queryEmbedding(content2)
//                .maxResults(2)//最多返回结果数
////                .minScore(0.5) //向量最少相似度要求
//                .build();
//
//        EmbeddingSearchResult<TextSegment> search = embeddingStore.search(request);
//        search.matches().forEach(match -> {
//            System.out.println(match.score());
//            System.out.println(match.embedded().text());
//        });
//    }
//
//    /**
//     * 测试向量数据库的使用
//     */
//    @Test
//    void ELPTest() {
//        Document document = ClassPathDocumentLoader.loadDocument("rag/terms-of-service.txt", new TextDocumentParser());
//
//        DocumentByCharacterSplitter documentByCharacterSplitter = new DocumentByCharacterSplitter(
//                90,//每段最大字符数
//                10//自然语音最大字符数
//        );
//        List<TextSegment> split = documentByCharacterSplitter.split(document);
//        //分割前面
//        System.out.println(document.text());
//        System.out.println("////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////");
//        //分割后面
//        System.out.println(split);
//
//        System.out.println("////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////");
//
//        //测试向量化
//        OllamaEmbeddingModel ollamaEmbeddingModel = OllamaEmbeddingModel.builder()
//                .baseUrl("http://localhost:11434")
//                .modelName("dengcao/Qwen3-Embedding-8B:Q8_0")
//                .build();
//        //利用向量模型进行文本向量化
//        List<Embedding> content = ollamaEmbeddingModel.embedAll(split).content();
//        System.out.println(content);
//        //存入到向量数据库
//        InMemoryEmbeddingStore<TextSegment> embeddingStore = new InMemoryEmbeddingStore<>();
//        embeddingStore.addAll(content, split);
//        System.out.println("////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////");
//        //测试向量搜索
//        Response<Embedding> embed = ollamaEmbeddingModel.embed("航班取消需要多少钱？");
//
//        EmbeddingSearchRequest request = EmbeddingSearchRequest.builder()
//                .queryEmbedding(embed.content())
//                .maxResults(2)//最多返回结果数
////                .minScore(0.5) //向量最少相似度要求
//                .build();
//
//        EmbeddingSearchResult<TextSegment> search = embeddingStore.search(request);
//        search.matches().forEach(match -> {
//            System.out.println(match.score());
//            System.out.println(match.embedded().text());
//        });
//    }
//
//}
