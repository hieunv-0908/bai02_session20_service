package app.product.ex02.repository;

import app.product.ex02.entity.Account;
import app.product.ex02.entity.TokenSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TokenSessionRepository extends JpaRepository<TokenSession, Long> {
	List<TokenSession> findByRefreshTokenValue(String refreshTokenValue);
	Optional<TokenSession> findByRefreshTokenValueAndIsRevokedFalseAndIsExpiredFalse(String refreshTokenValue);
	List<TokenSession> findByAccount(Account account);
}
