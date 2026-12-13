// يولّد صور المتجر: صورة الميزة 1024×500 ولقطات الشاشة المؤطّرة 1080×1920 للغتين.
// المصدر: لقطات Roborazzi الحقيقية (./gradlew :app:recordRoborazziDebug) والشعار docs/brand/logo.svg.
// التشغيل: node tools/store_graphics.js
const { chromium } = require('playwright'); // المتصفح
const fs = require('fs'), path = require('path'); // الملفات
const R = path.resolve(__dirname, '..'); // جذر المستودع
const font = (w, f) => `@font-face{font-family:Plex;font-weight:${w};src:url(file://${R}/designsystem/src/main/res/font/${f})}`; // الخط
const css = font(400,'ibm_plex_sans_arabic_regular.ttf')+font(500,'ibm_plex_sans_arabic_medium.ttf')+font(600,'ibm_plex_sans_arabic_semibold.ttf')+font(700,'ibm_plex_sans_arabic_bold.ttf')
 + `*{margin:0;box-sizing:border-box}body{font-family:Plex,sans-serif;background:#FFFDF7;color:#16161A}`; // الأنماط
const logo = fs.readFileSync(`${R}/docs/brand/logo.svg`,'utf8').replace('width="512" height="512"','width="100%" height="100%"'); // الشعار
// نمط التروس بشفافية 6% (مسموح في صور المتجر فقط)
const gear = (x, y, r) => { let d = ''; for (let i = 0; i < 16; i++) { const a = i * Math.PI / 8, rr = i % 2 ? r : r * 1.25; d += (i ? 'L' : 'M') + (x + rr * Math.cos(a)).toFixed(1) + ',' + (y + rr * Math.sin(a)).toFixed(1); } return `<path d="${d}Z" fill="none" stroke="#16161A" stroke-width="3"/><circle cx="${x}" cy="${y}" r="${r * 0.35}" fill="none" stroke="#16161A" stroke-width="3"/>`; }; // ترس
const pattern = (w, h) => { let s = ''; for (let y = 40; y < h; y += 130) for (let x = (y / 130 % 2) * 65 + 40; x < w; x += 130) s += gear(x, y, 22); return `<svg style="position:absolute;inset:0;opacity:.06" width="${w}" height="${h}">${s}</svg>`; }; // النمط
const T = {
 ar: { dir:'rtl', name:'سودوكو', tag:'ألغاز تعلّمك وأنت تلعب', sub:'كلاسيكي · للأطفال · قطري X · المجاميع · تحدٍّ يومي',
   shots:[['02_game','سودوكو كلاسيكي بستة مستويات','لكل لغز حل واحد وتقييم حسب التقنية'],['01_home','أنماط لكل الأعمار','كلاسيكي وأطفال وقطري X والمجاميع'],['13_lesson','تلميحات تعلّمك','دروس تفاعلية في تقنيات الحل'],['06_daily','تحدٍّ يومي جديد','تقويم هجري وميلادي وكؤوس شهرية'],['03_kids','للأطفال: صور بدل الأرقام','لوحات 4×4 و6×6 بأزرار كبيرة'],['11_themes','أربع سمات مجانية','تقليدية ويابانية وصينية وعربية']] },
 en: { dir:'ltr', name:'SudoFun', tag:'Sudoku that teaches you', sub:'Classic · Kids · Diagonal X · Killer · Daily challenge',
   shots:[['02_game','Classic sudoku, six levels','One solution, rated by technique'],['01_home','Modes for every age','Classic, Kids, Diagonal X, and Killer'],['13_lesson','Hints that teach','Interactive solving-technique lessons'],['06_daily','A new daily challenge','Calendar with monthly trophies'],['03_kids','Kids: pictures, not numbers','4×4 and 6×6 boards, big buttons'],['11_themes','Four free themes','Traditional, Japanese, Chinese, Arabic']] },
};
(async () => {
  const b = await chromium.launch(); // التشغيل
  const p = await b.newPage({ deviceScaleFactor: 1 }); // الصفحة
  const tmp = require('os').tmpdir() + '/sudofun_page.html'; // ملف مؤقت
  const render = async (html, w, h, out) => { // الرسم
    await p.setViewportSize({ width: w, height: h }); // الحجم
    fs.writeFileSync(tmp, `<!doctype html><html><head><meta charset=utf-8><style>${css}</style></head>${html}</html>`); // الكتابة
    await p.goto('file://' + tmp, { waitUntil: 'load' }); await p.evaluate(() => document.fonts.ready); // التحميل
    fs.mkdirSync(path.dirname(out), { recursive: true }); await p.screenshot({ path: out }); // الحفظ
  };
  for (const [lang, t] of Object.entries(T)) { // كل لغة
    await render(`<body dir="${t.dir}" style="position:relative;width:1024px;height:500px;display:flex;align-items:center;gap:56px;padding:0 80px">${pattern(1024, 500)}
      <div style="position:relative;width:230px;height:230px;flex:none;border:3px solid #16161A;border-radius:48px;overflow:hidden">${logo}</div>
      <div style="position:relative"><div style="font-size:96px;font-weight:700;line-height:1.1">${t.name}</div>
      <div style="font-size:40px;font-weight:600;color:#2B4C7E;margin-top:12px">${t.tag}</div>
      <div style="font-size:24px;font-weight:500;margin-top:20px;opacity:.8">${t.sub}</div></div></body>`, 1024, 500, `${R}/store/${lang}/feature_graphic_1024x500.png`); // صورة الميزة
    let i = 1; // الترقيم
    for (const [s, h, sub] of t.shots) { // كل لقطة
      const img = `file://${R}/app/build/outputs/roborazzi/${s}_${lang}_light.png`; // اللقطة الحقيقية
      await render(`<body dir="${t.dir}" style="position:relative;width:1080px;height:1920px;background:#2B4C7E;display:flex;flex-direction:column;align-items:center;padding-top:110px">
        <div style="font-size:72px;font-weight:700;color:#FFFDF7;text-align:center;line-height:1.2;padding:0 60px">${h}</div>
        <div style="font-size:40px;font-weight:500;color:#FFFDF7;opacity:.92;margin-top:24px;text-align:center;padding:0 60px">${sub}</div>
        <div style="margin-top:80px;width:760px;height:1460px;border:4px solid #16161A;border-bottom:none;border-radius:56px 56px 0 0;background:#16161A;padding:18px 18px 0;overflow:hidden">
          <img src="${img}" style="width:100%;display:block;border-radius:40px 40px 0 0"></div></body>`, 1080, 1920, `${R}/store/${lang}/screenshots/${String(i++).padStart(2, '0')}_${s.slice(3)}.png`); // اللقطة المؤطّرة
    }
  }
  await b.close(); // الإغلاق
})();
