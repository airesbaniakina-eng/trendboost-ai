import { useState } from 'react';
import {
  descriptionToClipboardText,
  ideaToClipboardText,
  parseDescriptions,
  parseHashtags,
  parseIdeas,
  parseScriptSections
} from '../data/parsers.ts';
import type { AiToolType, ContentLanguage } from '../types/models.ts';
import { CheckIcon, CopyIcon } from './Icons.tsx';
import { StatusPill } from './UiPrimitives.tsx';

export function ToolResultView({
  toolType,
  rawText,
  language,
  onCopyText
}: {
  toolType: AiToolType;
  rawText: string;
  language: ContentLanguage;
  onCopyText: (text: string, message: string) => void;
}) {
  const [copiedKey, setCopiedKey] = useState<string | null>(null);

  const flashCopy = (key: string, text: string, msg: string) => {
    onCopyText(text, msg);
    setCopiedKey(key);
    window.setTimeout(() => setCopiedKey((prev) => (prev === key ? null : prev)), 1800);
  };

  if (toolType === 'SCRIPT') {
    const { sections, footnote } = parseScriptSections(rawText);
    return (
      <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
        {sections.map((section, idx) => (
          <div
            key={`${section.title}-${idx}`}
            style={{
              background: '#070B18',
              border: '1px solid #243458',
              borderRadius: 14,
              padding: 14
            }}
          >
            <div style={{ fontSize: 11, fontWeight: 700, color: '#38BDF8', letterSpacing: '0.06em', marginBottom: 6 }}>
              {section.title}
            </div>
            <div style={{ fontSize: 14, color: '#F8FAFC', lineHeight: 1.55, whiteSpace: 'pre-wrap' }}>
              {section.body}
            </div>
          </div>
        ))}
        {footnote && <p style={{ fontSize: 12, color: '#94A3B8' }}>{footnote}</p>}
      </div>
    );
  }

  if (toolType === 'HASHTAGS') {
    const parsed = parseHashtags(rawText, language);
    const colors = {
      POPULAR: { bg: '#102A54', color: '#38BDF8' },
      NICHE: { bg: '#2B184B', color: '#A855F7' },
      DESCRIPTIVE: { bg: '#063427', color: '#10B981' }
    };

    return (
      <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        {parsed.groups.map((group) => {
          const palette = colors[group.kind];
          const groupKey = `group_${group.kind}`;
          const isCopied = copiedKey === groupKey;
          return (
            <div
              key={group.kind}
              style={{
                background: '#070B18',
                border: `1px solid ${palette.color}44`,
                borderRadius: 14,
                padding: 14,
                display: 'flex',
                flexDirection: 'column',
                gap: 10
              }}
            >
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 8 }}>
                <StatusPill text={`${group.title} (${group.hashtags.length})`} bg={palette.bg} color={palette.color} />
                <button
                  type="button"
                  className="btn-ghost"
                  style={{ color: isCopied ? '#10B981' : palette.color, minHeight: 36 }}
                  onClick={() =>
                    flashCopy(
                      groupKey,
                      group.hashtags.join(' '),
                      language === 'EN'
                        ? `${group.hashtags.length} ${group.title} hashtags copied!`
                        : `${group.hashtags.length} hashtags ${group.title} copiés !`
                    )
                  }
                >
                  {isCopied ? <CheckIcon size={14} /> : <CopyIcon size={14} />}
                  {isCopied ? (language === 'EN' ? 'Copied' : 'Copié') : language === 'EN' ? 'Copy' : 'Copier'}
                </button>
              </div>
              <div className="chip-row">
                {group.hashtags.map((tag) => {
                  const tagCopied = copiedKey === tag;
                  return (
                    <button
                      key={tag}
                      type="button"
                      className="chip"
                      style={{
                        borderColor: tagCopied ? '#10B981' : `${palette.color}55`,
                        color: tagCopied ? '#10B981' : '#F8FAFC',
                        background: tagCopied ? '#063427' : palette.bg
                      }}
                      title={language === 'EN' ? `Copy ${tag}` : `Copier ${tag}`}
                      onClick={() =>
                        flashCopy(
                          tag,
                          tag,
                          language === 'EN' ? `${tag} copied!` : `${tag} copié !`
                        )
                      }
                    >
                      {tagCopied ? <CheckIcon size={13} color="#10B981" /> : null}
                      {tag}
                    </button>
                  );
                })}
              </div>
            </div>
          );
        })}

        {parsed.tip && (
          <div
            style={{
              background: '#0D1426',
              border: '1px solid #243458',
              borderRadius: 12,
              padding: 12,
              fontSize: 13,
              color: '#CBD5E1'
            }}
          >
            <strong style={{ color: '#F59E0B' }}>
              {language === 'EN' ? 'Algorithm tip: ' : 'Astuce algorithme : '}
            </strong>
            {parsed.tip}
          </div>
        )}
        {parsed.footnote && <p style={{ fontSize: 12, color: '#94A3B8' }}>{parsed.footnote}</p>}
      </div>
    );
  }

  if (toolType === 'IDEAS') {
    const { ideas, footnote } = parseIdeas(rawText);
    return (
      <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
        {ideas.map((idea) => {
          const key = `idea_${idea.number}`;
          const isCopied = copiedKey === key;
          return (
            <div
              key={key}
              style={{
                background: '#070B18',
                border: '1px solid #243458',
                borderRadius: 14,
                padding: 14,
                display: 'flex',
                flexDirection: 'column',
                gap: 6
              }}
            >
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: 8 }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                  <StatusPill text={`#${idea.number}`} bg="#102A54" color="#38BDF8" />
                  <h4 style={{ fontSize: 15, color: '#F8FAFC' }}>{idea.title}</h4>
                </div>
                <button
                  type="button"
                  className="btn-icon"
                  aria-label={language === 'EN' ? `Copy idea ${idea.number}` : `Copier l’idée ${idea.number}`}
                  onClick={() =>
                    flashCopy(
                      key,
                      ideaToClipboardText(idea, language),
                      language === 'EN' ? `Idea #${idea.number} copied!` : `Idée n°${idea.number} copiée !`
                    )
                  }
                >
                  {isCopied ? <CheckIcon size={16} color="#10B981" /> : <CopyIcon size={16} color="#38BDF8" />}
                </button>
              </div>
              {idea.description && <p style={{ fontSize: 13, color: '#CBD5E1', lineHeight: 1.5 }}>{idea.description}</p>}
              {idea.hook && (
                <p style={{ fontSize: 13, color: '#E9D5FF' }}>
                  <strong style={{ color: '#A855F7' }}>Hook : </strong>
                  {idea.hook}
                </p>
              )}
              {idea.format && (
                <span style={{ fontSize: 12, color: '#38BDF8', fontWeight: 500 }}>
                  {language === 'EN' ? 'Format: ' : 'Format : '}
                  {idea.format}
                </span>
              )}
            </div>
          );
        })}
        {footnote && <p style={{ fontSize: 12, color: '#94A3B8' }}>{footnote}</p>}
      </div>
    );
  }

  // DESCRIPTION
  const { descriptions, footnote } = parseDescriptions(rawText);
  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
      {descriptions.map((item) => {
        const key = `desc_${item.number}`;
        const isCopied = copiedKey === key;
        return (
          <div
            key={key}
            style={{
              background: '#070B18',
              border: '1px solid #243458',
              borderRadius: 14,
              padding: 14,
              display: 'flex',
              flexDirection: 'column',
              gap: 8
            }}
          >
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: 8 }}>
              <StatusPill text={`#${item.number} • ${item.style || 'Légende'}`} bg="#063427" color="#10B981" />
              <button
                type="button"
                className="btn-icon"
                aria-label={
                  language === 'EN' ? `Copy description ${item.number}` : `Copier la description ${item.number}`
                }
                onClick={() =>
                  flashCopy(
                    key,
                    descriptionToClipboardText(item),
                    language === 'EN'
                      ? `Description #${item.number} copied!`
                      : `Description n°${item.number} copiée !`
                  )
                }
              >
                {isCopied ? <CheckIcon size={16} color="#10B981" /> : <CopyIcon size={16} color="#38BDF8" />}
              </button>
            </div>
            {item.opening && <p style={{ fontSize: 14, fontWeight: 600, color: '#F8FAFC' }}>{item.opening}</p>}
            {item.body && <p style={{ fontSize: 13, color: '#CBD5E1', lineHeight: 1.5 }}>{item.body}</p>}
            {item.cta && <p style={{ fontSize: 13, color: '#38BDF8', fontWeight: 600 }}>{item.cta}</p>}
            {item.hashtags && <p style={{ fontSize: 12, color: '#A855F7', wordBreak: 'break-word' }}>{item.hashtags}</p>}
          </div>
        );
      })}
      {footnote && <p style={{ fontSize: 12, color: '#94A3B8' }}>{footnote}</p>}
    </div>
  );
}
