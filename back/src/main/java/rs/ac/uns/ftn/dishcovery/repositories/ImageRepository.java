package rs.ac.uns.ftn.dishcovery.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import rs.ac.uns.ftn.dishcovery.models.Image;

import java.util.UUID;

public interface ImageRepository extends JpaRepository<Image, UUID> {
}