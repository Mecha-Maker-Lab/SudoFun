# معمارية سودوكو

التطبيق بنشاط واحد (`MainActivity`) وواجهة Compose كاملة، بنمط MVVM:

- الشاشات تقرأ حالتها من `StateFlow` وتستدعي دوال في الـ ViewModel.
- الـ ViewModel يكلّم المستودعات ومحرك اللعب.

لا خادم ولا تحليلات ولا تسجيل دخول: كل شيء على الجهاز، والنسخ الاحتياطي التلقائي من Android مفعّل.

## الوحدات

```mermaid
graph TD
    app[":app<br/>الواجهة والصوت والإعلانات والشراء"] --> designsystem[":designsystem<br/>الألوان والسمات والمكوّنات"]
    app --> data[":data<br/>DataStore + الأصول"]
    app --> domain[":domain<br/>Kotlin خالص"]
    data --> domain
    baselineprofile[":baselineprofile"] -.->|يولّد ملف التعريف| app
```

**`:domain`**: بلا أي اعتماد على Android، فيُختبر بسرعة على JVM (تغطية Kover ≥ 80%، والحالية نحو 99%). فيه:

| المجال | الملفات |
|---|---|
| النماذج | `Grid` (4×4 و6×6 و9×9 والقطري) و`Puzzle` و`Cage` و`Variant` و`Level` |
| الحل والتقييم | `BacktrackSolver` (حل بأقنعة البتات، وعدّ الحلول للتحقق من التفرد)؛ `LogicSolver` (21 تقنية في 6 درجات، ومنها يُحسب تقييم اللغز) |
| التوليد | `Generator` للأنماط كلها، ومعه أقفاص Killer |
| اللعب | `GameEngine` (دوال نقية: إدخال، ملاحظات، تراجع/إعادة، تلميح، أخطاء، فوز) و`Scoring` |
| التقدم | `Daily` (لغز اليوم من بذرة التاريخ) و`Stats` و`Achievements` |
| الدروس | `Lesson` و`LessonFinder` |
| أدوات وقت التطوير | `AssetGenerator` و`LessonTool` |

**`:data`**: يحوي:

- `SettingsRepository`: يعمل على Preferences DataStore.
- `ProgressRepository` و`GamesRepository` و`PoolRepository`: ملفات JSON في DataStore.
- `ArchiveRepository` و`LessonRepository`: تقرأ الأصول المضمّنة `archive.txt` و`lessons.json` و`pool.json`.

**`:designsystem`**: يحوي:

- `SudoColors` للسمات الأربع، والخط، والرموز.
- `Robot` بخمسة تعابير وأداة لكل سمة، و`PatternBackground` و`boardFrame` و`Celebration` و`MechanicalSwitch`.
- اختبار التباين `ContrastTest`.

**`:app`**: يحوي:

- الشاشات والتنقل الآمن بالأنواع (`@Serializable` routes).
- `PuzzleFactory`، و`Recorder`، و`SoundEngine` و`Feedback`.
- `AdsManager` و`BillingManager`، والتقييم داخل التطبيق والتحديث المرن.

## تدفّق البيانات

```mermaid
flowchart LR
    DS[(DataStore)] -->|Flow| Repos[المستودعات]
    Assets[(الأصول)] --> Repos
    Repos --> MVM[MainViewModel<br/>الإعدادات والتقدم والإعلانات]
    Repos --> GVM[GameViewModel<br/>GameUi: StateFlow]
    Engine[GameEngine<br/>دوال نقية] <--> GVM
    Factory[PuzzleFactory] --> GVM
    Billing[BillingManager] -->|adsRemoved| MVM
    MVM -->|حالة| UI[شاشات Compose]
    GVM -->|حالة| UI
    UI -->|أحداث| GVM
    GVM -->|حفظ تلقائي| Repos
```

- **`MainViewModel`** يعرض:
  - الإعدادات والتقدم والألعاب المحفوظة.
  - حالة الإعلانات `AdState`: البانر، ونمط المكافأة (مجاني / إعلان / بلا اتصال)، وإزالة الإعلانات.
- **`GameViewModel`** يحمل `GameState` واحدة (اللوحة والملاحظات والسجل والوقت والتلميحات والأخطاء):
  - كل حركة تمر عبر `GameEngine` ثم تُحفظ فورًا.
  - المؤقت يحفظ كل 10 ثوانٍ.
  - معاملات المسار والتحديد في `SavedStateHandle`، فتنجو اللعبة من موت العملية.
- **`PuzzleFactory`**:
  - يحضّر في الخلفية مخزونًا من ألغاز المستويات البطيئة (خبير، ومحترف، وأقصى، والقطري الصعب، وKiller المتوسط والصعب).
  - يحضّر لغز اليوم مسبقًا، فيبدأ اللعب فورًا.
- **`Recorder`** يسجّل البدء والخسارة والفوز، ويحدّث الإحصاءات والشارات وأفضل الأرقام وأيام اليومي.

## التنقل

```mermaid
flowchart TD
    Splash[الشاشة الافتتاحية] --> Home[الرئيسية]
    Home --> Game[اللعب]
    Home --> Archive[الأرشيف] --> Game
    Home --> HowTo[طريقة اللعب] --> Lesson[الدرس]
    HowTo --> KidsRules[قواعد الأطفال]
    Home --> Themes[السمات]
    Home --> Trophies[خزانة الكؤوس]
    Daily[اليومي] --> Game
    Game --> Result[النتيجة]
    Game -->|تلميح| Lesson
    Stats[الإحصاءات]
    Settings[الإعدادات] --> Themes
```

الشريط السفلي: الرئيسية، واليومي، والإحصاءات، والإعدادات. والرجوع التنبؤي مفعّل.

## الإعلانات والشراء

- إعلان البانر يظهر في الرئيسية والإحصاءات والأرشيف والتقويم اليومي والنتيجة فقط، وأبدًا فوق اللوحة. ولا يظهر أي إعلان في الجلسة الكاملة الأولى.
- الإعلانات بمكافأة في ثلاثة مواضع فقط: تلميح إضافي، وفرصة ثانية، ولغز يوم ماضٍ.
- إعدادات الأسرة:
  - `TFCD` و`TFUA` مفعّلان، وأقصى تصنيف محتوى G، والإعلانات غير مخصصة.
  - تُطلب الموافقة عبر UMP.
- بلا اتصال: يختفي البانر، وتتعطل أزرار المكافأة مع تلميح يشرح السبب.
- شراء "إزالة الإعلانات" (`remove_ads`) لمرة واحدة:
  - يزيل البانر.
  - يمنح كل مكافأة دون إعلان، ضمن الحدود نفسها.
- الشراء والروابط الخارجية خلف بوابة الوالدين.

## الأداء والجودة

- R8 مع تقليص الموارد، وحذف `Log` من الإصدار، وحفظ ملف `mapping.txt`.
- ملف Baseline Profile مضمّن، ووحدة `:baselineprofile` لإعادة توليده على جهاز.
- StrictMode في نسخة التطوير، وLeakCanary في نسخة التطوير فقط.
- التكامل المستمر (`.github/workflows/android.yml`): بناء نسخة التطوير، ثم اختبارات الوحدة واللقطات مع ATF، ثم Lint. بلا أي أسرار.
