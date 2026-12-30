import type { ContentLanguage } from '../types/models.ts';

export interface HashtagGroup {
  kind: 'POPULAR' | 'NICHE' | 'DESCRIPTIVE';
  title: string;
  hashtags: string[];
}

export interface ParsedHashtags {
  groups: HashtagGroup[];
  tip: string;
  footnote: string;
  allHashtags: string[];
}

export interface VideoIdea {
  number: number;
  title: string;
  description: string;
  hook: string;
  format: string;
}

export interface VideoDescription {
  number: number;
  style: string;
  opening: string;
  body: string;
  cta: string;
  hashtags: string;
}

export interface ScriptSection {
  title: string;
  body: string;
}

function splitFootnote(raw: string): { main: string; footnote: string } {
  const parts = raw.split(/\n\s*—\s*\n/);
  return {
    main: (parts[0] ?? '').trim(),
    footnote: parts.slice(1).join('\n').trim()
  };
}

export function parseScriptSections(raw: string): { sections: ScriptSection[]; footnote: string } {
  const { main, footnote } = splitFootnote(raw);
  const sections: ScriptSection[] = [];
  let currentTitle = '';
  let lines: string[] = [];

  const isHeader = (line: string): boolean => {
    const trimmed = line.trim();
    if (!trimmed || trimmed.length > 48) return false;
    const cleaned = trimmed.replace(/[*#:]/g, '').trim();
    if (cleaned.length < 3) return false;
    return /^[A-ZÀ-Ÿ0-9\s()–\-/]+$/.test(cleaned) && /[A-ZÀ-Ÿ]{3}/.test(cleaned);
  };

  for (const rawLine of main.split('\n')) {
    const line = rawLine.trim();
    if (!line) {
      if (lines.length > 0 && lines[lines.length - 1] !== '') lines.push('');
      continue;
    }
    if (isHeader(line)) {
      if (currentTitle && lines.length > 0) {
        sections.push({ title: currentTitle, body: lines.join('\n').trim() });
      }
      currentTitle = line.replace(/\*\*/g, '').replace(/:$/, '').trim();
      lines = [];
    } else {
      lines.push(rawLine.trimEnd());
    }
  }
  if (currentTitle && lines.length > 0) {
    sections.push({ title: currentTitle, body: lines.join('\n').trim() });
  }
  if (sections.length === 0 && main) {
    sections.push({ title: 'SCRIPT', body: main });
  }
  return { sections, footnote };
}

export function parseHashtags(raw: string, language: ContentLanguage): ParsedHashtags {
  const { main, footnote } = splitFootnote(raw);
  const popular: string[] = [];
  const niche: string[] = [];
  const descriptive: string[] = [];
  const seen = new Set<string>();
  const tipLines: string[] = [];
  let bucket: 'POPULAR' | 'NICHE' | 'DESCRIPTIVE' | 'TIP' | null = null;

  const tagRegex = /#[\p{L}\p{N}_]+/gu;

  for (const rawLine of main.split('\n')) {
    const line = rawLine.trim();
    if (!line) continue;
    const upper = line.toUpperCase();
    const hasTags = /#[\p{L}\p{N}_]+/u.test(line);

    if (!hasTags && (upper.includes('POPULAIRE') || upper.includes('POPULAR'))) {
      bucket = 'POPULAR';
      continue;
    }
    if (!hasTags && upper.includes('NICHE')) {
      bucket = 'NICHE';
      continue;
    }
    if (!hasTags && (upper.includes('DESCRIPTIF') || upper.includes('DESCRIPTIVE'))) {
      bucket = 'DESCRIPTIVE';
      continue;
    }
    if (!hasTags && (upper.includes('ASTUCE') || upper.includes('ALGORITHM TIP') || upper.startsWith('TIP'))) {
      bucket = 'TIP';
      continue;
    }

    if (bucket === 'TIP') {
      tipLines.push(line);
      continue;
    }

    const matches = line.match(tagRegex) ?? [];
    for (const token of matches) {
      const key = token.toLowerCase();
      if (seen.has(key)) continue;
      seen.add(key);
      if (bucket === 'POPULAR') popular.push(token);
      else if (bucket === 'NICHE') niche.push(token);
      else if (bucket === 'DESCRIPTIVE') descriptive.push(token);
      else {
        if (popular.length < 7) popular.push(token);
        else if (niche.length < 7) niche.push(token);
        else descriptive.push(token);
      }
    }
  }

  const rawGroups: HashtagGroup[] = [
    {
      kind: 'POPULAR',
      title: language === 'EN' ? 'Popular' : 'Populaires',
      hashtags: popular
    },
    {
      kind: 'NICHE',
      title: language === 'EN' ? 'Niche' : 'De niche',
      hashtags: niche
    },
    {
      kind: 'DESCRIPTIVE',
      title: language === 'EN' ? 'Descriptive' : 'Descriptifs',
      hashtags: descriptive
    }
  ];
  const groups = rawGroups.filter((g) => g.hashtags.length > 0);

  return {
    groups,
    tip: tipLines.join(' ').trim(),
    footnote,
    allHashtags: groups.flatMap((g) => g.hashtags)
  };
}

export function ideaToClipboardText(idea: VideoIdea, language: ContentLanguage): string {
  if (language === 'EN') {
    return [
      `${idea.number}. ${idea.title}`,
      idea.description ? `Description: ${idea.description}` : '',
      idea.hook ? `Opening Hook: ${idea.hook}` : '',
      idea.format ? `Recommended Format: ${idea.format}` : ''
    ]
      .filter(Boolean)
      .join('\n');
  }
  return [
    `${idea.number}. ${idea.title}`,
    idea.description ? `Description : ${idea.description}` : '',
    idea.hook ? `Hook d’ouverture : ${idea.hook}` : '',
    idea.format ? `Format recommandé : ${idea.format}` : ''
  ]
    .filter(Boolean)
    .join('\n');
}

export function parseIdeas(raw: string): { ideas: VideoIdea[]; footnote: string } {
  const { main, footnote } = splitFootnote(raw);
  const ideas: VideoIdea[] = [];
  let current: Partial<VideoIdea> | null = null;

  const flush = () => {
    if (current && current.title) {
      ideas.push({
        number: current.number ?? ideas.length + 1,
        title: current.title.trim(),
        description: (current.description ?? '').trim(),
        hook: (current.hook ?? '').trim(),
        format: (current.format ?? '').trim()
      });
    }
    current = null;
  };

  for (const rawLine of main.split('\n')) {
    const line = rawLine.trim();
    if (!line) continue;
    const header = /^(?:ID[EÉ]E|IDEA)\s+(\d+)\b/i.exec(line);
    if (header) {
      flush();
      current = { number: Number(header[1]), title: '', description: '', hook: '', format: '' };
      continue;
    }
    if (!current) continue;
    const kv = /^([A-Za-zÀ-ÿ\s'()-]+?)\s*:\s*(.+)$/.exec(line);
    if (!kv) continue;
    const label = kv[1].trim().toUpperCase();
    const value = kv[2].trim();
    if (label.startsWith('TITRE') || label.startsWith('TITLE')) current.title = value;
    else if (label.startsWith('DESCRIPTION')) current.description = value;
    else if (label.startsWith('HOOK')) current.hook = value;
    else if (label.startsWith('FORMAT')) current.format = value;
  }
  flush();
  return { ideas, footnote };
}

export function descriptionToClipboardText(item: VideoDescription): string {
  return [item.opening, item.body, item.cta, item.hashtags].filter(Boolean).join('\n\n');
}

export function parseDescriptions(raw: string): { descriptions: VideoDescription[]; footnote: string } {
  const { main, footnote } = splitFootnote(raw);
  const items: VideoDescription[] = [];
  let current: Partial<VideoDescription> | null = null;

  const flush = () => {
    if (current && (current.opening || current.body)) {
      items.push({
        number: current.number ?? items.length + 1,
        style: (current.style ?? '').trim(),
        opening: (current.opening ?? '').trim(),
        body: (current.body ?? '').trim(),
        cta: (current.cta ?? '').trim(),
        hashtags: (current.hashtags ?? '').trim()
      });
    }
    current = null;
  };

  for (const rawLine of main.split('\n')) {
    const line = rawLine.trim();
    if (!line) continue;
    const header = /^(?:DESCRIPTION|VERSION)\s+(\d+)\b/i.exec(line);
    if (header) {
      flush();
      current = { number: Number(header[1]), style: '', opening: '', body: '', cta: '', hashtags: '' };
      continue;
    }
    if (!current) continue;
    const kv = /^([A-Za-zÀ-ÿ\s'()-]+?)\s*:\s*(.+)$/.exec(line);
    if (!kv) continue;
    const label = kv[1].trim().toUpperCase();
    const value = kv[2].trim();
    if (label.startsWith('STYLE') || label.startsWith('ANGLE')) current.style = value;
    else if (label.startsWith('ACCROCHE') || label.startsWith('OPENING') || label.startsWith('HOOK')) current.opening = value;
    else if (label.startsWith('CORPS') || label.startsWith('BODY')) current.body = value;
    else if (label.startsWith('CTA')) current.cta = value;
    else if (label.startsWith('HASHTAG')) current.hashtags = value;
  }
  flush();
  return { descriptions: items, footnote };
}
