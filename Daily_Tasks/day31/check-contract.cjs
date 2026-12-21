// Run with Node.js after refreshing the exported snapshot.
const assert = require('node:assert/strict');
const spec = require('./openapi.json');
assert.match(spec.openapi, /^3[.]0[.]/);
const ids = new Set();
for (const [path, methods] of Object.entries(spec.paths)) {
  for (const op of Object.values(methods)) {
    assert.ok(op.summary && op.description, path);
    assert.ok(op.operationId && !ids.has(op.operationId), path);
    ids.add(op.operationId);
    assert.ok(Object.keys(op.responses).some(code => code.startsWith('2')), path);
    for (const [, name] of path.matchAll(/{([^}]+)}/g)) {
      assert.ok(op.parameters.some(p => p.in === 'path' && p.name === name && p.required), path);
    }
  }
}
function checkRefs(value) {
  if (!value || typeof value !== 'object') return;
  if (value.$ref) {
    const target = value.$ref.slice(2).split('/').reduce((obj, key) => obj?.[key], spec);
    assert.ok(target, value.$ref);
  }
  Object.values(value).forEach(checkRefs);
}
checkRefs(spec);
console.log(ids.size, 'operations checked');
