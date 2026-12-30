import assert from 'node:assert/strict';
import test from 'node:test';

import {
  formatMonthTitle,
  isValidIsoDate,
  isValidTime,
  monthGridFor,
  startOfWeekIso,
  weekDaysFor
} from '../src/data/calendarUtils.ts';
import {
  generateDemoOutput,
  generateDemoWeeklyStrategy,
  initialDemoContents,
  initialDemoPlannedPosts
} from '../src/data/demoData.ts';
import {
  descriptionToClipboardText,
  ideaToClipboardText,
  parseDescriptions,
  parseHashtags,
  parseIdeas,
  parseScriptSections
} from '../src/data/parsers.ts';

test('calendarUtils: weekDaysFor returns 7 days starting on Monday', () => {
  const week = weekDaysFor('2026-12-30', '2026-12-30');
  assert.equal(week.length, 7);
  assert.equal(startOfWeekIso('2026-12-30'), '2026-12-28');
  assert.equal(week[0].isoDate, '2026-12-28');
  assert.equal(week[0].weekdayShort, 'Lun');
  assert.equal(week[6].isoDate, '2027-01-03');
  assert.equal(week[6].weekdayShort, 'Dim');
  assert.equal(week[2].isToday, true);
});

test('calendarUtils: monthGridFor returns 42 cells and date/time validators work', () => {
  const grid = monthGridFor(2026, 11, '2026-12-15');
  assert.equal(grid.length, 42);
  assert.equal(grid.filter((d) => d.isCurrentMonth).length, 31);
  assert.equal(formatMonthTitle(2026, 11, 'FR'), 'Décembre 2026');

  assert.equal(isValidIsoDate('2026-12-29'), true);
  assert.equal(isValidIsoDate('2026-02-30'), false);
  assert.equal(isValidIsoDate('not-a-date'), false);
  assert.equal(isValidTime('18:30'), true);
  assert.equal(isValidTime('24:00'), false);
  assert.equal(isValidTime('12:99'), false);
});

test('SCRIPT generator produces structured sections in FR and EN', () => {
  for (const language of ['FR', 'EN']) {
    const out = generateDemoOutput({
      toolType: 'SCRIPT',
      topic: 'Montage rapide smartphone',
      platform: 'TIKTOK',
      tone: language === 'EN' ? 'Dynamic' : 'Dynamique',
      duration: '30 sec',
      language
    });
    const parsed = parseScriptSections(out);
    assert.ok(parsed.sections.length >= 4, `Expected >= 4 sections in ${language}`);
    assert.ok(parsed.sections.every((s) => s.title.length > 0 && s.body.length > 0));
  }
});

test('HASHTAGS generator returns strictly 20 unique tags grouped into 3 categories', () => {
  for (const language of ['FR', 'EN']) {
    const out = generateDemoOutput({
      toolType: 'HASHTAGS',
      topic: 'Cuisine rapide étudiant',
      platform: 'INSTAGRAM_REELS',
      tone: language === 'EN' ? 'Dynamic' : 'Dynamique',
      duration: '30 sec',
      language
    });
    const parsed = parseHashtags(out, language);
    assert.equal(parsed.groups.length, 3);
    assert.equal(parsed.allHashtags.length, 20, `Expected 20 tags in ${language}, got ${parsed.allHashtags.length}`);
    const unique = new Set(parsed.allHashtags.map((t) => t.toLowerCase()));
    assert.equal(unique.size, 20, `Expected 20 unique tags in ${language}`);
    assert.equal(parsed.groups[0].hashtags.length, 7);
    assert.equal(parsed.groups[1].hashtags.length, 7);
    assert.equal(parsed.groups[2].hashtags.length, 6);
  }
});

test('IDEAS generator produces 10 ideas with full metadata and batch rotation', () => {
  for (const language of ['FR', 'EN']) {
    const batch1 = generateDemoOutput({
      toolType: 'IDEAS',
      topic: 'Finance jeunes actifs',
      platform: 'YOUTUBE_SHORTS',
      tone: language === 'EN' ? 'Educational' : 'Éducatif',
      duration: '45 sec',
      language,
      batchNumber: 1
    });
    const batch2 = generateDemoOutput({
      toolType: 'IDEAS',
      topic: 'Finance jeunes actifs',
      platform: 'YOUTUBE_SHORTS',
      tone: language === 'EN' ? 'Educational' : 'Éducatif',
      duration: '45 sec',
      language,
      batchNumber: 2
    });
    const parsed1 = parseIdeas(batch1, language);
    const parsed2 = parseIdeas(batch2, language);
    assert.equal(parsed1.ideas.length, 10);
    assert.equal(parsed2.ideas.length, 10);
    for (const idea of parsed1.ideas) {
      assert.ok(idea.title.length > 0);
      assert.ok(idea.description.length > 0);
      assert.ok(idea.hook.length > 0);
      assert.ok(idea.format.length > 0);
    }
    assert.notEqual(parsed1.ideas[0].title, parsed2.ideas[0].title);
    assert.ok(ideaToClipboardText(parsed1.ideas[0], language).includes(parsed1.ideas[0].title));
  }
});

test('DESCRIPTION generator produces 5 descriptions with full structure and batch rotation', () => {
  for (const language of ['FR', 'EN']) {
    const batch1 = generateDemoOutput({
      toolType: 'DESCRIPTION',
      topic: 'Éclairage vidéo maison',
      platform: 'TIKTOK',
      tone: language === 'EN' ? 'Dynamic' : 'Dynamique',
      duration: '30 sec',
      language,
      batchNumber: 1
    });
    const batch2 = generateDemoOutput({
      toolType: 'DESCRIPTION',
      topic: 'Éclairage vidéo maison',
      platform: 'TIKTOK',
      tone: language === 'EN' ? 'Dynamic' : 'Dynamique',
      duration: '30 sec',
      language,
      batchNumber: 2
    });
    const parsed1 = parseDescriptions(batch1, language);
    const parsed2 = parseDescriptions(batch2, language);
    assert.equal(parsed1.descriptions.length, 5);
    assert.equal(parsed2.descriptions.length, 5);
    for (const desc of parsed1.descriptions) {
      assert.ok(desc.opening.length > 0);
      assert.ok(desc.body.length > 0);
      assert.ok(desc.cta.length > 0);
      assert.ok(desc.hashtags.length > 0);
    }
    assert.notEqual(parsed1.descriptions[0].style, parsed2.descriptions[0].style);
    assert.ok(descriptionToClipboardText(parsed1.descriptions[0]).includes(parsed1.descriptions[0].cta));
  }
});

test('Weekly strategy and seed demo data are valid', () => {
  const stratFr = generateDemoWeeklyStrategy('Fitness maison', '2026-12-28', 'FR');
  assert.equal(stratFr.length, 7);
  for (const item of stratFr) {
    assert.ok(isValidIsoDate(item.isoDate));
    assert.ok(isValidTime(item.time));
    assert.ok(item.title.length > 0);
    assert.ok(item.hook.length > 0);
  }
  const contents = initialDemoContents();
  const posts = initialDemoPlannedPosts();
  assert.equal(contents.length, 4);
  assert.equal(posts.length, 6);
});
