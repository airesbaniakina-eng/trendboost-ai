import type { ContentLanguage } from '../types/models.ts';

export interface CalendarDay {
  isoDate: string;
  dayNumber: number;
  weekdayShort: string;
  isCurrentMonth: boolean;
  isToday: boolean;
}

const WEEKDAYS_FR = ['Lun', 'Mar', 'Mer', 'Jeu', 'Ven', 'Sam', 'Dim'];
const WEEKDAYS_EN = ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'];
const MONTHS_FR = [
  'janvier',
  'février',
  'mars',
  'avril',
  'mai',
  'juin',
  'juillet',
  'août',
  'septembre',
  'octobre',
  'novembre',
  'décembre'
];
const MONTHS_EN = [
  'January',
  'February',
  'March',
  'April',
  'May',
  'June',
  'July',
  'August',
  'September',
  'October',
  'November',
  'December'
];

export function toIsoDate(date: Date): string {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
}

export function todayIso(): string {
  return toIsoDate(new Date());
}

export function parseIsoDate(iso: string): Date | null {
  if (!/^\d{4}-\d{2}-\d{2}$/.test(iso.trim())) return null;
  const [y, m, d] = iso.trim().split('-').map(Number);
  const dt = new Date(y, m - 1, d);
  if (dt.getFullYear() !== y || dt.getMonth() !== m - 1 || dt.getDate() !== d) return null;
  return dt;
}

export function isValidIsoDate(iso: string): boolean {
  return parseIsoDate(iso) !== null;
}

export function isValidTime(time: string): boolean {
  if (!/^\d{2}:\d{2}$/.test(time.trim())) return false;
  const [h, m] = time.trim().split(':').map(Number);
  return h >= 0 && h <= 23 && m >= 0 && m <= 59;
}

export function offsetDateIso(iso: string, days: number): string {
  const dt = parseIsoDate(iso) ?? new Date();
  dt.setDate(dt.getDate() + days);
  return toIsoDate(dt);
}

export function startOfWeekIso(iso: string): string {
  const dt = parseIsoDate(iso) ?? new Date();
  const day = dt.getDay(); // 0=Sun..6=Sat
  const mondayOffset = day === 0 ? -6 : 1 - day;
  dt.setDate(dt.getDate() + mondayOffset);
  return toIsoDate(dt);
}

export function weekDaysFor(anchorIso: string, today = todayIso()): CalendarDay[] {
  const mondayIso = startOfWeekIso(anchorIso);
  const monday = parseIsoDate(mondayIso) ?? new Date();
  const days: CalendarDay[] = [];
  for (let i = 0; i < 7; i++) {
    const dt = new Date(monday);
    dt.setDate(monday.getDate() + i);
    const iso = toIsoDate(dt);
    days.push({
      isoDate: iso,
      dayNumber: dt.getDate(),
      weekdayShort: WEEKDAYS_FR[i],
      isCurrentMonth: true,
      isToday: iso === today
    });
  }
  return days;
}

export function monthGridFor(year: number, monthIndex: number, today = todayIso()): CalendarDay[] {
  const firstOfMonth = new Date(year, monthIndex, 1);
  const jsWeekday = firstOfMonth.getDay(); // 0=Sun..6=Sat
  const leadDays = jsWeekday === 0 ? 6 : jsWeekday - 1;
  const start = new Date(year, monthIndex, 1 - leadDays);

  const cells: CalendarDay[] = [];
  for (let i = 0; i < 42; i++) {
    const dt = new Date(start);
    dt.setDate(start.getDate() + i);
    const iso = toIsoDate(dt);
    cells.push({
      isoDate: iso,
      dayNumber: dt.getDate(),
      weekdayShort: WEEKDAYS_FR[i % 7],
      isCurrentMonth: dt.getMonth() === monthIndex,
      isToday: iso === today
    });
  }
  return cells;
}

export function offsetMonth(year: number, monthIndex: number, delta: number): { year: number; month: number } {
  const dt = new Date(year, monthIndex + delta, 1);
  return { year: dt.getFullYear(), month: dt.getMonth() };
}

export function formatMonthTitle(year: number, monthIndex: number, lang: ContentLanguage = 'FR'): string {
  const names = lang === 'EN' ? MONTHS_EN : MONTHS_FR;
  const label = names[monthIndex] ?? '';
  return `${label.charAt(0).toUpperCase()}${label.slice(1)} ${year}`;
}

export function formatWeekRange(weekDays: CalendarDay[], lang: ContentLanguage = 'FR'): string {
  if (weekDays.length === 0) return '';
  const first = parseIsoDate(weekDays[0].isoDate);
  const last = parseIsoDate(weekDays[weekDays.length - 1].isoDate);
  if (!first || !last) return '';
  const months = lang === 'EN' ? MONTHS_EN : MONTHS_FR;
  const m1 = months[first.getMonth()].slice(0, 4);
  const m2 = months[last.getMonth()].slice(0, 4);
  if (first.getMonth() === last.getMonth()) {
    return `${first.getDate()} – ${last.getDate()} ${months[first.getMonth()]} ${last.getFullYear()}`;
  }
  return `${first.getDate()} ${m1}. – ${last.getDate()} ${m2}. ${last.getFullYear()}`;
}

export function formatFriendlyDate(iso: string, lang: ContentLanguage = 'FR'): string {
  const dt = parseIsoDate(iso);
  if (!dt) return iso;
  const dayIdx = dt.getDay() === 0 ? 6 : dt.getDay() - 1;
  const weekday = (lang === 'EN' ? WEEKDAYS_EN : WEEKDAYS_FR)[dayIdx];
  const month = (lang === 'EN' ? MONTHS_EN : MONTHS_FR)[dt.getMonth()];
  return `${weekday}. ${dt.getDate()} ${month}`;
}

export function dayLabelForIndex(dayIndex: number, lang: ContentLanguage = 'FR'): string {
  const labels = lang === 'EN'
    ? ['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday', 'Sunday']
    : ['Lundi', 'Mardi', 'Mercredi', 'Jeudi', 'Vendredi', 'Samedi', 'Dimanche'];
  return labels[((dayIndex % 7) + 7) % 7];
}
