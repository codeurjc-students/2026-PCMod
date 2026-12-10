const MAX_STARS = 5;

/**
 * Converts a numeric rating into a fixed-length string of filled (`★`) and empty (`☆`) stars
 * up to `MAX_STARS` (`5`), rounding `rating` to the nearest integer.
 *
 * @param rating Numeric rating score to format as stars.
 * @returns String of `5` star characters representing the rounded rating.
 */
export function convertRatingToStars(rating: number) {
  const ratingFormatted = rating.toFixed(0);
  const filled = "★".repeat(Number(ratingFormatted));
  const empty = "☆".repeat(MAX_STARS - Number(ratingFormatted));
  return filled + empty;
}
