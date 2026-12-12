'use strict';

const { describe, it } = require('node:test');
const { RuleTester } = require('eslint');
const tsParser = require('@typescript-eslint/parser');
const rules = require('../scaffold/overlay/eslint-rules/index.js').rules;

RuleTester.describe = describe;
RuleTester.it = it;
RuleTester.itOnly = it.only;

const ruleTester = new RuleTester({ languageOptions: { parser: tsParser } });

ruleTester.run('stepdown', rules.stepdown, {
  valid: [
    'class A { run() { return this.step(); } step() { return 1; } }',
    'class A { ngOnInit() { this.load(); } load() { this.parse(); } parse() {} }',
    'class A { a() { return this.b(); } b() { return 1; } c() { return this.b(); } }',
    'function main() { return helper(); } function helper() { return 1; }',
    'export function main() { return helper(); } function helper() { return 1; }',
    'class A { recurse() { return this.recurse(); } }',
    'class A { private readonly label = () => { return this.format(); }; format() { return ""; } }',
  ],
  invalid: [
    {
      code: 'class A { step() { return 1; } run() { return this.step(); } }',
      errors: [{ messageId: 'stepdown', data: { callee: 'step', caller: 'run' } }],
    },
    {
      code: 'function helper() { return 1; } export function main() { return helper(); }',
      errors: [{ messageId: 'stepdown', data: { callee: 'helper', caller: 'main' } }],
    },
    {
      code: 'class A { #parse() {} load() { this.#parse(); } }',
      errors: [{ messageId: 'stepdown', data: { callee: 'parse', caller: 'load' } }],
    },
  ],
});

ruleTester.run('no-comments', rules['no-comments'], {
  valid: [
    'const a = 1;',
    '// Why: the API returns 200 with an empty body on timeout\nconst a = 1;',
    "it('works', () => {\n  // Given\n  const a = 1;\n  // When\n  const b = a + 1;\n  // Then\n  expect(b).toBe(2);\n});",
    '/// <reference types="vitest" />\nconst a = 1;',
  ],
  invalid: [
    { code: '// adds one\nconst a = 1;', errors: [{ messageId: 'comment' }] },
    { code: '/** The total. */\nconst total = 1;', errors: [{ messageId: 'comment' }] },
    { code: 'const a = 1; // TODO later', errors: [{ messageId: 'comment' }] },
    { code: '// eslint-disable-next-line\nconst a = 1;', errors: [{ messageId: 'comment' }] },
    { code: '// Why:\nconst a = 1;', errors: [{ messageId: 'comment' }] },
  ],
});
