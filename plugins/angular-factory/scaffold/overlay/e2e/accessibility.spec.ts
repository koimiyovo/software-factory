import AxeBuilder from '@axe-core/playwright';
import { expect, test } from '@playwright/test';

const screens = [{ name: 'home', path: '/' }];
const colorSchemes = ['light', 'dark'] as const;
const wcagTags = ['wcag2a', 'wcag2aa', 'wcag21a', 'wcag21aa', 'wcag22aa', 'best-practice'];

for (const screen of screens) {
  for (const colorScheme of colorSchemes) {
    test.describe(`${screen.name} screen, ${colorScheme} color scheme`, () => {
      test.use({ colorScheme });

      test('given the screen is displayed when axe scans it then it finds no WCAG 2.2 AA violation', async ({
        page,
      }) => {
        // Given
        await page.route('**/api/**', (route) => {
          return route.fulfill({ json: { status: 'UP' } });
        });
        await page.goto(screen.path);
        await expect(page.getByRole('status')).not.toHaveText(/Checking/);

        // When
        const result = await new AxeBuilder({ page }).withTags(wcagTags).analyze();

        // Then
        expect(result.violations).toEqual([]);
      });
    });
  }
}
