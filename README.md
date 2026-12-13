# سودوكو (SudoFun)

لعبة سودوكو لنظام Android من Mecha Maker Lab. فيها:

- الكلاسيكي 9×9 بستة مستويات، ولكل لغز حل واحد، والتقييم حسب التقنية اللازمة للحل.
- ألغاز لا نهائية، وأرشيف من 600 لغز محقَّق.
- للأطفال: لوحات 4×4 و6×6، مع صور اختيارية بدل الأرقام.
- القطري X والمجاميع (Killer).
- تحدٍّ يومي مع تقويم هجري وميلادي وكؤوس شهرية.
- تلميحات تعليمية ودروس تفاعلية في التقنيات.
- أربع سمات بصرية مجانية: تقليدية، ويابانية، وصينية، وعربية.

كل البيانات محلية على الجهاز فقط.

- الحزمة: `com.mmlab.sudofun`. الإصدار: `1.0.0` (versionCode 1).
- التقنيات: Kotlin + Jetpack Compose + Material 3، بنشاط واحد، ونمط MVVM (ViewModel + StateFlow + SavedStateHandle).
- التخزين: DataStore (ملفات JSON + Preferences).
- minSdk 24، وtargetSdk 36، وcompileSdk 37.

## البنية

| الوحدة | المحتوى |
|---|---|
| `:app` | الواجهة والتنقل والصوت والاهتزاز والإعلانات والشراء |
| `:domain` | Kotlin خالص: الحلّال والمحلل المنطقي والمولّد والتقييم ومحرك اللعب والنقاط واليومي والشارات والدروس |
| `:data` | المستودعات والإعدادات والأصول (الأرشيف، ومخزون الألغاز الصعبة، والدروس) |
| `:designsystem` | الألوان والخطوط والمكوّنات والسمات الأربع واختبار التباين |
| `:baselineprofile` | توليد Baseline Profile على جهاز حقيقي أو محاكي |

التفاصيل في [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md)، ونظام التصميم في [docs/DESIGN_SYSTEM.md](docs/DESIGN_SYSTEM.md).

## التجهيز على Fedora

```bash
sudo dnf install java-21-openjdk-devel
```
يثبّت JDK 21 اللازم لتشغيل Gradle.

```bash
sudo dnf install android-tools
```
يثبّت `adb` للتثبيت على الهاتف.

ثبّت Android SDK (من Android Studio أو `sdkmanager`)، ثم أخبر Gradle بمكانه:

```bash
echo "sdk.dir=$HOME/Android/Sdk" > local.properties
```
يكتب مسار الـ SDK في ملف محلي غير مرفوع إلى Git.

## البناء والاختبار

```bash
./gradlew :app:assembleDebug
```
يبني نسخة التطوير في `app/build/outputs/apk/debug/`.

```bash
./gradlew :domain:test :domain:koverVerify
```
يشغّل اختبارات المنطق ويتحقق من تغطية المجال (80% على الأقل).

```bash
./gradlew :app:testDebugUnitTest
```
يشغّل لقطات كل الشاشات (عربي/إنجليزي × فاتح/داكن، والسمات الأربع × فاتح/داكن) مع فحص الوصول ATF.

```bash
./gradlew :app:recordRoborazziDebug
```
يحفظ صور اللقطات في `app/build/outputs/roborazzi/`.

```bash
./gradlew :app:lintDebug
```
يشغّل فحص Lint، ويجب ألا يكون فيه أي خطأ.

```bash
./gradlew :domain:generateAssets
```
اختياري: يعيد توليد الأرشيف ومخزون الألغاز والدروس (يستغرق عدة دقائق). بعده شغّل `./gradlew :domain:completeLessons` لإكمال دروس التقنيات النادرة.

## التوقيع ونسخة الإصدار

مرة واحدة فقط، أنشئ مفتاح الرفع على جهازك:

```bash
bash tools/make_keystore.sh
```
ينشئ `~/keys/sudofun-upload.jks` وملف `.env` (صلاحية 600) بكلمة مرور عشوائية قوية.

احفظ نسخة احتياطية من الملفين في مكان آمن. إن ضاع المفتاح، فلا بد من طلب إعادة تعيينه من Google.

```bash
set -a; . ./.env; set +a; ./gradlew :app:bundleRelease :app:assembleRelease
```
يحمّل أسرار التوقيع من `.env`، ثم يبني AAB وAPK موقّعين. الناتج:

- `app/build/outputs/bundle/release/app-release.aab`: للرفع إلى Google Play.
- `app/build/outputs/apk/release/app-release.apk`
- `app/build/outputs/mapping/release/mapping.txt`: ارفعه مع كل إصدار لتقرأ تقارير الأعطال.

ملفا `.env` والمفتاح مستبعدان من Git دائمًا، والقالب في `.env.example`.

## التثبيت اللاسلكي على الهاتف

على الهاتف، افتح: الإعدادات ‹ خيارات المطوّر ‹ تصحيح الأخطاء اللاسلكي ‹ إقران الجهاز برمز.

```bash
adb pair 192.168.1.20:37000
```
يقرن الكمبيوتر بالهاتف. استبدل العنوان والمنفذ بما يظهر على الهاتف، ثم أدخل الرمز.

```bash
adb connect 192.168.1.20:41000
```
يتصل بالهاتف بالعنوان والمنفذ الظاهرين في شاشة تصحيح الأخطاء اللاسلكي نفسها.

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
يثبّت نسخة التطوير. اسم حزمتها `com.mmlab.sudofun.debug`، فتعمل بجانب نسخة المتجر.

## قبل النشر

استبدل البريد والروابط المؤقتة في `app/src/main/kotlin/com/mmlab/sudofun/core/AppConfig.kt`، ومعرّفات AdMob التجريبية بمعرّفاتك (وأيضًا `admob_app_id` في `tools/strings_table.py`).
الخطوات كاملة في [store/release_guide.md](store/release_guide.md).

## الترخيص

جميع الحقوق محفوظة © Mecha Maker Lab. انظر [LICENSE](LICENSE) و[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
