import test from 'node:test';
import assert from 'node:assert/strict';
import {
  normalizePdfSlotTime,
  expandFacultyLabel,
  parseTimetableJSON,
  parseOfflineTimetableText,
  replacePdfTimetableRecords
} from '../shared/timetable-pdf.js';
import { validRecord } from '../shared/core.js';

const SAMPLE_OCR = `Weekly Time Table - Engineering Wing
Branch Name : Ambavadi W.e.f : 30/11/26 to 06/12/26
FS05 M2 C3 P2 C3 C3 P3 C3 M2 P3
FR05 C3 P2 M2 P3 P3 C3 P3 C3 M2
M1-ABHISHEK KUMAR F-9830 C1-CHHAVI PRAKASH F-17869 P1-JAY BALSARA F-18486 M3-ATUL LOHAR F-19322
M2-PANKAJ KANANI F-14652 C3-RAHUL MAHESHWARI F-14414 P3-HITESH SIR F-18808`;

test('normalizePdfSlotTime infers AM/PM accurately for Allen-style class slots', () => {
  assert.equal(normalizePdfSlotTime('9:30', false), '09:30');
  assert.equal(normalizePdfSlotTime('11:20', false), '11:20');
  assert.equal(normalizePdfSlotTime('1:00', false), '13:00');
  assert.equal(normalizePdfSlotTime('1:30', false), '13:30');
  assert.equal(normalizePdfSlotTime('3:45', true), '15:45');
  assert.equal(normalizePdfSlotTime('5:15', true), '17:15');
  assert.equal(normalizePdfSlotTime('6:45', true), '18:45');
  assert.equal(normalizePdfSlotTime('8:00', true), '20:00');
});

test('expandFacultyLabel turns short faculty codes into subject + teacher names', () => {
  const legend = {
    P3: 'HITESH SIR',
    C3: 'RAHUL MAHESHWARI',
    M2: 'PANKAJ KANANI'
  };
  assert.equal(expandFacultyLabel('P3', legend), 'Physics · Hitesh Sir');
  assert.equal(expandFacultyLabel('C3', legend), 'Chemistry · Rahul Maheshwari');
  assert.equal(expandFacultyLabel('M2', legend), 'Maths · Pankaj Kanani');
  assert.equal(expandFacultyLabel('AIATS-2 JEE (Main)', legend), 'AIATS-2 JEE (Main)');
});

test('parseTimetableJSON creates valid recurring tuition records with auto-breaks for FR05', () => {
  const payload = {
    weekLabel: '30/11/26 to 06/12/26',
    branch: 'Ambavadi',
    batchCode: 'FR05',
    faculty: { C3: 'RAHUL MAHESHWARI', P2: 'FACULTY P2', M2: 'PANKAJ KANANI', P3: 'HITESH SIR' },
    days: [
      {
        dayOfWeek: 1,
        dayName: 'Monday',
        date: '2026-11-30',
        slots: [
          { start: '15:45', end: '17:00', code: 'C3' },
          { start: '17:15', end: '18:30', code: 'P2' },
          { start: '18:45', end: '20:00', code: 'M2' }
        ]
      },
      {
        dayOfWeek: 2,
        dayName: 'Tuesday',
        date: '2026-12-01',
        slots: [
          { start: '15:45', end: '17:00', code: 'P3' },
          { start: '17:15', end: '18:30', code: 'P3' }
        ]
      }
    ]
  };
  const schedules = parseTimetableJSON(payload, { batchCode: 'FR05', timeZone: 'Asia/Kolkata' });
  assert.equal(schedules.length, 2);
  assert.equal(schedules[0].kind, 'tuition');
  assert.equal(schedules[0].title, 'Tuition · Monday');
  assert.equal(schedules[0].source, 'pdf-timetable');
  assert.equal(schedules[0].batchCode, 'FR05');
  assert.deepEqual(schedules[0].days, [1]);
  assert.equal(schedules[0].blocks.length, 5); // 3 classes + 2 auto-breaks
  assert.equal(schedules[0].blocks[0].tag, 'Chemistry · Rahul Maheshwari');
  assert.equal(schedules[0].blocks[1].isBreak, true);
  assert.equal(schedules[0].blocks[1].start, '17:00');
  assert.equal(schedules[0].blocks[1].end, '17:15');
  for (const s of schedules) {
    assert.equal(validRecord({ ...s, updatedAt: 1000, rev: 'test-1' }), true);
  }
});

test('parseOfflineTimetableText extracts FR05 slots and faculty legend from OCR text', () => {
  const result = parseOfflineTimetableText(SAMPLE_OCR, { batchCode: 'FR05' });
  assert.equal(result.batchCode, 'FR05');
  assert.equal(result.branch, 'Ambavadi');
  assert.equal(result.faculty.P3, 'HITESH SIR');
  assert.equal(result.faculty.C3, 'RAHUL MAHESHWARI');
  assert.equal(result.faculty.M2, 'PANKAJ KANANI');
  assert.ok(result.days.length >= 1);
  assert.ok(result.days.some(d => d.slots.some(s => s.code === 'C3' || s.code === 'P3')));
});

test('replacePdfTimetableRecords replaces only old PDF-imported schedules and keeps manual ones', () => {
  const existing = {
    schedule_manual: {
      id: 'schedule_manual', type: 'schedule', kind: 'tuition', title: 'Manual Tuition',
      time: '16:00', minutes: 60, days: [1], enabled: true, blocks: [{ id: 'a', start: '16:00', end: '17:00', tag: 'Tuition', isBreak: false }],
      timeZone: 'Asia/Kolkata', autoCredit: true, updatedAt: 10, rev: 'r1'
    },
    schedule_pdf_old: {
      id: 'schedule_pdf_old', type: 'schedule', kind: 'tuition', source: 'pdf-timetable', batchCode: 'FR05',
      title: 'Old PDF Monday', time: '15:45', minutes: 75, days: [1], enabled: true,
      blocks: [{ id: 'b', start: '15:45', end: '17:00', tag: 'Physics', isBreak: false }],
      timeZone: 'Asia/Kolkata', autoCredit: true, updatedAt: 10, rev: 'r2'
    }
  };
  const fresh = [{
    id: 'schedule_pdf_new', type: 'schedule', kind: 'tuition', source: 'pdf-timetable', batchCode: 'FR05',
    title: 'FR05 · Monday', time: '15:45', minutes: 75, days: [1], enabled: true,
    blocks: [{ id: 'c', start: '15:45', end: '17:00', tag: 'Chemistry · Rahul Maheshwari', isBreak: false }],
    timeZone: 'Asia/Kolkata', autoCredit: true
  }];
  const plan = replacePdfTimetableRecords(existing, fresh);
  assert.deepEqual(plan.removeIds, ['schedule_pdf_old']);
  assert.equal(plan.upsert.length, 1);
  assert.equal(plan.upsert[0].id, 'schedule_pdf_new');
});
