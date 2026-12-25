const { chromium } = require('playwright');
const fs = require('fs');
(async () => {
  const [,, dir, out, w, h] = process.argv;
  const files = fs.readdirSync(dir).filter(f => f.endsWith('.svg')).sort();
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: +w, height: +h }, deviceScaleFactor: 1 });
  fs.mkdirSync(out, { recursive: true });
  for (const f of files) {
    await page.setContent(`<html><body style="margin:0;background:transparent">${fs.readFileSync(dir + '/' + f, 'utf8')}</body></html>`);
    await page.screenshot({ path: `${out}/${f.replace('.svg', '.png')}`, omitBackground: true });
  }
  await browser.close();
})();
