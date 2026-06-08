package app.product.ex02.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "token_sessions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class TokenSession {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String refreshTokenValue;
	private boolean isRevoked;
	private boolean isExpired;

	@ManyToOne
	@JoinColumn(name = "account_id")
	private Account account;
}
