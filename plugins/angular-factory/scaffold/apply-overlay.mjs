import { cpSync, existsSync, readFileSync, rmSync, writeFileSync, appendFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const frontend = process.argv[2];
const overlay = join(dirname(fileURLToPath(import.meta.url)), 'overlay');

cpSync(overlay, frontend, { recursive: true });
rmSync(join(frontend, 'src/app/app.scss'), { force: true });
rmSync(join(frontend, 'README.md'), { force: true });

editJson('package.json', (pkg) => {
  pkg.scripts = {
    ng: 'ng',
    'generate:api': 'openapi-ts -i ../infrastructure-api/src/main/resources/openapi.yaml -o src/generated/api -p @hey-api/typescript -s --no-log-file',
    prestart: 'npm run generate:api',
    start: 'ng serve',
    prebuild: 'npm run generate:api',
    build: 'ng build',
    prelint: 'npm run generate:api',
    lint: 'ng lint --max-warnings=0 && prettier --check .',
    format: 'prettier --write .',
    knip: 'knip',
    'pretest:ci': 'npm run generate:api',
    'test:ci': 'ng test --watch=false',
    test: 'ng test',
    e2e: 'playwright test',
  };
  pkg['lint-staged'] = {
    'src/**/*.{ts,html}': ['eslint --max-warnings=0', 'prettier --check'],
    '*.{json,scss,css,md}': ['prettier --check'],
  };
  return pkg;
});

editJson('tsconfig.json', (tsconfig) => {
  Object.assign(tsconfig.compilerOptions, { strict: true, noUnusedLocals: true, noUnusedParameters: true });
  Object.assign(tsconfig.angularCompilerOptions, { strictTemplates: true });
  return tsconfig;
});

editJson('angular.json', (angular) => {
  const [project] = Object.values(angular.projects);
  project.architect.serve.options = { ...project.architect.serve.options, proxyConfig: 'proxy.conf.json' };
  return angular;
});

appendFileSync(join(frontend, '.gitignore'), '\n# Software factory\n/node\n/target\n/src/generated\n/test-results\n/playwright-report\n');
writeFileSync(join(frontend, '.prettierignore'), 'node\ntarget\nsrc/generated\ntest-results\nplaywright-report\npackage-lock.json\n');

function editJson(file, change) {
  const path = join(frontend, file);
  const text = readFileSync(path, 'utf8').replace(/^\s*\/\*.*\*\/\s*$/gm, '');
  writeFileSync(path, `${JSON.stringify(change(JSON.parse(text)), null, 2)}\n`);
}

if (!existsSync(join(frontend, 'package.json'))) {
  throw new Error(`${frontend} is not an Angular project`);
}
