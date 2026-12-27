# What's 4th D?
جاوا، حداقل Android 8، کاملاً آفلاین و بدون کتابخانه خارجی. (ساخت اول برای دانلود Gradle به اینترنت نیاز دارد.)

## ساخت APK
1. Android Studio را از developer.android.com/studio دانلود و با تنظیمات Standard نصب کنید.
2. فایل ZIP را استخراج کنید (راست‌کلیک ← Extract All). مسیر بدون حروف فارسی بهتر است.
3. در Android Studio گزینه Open را بزنید و پوشه Whats4thD را انتخاب کنید.
4. در Tools ← SDK Manager، ‏Android SDK Platform 34 را نصب کنید. در Settings ← Build Tools ← Gradle، ‏Gradle JDK را 17 بگذارید. سپس Sync.
5. خطاها: اگر دانلود وابستگی شکست خورد، اینترنت/پراکسی را بررسی و حالت Offline Gradle را خاموش کنید؛ بعد File ← Sync Project with Gradle Files. اگر SDK پیدا نشد، مسیر آن را در SDK Manager تنظیم کنید.
6. از Build ← Build App Bundle(s) / APK(s) ← Build APK(s) استفاده کنید.
7. خروجی: `app/build/outputs/apk/debug/app-debug.apk`
8. نصب: فایل را به گوشی ببرید، اجازه «نصب برنامه‌های ناشناس» بدهید و اجرا کنید. یا با USB Debugging دکمه Run را بزنید.
9. نسخه امضاشده: Build ← Generate Signed App Bundle / APK ← APK ← Create new keystore، سپس release. خروجی معمولاً در `app/release/` است. فایل keystore و رمز آن را حتماً نگه دارید.

## آزمایش
هر چهار مرحله، لغزنده‌ها، چرخش، تمرین، آزمون، ذخیره تصویر و حالت روشن/تاریک را امتحان کنید.
