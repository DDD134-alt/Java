package com.human.mini_prj.constant;

// 서로 관련 있는 상수들을 하나로 묶어서 관리하는 자료형, 즉 강력한 카테고리 분류 자료형
public enum IndexStatus {
    INDEXING, // 색인 대기, 진행중 (작성, 수정 직후)
    READY,    // 색인 완료 → 검색 기능
    FAILED,   // 색인 실패 → 재색인 복구

}
