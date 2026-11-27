package com.human.mini_prj.rag;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.time.Duration;

@ConfigurationProperties(prefix = "rag")
public record RagProperties(@DefaultValue("http://localhost:8001") String baseUrl,
                            String serviceToken,
                            @DefaultValue("4") int topK,
                            // timeout : 질문이 서버에 가서 답변을 받아오기까지 30초 기다리겠다
                            @DefaultValue("30s") Duration timeout) {
}
