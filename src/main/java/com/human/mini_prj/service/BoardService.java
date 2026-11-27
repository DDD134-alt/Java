package com.human.mini_prj.service;

import com.human.mini_prj.constant.IndexStatus;
import com.human.mini_prj.dto.BoardResDto;
import com.human.mini_prj.dto.BoardWriteReqDto;
import com.human.mini_prj.dto.PageResDto;
import com.human.mini_prj.entity.Board;
import com.human.mini_prj.entity.Member;
import com.human.mini_prj.rag.BoardIndexEvent;
import com.human.mini_prj.repository.BoardRepository;
import com.human.mini_prj.repository.CommentRepository;
import com.human.mini_prj.repository.MemberRepository;
import com.human.mini_prj.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class BoardService {
    private final BoardRepository boardRepository;
    private final MemberRepository memberRepository;
    private final CommentRepository commentRepository;
    private final ApplicationEventPublisher eventPublisher;

    // 게시글 전체 조회 (최신순)
    public List<BoardResDto> getBoardList() {
        List<Board> boardList = boardRepository.findAllByOrderByRegTimeDesc();
        List<BoardResDto> boardResDtoList = new ArrayList<>();
        for (Board board : boardList) {
            boardResDtoList.add(toDto(board));
        }
        return boardResDtoList;
    }


    // 게시글 상세 조회
    public BoardResDto getBoardDetail(Long id) {
        Optional<Board> board = boardRepository.findById(id);
        if (board.isEmpty()) {
            throw new IllegalArgumentException("해당 게시글이 존재하지 않습니다.");
        }
        return toDto(board.get());
    }

    // 게시글 작성
    public boolean writeBoard(BoardWriteReqDto dto) {
        try {
            String email = SecurityUtil.currentEmail();          // 토큰의 이메일
            Member member = memberRepository.findByEmail(email)
                    .orElseThrow(() -> new IllegalArgumentException("해당 회원이 존재하지 않습니다: " + email));
            Board board = new Board();
            board.setTitle(dto.getTitle());
            board.setContent(dto.getContent());
            board.setMember(member);
            boardRepository.save(board);
            // 커밋이 끝나면 BoardIndexListener가 FastAPI 에 색인 요청
            eventPublisher.publishEvent(BoardIndexEvent.upsert(board.getId()));
            return true;
        } catch (Exception e) {
            log.error("게시글 작성 시 오류 발생 : {}", e.getMessage());
            return false;
        }

    }

    // 게시글 수정
    public boolean updateBoard(Long id, BoardWriteReqDto dto) {
        try {
            Board board = boardRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("해당 게시글이 존재하지 않습니다: " + id));
            checkWriter(board.getMember());
            board.setTitle(dto.getTitle());
            board.setContent(dto.getContent());
            // [RAG] 수정하는 동안은 검색 대상에서 빠지고, 다시 색인되면 READY
            board.setIndexStatus(IndexStatus.INDEXING);
            eventPublisher.publishEvent(BoardIndexEvent.upsert(id));
            return true;
        } catch (Exception e) {
            log.error("게시글 수정 시 오류 발생: {}", e.getMessage());
            return false;
        }

    }

    // 게시글 삭제
    public boolean deleteBoard(Long id) {
        try {
            Board board = boardRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("해당 게시글이 존재하지 않습니다.: " + id));
            checkWriter(board.getMember());
            commentRepository.deleteByBoardId(id);   // 댓글(FK)을 먼저 지워야 게시글 삭제 가능
            boardRepository.delete(board);
            // [RAG] 벡터 DB 의 청크도 삭제 (실패해도 READY 허용목록에 없으므로 검색되지 않음)
            eventPublisher.publishEvent(BoardIndexEvent.delete(id));
            return true;
        } catch (Exception e) {
            log.error("게시글 삭제 시 오류 발생: {}", e.getMessage());
            return false;
        }
    }

    // 게시글 목록 페이지 페이지네이션 (최신순)
    public PageResDto<BoardResDto> getBoardPage(int page, int size) {
        // 1. 페이징 및 정렬 조건 객체 생성
        // - PageRequest.of : 페이지번호, 페이지크기, 정렬, 참고로 페이지번호는 0부터 시작 (0 = 첫 페이지)
        // - Sort.by("엔티티 필드명")  : 정렬방향, 괄호 안에는 DB 컬럼명이 아니라 '엔티티 필드명'을 씀
        Pageable pageable = PageRequest.of(page, size, Sort.by("regTime").descending());
        // 2. DB에서 페이징이 적용된 회원 엔티티 목록 조회
        Page<Board> boardPage = boardRepository.findAll(pageable);
        // 3. 조회한 엔티티(Entity)를 응답용 DTO로 변환
        Page<BoardResDto> boardResDtoPage = boardPage.map(this::toDto);
        // 4. 공통 페이지 응답 DTO로 감싸서 반환
        return new PageResDto<>(boardResDtoPage);
    }

    // 제목 또는 내용에 키워드 포함
    public PageResDto<BoardResDto> searchBoard(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("regTime").descending());
        Page<Board> boardPage = boardRepository.findByTitleContainingOrContentContaining(keyword, keyword, pageable);
        Page<BoardResDto> boardResDtoPage = boardPage.map(this::toDto);
        return new PageResDto<>(boardResDtoPage);
    }

    // 로그인 사용자 == 작성자 확인
    private void checkWriter(Member writer) {
        if (!writer.getEmail().equals(SecurityUtil.currentEmail())) {
            throw new IllegalArgumentException("작성자만 수정/삭제할 수 있습니다.");
        }
    }

    // Entity -> Dto
    private BoardResDto toDto(Board board) {
        BoardResDto dto = new BoardResDto();
        dto.setBoardId(board.getId());
        dto.setTitle(board.getTitle());
        dto.setContent(board.getContent());
        dto.setEmail(board.getMember().getEmail());
        dto.setName(board.getMember().getName());
        dto.setRegDate(board.getRegTime());
        dto.setIndexStatus(board.getIndexStatus());
        dto.setIndexError(board.getIndexError());
        return dto;
    }

}
