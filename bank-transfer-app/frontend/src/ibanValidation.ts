const IBAN_FORMAT = /^[A-Z]{2}[0-9]{2}[A-Z0-9]{11,30}$/;

export const IBAN_REQUIRED_MESSAGE = 'IBAN is required.';
export const IBAN_INVALID_MESSAGE = 'IBAN is invalid.';

export function normalizeIban(raw: string): string {
  return raw.replace(/[\s ]/g, '').toUpperCase();
}

/** Basic format check only (no checksum). Returns an error message, or '' if valid. */
export function validateIban(raw: string): string {
  const iban = normalizeIban(raw);
  if (iban === '') return IBAN_REQUIRED_MESSAGE;
  return IBAN_FORMAT.test(iban) ? '' : IBAN_INVALID_MESSAGE;
}
