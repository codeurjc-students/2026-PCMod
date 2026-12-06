const MAX_STARS = 5;

export function convertRatingToStars(rating: number) {
  const ratingFormatted = rating.toFixed(0);
  const filled = "★".repeat(Number(ratingFormatted));
  const empty = "☆".repeat(MAX_STARS - Number(ratingFormatted));
  return filled + empty;
}
