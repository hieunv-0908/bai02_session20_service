package app.product.ex02.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class AuthResponse {
	private String accessToken;
	private String refreshToken;
}

