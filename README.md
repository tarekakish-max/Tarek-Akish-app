منصة الأستاذ طارق التعليمية — تطبيق أندرويد

تطبيق Kotlin + Jetpack Compose يعرض محتوى مدونة https://tarekakish.blogspot.com بواجهة عربية RTL
وثيم ليلي (#0B1120 / #F59E0B)، مع سحب تلقائي للمنشورات من بلوجر، بحث فوري، مفضلة، وعمل دون إنترنت
لآخر قائمة محمّلة. بلا إعلانات.


كيف تحصل على ملف APK بدون Android Studio


أنشئ مستودعاً جديداً على GitHub (من الموقع، زر New repository).

ارفع كل محتويات هذا المجلد إلى المستودع (بما فيه المجلد المخفي .github) في الفرع main.

افتح تبويب Actions — سيبدأ البناء تلقائياً (5–10 دقائق). يمكنك أيضاً تشغيله يدوياً: Build Android APK → Run workflow.

بعد النجاح:
من Actions → آخر عملية → Artifacts حمّل Tarek-Academy-APK، أو
الأسهل للطلاب: من Releases (يمين صفحة المستودع) حمّل Tarek-Academy.apk برابط مباشر.

على الهاتف: افتح الملف وفعّل «السماح بالتثبيت من هذا المصدر» ثم ثبّت.



ملف Tarek-Academy.apk (release) أسرع وأخف من Tarek-Academy-debug.apk. إن فشل بناء release لأي سبب
يبقى ملف debug متاحاً دائماً.



أين أعدّل؟

ما تريد تغييره	الملف
إضافة صف/قسم/تصنيف جديد، أو تغيير أسماء التصنيفات	app/src/main/java/com/tarekakish/academy/data/Catalog.kt
إخفاء عناصر زائدة من صفحات المدونة داخل التطبيق	app/src/main/java/com/tarekakish/academy/ui/WebCss.kt
الألوان	app/src/main/java/com/tarekakish/academy/ui/Theme.kt
رقم واتساب والروابط	Catalog.kt
الأيقونة	app/src/main/res/drawable/ic_launcher_foreground.xml
اسم التطبيق تحت الأيقونة	app/src/main/res/values/strings.xml

ملاحظات


التحديثات: مفتاح التوقيع ثابت (app/tarek-academy.jks) فيمكن تثبيت كل نسخة جديدة فوق القديمة دون حذفها. رقم الإصدار يزداد تلقائياً مع كل عملية بناء.

الأمان: المفتاح موجود داخل المشروع (وكلمته في app/build.gradle.kts) لتسهيل الأمر. هذا مناسب لتوزيع التطبيق مباشرة على الطلاب، لكنه غير مناسب للنشر على Google Play؛ للنشر هناك أنشئ مفتاحاً جديداً وخزّنه في GitHub Secrets.

المنشورات: يُسحب ملخص كل منشور من تغذية feeds/posts/summary الخفيفة (بدل default الثقيلة بكود المختبرات)، ويعود تلقائياً إلى default إن لزم.

المشروع لا يحوي ملف gradle-wrapper.jar (ملف ثنائي)؛ يولّده ملف البناء تلقائياً ثم يشغّل ./gradlew assembleDebug.

