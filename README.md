# SMD Components Toolkit

**Offline bilingual (Persian RTL & English LTR) Android engineering toolkit for SMD resistors and SMD capacitors.**

**مجموعه ابزار کاملاً آفلاین و دوزبانه (فارسی راست‌به‌چپ و انگلیسی چپ‌به‌راست) برای شناسایی، رمزگشایی و محاسبات مقاومت‌ها و خازن‌های SMD.**

---

## English Overview

### Core Capabilities
- **SMD Resistor Module**
  - 3-digit standard codes (`103` = 10 kΩ, `472` = 4.7 kΩ, `220` = 22 Ω)
  - 4-digit precision codes (`1002` = 10 kΩ, `4701` = 4.7 kΩ, `2200` = 220 Ω)
  - Complete validated **EIA-96** table (96 base values `01`–`96` + multipliers `Z, Y/R, X/S, A, B/H, C, D, E, F`)
  - R-decimal notation (`4R7`, `R47`, `0R22`), zero-ohm jumpers (`0`, `00`, `000`, `0000`, `0R0`), and flagged extended `K`/`M` markings
  - Value-to-code encoder (3-digit, 4-digit, EIA-96) with exactness warnings & nearest standard value hints
  - Engineering calculators: Series, Parallel, Ohm's Law & Power (with 2× thermal derating package guidance), Voltage Divider
  - **IEC 60063 E6, E12, E24, E48, E96, E192** tables & nearest-standard finder
- **SMD Capacitor Module** (strictly separated from resistor logic)
  - Standard 3-digit pF codes (`104` = 100 nF, `103` = 10 nF, `105` = 1 µF, `472` = 4.7 nF)
  - Convention-gated decimal `R`-notation (`4R7` = 4.7 pF), explicit unit markings (`100n`, `4.7uF`), and **Manual Entry** for unmarked MLCCs
  - Simultaneous `pF` / `nF` / `µF` / `F` conversion
  - Strict non-guessing specification policy: **voltage rating, tolerance, and dielectric are never inferred** from numeric codes
  - Dielectrics reference (`C0G/NP0`, `X7R`, `X5R`, `Y5V`), categories (MLCC, Tantalum, Aluminum Electrolytic), and tolerance letter guide
  - Engineering calculators with formula & substitution proofs: Series, Parallel, RC Time Constant (`τ`), RC Cutoff Frequency (`f_c`), Capacitive Reactance (`X_C`), Stored Energy & Charge (`E`, `Q`), Unit Converter, RC Filter Design (`solve R or C`)
- **Electronics Learning Center**: Bilingual step-by-step guides, tap-to-try decoder examples, common bench mistakes, and expandable full EIA-96 lookup table.
- **UX & Accessibility**: Material 3, instant in-app Persian (RTL) / English (LTR) switching with LTR-isolated numeric readouts, bundled **Vazirmatn** and **JetBrains Mono** fonts, Light/Dark/System themes, 4 configurable palettes (*PCB Emerald*, *Blueprint Cobalt*, *Bench Amber*, *Dynamic*), adaptive `NavigationBar`/`NavigationRail`, and zero permissions required.

### Standards & References
- **IEC 60062**: Marking codes for resistors and capacitors
- **IEC 60063**: Preferred number series (`E6`, `E12`, `E24`, `E48`, `E96`, `E192`)
- **EIA-96**: 1% precision 3-character SMD resistor marking standard

### Store Readiness (Cafe Bazaar / Myket / Google Play)
- Unique `applicationId`: `com.veisimohammad.smdtoolkit`
- `versionCode = 1`, `versionName = "1.0.0"`
- `android:allowBackup="false"`
- **Permissions**: None (100% offline, privacy-preserving)
- **Signed Release APK**: Configure your upload keystore (`my-upload-key.jks`) and environment variables (`RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`), then run `./gradlew :app:assembleRelease`.

---

## معرفی فارسی

### قابلیت‌های اصلی
- **ماژول مقاومت SMD**
  - رمزگشایی کدهای ۳ رقمی (`103`، `472`، `220`)، ۴ رقمی (`1002`، `4701`، `2200`)، جدول کامل **EIA-96** (کدهای `01` تا `96` با تمام ضریب‌ها)، مارکینگ اعشاری `R`، جامپرهای صفر اهم (`0`, `00`, `000`, `0R0`) و کدهای K/M با هشدار عدم جهان‌شمولی
  - تبدیل مقدار مقاومت به کدهای معادل ۳ رقمی، ۴ رقمی و EIA-96
  - ماشین‌حساب‌های مهندسی: سری، موازی، قانون اهم و توان (همراه با راهنمای پکیج و ضریب اطمینان حرارتی)، مقسم ولتاژ
  - جداول استاندارد `E6` تا `E192` و یابنده نزدیک‌ترین مقدار استاندارد
- **ماژول خازن SMD** (کاملاً جدا از منطق مقاومت)
  - کدهای ۳ رقمی بر پایه پیکوفاراد (`104` = `100 nF`، `103` = `10 nF`، `105` = `1 µF`، `472` = `4.7 nF`)
  - انتخاب صریح روش کدگذاری (۳ رقمی، اعشاری با R، واحد صریح، یا **ورود دستی برای خازن‌های سرامیکی بدون مارکینگ**)
  - تبدیل هم‌زمان `pF`، `nF`، `µF` و `F`
  - **عدم حدس‌زنی مشخصات نامعلوم**: ولتاژ، تلرانس و نوع دی‌الکتریک هرگز بدون مستندات دیتاشیت حدس زده نمی‌شوند
  - ۸ ماشین‌حساب مهندسی همراه با نمایش فرمول و مراحل جایگذاری: سری، موازی، ثابت زمانی `τ`، فرکانس قطع `f_c`، راکتانس `X_C`، انرژی و بار ذخیره‌شده، تبدیل واحد و طراحی فیلتر RC
- **مرکز آموزش الکترونیک** با مقالات دوزبانه، مثال‌های قابل اجرا در دیکودر و جدول مرجع کامل EIA-96
- **طراحی و دسترسی‌پذیری**: پشتیبانی کامل از زبان فارسی (RTL) و انگلیسی (LTR) با فونت‌های داخلی **Vazirmatn** و **JetBrains Mono**، ایزوله‌سازی LTR برای اعداد و فرمول‌ها، حالت روشن/تاریک و ۴ پالت رنگی قابل انتخاب

### اجرای تست‌ها و ساخت خروجی
```bash
# اجرای تمام تست‌های واحد و رابط کاربری (Robolectric)
./gradlew :app:testDebugUnitTest

# ساخت APK نسخه دیباگ
./gradlew :app:assembleDebug

# ساخت APK نسخه انتشار امضاشده (پس از تنظیم کلید امضا)
RELEASE_STORE_FILE=/path/to/my-upload-key.jks RELEASE_STORE_PASSWORD=... RELEASE_KEY_ALIAS=... RELEASE_KEY_PASSWORD=... ./gradlew :app:assembleRelease
```
