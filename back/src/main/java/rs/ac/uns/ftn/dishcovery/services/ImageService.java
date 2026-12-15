package rs.ac.uns.ftn.dishcovery.services;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import rs.ac.uns.ftn.dishcovery.dto.image.ImageResponse;
import rs.ac.uns.ftn.dishcovery.models.Image;
import rs.ac.uns.ftn.dishcovery.repositories.ImageRepository;

import java.io.IOException;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ImageService {

    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp");

    private final ImageRepository imageRepository;
    private final ReportContentService reportContent;


    public ImageResponse upload(MultipartFile file) {
        return toResponse(store(file));
    }

    public Image store(MultipartFile file) {
        if (file.isEmpty())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is empty");

        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType))
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "Only JPEG, PNG and WebP images are allowed");

        try {
            return imageRepository.save(
                    new Image(file.getOriginalFilename(), contentType, file.getBytes()));
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not read file");
        }
    }

    @Transactional(readOnly = true)
    public Image getImage(UUID id) {
        return imageRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found"));
    }

    @Transactional(readOnly = true)
    public ImageResponse getMetadata(UUID id) {
        return toResponse(getImage(id));
    }

    public void delete(UUID id) {
        Image image = getImage(id);
        reportContent.beforeImageDeletion(id);
        imageRepository.delete(image);
    }

    private ImageResponse toResponse(Image image) {
        return new ImageResponse(
                image.getId(),
                image.getFileName(),
                image.getContentType(),
                image.getSizeBytes(),
                image.getUploadedAt()
        );
    }
}