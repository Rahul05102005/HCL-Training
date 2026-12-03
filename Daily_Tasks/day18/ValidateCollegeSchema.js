const fs = require('node:fs');
const { DatabaseSync } = require('node:sqlite');

const database = new DatabaseSync(':memory:');
database.exec(fs.readFileSync('Daily_Tasks/day18/college-schema.sql', 'utf8'));

const count = (table) => database.prepare(`SELECT COUNT(*) AS total FROM ${table}`).get().total;
const integrityProblems = database.prepare('PRAGMA foreign_key_check').all();
if (count('Student') !== 3 || count('Faculty') !== 2 || count('Course') !== 3 || count('Registration') !== 5) {
  throw new Error('Unexpected sample row counts');
}
if (integrityProblems.length !== 0) throw new Error('Foreign-key check failed');

const duplicateRejected = (() => {
  try {
    database.prepare(`INSERT INTO Registration VALUES (?, ?, ?, ?, ?)`).run(
      'R1006', 'S101', 'C201', '2026-08-06', 'PAID');
    return false;
  } catch (error) {
    return error.code === 'ERR_SQLITE_ERROR';
  }
})();
if (!duplicateRejected) throw new Error('Duplicate student/course registration was not rejected');

const orphanRejected = (() => {
  try {
    database.prepare(`INSERT INTO Registration VALUES (?, ?, ?, ?, ?)`).run(
      'R1007', 'S999', 'C201', '2026-08-07', 'PAID');
    return false;
  } catch (error) {
    return error.code === 'ERR_SQLITE_ERROR';
  }
})();
if (!orphanRejected) throw new Error('Registration with missing student was not rejected');

console.log('SQLite college schema execution: PASS');
console.log('Rows: Student=3, Faculty=2, Course=3, Registration=5');
console.log('Foreign-key integrity check: PASS (0 violations)');
console.log('Unique student/course constraint: PASS (duplicate rejected)');
console.log('Registration foreign key: PASS (orphan student rejected)');
database.close();
