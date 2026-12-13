# دليل النشر: سودوكو 1.0.0 (versionCode 1)

اتبع الخطوات بالترتيب. كل أمر للطرفية يعمل على Fedora.

## 0. قبل البناء: استبدل العناصر النائبة
| الملف | ما يُستبدل |
|---|---|
| `app/src/main/kotlin/com/mmlab/sudofun/core/AppConfig.kt` | `CONTACT_EMAIL` و`DEVELOPER_PAGE_URL`، ومعرّفا وحدتي الإعلان `BANNER_UNIT_ID` و`REWARDED_UNIT_ID` (القيم الحالية تجريبية من Google) |
| `tools/strings_table.py` | `admob_app_id` (معرّف تطبيق AdMob الحقيقي)، ثم شغّل `python3 tools/strings_table.py` |
| `store/*/privacy_policy.md` و`docs/privacy/sudofun/index.html` | البريد `PLACEHOLDER_CONTACT_EMAIL@example.com` |
| `store/app-ads.txt` | `pub-XXXXXXXXXXXXXXXX` |

في AdMob:

1. أنشئ التطبيق ووحدتين: Banner متكيّف وRewarded.
2. فعّل في إعدادات التطبيق «موجّه للأطفال» (Child-directed)، واجعل تصنيف المحتوى الأقصى **G**.
3. أنشئ رسالة GDPR من قسم Privacy & messaging.

## 1. مفتاح الرفع (على جهازك)
```bash
bash tools/make_keystore.sh
```
ينشئ `~/keys/sudofun-upload.jks` وملف `.env` (صلاحية 600) بكلمة مرور عشوائية قوية.

**انسخ الملفين احتياطيًا في مكانين آمنين.** إن فقدتهما، فلا بد من طلب إعادة تعيين مفتاح الرفع من Google.

## 2. البناء الموقّع
```bash
set -a; . ./.env; set +a; ./gradlew clean :app:bundleRelease
```
يحمّل متغيرات التوقيع، ثم يبني ملف AAB مع Baseline Profile.

- الناتج: `app/build/outputs/bundle/release/app-release.aab`
- ملف الربط: `app/build/outputs/mapping/release/mapping.txt`. **احتفظ به لكل إصدار.**

## 3. نشر سياسة الخصوصية وapp-ads.txt (GitHub Pages)
مستودع التطبيق خاص، وصفحات GitHub Pages المجانية تحتاج مستودعًا عامًا. لذلك تُنشر السياسة من مستودع عام منفصل:

1. أنشئ مستودعًا **عامًا** باسم `Mecha-Maker-Lab.github.io` بالضبط (أو استخدمه إن كان موجودًا).
2. ارفع إليه المجلد `docs/privacy` كما هو، ليصبح المسار `privacy/sudofun/index.html`.
3. ارفع `store/app-ads.txt` إلى جذر المستودع نفسه.
4. الرابط: `https://mecha-maker-lab.github.io/privacy/sudofun/`، وهو موضوع مسبقًا في `AppConfig.PRIVACY_POLICY_URL`.
5. في Play Console: ضع `https://mecha-maker-lab.github.io` موقعًا للمطوّر حتى يجد AdMob ملف app-ads.txt.

## 4. إنشاء التطبيق في Play Console
1. **Create app**: الاسم، والعربية افتراضيًا، و**لعبة**، ومجانية.
2. **محتوى التطبيق**: املأه من `store/play_console_answers.md`، ومنه سياسة العائلات.
3. **Store listing**:
   - النصوص من `store/ar` و`store/en`.
   - الأيقونة `store/icon_512.png`، وصورة الميزة `feature_graphic_1024x500.png`.
   - اللقطات من `screenshots/`. أعِد توليدها بالأمرين `./gradlew :app:recordRoborazziDebug` ثم `node tools/store_graphics.js`.
4. **Monetize › Products › In-app products**: أنشئ `remove_ads` وفعّله.
5. **App integrity › Play App Signing**: اتركه مفعّلًا. Google تحتفظ بمفتاح التوقيع، وأنت تحتفظ بمفتاح الرفع.
6. **Store listing experiments** (اختياري): البدائل في `store/experiments/`.

## 5. مسار الاختبار (حساب مطوّر شخصي جديد)
تشترط Google **اختبارًا مغلقًا بـ 12 مختبِرًا على الأقل لمدة 14 يومًا متتالية** قبل طلب الإنتاج.

1. **Testing › Internal testing**: ارفع AAB وجرّبه بنفسك أولًا. للشراء التجريبي، أضف بريدك في Settings › License testing.
2. **Testing › Closed testing**: أنشئ مسارًا وقائمة بريدية بـ 12 مختبِرًا أو أكثر (يفضّل 15 احتياطًا)، وارفع الإصدار نفسه.
3. أرسل رابط الاشتراك. يجب أن يبقى 12 مختبِرًا على الأقل مشتركين طوال 14 يومًا.
4. بعد 14 يومًا: **Dashboard › Apply for production**، وأجب عن الأسئلة بصدق (كيف وجدت المختبرين، وما الملاحظات التي أصلحتها).

### رسالة الدعوة (عربي)
> مرحبًا! أطلقت لعبة «سودوكو»: ألغاز بالعربية فيها نمط للأطفال وتحدٍّ يومي، وأحتاج مساعدتكم في اختبارها 14 يومًا.
> 1. افتحوا الرابط وانضموا كمختبِرين: <رابط الاشتراك>
> 2. ثبّتوا اللعبة من Google Play وأبقوها مثبّتة 14 يومًا.
> 3. العبوا لغزًا أو اثنين وأرسلوا لي أي ملاحظة.
> شكرًا جزيلًا!

### Invitation message (English)
> Hi! I've built SudoFun, a Sudoku game with a kids mode and a daily challenge, and I need your help testing it for 14 days.
> 1. Open this link and join as a tester: <opt-in link>
> 2. Install the game from Google Play and keep it installed for 14 days.
> 3. Play a puzzle or two and send me any feedback.
> Thank you so much!

## 6. الإطلاق التدريجي للإنتاج
1. **Production › Create release**: الإصدار نفسه، وملاحظات الإصدار من `store/*/release_notes.txt`.
2. ابدأ بنسبة **10%**، وراقب يومين، ثم **25%**، ثم **50%**، ثم **100%**.
3. أوقف الإطلاق (Halt rollout) فورًا إن ارتفعت الأعطال.

## 7. مراقبة Android vitals
- حدود Google السيئة: **معدل الأعطال المرئية للمستخدم ≥ 1.09%**، و**ANR ≥ 0.47%**.
- راقب Quality › Android vitals يوميًا في الأسبوع الأول، وكذلك زمن الإقلاع والإطارات البطيئة.

## 8. رفع ملف الربط (mapping)
App bundle explorer › اختر الإصدار › Downloads › **ReTrace mapping file** › ارفع `mapping.txt`.
غالبًا يُرفع تلقائيًا مع AAB، لكن تحقق من وجوده.

## 9. الإصدارات التالية
- زد `versionCode` بواحد، وحدّث `versionName` في `app/build.gradle.kts`.
- حدّث `CHANGELOG.md` و`store/*/release_notes.txt` (500 حرف على الأكثر).

## 10. أشياء تحتاج جهازًا حقيقيًا (لم تُختبر في بيئة البناء)
- الإعلانات التجريبية والشراء الفعلي (بحساب License testing) على جهاز فيه Google Play.
- إعادة توليد Baseline Profile بالأمر التالي، على جهاز أو محاكٍ بنظام API 28 أو أحدث:
  ```bash
  ./gradlew :app:generateBaselineProfile
  ```
  الملف المضمّن حاليًا مكتوب يدويًا.
- على محاكيين بنظامي API 36 وAPI 24:
  - الوضعان العمودي والأفقي.
  - logcat.
  - اختبار monkey طويل:
    ```bash
    adb shell monkey -p com.mmlab.sudofun -v 10000
    ```
  - زمن الإقلاع البارد.
  - موت العملية:
    ```bash
    adb shell am kill com.mmlab.sudofun
    ```
