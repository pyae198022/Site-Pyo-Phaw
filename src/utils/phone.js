// Myanmar mobile only: +959 + 8–9 digits (national 09XXXXXXXXX / 9XXXXXXXXX).
const MYANMAR_MOBILE = /^\+959[0-9]{8,9}$/;

// Mirrors MyanmarPhoneNumber.normalize on the Spring Boot backend.
// Returns { value } with the E.164 number, or { error } with a message.
export function normalizeMyanmarPhone(raw) {
  if (raw == null || String(raw).trim() === '') {
    return { error: 'Phone number is required' };
  }

  let digits = '';
  let plus = false;
  for (const ch of String(raw)) {
    if (ch === '+' && digits === '' && !plus) {
      plus = true;
      continue;
    }
    if (ch >= '0' && ch <= '9') {
      digits += ch;
    } else if (!/\s/.test(ch) && !'-().'.includes(ch)) {
      return { error: 'Enter a Myanmar phone number starting with 09' };
    }
  }

  let normalized;
  if (plus) normalized = '+' + digits;
  else if (digits.startsWith('00')) normalized = '+' + digits.slice(2);
  else if (digits.startsWith('95')) normalized = '+' + digits;
  else if (digits.startsWith('0')) normalized = '+95' + digits.slice(1);
  else if (digits.startsWith('9')) normalized = '+95' + digits;
  else normalized = '+' + digits;

  if (!MYANMAR_MOBILE.test(normalized)) {
    return { error: 'Enter a Myanmar phone number starting with 09' };
  }
  return { value: normalized };
}

// Legacy email accounts sign in through the same phone field.
export function isLegacyEmailIdentifier(value) {
  return String(value || '').includes('@');
}
