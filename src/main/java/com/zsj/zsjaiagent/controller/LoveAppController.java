package com.zsj.zsjaiagent.controller;

import com.zsj.zsjaiagent.service.LoveAppService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/love_app")
public class LoveAppController {

    private final ObjectProvider<LoveAppService> loveAppServiceProvider;

    public LoveAppController(ObjectProvider<LoveAppService> loveAppServiceProvider) {
        this.loveAppServiceProvider = loveAppServiceProvider;
    }

    @GetMapping("/chat/rag")
    public ResponseEntity<String> chatWithRag(@RequestParam String message,
                                              @RequestParam(required = false) String chatId) {
        LoveAppService loveAppService = loveAppServiceProvider.getIfAvailable();
        if (loveAppService == null) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("RAG is not enabled. Please set app.rag.enabled=true.");
        }
        String conversationId = StringUtils.hasText(chatId) ? chatId : UUID.randomUUID().toString();
        return ResponseEntity.ok(loveAppService.doChatWithRag(message, conversationId));
    }
}
