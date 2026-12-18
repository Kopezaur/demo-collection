import { describe, it, expect } from 'vitest';
import { validateIban, IBAN_REQUIRED_MESSAGE, IBAN_INVALID_MESSAGE } from './ibanValidation';

describe('validateIban', () => {
  it('accepts a valid IBAN, with spaces and lowercase', () => {
    expect(validateIban('DE89 3704 0044 0532 0130 00')).toBe('');
    expect(validateIban('de89370400440532013000')).toBe('');
  });
  it('requires a value', () => {
    expect(validateIban('')).toBe(IBAN_REQUIRED_MESSAGE);
  });
  it('rejects too short and too long values', () => {
    expect(validateIban('DE8937040044053')).toBe('');
    expect(validateIban('DE893704004405')).toBe(IBAN_INVALID_MESSAGE);
    expect(validateIban('DE89' + '1'.repeat(31))).toBe(IBAN_INVALID_MESSAGE);
  });
  it('rejects a wrong prefix', () => {
    expect(validateIban('1234370400440532013000')).toBe(IBAN_INVALID_MESSAGE);
  });
  it('rejects invalid characters', () => {
    expect(validateIban('DE8937040044053201300!')).toBe(IBAN_INVALID_MESSAGE);
  });
});
