package app.product.ex02.service;

import app.product.ex02.dto.ArtworkDTO;
import app.product.ex02.entity.Artwork;
import app.product.ex02.repository.ArtworkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArtworkService {

	private final ArtworkRepository artworkRepository;

	public List<ArtworkDTO> getArtworks() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		assert authentication != null;
		List<String> userRoles = authentication.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority)
				.toList();

		String currentUsername = authentication.getName();

		List<Artwork> allArtworks = artworkRepository.findAll();

		return allArtworks.stream()
				.filter(artwork -> {
					if (userRoles.contains("ROLE_ADMIN")) {
						return true;
					}

					if (userRoles.contains("ROLE_ARTIST")) {
						if (artwork.isPublished()) {
							return true;
						}
						return true;
					}

					return false;
				})
				.map(this::convertToDTO)
				.collect(Collectors.toList());
	}

	private ArtworkDTO convertToDTO(Artwork artwork) {
		ArtworkDTO dto = new ArtworkDTO();
		dto.setId(artwork.getId());
		dto.setTitle(artwork.getTitle());
		dto.setDescription(artwork.getDescription());
		dto.setPublished(artwork.isPublished());
		dto.setOwnerId(artwork.getOwnerId());
		return dto;
	}
}

