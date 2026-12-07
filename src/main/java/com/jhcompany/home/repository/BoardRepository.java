package com.jhcompany.home.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jhcompany.home.entity.Board;

public interface BoardRepository extends JpaRepository<Board, Long> {

	
}
