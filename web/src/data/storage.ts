import type { GeneratedContent, PlannedPost } from '../types/models.ts';
import { initialDemoContents, initialDemoPlannedPosts } from './demoData.ts';

const CONTENTS_KEY = 'trendboost_web_contents_v1';
const POSTS_KEY = 'trendboost_web_posts_v1';

function hasStorage(): boolean {
  try {
    return typeof window !== 'undefined' && typeof window.localStorage !== 'undefined';
  } catch {
    return false;
  }
}

export function loadContents(): GeneratedContent[] {
  if (!hasStorage()) return initialDemoContents();
  try {
    const raw = window.localStorage.getItem(CONTENTS_KEY);
    if (!raw) {
      const seed = initialDemoContents();
      window.localStorage.setItem(CONTENTS_KEY, JSON.stringify(seed));
      return seed;
    }
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? parsed : initialDemoContents();
  } catch {
    return initialDemoContents();
  }
}

export function saveContents(contents: GeneratedContent[]): void {
  if (!hasStorage()) return;
  try {
    window.localStorage.setItem(CONTENTS_KEY, JSON.stringify(contents));
  } catch {
    // Storage quota exceeded or restricted — keep state in memory without crashing
  }
}

export function loadPosts(): PlannedPost[] {
  if (!hasStorage()) return initialDemoPlannedPosts();
  try {
    const raw = window.localStorage.getItem(POSTS_KEY);
    if (!raw) {
      const seed = initialDemoPlannedPosts();
      window.localStorage.setItem(POSTS_KEY, JSON.stringify(seed));
      return seed;
    }
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? parsed : initialDemoPlannedPosts();
  } catch {
    return initialDemoPlannedPosts();
  }
}

export function savePosts(posts: PlannedPost[]): void {
  if (!hasStorage()) return;
  try {
    window.localStorage.setItem(POSTS_KEY, JSON.stringify(posts));
  } catch {
    // Ignore restricted storage errors gracefully
  }
}

export function resetAllDemoData(): { contents: GeneratedContent[]; posts: PlannedPost[] } {
  const contents = initialDemoContents();
  const posts = initialDemoPlannedPosts();
  saveContents(contents);
  savePosts(posts);
  return { contents, posts };
}

export async function copyTextToClipboard(text: string): Promise<boolean> {
  try {
    if (typeof navigator !== 'undefined' && navigator.clipboard?.writeText) {
      await navigator.clipboard.writeText(text);
      return true;
    }
  } catch {
    // Fall through to legacy textarea method
  }
  try {
    const ta = document.createElement('textarea');
    ta.value = text;
    ta.setAttribute('readonly', '');
    ta.style.position = 'fixed';
    ta.style.left = '-9999px';
    document.body.appendChild(ta);
    ta.select();
    const ok = document.execCommand('copy');
    document.body.removeChild(ta);
    return ok;
  } catch {
    return false;
  }
}
