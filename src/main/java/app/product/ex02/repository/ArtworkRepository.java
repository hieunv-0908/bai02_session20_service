package app.product.ex02.repository;

import app.product.ex02.entity.Artwork;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ArtworkRepository extends JpaRepository<Artwork, Long> {
	List<Artwork> findAll();
}

