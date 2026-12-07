package com.jhcompany.home.service;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.jhcompany.home.security.JWTUtil;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JWTAuthenticationFilter extends OncePerRequestFilter {

	private final JWTUtil jwtUtil;
	private final CustomUserDetailsService userDetailsService;
	
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		
		//react에서 보낸 Authorization 헤더 저장
		String header = request.getHeader("Authorization");
		
		if(header != null && header.startsWith("Bearer ")) {
			//Bearer 다음에 오는 실제 jwt 토큰 문자열 추출
			String token = header.substring(7);
			
			try {
				//토큰 검증(위조 여부 확인) 후에 username 추출
				String username = jwtUtil.getUsername(token);
				
				//오늘 출입 허가 명단에 이름을 올리는 작업
				if(SecurityContextHolder.getContext().getAuthentication() == null) {
					UserDetails userDetails = userDetailsService.loadUserByUsername(username);
					
					UsernamePasswordAuthenticationToken authentication =
							new UsernamePasswordAuthenticationToken(
									userDetails,
									null,
									userDetails.getAuthorities());
					authentication.setDetails(
							new WebAuthenticationDetailsSource()
							.buildDetails(request)							
							);
					
					SecurityContextHolder.getContext()
						.setAuthentication(authentication);
				}
			} catch(Exception e) { //출입증이 불량일 경우, 출입 허가 없이 초기화
				SecurityContextHolder.clearContext();
			}
		}
		//검사가 끝났으니 다음 컨트롤러 요청으로 보내기
		filterChain.doFilter(request, response);
		
	}
	
	
}
