package es.codeurjcstudents.pcmod.model;

import java.sql.Blob;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;

/**
 * JPA entity representing a stored image binary in the system.
 */
@Entity
public class Image {

  /**
   * Primary key identifier of the image.
   */
  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  private Long id;

  /**
   * Binary content of the image persisted as a large object ({@link Blob}).
   */
  @Lob
  private Blob imageFile;

  public Image() {
  }

  /**
   * Creates an image entity with the given binary content.
   *
   * @param imageFile Binary image data.
   */
  public Image(Blob imageFile) {
    this.imageFile = imageFile;
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Blob getImageFile() {
    return imageFile;
  }

  public void setImageFile(Blob imageFile) {
    this.imageFile = imageFile;
  }

  @Override
  public String toString() {
    return "Image [id=" + id + "]";
  }
}