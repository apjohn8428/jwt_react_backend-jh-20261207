package com.jhcompany.home.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jhcompany.home.dto.LoginRequestDto;
import com.jhcompany.home.dto.LoginResponseDto;
import com.jhcompany.home.dto.SignupRequestDto;
import com.jhcompany.home.security.JWTUtil;
import com.jhcompany.home.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

	private final UserService userService;
	private final AuthenticationManager authenticationManager;
	private final JWTUtil jwtUtil;
	
	//회원가입 요청
	@PostMapping("/signup")
	public ResponseEntity<String> signup(@Valid @RequestBody SignupRequestDto sdto) { //JSON 타입으로 전송
		userService.signup(sdto.getUsername(), sdto.getPassword());
		
		return ResponseEntity.ok("회원가입 성공");
	}
	
	//로그인 요청
	@PostMapping("/login")
	public ResponseEntity<?> login(@RequestBody LoginRequestDto logindto) {
		try {
			//사용자가 입력한 아이디와 비밀번호 확인 과정
			Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(
						logindto.getUsername(),
						logindto.getPassword())	
			);
			
			//아이디, 비밀번호 인증 성공 후 사용자를 조회
			String username = authentication.getName();
			
			//인증 후 권한 문자열 가져오기
			String role = authentication.getAuthorities()
			.iterator().next().getAuthority().replace("ROLE_", ""); //'ROEL_'을 제거
			
			//토큰 생성 후 전달
			String token = jwtUtil.createToken(username, role);
			
			return ResponseEntity.ok(new LoginResponseDto(token, username));
			
		} catch(Exception e) {
			return ResponseEntity.status(401)
		               .body("아이디 또는 비밀번호가 올바르지 않습니다.");
		}
	}
	
	@GetMapping("/me") //리엑트에서 요청 시, 현재 로그인 중인 사용자의 username 반환
	public ResponseEntity<?> getMe(Authentication authentication) {
		
		return ResponseEntity.ok(
				Map.of("username", authentication.getName())
			);
	}
}
