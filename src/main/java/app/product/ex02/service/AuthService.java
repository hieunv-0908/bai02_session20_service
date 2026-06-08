package app.product.ex02.service;


import app.product.ex02.dto.AuthResponse;
import app.product.ex02.dto.LoginRequest;
import app.product.ex02.entity.Account;
import app.product.ex02.entity.Role;
import app.product.ex02.entity.TokenSession;
import app.product.ex02.repository.AccountRepository;
import app.product.ex02.repository.TokenSessionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final AccountRepository accountRepo;
	private final TokenSessionRepository tokenSessionRepo;
	private final JwtService jwtService;
	private final PasswordEncoder passwordEncoder;

	@Transactional
	public AuthResponse login(LoginRequest request) {
		Account account = accountRepo.findByUsername(request.getUsername())
				                  .orElseThrow(() -> new RuntimeException("User not found"));

		if (!passwordEncoder.matches(request.getPassword(), account.getPassword())) {
			throw new RuntimeException("Invalid credentials");
		}

		List<String> roles = account.getRoles().stream()
				                     .map(Role::getRoleName)
				                     .collect(Collectors.toList());

		String accessToken = jwtService.generateAccessToken(account.getUsername(), roles);
		String refreshToken = jwtService.generateRefreshToken(account.getUsername());

		TokenSession session = new TokenSession(null, refreshToken, false, false, account);
		tokenSessionRepo.save(session);

		return new AuthResponse(accessToken, refreshToken);
	}

	@Transactional
	public void logout(String currentRefreshToken) {
		List<TokenSession> activeSessions = tokenSessionRepo.findByRefreshTokenValue(currentRefreshToken);

		List<TokenSession> revokedSessions = activeSessions.stream()
				                                     .peek(session -> session.setRevoked(true))
				                                     .collect(Collectors.toList());

		tokenSessionRepo.saveAll(revokedSessions);
	}

	@Transactional
	public AuthResponse refresh(String refreshToken) {
		TokenSession session = tokenSessionRepo.findByRefreshTokenValueAndIsRevokedFalseAndIsExpiredFalse(refreshToken)
				                       .orElseThrow(() -> new RuntimeException("Invalid or revoked refresh token"));

		Account account = session.getAccount();
		List<String> roles = account.getRoles().stream()
				                     .map(Role::getRoleName)
				                     .collect(Collectors.toList());

		String newAccessToken = jwtService.generateAccessToken(account.getUsername(), roles);
		return new AuthResponse(newAccessToken, refreshToken);
	}
}
