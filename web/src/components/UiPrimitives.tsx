import type { AiToolType } from '../types/models.ts';
import { BoltIcon, BulbIcon, HashIcon, ScriptIcon, TextIcon } from './Icons.tsx';

export function LogoMark({ size = 36 }: { size?: number }) {
  return (
    <span className="logo-mark" style={{ width: size, height: size }} aria-label="Logo TrendBoost AI">
      <BoltIcon size={Math.round(size * 0.58)} color="#F8FAFC" />
    </span>
  );
}

export function StatusPill({
  text,
  bg = '#102A54',
  color = '#38BDF8'
}: {
  text: string;
  bg?: string;
  color?: string;
}) {
  return (
    <span className="pill" style={{ background: bg, color }}>
      {text}
    </span>
  );
}

export function ToolIcon({ tool, size = 20, color }: { tool: AiToolType; size?: number; color?: string }) {
  if (tool === 'SCRIPT') return <ScriptIcon size={size} color={color} />;
  if (tool === 'HASHTAGS') return <HashIcon size={size} color={color} />;
  if (tool === 'IDEAS') return <BulbIcon size={size} color={color} />;
  return <TextIcon size={size} color={color} />;
}

export function ErrorBanner({ message }: { message: string }) {
  return (
    <div className="error-banner" role="alert">
      <span style={{ fontWeight: 700 }}>!</span>
      <span>{message}</span>
    </div>
  );
}

export function LoadingSkeleton({ lines = 3 }: { lines?: number }) {
  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }} aria-busy="true" aria-label="Chargement en cours">
      {Array.from({ length: lines }, (_, i) => (
        <div
          key={i}
          className="skeleton-line"
          style={{
            height: i === 0 ? 18 : 14,
            width: i === lines - 1 ? '68%' : i % 2 === 0 ? '96%' : '84%'
          }}
        />
      ))}
    </div>
  );
}
