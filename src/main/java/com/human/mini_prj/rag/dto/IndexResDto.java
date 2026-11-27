package com.human.mini_prj.rag.dto;

// FastAPI 색인 응답을 받음, 몇 개의 청크로 나뉘었는지
// FastAPI에 게시글 식별 아이디(boardId)에 청크를 잘 저장했다 알림용
public record IndexResDto(Long boardId, int chunks) {
}
