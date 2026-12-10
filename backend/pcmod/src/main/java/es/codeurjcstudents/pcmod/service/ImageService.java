package es.codeurjcstudents.pcmod.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import javax.sql.rowset.serial.SerialBlob;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import es.codeurjcstudents.pcmod.model.Image;
import es.codeurjcstudents.pcmod.repository.ImageRepository;

/**
 * Service layer for creating, updating, deleting, and validating {@link Image} entities and binary streams.
 */
@Service
public class ImageService {

  private static final long MAX_SIZE = 10L * 1024L * 1024L; // 10MB
  private static final List<String> ALLOWED_TYPES = List.of("image/jpeg", "image/png", "image/webp");
  private static final String NOT_FOUND_MESSAGE = "Imagen no encontrada.";

  private final ImageRepository imageRepository;

  public ImageService(ImageRepository imageRepository) {
    this.imageRepository = imageRepository;
  }

  /**
   * Retrieves all stored {@link Image} entities.
   *
   * @return List of all {@link Image} entities.
   */
  public List<Image> findAll() {
    return imageRepository.findAll();
  }

  /**
   * Reads binary data from {@code inputStream}, wraps it in a {@link SerialBlob}, and persists a new {@link Image}.
   *
   * @param inputStream Source stream containing the image bytes.
   * @return Saved {@link Image} entity.
   * @throws IOException if reading the stream or creating the {@link SerialBlob} fails.
   */
  public Image createImage(InputStream inputStream) throws IOException {

    Image image = new Image();

    try {
      image.setImageFile(new SerialBlob(inputStream.readAllBytes()));
    } catch (Exception e) {
      throw new IOException("Failed to create image", e);
    }

    imageRepository.save(image);

    return image;
  }

  /**
   * Replaces the binary content of an existing {@link Image} with data read from {@code inputStream}.
   *
   * @param id Identifier of the image to update.
   * @param inputStream Source stream containing the replacement image bytes.
   * @return Updated {@link Image} entity.
   * @throws IOException if reading the stream or creating the {@link SerialBlob} fails.
   * @throws ResponseStatusException with status 404 (Not Found) if no image exists with the given ID.
   */
  public Image replaceImageFile(long id, InputStream inputStream) throws IOException {

    Image image = imageRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, NOT_FOUND_MESSAGE));

    try {
      image.setImageFile(new SerialBlob(inputStream.readAllBytes()));
    } catch (Exception e) {
      throw new IOException("Failed to create image", e);
    }

    imageRepository.save(image);

    return image;
  }

  /**
   * Deletes an existing {@link Image} by ID and returns the entity that was removed.
   *
   * @param id Identifier of the image to delete.
   * @return Deleted {@link Image} entity.
   * @throws ResponseStatusException with status 404 (Not Found) if no image exists with the given ID.
   */
  public Image deleteImage(long id) {

    Image image = imageRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, NOT_FOUND_MESSAGE));
    imageRepository.deleteById(id);

    return image;
  }

  /**
   * Validates that an uploaded image does not exceed 10 MB and uses an allowed content type
   * ({@code image/jpeg}, {@code image/png}, or {@code image/webp}).
   *
   * @param imageField Uploaded multipart file to validate.
   * @throws ResponseStatusException with status 400 (Bad Request) if the file exceeds 10 MB or has an unsupported type.
   */
  public void validate(MultipartFile imageField) {

    if (imageField.getSize() > MAX_SIZE) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El tamaño de la imagen no puede superar los 10MB.");
    }

    String contentType = imageField.getContentType();
    if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
          "El tipo de archivo no es válido. Solo se permiten imágenes JPEG, PNG y WebP.");
    }

  }
}