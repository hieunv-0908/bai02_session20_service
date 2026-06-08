package app.product.ex02.controller;

import app.product.ex02.dto.ArtworkDTO;
import app.product.ex02.service.ArtworkService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/gallery")
@RequiredArgsConstructor
public class ArtworkController {

	private final ArtworkService artworkService;

	@GetMapping("/artworks")
	public ResponseEntity<List<ArtworkDTO>> getArtworks() {
		List<ArtworkDTO> artworks = artworkService.getArtworks();
		return ResponseEntity.ok(artworks);
	}
}

