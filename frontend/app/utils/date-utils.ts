/**
 * Formats a date string into `dd/mm/aaaa-hh:mm` using the `es-ES` locale, 24-hour clock
 * (`hour12: false`), and the `Europe/Madrid` timezone, returning the original `date` string
 * if parsing fails.
 *
 * @param date Date string accepted by `new Date(date)`.
 * @returns Formatted date string, or the original `date` value if invalid.
 */
export function formatDate(date: string): string {
  const parsedDate = new Date(date);

  if (Number.isNaN(parsedDate.getTime())) {
    return date;
  }

  return parsedDate
    .toLocaleString("es-ES", {
      year: "numeric",
      month: "2-digit",
      day: "2-digit",
      hour: "2-digit",
      minute: "2-digit",
      hour12: false,
      timeZone: "Europe/Madrid",
    })
    .replace(", ", "-");
}