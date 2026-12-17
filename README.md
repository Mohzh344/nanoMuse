# nanoMuse for Android

**A Muse-inspired redesign, with Arabic support, an AMOLED theme, and emoji reactions.**

[العربية](#arabic) · [Download signed ARM64 APK](https://github.com/Mohzh344/nanoMuse/releases/download/v1.0.11-build63-arm64/app-release.apk) · [All releases](https://github.com/Mohzh344/nanoMuse/releases)

This is an independent Android fork of the open-source [nanoMuse](https://github.com/nano-muse/nanoMuse) personal agent. The interface is inspired by Muse. This project is not affiliated with or endorsed by Meta.

## What's different

- **Muse-inspired design.** Floating controls with real backdrop blur, capsule-shaped Settings, and a restyled drawer and pop-up menus.
- **Arabic support.** An Arabic interface with proper right-to-left layout and fixes for messages that mix Arabic, Latin text, numbers, and punctuation.
- **True-black AMOLED theme.** A black canvas rather than dark grey.
- **Emoji reactions.** Long-press a message to react. Your chosen emoji appears in a small capsule on the message.

### More improvements

- **Real logos for 58 connectors** replace letter tiles.
- **Material Symbols Rounded throughout**, with a specific glyph for each conversation action, including protection, token usage, Skills, MCP servers, Memory, and Read replies.
- **Compact, animated composer menu**, plus a grey rounded conversation menu with circular icon chips.
- **A floating Back disc** with backdrop blur and a soft shadow, whose press indication stays inside the circle; the Settings title band is solid and fades below it, so scrolling rows never show through the title.
- **A "nanoMuse Computer" panel.** When nanoMuse uses your screen, tap the run's chip in the conversation, or the strip above the composer while it runs, to see the mirrored screen, the step it is on, and how long it has taken.
- **Cleaner Settings labels** in English sentence case, correctly mirrored Arabic rows, and a selectable color for your own chat bubbles.

## Screenshots

| Arabic (RTL) | English (LTR) |
| :---: | :---: |
| <img src="docs/screenshots/fork/settings-ar.png" width="255" alt="Arabic Settings with the floating back button at the upper right."> | <img src="docs/screenshots/fork/settings-en.png" width="255" alt="English Settings with the floating back button at the upper left."> |

*Settings in the installed Android app, captured on a clean emulator.*

## Install

1. Use a phone running **Android 8.0 or later** with an **ARM64 (`arm64-v8a`)** system. This APK is not for 32-bit or x86 devices.
2. Download and open [`app-release.apk`](https://github.com/Mohzh344/nanoMuse/releases/download/v1.0.11-build63-arm64/app-release.apk). If Android asks, allow installs from the browser or file manager you used. You can turn that permission off again afterward.
3. Open nanoMuse. Use **Settings → Appearance → Language** to choose Arabic. **Appearance** also holds the theme and bubble color options.

An update from this fork normally keeps your data. The official upstream APK uses a different signing key, so Android may refuse to install this fork over it. Back up what you need before uninstalling either app; uninstalling can erase its local data.

## Source and license

- [Exact source of the current APK](https://github.com/Mohzh344/nanoMuse/commit/8c53b42fc43a4428efde57f0d7a416d603aea99a). Clone this fork with `git clone --recurse-submodules https://github.com/Mohzh344/nanoMuse.git`; see [build instructions](android/BUILDING.md) and the [release workflow](.github/workflows/release-apk.yml).
- Based on [nano-muse/nanoMuse](https://github.com/nano-muse/nanoMuse). Credit goes to the nanoMuse and OpenMinis contributors. For desktop, iOS, and web versions, see upstream.
- Licensed under **GNU GPL version 3 or later**. See [LICENSE](LICENSE), [NOTICE](NOTICE), and the [third-party notices](THIRD_PARTY_NOTICES.md).

<a name="arabic"></a>

## العربية

<div dir="rtl">
<h3>واجهة مستوحاة من Muse، مع دعم العربية وسمة AMOLED والتفاعلات بالإيموجي</h3>
<p>هذه نسخة مستقلة من تطبيق <a href="https://github.com/nano-muse/nanoMuse">nanoMuse</a> مفتوح المصدر لنظام أندرويد. تصميمها مستوحى من Muse، لكنها غير تابعة لشركة Meta ولا تحظى بتأييدها.</p>
<ul>
<li><b>تصميم مستوحى من Muse.</b> أزرار عائمة تُموّه المحتوى خلفها فعليًا، وإعدادات بعناصر مستديرة، وتصميم جديد للشريط الجانبي والقوائم المنبثقة.</li>
<li><b>واجهة عربية.</b> تخطيط من اليمين إلى اليسار، مع إصلاح عرض الرسائل التي تجمع بين العربية والحروف اللاتينية والأرقام وعلامات الترقيم.</li>
<li><b>سمة AMOLED بالأسود الخالص.</b> خلفية سوداء بدل الرمادي الداكن.</li>
<li><b>التفاعل بالإيموجي.</b> اضغط مطوّلًا على رسالة واختر تفاعلًا؛ يظهر الإيموجي في شارة مستديرة صغيرة على الرسالة.</li>
</ul>
<h3>تحسينات أخرى</h3>
<ul>
<li><b>الشعارات الحقيقية لـ58 خدمة متكاملة</b> بدل المربعات التي تحمل الحروف الأولى.</li>
<li><b>أيقونات Material Symbols Rounded في أنحاء التطبيق.</b> لكل إجراء في قائمة المحادثة رمز يدل عليه، مثل الحماية واستخدام الرموز والمهارات وخوادم MCP والذاكرة وقراءة الردود.</li>
<li><b>قائمة مرفقات مدمجة ومتحرّكة</b>، وقائمة محادثة رمادية بحواف مستديرة وأيقونات داخل دوائر.</li>
<li><b>زر رجوع عائم</b> يموّه المحتوى خلفه وله ظل خفيف، ويبقى أثر الضغط داخل الدائرة. ويبقى عنوان الصفحة صلبًا مع تلاشٍ أسفله، فلا تظهر صفوف القائمة خلفه أثناء التمرير.</li>
<li><b>تسميات إنجليزية متّسقة في الإعدادات</b>، وصفوف تنعكس في الواجهة العربية، وخيار لتغيير لون فقاعة رسائلك.</li>
</ul>
<h3>التثبيت</h3>
<ol>
<li>تحتاج إلى هاتف يعمل بنظام <b>أندرويد 8.0 أو أحدث</b> وبمعمارية <b><code>arm64-v8a</code></b>. لا تعمل هذه الحزمة على أجهزة 32 بت أو أجهزة x86.</li>
<li>نزّل <a href="https://github.com/Mohzh344/nanoMuse/releases/download/v1.0.11-build63-arm64/app-release.apk">ملف APK الموقّع</a> من <a href="https://github.com/Mohzh344/nanoMuse/releases">إصدارات هذا الفرع</a> وافتحه على هاتفك. إن طلب أندرويد السماح بالتثبيت من المتصفّح أو مدير الملفات الذي استخدمته، يمكنك إلغاء الإذن بعد التثبيت.</li>
<li>افتح التطبيق، ثم اختر <b>العربية</b> من <b>الإعدادات ← المظهر ← اللغة</b>. ومن <b>المظهر</b> يمكنك أيضًا اختيار السمة ولون فقاعة رسائلك.</li>
</ol>
<p>عادةً يحتفظ التحديث فوق إصدار سابق من هذا الفرع ببياناتك. النسخة الرسمية موقّعة بمفتاح مختلف، لذلك قد يرفض أندرويد تثبيت هذا الفرع فوقها. خذ نسخة احتياطية مما تحتاجه قبل إزالة أي نسخة، لأن إزالة التطبيق قد تمحو بياناته المحلية.</p>
<h3>المصدر والترخيص</h3>
<p><a href="https://github.com/Mohzh344/nanoMuse/commit/8c53b42fc43a4428efde57f0d7a416d603aea99a">الشيفرة المصدرية المطابقة لملف APK الحالي</a> متوفرة في هذا المستودع، مع <a href="android/BUILDING.md">تعليمات البناء</a>. يستند هذا الفرع إلى <a href="https://github.com/nano-muse/nanoMuse">nanoMuse</a> ويحفظ حقوق ونَسب مساهمي nanoMuse وOpenMinis. تتوفر نسخ سطح المكتب وiOS والويب في المشروع الأصلي.</p>
<p>الترخيص هو <b>GNU GPL، الإصدار الثالث أو أي إصدار لاحق</b>. راجع <a href="LICENSE">الترخيص</a> و<a href="NOTICE">إشعار حقوق النشر</a> و<a href="THIRD_PARTY_NOTICES.md">إشعارات المكونات الخارجية</a>.</p>
</div>
