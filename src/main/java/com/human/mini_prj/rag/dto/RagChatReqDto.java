package com.human.mini_prj.rag.dto;

// question : React → Spring Boot로 질문 요청
// scope    : 질문을 날릴때 검색 범위, 카테고리
// 카테고리를 나누어 질문하는 거라 String말고 Enum이 나을수도
// React -> Spring 으로 질문 요청
public record RagChatReqDto(String question, String scope) {
}
