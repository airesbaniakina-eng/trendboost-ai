interface IconProps {
  size?: number;
  color?: string;
}

const base = (size = 18, color = 'currentColor') => ({
  width: size,
  height: size,
  viewBox: '0 0 24 24',
  fill: 'none',
  stroke: color,
  strokeWidth: 2,
  strokeLinecap: 'round' as const,
  strokeLinejoin: 'round' as const,
  'aria-hidden': true
});

export function BoltIcon({ size, color }: IconProps) {
  return (
    <svg {...base(size, color)} fill={color ?? 'currentColor'}>
      <path d="M13 2 4 14h7l-1 8 10-12h-7l1-8z" strokeWidth={1.4} />
    </svg>
  );
}

export function DashboardIcon({ size, color }: IconProps) {
  return (
    <svg {...base(size, color)}>
      <rect x="3" y="3" width="7" height="9" rx="2" />
      <rect x="14" y="3" width="7" height="5" rx="2" />
      <rect x="14" y="12" width="7" height="9" rx="2" />
      <rect x="3" y="16" width="7" height="5" rx="2" />
    </svg>
  );
}

export function SparklesIcon({ size, color }: IconProps) {
  return (
    <svg {...base(size, color)}>
      <path d="m12 3-1.9 5.8a2 2 0 0 1-1.3 1.3L3 12l5.8 1.9a2 2 0 0 1 1.3 1.3L12 21l1.9-5.8a2 2 0 0 1 1.3-1.3L21 12l-5.8-1.9a2 2 0 0 1-1.3-1.3Z" />
    </svg>
  );
}

export function CalendarIcon({ size, color }: IconProps) {
  return (
    <svg {...base(size, color)}>
      <rect x="3" y="4" width="18" height="18" rx="3" />
      <path d="M16 2v4M8 2v4M3 10h18" />
    </svg>
  );
}

export function HistoryIcon({ size, color }: IconProps) {
  return (
    <svg {...base(size, color)}>
      <path d="M3 12a9 9 0 1 0 3-6.7L3 8" />
      <path d="M3 3v5h5" />
      <path d="M12 7v5l4 2" />
    </svg>
  );
}

export function CrownIcon({ size, color }: IconProps) {
  return (
    <svg {...base(size, color)}>
      <path d="m2 7 4.5 4L12 4l5.5 7L22 7l-2 12H4L2 7z" />
    </svg>
  );
}

export function ScriptIcon({ size, color }: IconProps) {
  return (
    <svg {...base(size, color)}>
      <rect x="3" y="5" width="18" height="14" rx="2" />
      <path d="M7 9h6M7 13h10M7 16h4" />
    </svg>
  );
}

export function HashIcon({ size, color }: IconProps) {
  return (
    <svg {...base(size, color)}>
      <path d="M4 9h16M4 15h16M10 3 8 21M16 3l-2 18" />
    </svg>
  );
}

export function BulbIcon({ size, color }: IconProps) {
  return (
    <svg {...base(size, color)}>
      <path d="M9 18h6M10 22h4M12 2a7 7 0 0 0-4 12.7c.7.6 1 1.4 1 2.3h6c0-.9.3-1.7 1-2.3A7 7 0 0 0 12 2z" />
    </svg>
  );
}

export function TextIcon({ size, color }: IconProps) {
  return (
    <svg {...base(size, color)}>
      <path d="M4 6h16M4 12h12M4 18h8" />
    </svg>
  );
}

export function CopyIcon({ size, color }: IconProps) {
  return (
    <svg {...base(size, color)}>
      <rect x="9" y="9" width="13" height="13" rx="2" />
      <path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1" />
    </svg>
  );
}

export function CheckIcon({ size, color }: IconProps) {
  return (
    <svg {...base(size, color)}>
      <path d="m20 6-11 11-5-5" />
    </svg>
  );
}

export function HeartIcon({ size, color, filled }: IconProps & { filled?: boolean }) {
  return (
    <svg {...base(size, color)} fill={filled ? color ?? 'currentColor' : 'none'}>
      <path d="M20.8 4.6a5.5 5.5 0 0 0-7.8 0L12 5.7l-1-1a5.5 5.5 0 0 0-7.8 7.8l1 1L12 21l7.8-7.5 1-1a5.5 5.5 0 0 0 0-7.9z" />
    </svg>
  );
}

export function BookmarkIcon({ size, color }: IconProps) {
  return (
    <svg {...base(size, color)}>
      <path d="M19 21l-7-5-7 5V5a2 2 0 0 1 2-2h10a2 2 0 0 1 2 2z" />
    </svg>
  );
}

export function TrashIcon({ size, color }: IconProps) {
  return (
    <svg {...base(size, color)}>
      <path d="M3 6h18M8 6V4h8v2M19 6l-1 14H6L5 6" />
    </svg>
  );
}

export function EditIcon({ size, color }: IconProps) {
  return (
    <svg {...base(size, color)}>
      <path d="M12 20h9M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4Z" />
    </svg>
  );
}

export function PlusIcon({ size, color }: IconProps) {
  return (
    <svg {...base(size, color)}>
      <path d="M12 5v14M5 12h14" />
    </svg>
  );
}

export function RefreshIcon({ size, color }: IconProps) {
  return (
    <svg {...base(size, color)}>
      <path d="M21 12a9 9 0 0 0-15-6.7L3 8" />
      <path d="M3 3v5h5" />
      <path d="M3 12a9 9 0 0 0 15 6.7L21 16" />
      <path d="M16 16h5v5" />
    </svg>
  );
}

export function SearchIcon({ size, color }: IconProps) {
  return (
    <svg {...base(size, color)}>
      <circle cx="11" cy="11" r="7" />
      <path d="m20 20-3.5-3.5" />
    </svg>
  );
}

export function CloseIcon({ size, color }: IconProps) {
  return (
    <svg {...base(size, color)}>
      <path d="M18 6 6 18M6 6l12 12" />
    </svg>
  );
}

export function ChevronRightIcon({ size, color }: IconProps) {
  return (
    <svg {...base(size, color)}>
      <path d="m9 18 6-6-6-6" />
    </svg>
  );
}

export function ChevronLeftIcon({ size, color }: IconProps) {
  return (
    <svg {...base(size, color)}>
      <path d="m15 18-6-6 6-6" />
    </svg>
  );
}

export function ShieldIcon({ size, color }: IconProps) {
  return (
    <svg {...base(size, color)}>
      <path d="M12 2 4 5v6c0 5.3 3.4 9.9 8 11 4.6-1.1 8-5.7 8-11V5l-8-3z" />
      <path d="m9 12 2 2 4-4" />
    </svg>
  );
}

export function LockIcon({ size, color }: IconProps) {
  return (
    <svg {...base(size, color)}>
      <rect x="4" y="11" width="16" height="10" rx="2" />
      <path d="M8 11V7a4 4 0 0 1 8 0v4" />
    </svg>
  );
}

export function RocketIcon({ size, color }: IconProps) {
  return (
    <svg {...base(size, color)}>
      <path d="M4.5 16.5c-1.5 1.3-2 5-2 5s3.7-.5 5-2c.7-.8.7-2.1-.1-2.9a2.1 2.1 0 0 0-2.9-.1z" />
      <path d="m12 15-3-3a22 22 0 0 1 2-3.9A12.9 12.9 0 0 1 22 2c0 2.7-.8 7.5-6 11a22.4 22.4 0 0 1-4 2z" />
    </svg>
  );
}

export function ReplayIcon({ size, color }: IconProps) {
  return (
    <svg {...base(size, color)}>
      <path d="M3 12a9 9 0 1 0 3-6.7L3 8" />
      <path d="M3 3v5h5" />
    </svg>
  );
}
