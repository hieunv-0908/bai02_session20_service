package app.product.ex02.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "artworks")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Artwork {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String title;
	private String description;
	private boolean isPublished;

	@Column(name = "owner_id")
	private Long ownerId;
}