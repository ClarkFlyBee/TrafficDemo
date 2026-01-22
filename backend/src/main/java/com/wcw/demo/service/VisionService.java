package com.wcw.demo.service;

import ai.z.openapi.ZhipuAiClient;
import ai.z.openapi.service.model.*;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VisionService {

    @Resource
    private ZhipuAiClient zhipuAiClient;

    public String describeImage(String image, String prompt, boolean isUrl) {
        MessageContent imgContent;
        if (isUrl) {
            imgContent = MessageContent.builder()
                    .type("image_url")
                    .imageUrl(ImageUrl.builder().url(image).build())
                    .build();
        } else {
            imgContent = MessageContent.builder()
                    .type("image_url")
                    .imageUrl(ImageUrl.builder().url(image).build()) // base64 dataUrl
                    .build();
        }

        ChatCompletionCreateParams request = ChatCompletionCreateParams.builder()
                .model("glm-4.5v")
                .messages(List.of(
                        ChatMessage.builder()
                                .role(ChatMessageRole.USER.value())
                                .content(List.of(
                                        MessageContent.builder().type("text").text(prompt).build(),
                                        imgContent
                                ))
                                .build()
                ))
                .build();

        ChatCompletionResponse resp = zhipuAiClient.chat().createChatCompletion(request);
        if (resp.isSuccess()) {
            return resp.getData().getChoices().get(0).getMessage().getContent().toString();
        }
        throw new RuntimeException("Zhipu api error: " + resp.getMsg());
    }

}
