const MONTHS = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];

export function formatDisplayDate(iso: string | null | undefined): string {
  if (!iso) return 'Not Set';
  const datePart = iso.slice(0, 10);
  const [y, m, d] = datePart.split('-').map(Number);
  if (!y || !m || !d) return iso;
  return `${String(d).padStart(2, '0')} ${MONTHS[m - 1] ?? ''} ${y}`;
}

export function formatNumericDate(iso: string | null | undefined): string {
  if (!iso) return '-';
  const datePart = iso.slice(0, 10);
  const [y, m, d] = datePart.split('-');
  if (!y || !m || !d) return iso;
  return `${d}-${m}-${y}`;
}

export function formatTimestamp(iso: string | null | undefined): string {
  if (!iso) return '';
  const dt = new Date(iso);
  if (Number.isNaN(dt.getTime())) return iso;
  const dateStr = formatDisplayDate(dt.toISOString());
  const timeStr = dt.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  return `${dateStr}, ${timeStr}`;
}

export function getAvatarSrc(profileImage: string | null | undefined, _gender?: string | null | undefined): string {
  return profileImage || '';
}

export function getInitials(fullName: string | null | undefined): string {
  const cleaned = (fullName || '').trim();
  if (!cleaned) return 'U';
  const parts = cleaned.split(/\s+/).filter(Boolean);
  if (parts.length === 1) {
    return parts[0].slice(0, 2).toUpperCase();
  }
  return `${parts[0][0] ?? ''}${parts[parts.length - 1][0] ?? ''}`.toUpperCase();
}

export function formatRoleLabel(role: string | null | undefined): string {
  switch ((role || '').toUpperCase()) {
    case 'ADMIN':
      return 'Administrator';
    case 'SEEKER':
      return 'Blood Seeker';
    case 'DONOR':
      return 'Verified Donor';
    default:
      return 'Member';
  }
}

export function todayPlusDays(days: number): string {
  const d = new Date();
  d.setDate(d.getDate() + days);
  return d.toISOString().slice(0, 10);
}

export function readImageFileAsDataUrl(file: File): Promise<string> {
  return new Promise((resolve, reject) => {
    if (!['image/png', 'image/jpeg', 'image/webp'].includes(file.type)) {
      reject(new Error('Please select a PNG, JPG, or WEBP image.'));
      return;
    }
    if (file.size > 2 * 1024 * 1024) {
      reject(new Error('Image size must be under 2 MB.'));
      return;
    }
    const reader = new FileReader();
    reader.onload = () => resolve(String(reader.result));
    reader.onerror = () => reject(new Error('Failed to read image file.'));
    reader.readAsDataURL(file);
  });
}
