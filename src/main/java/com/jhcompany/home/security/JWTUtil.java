package com.jhcompany.home.security;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component //jwt 토큰을 생성해주는 클래스
public class JWTUtil {

	private final SecretKey key;
	private final long expiration;
	
	public JWTUtil(
			@Value("${jwt.secret}") String secret,
			@Value("${jwt.expiration}") long expiration) {
		//application properties에 입력한 jwt 설정을 매개변수로 사용
		this.key = Keys.hmacShaKeyFor(
			secret.getBytes(StandardCharsets.UTF_8)
		);
		this.expiration = expiration;
	}
	
	//jwt 토큰 생성
	public String createToken(String username, String role) {
		Date now = new Date();
		Date expiredDate = new Date(now.getTime() + expiration);
		
		return Jwts.builder()
				.subject(username)
				.claim("role", role)
				.issuedAt(now) //토큰 발급 시간
				.expiration(expiredDate) //토큰 만료 시간
				.signWith(key) //서버에서 서명
				.compact();
	}
	
	//jwt 토큰 검증 및 정보 추출
	public Claims getClaims(String token) {
		
		return Jwts.parser()
				.verifyWith(key)
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}
	
	//토큰 검증 후에 토큰에서 username과 role 추출
	public String getUsername(String token) {
		
		return getClaims(token).getSubject();
	}
	
	public String getRole(String token) {
		
		return getClaims(token).get("role", String.class);
	}
		
}
