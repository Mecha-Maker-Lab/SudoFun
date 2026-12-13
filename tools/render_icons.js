// يرسم أيقونات PNG من الشعار المتجه: أيقونات المشغّل القديمة (Android 7) وأيقونة المتجر 512 والبديل التجريبي.
// التشغيل: node tools/render_icons.js (يتطلب Playwright المثبت مسبقًا)
const { chromium } = require('playwright'); // المتصفح
const fs = require('fs'), path = require('path'); // الملفات
const R = path.resolve(__dirname, '..'); // جذر المستودع
const logo = fs.readFileSync(`${R}/docs/brand/logo.svg`, 'utf8'); // الشعار
(async () => {
  const b = await chromium.launch(); // التشغيل
  const p = await b.newPage({ deviceScaleFactor: 1 }); // الصفحة
  const shot = async (html, size, out) => { // لقطة واحدة
    await p.setViewportSize({ width: size, height: size }); // الحجم
    await p.setContent(`<body style="margin:0;background:transparent">${html}</body>`); // المحتوى
    fs.mkdirSync(path.dirname(out), { recursive: true }); // المجلد
    await p.screenshot({ path: out, omitBackground: true }); // الحفظ بخلفية شفافة
  };
  const full = (svg, s) => svg.replace('width="512" height="512"', `width="${s}" height="${s}"`); // تغيير الحجم
  // أيقونة قديمة: مربع مستدير مقصوص على منطقة 72 من 108 ليملأ الرمز الأيقونة
  const legacy = (s) => `<div style="width:${s}px;height:${s}px;border-radius:${s * 0.2}px;overflow:hidden">${full(logo, s).replace('viewBox="0 0 108 108"', 'viewBox="18 18 72 72"')}</div>`; // القص
  for (const [d, s] of [['mdpi', 48], ['hdpi', 72], ['xhdpi', 96], ['xxhdpi', 144], ['xxxhdpi', 192]]) await shot(legacy(s), s, `${R}/app/src/main/res/mipmap-${d}/ic_launcher.png`); // الكثافات
  await shot(full(logo, 512), 512, `${R}/store/icon_512.png`); // أيقونة المتجر (Play يطبّق القناع بنفسه)
  await shot(full(fs.readFileSync(`${R}/store/experiments/icon_alt.svg`, 'utf8'), 512), 512, `${R}/store/experiments/icon_512_alt.png`); // البديل
  await b.close(); // الإغلاق
})();
