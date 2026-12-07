package com.jhcompany.home.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.jhcompany.home.dto.BoardRequestDto;
import com.jhcompany.home.dto.BoardResponseDto;
import com.jhcompany.home.entity.Board;
import com.jhcompany.home.entity.SiteUser;
import com.jhcompany.home.repository.BoardRepository;
import com.jhcompany.home.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BoardService {

	private BoardRepository boardRepository;
	private UserRepository userRepository;
	
	//모든 게시글 가져오기
	public List<BoardResponseDto> getList() {
		return boardRepository.findAll()
				.stream()
				.map(BoardResponseDto::new)
				.toList(); //Board entity를 BoardResponseDto로 변경
	}
	
	//해당 id를 가진 게시글 가져오기
	public BoardResponseDto getDetail(Long id) {
		Board board = boardRepository.findById(id).orElseThrow(() ->
			new IllegalArgumentException("게시글이 없습니다")
		);
		
		return new BoardResponseDto(board); //Board entity를 BoardResponseDto로 변경
	}
	
	//게시글 쓰기
	public void create(BoardRequestDto bdto, String username) {
		SiteUser user = userRepository.findByUsername(username).orElseThrow(() ->
				new IllegalArgumentException("회원이 없습니다")
		);
		
		Board board = new Board();
		board.setTitle(bdto.getTitle());
		board.setContent(bdto.getContent());
		board.setAuthor(user);
		
		boardRepository.save(board);
	}
	
	//게시글 수정
	public void update(Long id, BoardRequestDto bdto, String username) {
		Board board = boardRepository.findById(id).orElseThrow(() ->
				new IllegalArgumentException("해당 게시글이 없습니다")
		); //기존 글 불러오기
		
		if(!board.getAuthor().getUsername().equals(username)) {
			throw new IllegalArgumentException("작성자만 수정 또는 삭제할 수 있습니다");
		}
		
		board.setTitle(bdto.getTitle());
		board.setContent(bdto.getContent());
	}
	
	//게시글 삭제
	public void delete(Long id, String username) {
		Board board = boardRepository.findById(id).orElseThrow(() ->
				new IllegalArgumentException("해당 게시글이 없습니다")
		);
		
		if(!board.getAuthor().getUsername().equals(username)) {
			throw new IllegalArgumentException("작성자만 수정 또는 삭제할 수 있습니다");
		}
		
		boardRepository.delete(board);
	}
}
