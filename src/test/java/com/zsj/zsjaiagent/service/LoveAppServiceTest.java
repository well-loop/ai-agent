package com.zsj.zsjaiagent.service;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.rag.DashScopeDocumentRetriever;
import com.alibaba.cloud.ai.dashscope.rag.DashScopeDocumentRetrieverOptions;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoveAppServiceTest {

    @Test
    void doChatWithRag() {
        // 调用大模型的 API
        var dashScopeApi = new DashScopeApi("sk-ws-H.RYXXHXE.vAa0.MEUCIFpHP7jeR01GDph3x4qreWj8SG8JxwnLRmkD659J-rjUAiEAwITS26MsHhMXlSAkgCNssKWKQ7tlmvfU5NxEPJzXR54");
        // 创建文档检索器
        DocumentRetriever retriever = new DashScopeDocumentRetriever(dashScopeApi,
                DashScopeDocumentRetrieverOptions.builder()
                        .withIndexName("恋爱大师")
                        .build());
        // 测试从云知识库中查询
        List<Document> documentList = retriever.retrieve(new Query("XXXXX"));
        for (int i = 0; i < documentList.size(); i++) {
            System.out.println(documentList.get(i));
        }
    }

    @Test
    void doChatWithRagUsesVectorStoreAndReturnsModelContent() {
        RecordingChatModel chatModel = new RecordingChatModel("RAG answer");
        RecordingVectorStore vectorStore = new RecordingVectorStore(
                List.of(new Document("Knowledge base says: stay honest and communicate clearly.")));
        LoveAppService loveAppService = createLoveAppService(chatModel, vectorStore);

        String content = loveAppService.doChatWithRag("How should I talk with my partner?", "chat-1");

        assertEquals("RAG answer", content);
        assertEquals(1, vectorStore.searchCount);
        assertEquals("How should I talk with my partner?", vectorStore.lastRequest.getQuery());
        assertNotNull(chatModel.lastPrompt);
        assertTrue(chatModel.lastPrompt.getContents().contains("Knowledge base says"));
    }

    private static LoveAppService createLoveAppService(ChatModel chatModel, VectorStore vectorStore) {
        LoveAppService loveAppService = new LoveAppService();
        ReflectionTestUtils.setField(loveAppService, "chatClient", ChatClient.create(chatModel));
        ReflectionTestUtils.setField(loveAppService, "loveAppVectorStore", vectorStore);
        return loveAppService;
    }

    private static class RecordingChatModel implements ChatModel {

        private final String responseText;
        private Prompt lastPrompt;

        private RecordingChatModel(String responseText) {
            this.responseText = responseText;
        }

        @Override
        public ChatResponse call(Prompt prompt) {
            this.lastPrompt = prompt;
            return new ChatResponse(List.of(new Generation(new AssistantMessage(responseText))));
        }
    }

    private static class RecordingVectorStore implements VectorStore {

        private final List<Document> documents;
        private int searchCount;
        private SearchRequest lastRequest;

        private RecordingVectorStore(List<Document> documents) {
            this.documents = documents;
        }

        @Override
        public void add(List<Document> documents) {
        }

        @Override
        public void delete(List<String> idList) {
        }

        @Override
        public void delete(org.springframework.ai.vectorstore.filter.Filter.Expression filterExpression) {
        }

        @Override
        public List<Document> similaritySearch(SearchRequest request) {
            this.searchCount++;
            this.lastRequest = request;
            return documents;
        }
    }
}
