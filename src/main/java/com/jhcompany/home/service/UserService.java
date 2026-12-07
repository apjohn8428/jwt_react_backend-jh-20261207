package com.jhcompany.home.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.jhcompany.home.entity.SiteUser;
import com.jhcompany.home.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	
	//회원가입 메서드
	public void signup(String username, String password) {
		if(userRepository.existsByUsername(username)) { //참 -> 해당 아이디가 이미 존재
			throw new IllegalArgumentException("이미 사용 중인 아이디입니다");
		}
		
		SiteUser user = new SiteUser();
		user.setUsername(username);
		user.setPassword(passwordEncoder.encode(password)); //비밀번호 암호화
		user.setRole("USER"); //회원 권한
		
		userRepository.save(user);
	}
}
