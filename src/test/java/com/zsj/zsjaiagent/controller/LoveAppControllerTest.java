package com.zsj.zsjaiagent.controller;

import com.zsj.zsjaiagent.service.LoveAppService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class LoveAppControllerTest {

    private final FakeLoveAppService loveAppService = new FakeLoveAppService();
    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new LoveAppController(new StaticLoveAppServiceProvider(loveAppService)))
            .build();

    @Test
    void chatWithRagReturnsServiceAnswer() throws Exception {
        mockMvc.perform(get("/love_app/chat/rag")
                        .param("message", "How should I talk with my partner?")
                        .param("chatId", "chat-1"))
                .andExpect(status().isOk())
                .andExpect(content().string("RAG answer"));

        assertEquals("How should I talk with my partner?", loveAppService.message);
        assertEquals("chat-1", loveAppService.chatId);
    }

    @Test
    void chatWithRagGeneratesChatIdWhenMissing() throws Exception {
        mockMvc.perform(get("/love_app/chat/rag")
                        .param("message", "How should I talk with my partner?"))
                .andExpect(status().isOk())
                .andExpect(content().string("RAG answer"));

        assertNotNull(loveAppService.chatId);
        assertFalse(loveAppService.chatId.isBlank());
    }

    @Test
    void chatWithRagReturnsUnavailableWhenRagIsDisabled() throws Exception {
        MockMvc disabledMvc = MockMvcBuilders
                .standaloneSetup(new LoveAppController(new StaticLoveAppServiceProvider(null)))
                .build();

        disabledMvc.perform(get("/love_app/chat/rag")
                        .param("message", "How should I talk with my partner?"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().string("RAG is not enabled. Please set app.rag.enabled=true."));
    }

    private record StaticLoveAppServiceProvider(LoveAppService loveAppService) implements ObjectProvider<LoveAppService> {

        @Override
        public LoveAppService getIfAvailable() {
            return loveAppService;
        }
    }

    private static class FakeLoveAppService extends LoveAppService {

        private String message;
        private String chatId;

        @Override
        public String doChatWithRag(String message, String chatId) {
            this.message = message;
            this.chatId = chatId;
            return "RAG answer";
        }
    }
}
