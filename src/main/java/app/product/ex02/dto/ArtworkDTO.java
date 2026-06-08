package app.product.ex02.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ArtworkDTO {
	private Long id;
	private String title;
	private String description;
	private boolean isPublished;
	private Long ownerId;
}

