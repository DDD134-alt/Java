package com.human.mini_prj.rag.dto;

// 답변의 근거가 된 게시글
// boardId : 원본 게시글 ID
// snippet : 실제로 검색된 청크
// score   : 질문과 청크의 유사도 점수, 0에 가까울수록 오답, 1과 가까울수로 정답
public record SourceDto(Long boardId,
                        String title,
                        String author,
                        String snippet,
                        double score) {
}
