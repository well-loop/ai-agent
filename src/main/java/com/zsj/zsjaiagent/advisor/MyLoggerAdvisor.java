package com.zsj.zsjaiagent.advisor;

import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.AdvisedRequest;
import org.springframework.ai.chat.model.ChatResponse;

public class MyLoggerAdvisor extends SimpleLoggerAdvisor {

    public MyLoggerAdvisor() {
        super(MyLoggerAdvisor::requestToString, MyLoggerAdvisor::responseToString, 0);
    }

    private static String requestToString(AdvisedRequest request) {
        return "request: userText=%s, systemText=%s, advisorParams=%s"
                .formatted(request.userText(), request.systemText(), request.advisorParams());
    }

    private static String responseToString(ChatResponse response) {
        if (response == null || response.getResult() == null || response.getResult().getOutput() == null) {
            return "response: null";
        }
        return "response: " + response.getResult().getOutput().getText();
    }
}
