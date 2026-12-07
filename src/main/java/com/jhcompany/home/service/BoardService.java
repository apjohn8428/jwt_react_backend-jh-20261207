package com.jhcompany.home.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.jhcompany.home.dto.BoardResponseDto;
import com.jhcompany.home.entity.Board;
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
}
