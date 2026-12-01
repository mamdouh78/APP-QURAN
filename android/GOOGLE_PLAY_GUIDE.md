# دليل التحديث المستمر والرفع على Google Play لتطبيق رفيق القرآن

## أولاً: التحديث فوق التطبيق المثبت على الجوال بدون حذفه أبداً
لتثبيت أي إصدار جديد فوق النسخة الحالية مع الحفاظ على العلامات المرجعية، الختمة، والإعدادات:

1. **ثبات التوقيع في GitHub Actions:**
   - تم تجهيز ملف `.github/workflows/build-apk.yml` ليحفظ نفس مفتاح الـ Debug عبر `actions/cache` تلقائياً، وينشر ملف التحديث مباشرة في **GitHub Releases** بعنوان `latest` (`RafiqAlQuran-latest.apk`).
   - **ولضمان مفتاح دائم 100% لا يتغير أبداً (حتى لو مرت شهور) ومناسب أيضاً لمتجر Google Play:** أضف الأسرار الأربعة التالية في مستودعك عبر:
     `GitHub Repo → Settings → Secrets and variables → Actions → New repository secret`
     - `RELEASE_KEYSTORE_BASE64`: محتوى ملف `.jks` محولاً إلى Base64.
     - `RELEASE_STORE_PASSWORD`: كلمة مرور Keystore.
     - `RELEASE_KEY_ALIAS`: اسم المفتاح (Key Alias).
     - `RELEASE_KEY_PASSWORD`: كلمة مرور المفتاح.
   - بمجرد إضافة هذه الأسرار، سيبني GitHub تلقائياً ملف **`RafiqAlQuran-latest.apk`** (موقّعاً رسمياً للتحديث المباشر) وملف **`RafiqAlQuran-release.aab`** (الجاهز لمتجر Google Play).

2. **كيف يصل التحديث لهاتفك تلقائياً؟**
   - مع كل تعديل ترفعه على GitHub، ارفع قيمة `versionCode` (مثلاً من `220` إلى `221`) و`versionName` في `app/build.gradle.kts` وفي ملف `version.json`.
   - عند فتح التطبيق على هاتفك، يفحص `AppUpdateChecker` ملف `version.json` تلقائياً ويعرض نافذة **«تحديث وتثبيت الآن»** لتحميل التحديث وتثبيته فوق التطبيق الحالي بدون حذفه!

---

## ثانياً: خطوات النشر على Google Play Console
1. أنشئ ملف التوقيع (`.jks`) في Android Studio أو بأمر `keytool`:
   ```bash
   keytool -genkey -v -keystore upload-keystore.jks -keyalg RSA -keysize 2048 -validity 10000 -alias rafiq_key
   ```
2. حوّله إلى Base64 وأضفه في GitHub Secrets، أو استخدم `Build > Generate Signed Bundle / APK > Android App Bundle (.aab)` في Android Studio.
3. ارفع ملف `app-release.aab` على Google Play Console وفعّل **Play App Signing** وأرفق رابط سياسة الخصوصية (`PRIVACY_POLICY.md`).
