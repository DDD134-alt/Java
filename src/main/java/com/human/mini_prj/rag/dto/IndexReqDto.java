package com.human.mini_prj.rag.dto;

// record란?
// 불변 데이터 전달 객체
// 모든 필드는 자동으로 private final가 됨
// 생성자, 접근 메서드 등등 자동 생성(보일러 플레이트 방지 역할)
// 보일러 플레이트 : 영국에서 각 가정집마다 보일러를 집에 맞춰 조금씩 변형시켜 만듦,
// 이렇게 같은 역항이지만 각 코드에 따라 조금씩 바꾸며 반복해서 적어야 하는 코딩을 가르키는 말
// author 개시글 내용
//백엔드와 FastAPI가 서로 연결하기 위해 만든 DTO
// Spring -> Fast API 색인 요청
public record IndexReqDto(Long boardId, String title, String content, String author, String email) {

}
