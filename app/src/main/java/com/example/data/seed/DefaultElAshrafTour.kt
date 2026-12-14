package com.example.data.seed

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.model.QuizQuestion
import com.example.data.model.TourStop

object DefaultElAshrafTour {

    const val CURRENT_SEED_VERSION = 6

    @DrawableRes
    fun resolveDrawableRes(key: String): Int? = when (key) {
        "stop_01_sayeda_nafisa" -> R.drawable.stop_01_sayeda_nafisa
        "stop_02_qalawun" -> R.drawable.stop_02_qalawun
        "stop_03_fatima_khatun" -> R.drawable.stop_03_fatima_khatun
        "stop_04_ibn_sirin" -> R.drawable.stop_04_ibn_sirin
        "stop_05_sayeda_ruqayya" -> R.drawable.stop_05_sayeda_ruqayya
        "stop_06_jafari_atika" -> R.drawable.stop_06_jafari_atika
        "stop_07_shajar_al_durr" -> R.drawable.stop_07_shajar_al_durr
        "stop_08_sayeda_sukaina" -> R.drawable.stop_08_sayeda_sukaina
        "stop_09_mohamed_al_anwar" -> R.drawable.stop_09_mohamed_al_anwar
        "stop_10_sabil_om_abbas" -> R.drawable.stop_10_sabil_om_abbas
        else -> null
    }

    fun defaultStops(): List<TourStop> = listOf(
        TourStop(
            id = "stop_01",
            orderIndex = 1L,
            titleEn = "Al-Sayeda Nafisa Mosque",
            titleAr = "مسجد السيدة نفيسة",
            subtitleEn = "Start Point • Gateway to El Ashraf Street",
            subtitleAr = "نقطة البداية • بوابة شارع الأشراف",
            eraEn = "19th-Century Mamluk Revival / Shrine of Ahl al-Bayt",
            eraAr = "مقام أهل البيت • بوابة المسار التاريخي",
            descriptionEn = "Our motion-picture journey begins at the revered Mosque of Al-Sayeda Nafisa, celebrated for its striped ablaq limestone facade, carved muqarnas portal, and deep spiritual heritage along El Ashraf Street.",
            descriptionAr = "تبدأ رحلتنا السينمائية من مسجد السيدة نفيسة رضي الله عنها، بوابة شارع الأشراف، حيث تتألق الواجهة الحجرية المقلمة والمقرنصات المملوكية العريقة.",
            narrationEn = "Welcome travelers! I'm Marwan, your masked tour guide. We begin our flight at Al-Sayeda Nafisa Mosque—gateway to historic El Ashraf Street. Scroll down to fly with me to the next landmark!",
            narrationAr = "أهلاً بكم يا أصدقاء! أنا مروان، مرشدكم المقنّع. نبدأ رحلتنا من مسجد السيدة نفيسة، بوابة شارع الأشراف التاريخي. مرّروا الشاشة لنطير معاً إلى المعلم التالي!",
            mapX = 0.52,
            mapY = 0.18,
            heroDrawableKey = "stop_01_sayeda_nafisa"
        ),
        TourStop(
            id = "stop_02",
            orderIndex = 2L,
            titleEn = "Dome of Al-Ashraf Khalil ibn Qalawun",
            titleAr = "قبة الأشرف خليل بن قلاوون",
            subtitleEn = "Stop 2 • Bahri Mamluk Octagonal Dome",
            subtitleAr = "المحطة ٢ • قبة السلطان الأشرف خليل",
            eraEn = "Bahri Mamluk • 1288 CE",
            eraAr = "العصر المملوكي البحري • ١٢٨٨ م",
            descriptionEn = "Built in 1288 CE by Sultan Al-Ashraf Khalil ibn Qalawun, this iconic Mamluk mausoleum rises on a stone base with an octagonal drum, round windows, and carved stucco bands.",
            descriptionAr = "شيدها السلطان الأشرف صلاح الدين خليل بن قلاوون عام ١٢٨٨ م، وتتميز برقبة مثمنة الأضلاع ونوافذ دائرية وزخارف جصية من روائع العمارة المملوكية.",
            narrationEn = "Whoosh! We've landed at the Dome of Al-Ashraf Khalil ibn Qalawun from 1288 CE. Look up at the octagonal drum and circular medallions crowning the stone dome!",
            narrationAr = "وصلنا طيراناً إلى قبة الأشرف خليل بن قلاوون من عام ١٢٨٨ ميلادية! تأملوا الرقبة المثمنة والنوافذ الدائرية التي تزين هذه القبة المملوكية البديعة.",
            mapX = 0.22,
            mapY = 0.30,
            heroDrawableKey = "stop_02_qalawun"
        ),
        TourStop(
            id = "stop_03",
            orderIndex = 3L,
            titleEn = "Dome of Fatima Khatun",
            titleAr = "قبة فاطمة خاتون",
            subtitleEn = "Stop 3 • Umm al-Salih Mausoleum Complex",
            subtitleAr = "المحطة ٣ • قبة أم الصالح",
            eraEn = "Bahri Mamluk • 1284 CE",
            eraAr = "العصر المملوكي البحري • ١٢٨٤ م",
            descriptionEn = "Commissioned by Sultan Qalawun for his wife Fatima Khatun in 1284 CE, this monument preserves one of Cairo's finest early Mamluk triple-arched window compositions and carved minaret fragments.",
            descriptionAr = "بناها السلطان المنصور قلاوون لزوجته فاطمة خاتون (أم الصالح) سنة ١٢٨٤ م، وتشتهر بفتحاتها الثلاثية المعقودة وبقايا مئذنتها المملوكية الفريدة.",
            narrationEn = "Across the street sits the Dome of Fatima Khatun, built in 1284 CE! Notice the triple-arched openings nestled inside the historic stone archway.",
            narrationAr = "وعلى الجانب المقابل تقف قبة فاطمة خاتون التي شُيدت سنة ١٢٨٤ م! لاحظوا العقود الثلاثية البديعة داخل الواجهة الحجرية التاريخية.",
            mapX = 0.71,
            mapY = 0.27,
            heroDrawableKey = "stop_03_fatima_khatun"
        ),
        TourStop(
            id = "stop_04",
            orderIndex = 4L,
            titleEn = "Shrine of Muhammad ibn Sirin",
            titleAr = "مقام محمد بن سيرين",
            subtitleEn = "Stop 4 • Commemorative Shrine of the Great Scholar",
            subtitleAr = "المحطة ٤ • مقام العالم الجليل",
            eraEn = "Ottoman-Era Renovation • Heritage Landmark",
            eraAr = "تجديد عثماني • معلم تراثي",
            descriptionEn = "A revered neighborhood shrine honoring Imam Muhammad ibn Sirin, known in Islamic history for scholarship and dream interpretation, distinguished by its green-and-ochre ablaq stonework and marble plaque.",
            descriptionAr = "مقام أثري تبركي باسم الإمام محمد بن سيرين، ويتميز بواجهته الحجرية ذات المداميك الخضراء والصفراء واللوحة الرخامية التاريخية.",
            narrationEn = "Touchdown at Stop 4: the Shrine of Muhammad ibn Sirin! Admire the striped green and limestone facade honoring one of classical Islam's most famous scholars.",
            narrationAr = "نحلق ونحط في المحطة الرابعة: مقام محمد بن سيرين! تأملوا الواجهة المزينة بالخطوط الخضراء والحجر الجيري تخليداً لذكرى الإمام الجليل.",
            mapX = 0.25,
            mapY = 0.44,
            heroDrawableKey = "stop_04_ibn_sirin"
        ),
        TourStop(
            id = "stop_05",
            orderIndex = 5L,
            titleEn = "Al-Sayeda Ruqayya Mosque",
            titleAr = "مسجد السيدة رقية",
            subtitleEn = "Stop 5 • Fatimid Mashhad & Stucco Mihrabs",
            subtitleAr = "المحطة ٥ • المشهد الفاطمي والمحاريب الجصية",
            eraEn = "Fatimid Dynasty • 1133 CE",
            eraAr = "العصر الفاطمي • ١١٣٣ م",
            descriptionEn = "Constructed in 1133 CE during the Fatimid caliphate, the Shrine of Al-Sayeda Ruqayya houses some of the most intricate carved stucco prayer niches (mihrabs) in medieval Islamic art.",
            descriptionAr = "أُنشئ مشهد السيدة رقية عام ١١٣٣ م في العصر الفاطمي، ويضم محاريب جصية محفورة بدقة فائقة تُعد من أعظم روائع الزخرفة الفاطمية.",
            narrationEn = "Flying across to Stop 5: Al-Sayeda Ruqayya Mosque from 1133 CE! Inside lie world-famous Fatimid stucco mihrabs carved with astonishing floral geometry.",
            narrationAr = "نطير إلى المحطة الخامسة: مسجد السيدة رقية من العصر الفاطمي سنة ١١٣٣ م! يشتهر بمحاريبه الجصية الفاطمية النادرة وزخارفه الهندسية المدهشة.",
            mapX = 0.71,
            mapY = 0.41,
            heroDrawableKey = "stop_05_sayeda_ruqayya"
        ),
        TourStop(
            id = "stop_06",
            orderIndex = 6L,
            titleEn = "Dome of Al-Ja'fari and Atika",
            titleAr = "قبة الجعفري وعاتكة",
            subtitleEn = "Stop 6 • Twin Fatimid Funerary Domes",
            subtitleAr = "المحطة ٦ • القبتان الفاطميتان المتجاورتان",
            eraEn = "Fatimid Dynasty • c. 1120 CE",
            eraAr = "العصر الفاطمي • قرابة ١١٢٠ م",
            descriptionEn = "Two adjoining Fatimid mausolea dedicated to Muhammad al-Ja'fari and Sayeda Atika, famed for their three triangular pointed windows and ribbed stucco domes.",
            descriptionAr = "قبتان متجاورتان من العصر الفاطمي تعودان إلى نحو ١١٢٠ م، وتتميزان بثلاث نوافذ مثلثة الترتيب وقبة جصية مضلعة بديعة.",
            narrationEn = "Next stop, number 6: the twin Fatimid domes of Al-Ja'fari and Atika! Count the three pointed windows arranged in a crisp triangle below the sunlit dome.",
            narrationAr = "محطتنا السادسة هي قبة الجعفري وعاتكة من العصر الفاطمي! عدّوا النوافذ الثلاث المدببة المرتبة في مثلث هندسي أنيق أسفل القبة.",
            mapX = 0.24,
            mapY = 0.59,
            heroDrawableKey = "stop_06_jafari_atika"
        ),
        TourStop(
            id = "stop_07",
            orderIndex = 7L,
            titleEn = "Dome of Shajar al-Durr",
            titleAr = "قبة شجرة الدر",
            subtitleEn = "Stop 7 • Mausoleum of Egypt's Sultana",
            subtitleAr = "المحطة ٧ • قبة السلطانة شجر الدر",
            eraEn = "Ayyubid–Mamluk Transition • 1250 CE",
            eraAr = "الانتقال الأيوبي المملوكي • ١٢٥٠ م",
            descriptionEn = "Built in 1250 CE by Sultana Shajar al-Durr, one of the few women to rule Egypt, featuring a legendary glass-mosaic mihrab depicting a branching tree of pearls.",
            descriptionAr = "شيدتها السلطانة شجر الدر عام ١٢٥٠ م في مرحلة التحول إلى الدولة المملوكية، وتزدان بمحراب نادر من الفسيفساء الزجاجية يمثل شجرة اللؤلؤ.",
            narrationEn = "Welcome to Stop 7: the Dome of Sultana Shajar al-Durr from 1250 CE! Inside hides a dazzling glass-mosaic mihrab symbolizing her name—Tree of Pearls.",
            narrationAr = "أهلاً بكم في المحطة السابعة: قبة السلطانة شجر الدر من عام ١٢٥٠ م! بداخلها محراب فسيفساء زجاجية مذهل يرمز إلى اسمها: شجرة الدر واللؤلؤ.",
            mapX = 0.72,
            mapY = 0.56,
            heroDrawableKey = "stop_07_shajar_al_durr"
        ),
        TourStop(
            id = "stop_08",
            orderIndex = 8L,
            titleEn = "Al-Sayeda Sukaina Mosque",
            titleAr = "مسجد السيدة سكينة",
            subtitleEn = "Stop 8 • Ornamental Limestone & Minaret",
            subtitleAr = "المحطة ٨ • الواجهة المنحوتة والمئذنة",
            eraEn = "Ottoman & 19th-Century Restoration",
            eraAr = "تجديد عثماني وخديوي عريق",
            descriptionEn = "Dedicated to Al-Sayeda Sukaina bint al-Imam al-Husayn, this luminous mosque showcases intricate stone arabesques, an emerald endowment plaque above the portal, and a soaring Ottoman-style minaret.",
            descriptionAr = "مسجد السيدة سكينة بنت الإمام الحسين، يجمع بين النقوش الحجرية الدقيقة واللافتة الخضراء فوق المدخل الرئيسي والمئذنة العثمانية الشاهقة.",
            narrationEn = "Zooming over to Stop 8: Al-Sayeda Sukaina Mosque! Look closely at the fine stone carvings above the emerald doorway sign and the tall carved minaret.",
            narrationAr = "نتجه سريعاً إلى المحطة الثامنة: مسجد السيدة سكينة! شاهدوا دقة النقوش الحجرية فوق اللافتة الخضراء والمدخل المزخرف والمئذنة الشاهقة.",
            mapX = 0.28,
            mapY = 0.73,
            heroDrawableKey = "stop_08_sayeda_sukaina"
        ),
        TourStop(
            id = "stop_09",
            orderIndex = 9L,
            titleEn = "Sidi Mohamed Al-Anwar Mosque",
            titleAr = "مسجد سيدي محمد الأنور",
            subtitleEn = "Stop 9 • Historic Southern Neighborhood Mosque",
            subtitleAr = "المحطة ٩ • مسجد سيدي محمد الأنور الأثري",
            eraEn = "Historic Cairo Heritage Landmark",
            eraAr = "معلم تراثي في جنوب القاهرة التاريخية",
            descriptionEn = "Located near the southern bend of El Ashraf Street, Sidi Mohamed Al-Anwar Mosque greets visitors with warm golden masonry, arched portal carvings, and tranquil courtyard light.",
            descriptionAr = "يقع مسجد سيدي محمد الأنور بالقرب من نهاية شارع الأشراف الجنوبية، ويستقبل الزوار ببوابته المعقودة وحجارته الدافئة المضيئة.",
            narrationEn = "Almost at the finish line—Stop 9, Sidi Mohamed Al-Anwar Mosque! Feel the serene evening glow along the warm limestone doorway before our grand finale.",
            narrationAr = "اقتربنا من ختام الجولة في المحطة التاسعة: مسجد سيدي محمد الأنور! استشعروا دفء الحجارة الذهبية وبوابته التراثية قبل محطتنا الأخيرة.",
            mapX = 0.53,
            mapY = 0.80,
            heroDrawableKey = "stop_09_mohamed_al_anwar"
        ),
        TourStop(
            id = "stop_10",
            orderIndex = 10L,
            titleEn = "Sabil Om Abbas (Om Abas Home)",
            titleAr = "سبيل أم عباس",
            subtitleEn = "End Point • Royal Ottoman-Baroque Water Pavilion",
            subtitleAr = "نقطة النهاية • سبيل أم عباس التاريخي",
            eraEn = "Muhammad Ali Dynasty • 1867 CE",
            eraAr = "عصر أسرة محمد علي • ١٨٦٧ م",
            descriptionEn = "Our final destination! Built in 1867 CE by Princess Banba Qaden (mother of Khedive Abbas Helmi I), Sabil Om Abbas crowns the route with its sweeping painted wooden canopy and curved marble facade.",
            descriptionAr = "نقطة النهاية لرحلتنا! شيدته الأميرة بنبا قادن (أم عباس حلمي الأول) عام ١٨٦٧ م، ويتألق بمظلته الخشبية الواسعة المزخرفة وواجهته الرخامية المستديرة.",
            narrationEn = "Grand finale! We've arrived at Stop 10, Sabil Om Abbas—Om Abas Home from 1867 CE! Look up at the magnificent overhanging painted wood roof. Thank you for flying along El Ashraf Street with Marwan!",
            narrationAr = "المحطة الختامية يا أبطال! وصلنا إلى نقطة النهاية: سبيل أم عباس من عام ١٨٦٧ ميلادية! تأملوا المظلة الخشبية الضخمة المزخرفة. شكراً لمرافقة مروان في شارع الأشراف!",
            mapX = 0.70,
            mapY = 0.70,
            heroDrawableKey = "stop_10_sabil_om_abbas"
        )
    )

    fun defaultQuizQuestions(): List<QuizQuestion> = listOf(
        // Stop 1: Al-Sayeda Nafisa Mosque
        QuizQuestion(
            id = "quiz_stop_01_1",
            stopId = "stop_01",
            orderIndex = 1L,
            questionEn = "Which landmark serves as the Starting Point of our El Ashraf Street tour?",
            questionAr = "أي معلم يمثل نقطة البداية في مسار رحلتنا بشارع الأشراف؟",
            optionsEn = listOf("Al-Sayeda Nafisa Mosque", "Sabil Om Abbas", "Dome of Shajar al-Durr"),
            optionsAr = listOf("مسجد السيدة نفيسة", "سبيل أم عباس", "قبة شجرة الدر"),
            correctIndex = 0,
            explanationEn = "The route starts at Al-Sayeda Nafisa Mosque and concludes at Sabil Om Abbas.",
            explanationAr = "تبدأ الجولة من مسجد السيدة نفيسة وتنتهي عند سبيل أم عباس."
        ),
        QuizQuestion(
            id = "quiz_stop_01_2",
            stopId = "stop_01",
            orderIndex = 2L,
            questionEn = "Who rebuilt Al-Sayeda Nafisa Mosque in its grand Mamluk-revival style in 1897 CE?",
            questionAr = "من الذي أعاد بناء مسجد السيدة نفيسة بشكله الحالي الفخم عام ١٨٩٧ م؟",
            optionsEn = listOf("Khedive Abbas Helmi II", "Sultan Qalawun", "Caliph Al-Hakim"),
            optionsAr = listOf("الخديوي عباس حلمي الثاني", "السلطان المنصور قلاوون", "الخليفة الحاكم بأمر الله"),
            correctIndex = 0,
            explanationEn = "Khedive Abbas Helmi II rebuilt the mosque in 1314 AH / 1897 CE with ornate stonework.",
            explanationAr = "أعاد الخديوي عباس حلمي الثاني بناء المسجد بشكله الحالي سنة ١٣١٤ هـ / ١٨٩٧ م."
        ),
        QuizQuestion(
            id = "quiz_stop_01_3",
            stopId = "stop_01",
            orderIndex = 3L,
            questionEn = "What masonry style creates the horizontal two-tone bands on Al-Sayeda Nafisa's facade?",
            questionAr = "ما الطراز المعماري الذي يميز الخطوط الحجرية المتناوبة في واجهة مسجد السيدة نفيسة؟",
            optionsEn = listOf("Striped ablaq stonework", "Baked mud-brick plaster", "Corrugated marble sheeting"),
            optionsAr = listOf("المداميك الحجرية المقلمة «الأبلق»", "الطوب اللبن المدهون", "ألواح الرخام المموجة"),
            correctIndex = 0,
            explanationEn = "Alternating warm ochre and pale limestone courses—known as ablaq—frame the portal.",
            explanationAr = "تتألق الواجهة بأسلوب الأبلق ذي المداميك الحجرية الفاتحة والذهبية المتناوبة."
        ),

        // Stop 2: Dome of Al-Ashraf Khalil ibn Qalawun
        QuizQuestion(
            id = "quiz_stop_02_1",
            stopId = "stop_02",
            orderIndex = 4L,
            questionEn = "Which Bahri Mamluk ruler built the Dome of Al-Ashraf Khalil in 1288 CE?",
            questionAr = "من الذي شيد القبة المملوكية في المحطة الثانية عام ١٢٨٨ م؟",
            optionsEn = listOf("Sultan Al-Ashraf Khalil ibn Qalawun", "Princess Banba Qaden", "Amir Abd al-Rahman Katkhuda"),
            optionsAr = listOf("السلطان الأشرف خليل بن قلاوون", "الأميرة بنبا قادن", "الأمير عبد الرحمن كتخدا"),
            correctIndex = 0,
            explanationEn = "Built by Sultan Al-Ashraf Salah al-Din Khalil ibn Qalawun in 687 AH / 1288 CE.",
            explanationAr = "بناها السلطان الأشرف صلاح الدين خليل بن قلاوون سنة ٦٨٧ هـ / ١٢٨٨ م."
        ),
        QuizQuestion(
            id = "quiz_stop_02_2",
            stopId = "stop_02",
            orderIndex = 5L,
            questionEn = "What architectural transition rises above the square limestone walls of Stop 2?",
            questionAr = "ما الشكل المعماري الذي يعلو القاعدة الحجرية المربعة في قبة الأشرف خليل؟",
            optionsEn = listOf("An octagonal drum with round oculus windows", "Twin wooden bell towers", "A flat pharaonic pylon"),
            optionsAr = listOf("رقبة مثمنة الأضلاع ونوافذ دائرية", "برجان خشبيان للأجراس", "صرح فرعوني مسطح"),
            correctIndex = 0,
            explanationEn = "Its tall octagonal drum carries engaged corner colonnettes and pierced circular windows.",
            explanationAr = "تعلو القاعدة رقبة مثمنة الأضلاع مزودة بأعمدة ركنية ونوافذ دائرية مفرغة."
        ),
        QuizQuestion(
            id = "quiz_stop_02_3",
            stopId = "stop_02",
            orderIndex = 6L,
            questionEn = "What decorative band runs along the exterior stone wall beneath the stepped crenellations?",
            questionAr = "ما الشريط الزخرفي الممتد على الجدار الخارجي أسفل الشرفات المتدرجة للقبة؟",
            optionsEn = listOf("A carved Arabic epigraphic frieze", "Blue ceramic animal tiles", "Roman Latin mosaics"),
            optionsAr = listOf("شريط كتابي منقوش بالخط العربي", "بلاط خزفي أزرق برسوم حيوانات", "فسيفساء رومانية باللاتينية"),
            correctIndex = 0,
            explanationEn = "A monumental carved Arabic inscription band records royal titles along the stone wall.",
            explanationAr = "يلتف حول الجدار الحجري شريط كتابي أثري يوثق ألقاب السلطان وتاريخ البناء."
        ),

        // Stop 3: Dome of Fatima Khatun
        QuizQuestion(
            id = "quiz_stop_03_1",
            stopId = "stop_03",
            orderIndex = 7L,
            questionEn = "Who commissioned the Dome of Fatima Khatun (Umm al-Salih) in 1284 CE?",
            questionAr = "من الذي بنى قبة فاطمة خاتون (أم الصالح) سنة ١٢٨٤ م؟",
            optionsEn = listOf("Sultan Al-Mansur Qalawun for his wife", "Khedive Ismail", "Caliph Al-Aziz Billah"),
            optionsAr = listOf("السلطان المنصور قلاوون لزوجته", "الخديوي إسماعيل", "الخليفة العزيز بالله"),
            correctIndex = 0,
            explanationEn = "Sultan Al-Mansur Qalawun built it in 1284 CE for his wife Fatima Khatun, mother of al-Salih Ali.",
            explanationAr = "بناها السلطان المنصور قلاوون لزوجته فاطمة خاتون والدة الصالح علاء الدين علي سنة ١٢٨٤ م."
        ),
        QuizQuestion(
            id = "quiz_stop_03_2",
            stopId = "stop_03",
            orderIndex = 8L,
            questionEn = "Which window arrangement sits inside the arched bay beneath Fatima Khatun's octagonal drum?",
            questionAr = "ما التكوين المعماري للنوافذ أسفل الرقبة المثمنة في واجهة قبة فاطمة خاتون؟",
            optionsEn = listOf("Triple-arched openings topped by a round window", "Single rectangular steel frame", "Five pointed wooden shutters"),
            optionsAr = listOf("فتحات ثلاثية معقودة تعلوها قمرية دائرية", "نافذة معدنية مستطيلة مفردة", "خمس مصاريع خشبية مدببة"),
            correctIndex = 0,
            explanationEn = "The early Mamluk triple-arched composition crowned by a circular oculus is a Cairo landmark.",
            explanationAr = "تشتهر القبة بتكوينها المملوكي المبكر من فتحتين معقودتين تعلوهما نافذة دائرية."
        ),
        QuizQuestion(
            id = "quiz_stop_03_3",
            stopId = "stop_03",
            orderIndex = 9L,
            questionEn = "What social history story does the Dome of Fatima Khatun highlight on El Ashraf Street?",
            questionAr = "ما الجانب التاريخي المهم الذي تبرزه قبة فاطمة خاتون في القاهرة الإسلامية؟",
            optionsEn = listOf("Women's role in patronage and charitable endowments", "Medieval naval shipbuilding", "Ancient papyrus papermaking"),
            optionsAr = listOf("دور السيدات في العمارة والوقف الخيري", "صناعة السفن الحربية", "صناعة ورق البردي"),
            correctIndex = 0,
            explanationEn = "It commemorates influential royal women and charitable religious foundations in Mamluk Cairo.",
            explanationAr = "تُعد من القباب الأثرية التي تبرز مكانة المرأة ودورها في البناء والوقف الخيري."
        ),

        // Stop 4: Shrine of Muhammad ibn Sirin
        QuizQuestion(
            id = "quiz_stop_04_1",
            stopId = "stop_04",
            orderIndex = 10L,
            questionEn = "Which scholarly tradition is Imam Muhammad ibn Sirin famously linked with on the shrine sign?",
            questionAr = "بأي علم اشتهر الإمام محمد بن سيرين كما يظهر على لافتة المقام؟",
            optionsEn = listOf("Dream interpretation and piety", "Celestial navigation", "Glassblowing metallurgy"),
            optionsAr = listOf("تفسير الأحلام والزهد والورع", "الملاحة الفلكية", "صناعة الزجاج والمعادن"),
            correctIndex = 0,
            explanationEn = "The white plaque explicitly honors Imam Muhammad ibn Sirin, celebrated interpreter of dreams.",
            explanationAr = "تحمل اللوحة عنوان «مقام سيدي محمد بن سيرين مفسر الأحلام» المرتبط بالزهد والورع."
        ),
        QuizQuestion(
            id = "quiz_stop_04_2",
            stopId = "stop_04",
            orderIndex = 11L,
            questionEn = "What exterior colors and architectural details distinguish Stop 4 along the street?",
            questionAr = "ما الألوان والزخارف التي تميز الواجهة الخارجية لمقام ابن سيرين؟",
            optionsEn = listOf("Green-and-ochre masonry bands with muqarnas", "All-black basalt columns", "Red terracotta brick spires"),
            optionsAr = listOf("مداميك خضراء وصفراء مع مقرنصات حجرية", "أعمدة بازلتية سوداء بالكامل", "أبراج من الطوب الأحمر"),
            correctIndex = 0,
            explanationEn = "Its distinctive green and limestone bands surround a row of carved muqarnas niches.",
            explanationAr = "تتميز الواجهة بخطوطها الخضراء والحجرية المتناوبة مع صف أنيق من المقرنصات."
        ),
        QuizQuestion(
            id = "quiz_stop_04_3",
            stopId = "stop_04",
            orderIndex = 12L,
            questionEn = "Where was the historical scholar Muhammad ibn Sirin actually buried while Cairo hosts this commemorative shrine?",
            questionAr = "أين دُفن الإمام محمد بن سيرين تاريخياً بينما يقام هذا المقام تبركاً بذكراه في القاهرة؟",
            optionsEn = listOf("Basra in Iraq", "Alexandria in Egypt", "Cordoba in Spain"),
            optionsAr = listOf("البصرة في العراق", "الإسكندرية في مصر", "قرطبة في الأندلس"),
            correctIndex = 0,
            explanationEn = "Ibn Sirin lived and was buried in Basra, and Egyptians dedicated this Cairo shrine in his honor.",
            explanationAr = "توفي الإمام محمد بن سيرين ودُفن في البصرة، وأُقيم المقام في القاهرة تبركاً وتخليداً لذكراه."
        ),

        // Stop 5: Al-Sayeda Ruqayya Mosque
        QuizQuestion(
            id = "quiz_stop_05_1",
            stopId = "stop_05",
            orderIndex = 13L,
            questionEn = "What artistic treasure is Al-Sayeda Ruqayya Mosque (1133 CE) most famous for?",
            questionAr = "بماذا يشتهر مسجد السيدة رقية الذي أُنشئ عام ١١٣٣ م؟",
            optionsEn = listOf("Intricately carved Fatimid stucco mihrabs", "Pharaonic granite obelisks", "Roman stone aqueducts"),
            optionsAr = listOf("المحاريب الجصية الفاطمية المحفورة بدقة", "المسلات الجرانيتية الفرعونية", "القناطر الحجرية الرومانية"),
            correctIndex = 0,
            explanationEn = "Its carved stucco mihrabs are world-renowned masterpieces of 12th-century Fatimid craft.",
            explanationAr = "تُعد محاريبه الجصية من أعظم روائع الفن والزخرفة الفاطمية في القرن الثاني عشر."
        ),
        QuizQuestion(
            id = "quiz_stop_05_2",
            stopId = "stop_05",
            orderIndex = 14L,
            questionEn = "Who commissioned the original Fatimid Mashhad of Al-Sayeda Ruqayya in 1133 CE?",
            questionAr = "من التي أنشأت المشهد الفاطمي للسيدة رقية عام ٥٢٧ هـ / ١١٣٣ م؟",
            optionsEn = listOf("Al-Sayeda Alam al-Amiriyya", "Sultana Shajar al-Durr", "Princess Banba Qaden"),
            optionsAr = listOf("السيدة عَلَم الآمرية", "السلطانة شجر الدر", "الأميرة بنبا قادن"),
            correctIndex = 0,
            explanationEn = "Built in 1133 CE by Sayeda Alam al-Amiriyya and later renovated by Amir Katkhuda in 1760 CE.",
            explanationAr = "أنشأته السيدة عَلَم الآمرية سنة ١١٣٣ م وجدده الأمير عبد الرحمن كتخدا سنة ١٧٦٠ م."
        ),
        QuizQuestion(
            id = "quiz_stop_05_3",
            stopId = "stop_05",
            orderIndex = 15L,
            questionEn = "What structural feature under the dome made Sayeda Ruqayya a milestone in Cairo architecture?",
            questionAr = "ما العنصر الإنشائي أسفل القبة الذي جعل مشهد السيدة رقية محطة فارقة في عمارة القاهرة؟",
            optionsEn = listOf("Early tiered keel-arch niches precursor to muqarnas", "Cast-iron dome trusses", "Hanging cedar wood chains"),
            optionsAr = listOf("حنيات معقودة متدرجة مهّدت لظهور المقرنصات", "دعامات حديدية مصبوبة", "سلاسل خشبية معلقة"),
            correctIndex = 0,
            explanationEn = "Its transition zone of stacked keel-arched niches helped pioneer full Mamluk muqarnas pendentives.",
            explanationAr = "مهّدت حنياته المتدرجة أسفل القبة لتطور مقرنصات الانتقال في العمارة الإسلامية اللاحقة."
        ),

        // Stop 6: Dome of Al-Ja'fari and Atika
        QuizQuestion(
            id = "quiz_stop_06_1",
            stopId = "stop_06",
            orderIndex = 16L,
            questionEn = "How do the twin adjacent domes of Al-Ja'fari and Sayeda Atika differ visually?",
            questionAr = "كيف تختلف القبتان المتجاورتان في مشهد الجعفري وعاتكة من الخارج؟",
            optionsEn = listOf("One dome is smooth and the other is fluted", "One is glass and the other is copper", "Both are flat terraced roofs"),
            optionsAr = listOf("إحداهما ملساء والأخرى مضلعة", "إحداهما زجاجية والأخرى نحاسية", "كلتاهما ذات سقف أفقي مسطح"),
            correctIndex = 0,
            explanationEn = "Standing side by side, Al-Ja'fari has a smooth dome while Sayeda Atika features a fluted ribbed dome.",
            explanationAr = "تجاور القبة الملساء للجعفري قبةَ السيدة عاتكة المضلعة ذات الأضلاع البارزة."
        ),
        QuizQuestion(
            id = "quiz_stop_06_2",
            stopId = "stop_06",
            orderIndex = 17L,
            questionEn = "During which era were the twin domes of Al-Ja'fari and Atika constructed (c. 1120 CE)?",
            questionAr = "إلى أي عصر تاريخي تعود قبتا الجعفري وعاتكة (نحو ٥١٤ هـ / ١١٢٠ م)؟",
            optionsEn = listOf("The Fatimid era", "The Modern 20th century", "The Pharaonic Old Kingdom"),
            optionsAr = listOf("العصر الفاطمي", "العصر الحديث في القرن العشرين", "الدولة القديمة الفرعونية"),
            correctIndex = 0,
            explanationEn = "Built around 514 AH / 1120 CE under Fatimid Caliph al-Amir bi-Ahkam Allah.",
            explanationAr = "أُنشئتا في العصر الفاطمي في عهد الخليفة الآمر بأحكام الله قرابة سنة ١١٢٠ م."
        ),
        QuizQuestion(
            id = "quiz_stop_06_3",
            stopId = "stop_06",
            orderIndex = 18L,
            questionEn = "What distinction does the ribbed dome of Sayeda Atika hold in Cairo's architectural history?",
            questionAr = "ما المكانة المعمارية الخاصة التي تحظى بها القبة المضلعة للسيدة عاتكة؟",
            optionsEn = listOf("Cairo's earliest surviving fluted dome", "The tallest skyscraper in Al-Khalifa", "A 19th-century train depot roof"),
            optionsAr = listOf("أقدم قبة مضلعة باقية في القاهرة", "أعلى برج سكني في حي الخليفة", "سقف محطة قطار من القرن التاسع عشر"),
            correctIndex = 0,
            explanationEn = "Architectural historians recognize Sayeda Atika's dome as the earliest extant fluted dome in Cairo.",
            explanationAr = "تُعد قبة السيدة عاتكة من أقدم القباب المضلعة الباقية في القاهرة الإسلامية."
        ),

        // Stop 7: Dome of Shajar al-Durr
        QuizQuestion(
            id = "quiz_stop_07_1",
            stopId = "stop_07",
            orderIndex = 19L,
            questionEn = "What motif decorates the rare glass-mosaic mihrab inside the Dome of Shajar al-Durr?",
            questionAr = "ما الرسم الزخرفي في محراب الفسيفساء الزجاجية داخل قبة شجرة الدر؟",
            optionsEn = listOf("A branching tree of pearls", "A sailing Nile felucca", "A golden sundial"),
            optionsAr = listOf("شجرة مثمرة بالدر واللؤلؤ", "مركب شراعي في النيل", "ساعة شمسية ذهبية"),
            correctIndex = 0,
            explanationEn = "The Tree of Pearls glass mosaic echoes the Sultana's name, Shajar al-Durr.",
            explanationAr = "ترمز شجرة الدر واللؤلؤ في الفسيفساء الذهبية إلى اسم السلطانة شجر الدر."
        ),
        QuizQuestion(
            id = "quiz_stop_07_2",
            stopId = "stop_07",
            orderIndex = 20L,
            questionEn = "Who built the Dome of Shajar al-Durr in 1250 CE?",
            questionAr = "من التي شيدت قبة شجر الدر لنفسها عام ٦٤٨ هـ / ١٢٥٠ م؟",
            optionsEn = listOf("Sultana Shajar al-Durr, female ruler of Egypt", "Queen Nefertari", "Fatima al-Fihri"),
            optionsAr = listOf("السلطانة شجر الدر حاكمة مصر", "الملكة نفرتاري", "فاطمة الفهرية"),
            correctIndex = 0,
            explanationEn = "Built by Shajar al-Durr, one of the very few women to rule Egypt, at the close of the Ayyubid era.",
            explanationAr = "شيدتها السلطانة شجر الدر، إحدى أشهر الشخصيات النسائية التي تولت حكم مصر."
        ),
        QuizQuestion(
            id = "quiz_stop_07_3",
            stopId = "stop_07",
            orderIndex = 21L,
            questionEn = "Which historical crossroads does the 1250 CE Dome of Shajar al-Durr mark in Egypt?",
            questionAr = "ما المرحلة التاريخية المفصلية التي تمثلها قبة شجر الدر سنة ١٢٥٠ م؟",
            optionsEn = listOf("Transition from Ayyubid to Mamluk rule", "Construction of the Aswan High Dam", "Arrival of Hellenistic Alexandria"),
            optionsAr = listOf("الانتقال من العصر الأيوبي إلى المملوكي", "بناء السد العالي بأسوان", "تأسيس الإسكندرية الهلنستية"),
            correctIndex = 0,
            explanationEn = "Constructed in 1250 CE right as power shifted from the Ayyubid dynasty to the Bahri Mamluks.",
            explanationAr = "بُنيت عام ١٢٥٠ م في أواخر العصر الأيوبي وبداية قيام الدولة المملوكية."
        ),

        // Stop 8: Al-Sayeda Sukaina Mosque
        QuizQuestion(
            id = "quiz_stop_08_1",
            stopId = "stop_08",
            orderIndex = 22L,
            questionEn = "Whom does the green portal sign honor at Stop 8 along El Ashraf Street?",
            questionAr = "لمن يُنسب المسجد والمقام في المحطة الثامنة وفق اللافتة الخضراء على مدخله؟",
            optionsEn = listOf("Al-Sayeda Sukaina bint al-Imam al-Husayn", "Sultan Qaitbay", "Ibn Tulun"),
            optionsAr = listOf("السيدة سكينة بنت الإمام الحسين", "السلطان قايتباي", "أحمد بن طولون"),
            correctIndex = 0,
            explanationEn = "The emerald Awqaf plaque above the carved portal honors Sayeda Sukaina bint al-Imam al-Husayn.",
            explanationAr = "تحمل اللافتة الخضراء فوق البوابة المنحوتة اسم «السيدة سكينة بنت مولانا الإمام الحسين»."
        ),
        QuizQuestion(
            id = "quiz_stop_08_2",
            stopId = "stop_08",
            orderIndex = 23L,
            questionEn = "What architectural highlights greet visitors looking up at Al-Sayeda Sukaina Mosque's exterior?",
            questionAr = "ما أبرز الملامح المعمارية التي تلفت النظر في واجهة مسجد السيدة سكينة؟",
            optionsEn = listOf("Carved limestone muqarnas portal and tall minaret", "Exposed steel scaffolding tower", "Polychrome glass pyramid"),
            optionsAr = listOf("بوابة حجرية بمقرنصات دقيقة ومئذنة شامخة", "برج معدني مكشوف", "هرم زجاجي ملون"),
            correctIndex = 0,
            explanationEn = "A finely carved limestone portal with muqarnas stalactites rises beside a tiered Ottoman-style minaret.",
            explanationAr = "تزدان الواجهة ببوابة مقرنصة محفورة بدقة وتعلوها مئذنة شامخة ذات شرفات مزخرفة."
        ),
        QuizQuestion(
            id = "quiz_stop_08_3",
            stopId = "stop_08",
            orderIndex = 24L,
            questionEn = "Which Hijri year appears in Arabic numerals on the green plaque above Al-Sayeda Sukaina's doorway?",
            questionAr = "ما السنة الهجرية المدوّنة بالأرقام العربية على اللافتة الخضراء فوق باب مسجد السيدة سكينة؟",
            optionsEn = listOf("117 AH (١١٧ هـ)", "1400 AH (١٤٠٠ هـ)", "10 AH (١٠ هـ)"),
            optionsAr = listOf("١١٧ هـ", "١٤٠٠ هـ", "١٠ هـ"),
            correctIndex = 0,
            explanationEn = "The historic green endowment plaque displays the year 117 AH commemorating Sayeda Sukaina.",
            explanationAr = "يظهر عام ١١٧ هـ بوضوح أسفل اسم السيدة سكينة على اللافتة الخضراء فوق المدخل."
        ),

        // Stop 9: Sidi Mohamed Al-Anwar Mosque
        QuizQuestion(
            id = "quiz_stop_09_1",
            stopId = "stop_09",
            orderIndex = 25L,
            questionEn = "What family relation to Sayeda Nafisa is inscribed on the stone plaque of Sidi Mohamed Al-Anwar?",
            questionAr = "ما صلة القرابة بالسيدة نفيسة المذكورة على لوحة مسجد سيدي محمد الأنور؟",
            optionsEn = listOf("He is her uncle, ibn Zayd al-Ablaj", "He is her grandson from Damascus", "He was the royal architect of Cairo"),
            optionsAr = listOf("عم السيدة نفيسة وابن زيد الأبلج", "حفيدها القادم من دمشق", "المهندس الملكي لبناء القاهرة"),
            correctIndex = 0,
            explanationEn = "The carved marble plaque reads: ibn Zayd al-Ablaj, brother of Hasan al-Anwar and uncle of Sayeda Nafisa.",
            explanationAr = "تذكر اللوحة أنه ابن زيد الأبلج بن الإمام الحسن وشقيق حسن الأنور وعم السيدة نفيسة."
        ),
        QuizQuestion(
            id = "quiz_stop_09_2",
            stopId = "stop_09",
            orderIndex = 26L,
            questionEn = "Which part of El Ashraf Street hosts Sidi Mohamed Al-Anwar Mosque?",
            questionAr = "في أي جزء من مسار شارع الأشراف يقع مسجد سيدي محمد الأنور؟",
            optionsEn = listOf("Near the southern bend just before Sabil Om Abbas", "Before Stop 1 at the northern gate", "Across the Nile on Gezira Island"),
            optionsAr = listOf("قرب المنعطف الجنوبي قبل سبيل أم عباس", "قبل المحطة الأولى عند البوابة الشمالية", "على جزيرة الزمالك غرب النيل"),
            correctIndex = 0,
            explanationEn = "It stands at Stop 9 near the southern end of the tour, immediately preceding Sabil Om Abbas.",
            explanationAr = "يقع في المحطة التاسعة قرب نهاية شارع الأشراف الجنوبية قبل سبيل أم عباس مباشرة."
        ),
        QuizQuestion(
            id = "quiz_stop_09_3",
            stopId = "stop_09",
            orderIndex = 27L,
            questionEn = "What opens the calligraphy plaque mounted on Sidi Mohamed Al-Anwar's exterior masonry?",
            questionAr = "بماذا تبدأ اللوحة الرخامية المثبتة على الجدار الخارجي لمسجد سيدي محمد الأنور؟",
            optionsEn = listOf("The Qur'anic verse on the friends of God (Awliya Allah)", "A tax edict from Napoleon", "A 1950s street transit map"),
            optionsAr = listOf("الآية الكريمة «ألا إن أولياء الله لا خوف عليهم»", "مرسوم ضريبي من الحملة الفرنسية", "خريطة مواصلات من الخمسينيات"),
            correctIndex = 0,
            explanationEn = "The stone sign opens with the Bismillah and Surah Yunus verse 62 honoring righteous saints.",
            explanationAr = "تُستهل اللوحة بالبسملة والآية الكريمة «ألا إن أولياء الله لا خوف عليهم ولا هم يحزنون»."
        ),

        // Stop 10: Sabil Om Abbas
        QuizQuestion(
            id = "quiz_stop_10_1",
            stopId = "stop_10",
            orderIndex = 28L,
            questionEn = "Who built Sabil Om Abbas (Stop 10) in 1867 CE?",
            questionAr = "من التي أنشأت سبيل أم عباس (نقطة النهاية) عام ١٨٦٧ م؟",
            optionsEn = listOf("Princess Banba Qaden, mother of Khedive Abbas Helmi I", "Fatima Khatun", "Sayeda Atika"),
            optionsAr = listOf("الأميرة بنبا قادن (أم عباس حلمي الأول)", "فاطمة خاتون", "السيدة عاتكة"),
            correctIndex = 0,
            explanationEn = "Princess Banba Qaden, mother of Khedive Abbas Helmi I, endowed this monument in 1284 AH / 1867 CE.",
            explanationAr = "أنشأته الأميرة بنبا قادن والدة الخديوي عباس حلمي الأول سنة ١٢٨٤ هـ / ١٨٦٧ م."
        ),
        QuizQuestion(
            id = "quiz_stop_10_2",
            stopId = "stop_10",
            orderIndex = 29L,
            questionEn = "What community service did historic Cairo sabils like Sabil Om Abbas provide?",
            questionAr = "ما الوظيفة الاجتماعية الخيرية التي كانت تقدمها الأسبلة قديماً مثل سبيل أم عباس؟",
            optionsEn = listOf("Free fresh drinking water for passersby", "Minting gold coins for merchants", "Storing harbor cargo"),
            optionsAr = listOf("توفير المياه العذبة مجاناً للناس والمارة", "سك العملات الذهبية للتجار", "تخزين بضائع الميناء"),
            correctIndex = 0,
            explanationEn = "Sabils were lifelong charitable endowments offering cool, clean water to travelers and neighbors.",
            explanationAr = "كانت الأسبلة عملاً خيرياً مستمراً لتقديم مياه الشرب العذبة للناس وعابري السبيل."
        ),
        QuizQuestion(
            id = "quiz_stop_10_3",
            stopId = "stop_10",
            orderIndex = 30L,
            questionEn = "Which signature feature overhangs the curved marble pavilion of Sabil Om Abbas?",
            questionAr = "ما العنصر المعماري اللافت الذي يظلل الواجهة الرخامية المثمنة لسبيل أم عباس؟",
            optionsEn = listOf("A sweeping painted wooden canopy roof", "Two twin stone pyramids", "A revolving brass lighthouse"),
            optionsAr = listOf("مظلة خشبية واسعة مدهونة ومزخرفة", "هرمان حجريان متجاوران", "فنار نحاسي دوار"),
            correctIndex = 0,
            explanationEn = "Its dramatic wide, decorated Ottoman-Baroque wooden eave shades the marble grilles below.",
            explanationAr = "يتميز بمظلته الخشبية الواسعة المزخرفة التي تظلل شبابيك السبيل الرخامية."
        )
    )
}
