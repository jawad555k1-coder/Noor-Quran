package com.example.data.local

object SeedData {

    fun arabicAudioUrl(globalNumber: Int): String =
        "https://cdn.islamic.network/quran/audio/128/ar.alafasy/$globalNumber.mp3"

    fun urduAudioUrl(globalNumber: Int): String =
        "https://cdn.islamic.network/quran/audio/64/ur.khan/$globalNumber.mp3"

    fun englishAudioUrl(globalNumber: Int): String =
        "https://cdn.islamic.network/quran/audio/128/en.walk/$globalNumber.mp3"

    val allSurahs: List<SurahEntity> by lazy {
        val raw = listOf(
            SurahSeed(1, "سُورَةُ ٱلْفَاتِحَةِ", "Al-Fatihah", "The Opening", "Meccan", 7, true),
            SurahSeed(2, "سُورَةُ البَقَرَةِ", "Al-Baqarah", "The Cow", "Medinan", 286),
            SurahSeed(3, "سُورَةُ آلِ عِمۡرَانَ", "Aal-E-Imran", "Family of Imran", "Medinan", 200),
            SurahSeed(4, "سُورَةُ النِّسَاءِ", "An-Nisa", "The Women", "Medinan", 176),
            SurahSeed(5, "سُورَةُ المَائـِدَةِ", "Al-Ma'idah", "The Table Spread", "Medinan", 120),
            SurahSeed(6, "سُورَةُ الأَنۡعَامِ", "Al-An'am", "The Cattle", "Meccan", 165),
            SurahSeed(7, "سُورَةُ الأَعۡرَافِ", "Al-A'raf", "The Heights", "Meccan", 206),
            SurahSeed(8, "سُورَةُ الأَنفَالِ", "Al-Anfal", "The Spoils of War", "Medinan", 75),
            SurahSeed(9, "سُورَةُ التَّوۡبَةِ", "At-Tawbah", "The Repentance", "Medinan", 129),
            SurahSeed(10, "سُورَةُ يُونُسَ", "Yunus", "Jonah", "Meccan", 109),
            SurahSeed(11, "سُورَةُ هُودٍ", "Hud", "Hud", "Meccan", 123),
            SurahSeed(12, "سُورَةُ يُوسُفَ", "Yusuf", "Joseph", "Meccan", 111),
            SurahSeed(13, "سُورَةُ الرَّعۡدِ", "Ar-Ra'd", "The Thunder", "Medinan", 43),
            SurahSeed(14, "سُورَةُ إِبۡرَاهِيمَ", "Ibrahim", "Abraham", "Meccan", 52),
            SurahSeed(15, "سُورَةُ الحِجۡرِ", "Al-Hijr", "The Rocky Tract", "Meccan", 99),
            SurahSeed(16, "سُورَةُ النَّحۡلِ", "An-Nahl", "The Bee", "Meccan", 128),
            SurahSeed(17, "سُورَةُ الإِسۡرَاءِ", "Al-Isra", "The Night Journey", "Meccan", 111),
            SurahSeed(18, "سُورَةُ الكَهۡفِ", "Al-Kahf", "The Cave", "Meccan", 110),
            SurahSeed(19, "سُورَةُ مَرۡيَمَ", "Maryam", "Mary", "Meccan", 98),
            SurahSeed(20, "سُورَةُ طه", "Ta-Ha", "Ta-Ha", "Meccan", 135),
            SurahSeed(21, "سُورَةُ الأَنبِيَاءِ", "Al-Anbiya", "The Prophets", "Meccan", 112),
            SurahSeed(22, "سُورَةُ الحَجِّ", "Al-Hajj", "The Pilgrimage", "Medinan", 78),
            SurahSeed(23, "سُورَةُ المُؤۡمِنُونَ", "Al-Mu'minun", "The Believers", "Meccan", 118),
            SurahSeed(24, "سُورَةُ النُّورِ", "An-Nur", "The Light", "Medinan", 64),
            SurahSeed(25, "سُورَةُ الفُرۡقَانِ", "Al-Furqan", "The Criterion", "Meccan", 77),
            SurahSeed(26, "سُورَةُ الشُّعَرَاءِ", "Ash-Shu'ara", "The Poets", "Meccan", 227),
            SurahSeed(27, "سُورَةُ النَّمۡلِ", "An-Naml", "The Ant", "Meccan", 93),
            SurahSeed(28, "سُورَةُ القَصَصِ", "Al-Qasas", "The Stories", "Meccan", 88),
            SurahSeed(29, "سُورَةُ العَنكَبُوتِ", "Al-Ankabut", "The Spider", "Meccan", 69),
            SurahSeed(30, "سُورَةُ الرُّومِ", "Ar-Rum", "The Romans", "Meccan", 60),
            SurahSeed(31, "سُورَةُ لُقۡمَانَ", "Luqman", "Luqman", "Meccan", 34),
            SurahSeed(32, "سُورَةُ السَّجۡدَةِ", "As-Sajdah", "The Prostration", "Meccan", 30),
            SurahSeed(33, "سُورَةُ الأَحۡزَابِ", "Al-Ahzab", "The Combined Forces", "Medinan", 73),
            SurahSeed(34, "سُورَةُ سَبَإٍ", "Saba", "Sheba", "Meccan", 54),
            SurahSeed(35, "سُورَةُ فَاطِرٍ", "Fatir", "Originator", "Meccan", 45),
            SurahSeed(36, "سُورَةُ يسٓ", "Ya-Sin", "Ya-Sin", "Meccan", 83),
            SurahSeed(37, "سُورَةُ الصَّافَّاتِ", "As-Saffat", "Those Ranged in Ranks", "Meccan", 182),
            SurahSeed(38, "سُورَةُ صٓ", "Sad", "The Letter Sad", "Meccan", 88),
            SurahSeed(39, "سُورَةُ الزُّمَرِ", "Az-Zumar", "The Troops", "Meccan", 75),
            SurahSeed(40, "سُورَةُ غَافِرٍ", "Ghafir", "The Forgiver", "Meccan", 85),
            SurahSeed(41, "سُورَةُ فُصِّلَتۡ", "Fussilat", "Explained in Detail", "Meccan", 54),
            SurahSeed(42, "سُورَةُ الشُّورَىٰ", "Ash-Shura", "The Consultation", "Meccan", 53),
            SurahSeed(43, "سُورَةُ الزُّخۡرُفِ", "Az-Zukhruf", "Ornaments of Gold", "Meccan", 89),
            SurahSeed(44, "سُورَةُ الدُّخَانِ", "Ad-Dukhan", "The Smoke", "Meccan", 59),
            SurahSeed(45, "سُورَةُ الجَاثِيَةِ", "Al-Jathiyah", "The Crouching", "Meccan", 37),
            SurahSeed(46, "سُورَةُ الأَحۡقَافِ", "Al-Ahqaf", "The Wind-Curved Sandhills", "Meccan", 35),
            SurahSeed(47, "سُورَةُ مُحَمَّدٍ", "Muhammad", "Muhammad", "Medinan", 38),
            SurahSeed(48, "سُورَةُ الفَتۡحِ", "Al-Fath", "The Victory", "Medinan", 29),
            SurahSeed(49, "سُورَةُ الحُجُرَاتِ", "Al-Hujurat", "The Rooms", "Medinan", 18),
            SurahSeed(50, "سُورَةُ قٓ", "Qaf", "The Letter Qaf", "Meccan", 45),
            SurahSeed(51, "سُورَةُ الذَّارِيَاتِ", "Adh-Dhariyat", "The Winnowing Winds", "Meccan", 60),
            SurahSeed(52, "سُورَةُ الطُّورِ", "At-Tur", "The Mount", "Meccan", 49),
            SurahSeed(53, "سُورَةُ النَّجۡمِ", "An-Najm", "The Star", "Meccan", 62),
            SurahSeed(54, "سُورَةُ القَمَرِ", "Al-Qamar", "The Moon", "Meccan", 55),
            SurahSeed(55, "سُورَةُ الرَّحۡمَٰن", "Ar-Rahman", "The Beneficent", "Medinan", 78),
            SurahSeed(56, "سُورَةُ الوَاقِعَةِ", "Al-Waqi'ah", "The Inevitable", "Meccan", 96),
            SurahSeed(57, "سُورَةُ الحَدِيدِ", "Al-Hadid", "The Iron", "Medinan", 29),
            SurahSeed(58, "سُورَةُ المُجَادلَةِ", "Al-Mujadila", "The Pleading Woman", "Medinan", 22),
            SurahSeed(59, "سُورَةُ الحَشۡرِ", "Al-Hashr", "The Exile", "Medinan", 24),
            SurahSeed(60, "سُورَةُ المُمۡتَحنَةِ", "Al-Mumtahanah", "She That Is Examined", "Medinan", 13),
            SurahSeed(61, "سُورَةُ الصَّفِّ", "As-Saf", "The Ranks", "Medinan", 14),
            SurahSeed(62, "سُورَةُ الجُمُعَةِ", "Al-Jumu'ah", "The Congregation", "Medinan", 11),
            SurahSeed(63, "سُورَةُ المُنَافِقُونَ", "Al-Munafiqun", "The Hypocrites", "Medinan", 11),
            SurahSeed(64, "سُورَةُ التَّغَابُنِ", "At-Taghabun", "The Mutual Disillusion", "Medinan", 18),
            SurahSeed(65, "سُورَةُ الطَّلَاقِ", "At-Talaq", "The Divorce", "Medinan", 12),
            SurahSeed(66, "سُورَةُ التَّحۡرِيمِ", "At-Tahrim", "The Prohibition", "Medinan", 12),
            SurahSeed(67, "سُورَةُ المُلۡكِ", "Al-Mulk", "The Sovereignty", "Meccan", 30),
            SurahSeed(68, "سُورَةُ القَلَمِ", "Al-Qalam", "The Pen", "Meccan", 52),
            SurahSeed(69, "سُورَةُ الحَاقَّةِ", "Al-Haqqah", "The Reality", "Meccan", 52),
            SurahSeed(70, "سُورَةُ المَعَارِجِ", "Al-Ma'arij", "The Ascending Stairways", "Meccan", 44),
            SurahSeed(71, "سُورَةُ نُوحٍ", "Nuh", "Noah", "Meccan", 28),
            SurahSeed(72, "سُورَةُ الجِنِّ", "Al-Jinn", "The Jinn", "Meccan", 28),
            SurahSeed(73, "سُورَةُ المُزَّمِّلِ", "Al-Muzzammil", "The Enshrouded One", "Meccan", 20),
            SurahSeed(74, "سُورَةُ المُدَّثِّرِ", "Al-Muddaththir", "The Cloaked One", "Meccan", 56),
            SurahSeed(75, "سُورَةُ القِيَامَةِ", "Al-Qiyamah", "The Resurrection", "Meccan", 40),
            SurahSeed(76, "سُورَةُ الإِنسَانِ", "Al-Insan", "The Man", "Medinan", 31),
            SurahSeed(77, "سُورَةُ المُرۡسَلَاتِ", "Al-Mursalat", "The Emissaries", "Meccan", 50),
            SurahSeed(78, "سُورَةُ النَّبَإِ", "An-Naba", "The Tidings", "Meccan", 40),
            SurahSeed(79, "سُورَةُ النَّازِعَاتِ", "An-Nazi'at", "Those Who Drag Forth", "Meccan", 46),
            SurahSeed(80, "سُورَةُ عَبَسَ", "Abasa", "He Frowned", "Meccan", 42),
            SurahSeed(81, "سُورَةُ التَّكۡوِيرِ", "At-Takwir", "The Overthrowing", "Meccan", 29),
            SurahSeed(82, "سُورَةُ الانفِطَارِ", "Al-Infitar", "The Cleaving", "Meccan", 19),
            SurahSeed(83, "سُورَةُ المُطَفِّفِينَ", "Al-Mutaffifin", "The Defrauding", "Meccan", 36),
            SurahSeed(84, "سُورَةُ الانشِقَاقِ", "Al-Inshiqaq", "The Sundering", "Meccan", 25),
            SurahSeed(85, "سُورَةُ البُرُوجِ", "Al-Buruj", "The Mansions of the Stars", "Meccan", 22),
            SurahSeed(86, "سُورَةُ الطَّارِقِ", "At-Tariq", "The Morning Star", "Meccan", 17),
            SurahSeed(87, "سُورَةُ الأَعۡلَىٰ", "Al-A'la", "The Most High", "Meccan", 19),
            SurahSeed(88, "سُورَةُ الغَاشِيَةِ", "Al-Ghashiyah", "The Overwhelming", "Meccan", 26),
            SurahSeed(89, "سُورَةُ الفَجۡرِ", "Al-Fajr", "The Dawn", "Meccan", 30),
            SurahSeed(90, "سُورَةُ البَلَدِ", "Al-Balad", "The City", "Meccan", 20),
            SurahSeed(91, "سُورَةُ الشَّمۡسِ", "Ash-Shams", "The Sun", "Meccan", 15),
            SurahSeed(92, "سُورَةُ اللَّيۡلِ", "Al-Layl", "The Night", "Meccan", 21),
            SurahSeed(93, "سُورَةُ الضُّحَىٰ", "Ad-Duha", "The Morning Hours", "Meccan", 11),
            SurahSeed(94, "سُورَةُ الشَّرۡحِ", "Ash-Sharh", "The Relief", "Meccan", 8),
            SurahSeed(95, "سُورَةُ التِّينِ", "At-Tin", "The Fig", "Meccan", 8),
            SurahSeed(96, "سُورَةُ العَلَقِ", "Al-Alaq", "The Clot", "Meccan", 19),
            SurahSeed(97, "سُورَةُ القَدۡرِ", "Al-Qadr", "The Power", "Meccan", 5),
            SurahSeed(98, "سُورَةُ البَيِّنَةِ", "Al-Bayyinah", "The Clear Proof", "Medinan", 8),
            SurahSeed(99, "سُورَةُ الزَّلۡزَلَةِ", "Az-Zalzalah", "The Earthquake", "Medinan", 8),
            SurahSeed(100, "سُورَةُ العَادِيَاتِ", "Al-Adiyat", "The Courser", "Meccan", 11),
            SurahSeed(101, "سُورَةُ القَارِعَةِ", "Al-Qari'ah", "The Calamity", "Meccan", 11),
            SurahSeed(102, "سُورَةُ التَّكَاثُرِ", "At-Takathur", "The Rivalry in Increase", "Meccan", 8),
            SurahSeed(103, "سُورَةُ العَصۡرِ", "Al-Asr", "The Declining Day", "Meccan", 3),
            SurahSeed(104, "سُورَةُ الهُمَزَةِ", "Al-Humazah", "The Traducer", "Meccan", 9),
            SurahSeed(105, "سُورَةُ الفِيلِ", "Al-Fil", "The Elephant", "Meccan", 5),
            SurahSeed(106, "سُورَةُ قُرَيۡشٍ", "Quraish", "Quraish", "Meccan", 4),
            SurahSeed(107, "سُورَةُ المَاعُونِ", "Al-Ma'un", "Small Kindnesses", "Meccan", 7),
            SurahSeed(108, "سُورَةُ الكَوۡثَرِ", "Al-Kawthar", "The Abundance", "Meccan", 3),
            SurahSeed(109, "سُورَةُ الكَافِرُونَ", "Al-Kafirun", "The Disbelievers", "Meccan", 6),
            SurahSeed(110, "سُورَةُ النَّصۡرِ", "An-Nasr", "The Divine Support", "Medinan", 3),
            SurahSeed(111, "سُورَةُ المَسَدِ", "Al-Masad", "The Palm Fiber", "Meccan", 5),
            SurahSeed(112, "سُورَةُ الإِخۡلَاصِ", "Al-Ikhlas", "The Sincerity", "Meccan", 4, true),
            SurahSeed(113, "سُورَةُ الفَلَقِ", "Al-Falaq", "The Daybreak", "Meccan", 5, true),
            SurahSeed(114, "سُورَةُ النَّاسِ", "An-Nas", "Mankind", "Meccan", 6, true)
        )
        var offset = 0
        raw.map { seed ->
            val entity = SurahEntity(
                number = seed.number,
                arabicName = seed.arabicName,
                englishName = seed.englishName,
                englishTranslation = seed.englishTranslation,
                revelationType = seed.revelationType,
                numberOfAyahs = seed.ayahs,
                globalAyahOffset = offset,
                isCached = seed.preCached
            )
            offset += seed.ayahs
            entity
        }
    }

    private fun ayah(
        surah: Int,
        num: Int,
        global: Int,
        ar: String,
        ur: String,
        ps: String,
        en: String
    ) = AyahEntity(
        surahNumber = surah,
        numberInSurah = num,
        globalNumber = global,
        arabicText = ar,
        urduText = ur,
        pashtoText = ps,
        englishText = en,
        arabicAudioUrl = arabicAudioUrl(global),
        urduAudioUrl = urduAudioUrl(global),
        englishAudioUrl = englishAudioUrl(global)
    )

    val prebundledAyahs: List<AyahEntity> = listOf(
        // Surah 1: Al-Fatihah (1..7)
        ayah(
            1, 1, 1,
            "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ",
            "شروع الله کا نام لے کر جو بڑا مہربان نہایت رحم والا ہے۔",
            "د الله په نوم پیل کوم چې ډېر مهربان او بې حده رحم کوونکی دی.",
            "In the name of Allah, the Entirely Merciful, the Especially Merciful."
        ),
        ayah(
            1, 2, 2,
            "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَـٰلَمِينَ",
            "سب طرح کی تعریف خدا ہی کو (سزاوار) ہے جو تمام مخلوقات کا پروردگار ہے۔",
            "ټوله ستاینه او ثنا د الله لپاره ده چې د ټولو عالمونو پالونکی دی.",
            "[All] praise is [due] to Allah, Lord of the worlds—"
        ),
        ayah(
            1, 3, 3,
            "ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ",
            "بڑا مہربان نہایت رحم والا۔",
            "ډېر مهربان او بې حده رحم کوونکی دی.",
            "The Entirely Merciful, the Especially Merciful,"
        ),
        ayah(
            1, 4, 4,
            "مَـٰلِكِ يَوْمِ ٱلدِّينِ",
            "انصاف کے دن کا حاکم۔",
            "د قیامت (جزا او حساب) د ورځې مالک دی.",
            "Sovereign of the Day of Recompense."
        ),
        ayah(
            1, 5, 5,
            "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
            "(اے پروردگار) ہم تیری ہی عبادت کرتے ہیں اور تجھ ہی سے مدد مانگتے ہیں۔",
            "یوازې ستا عبادت کوو او یوازې له تا څخه مرسته غواړو.",
            "It is You we worship and You we ask for help."
        ),
        ayah(
            1, 6, 6,
            "ٱهْدِنَا ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ",
            "ہم کو سیدھے رستے چلا۔",
            "موږ ته نېغه (سمه) لاره وښیه.",
            "Guide us to the straight path—"
        ),
        ayah(
            1, 7, 7,
            "صِرَٰطَ ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ ٱلْمَغْضُوبِ عَلَيْهِمْ وَلَا ٱلضَّآلِّينَ",
            "ان لوگوں کے رستے جن پر تو اپنا فضل وکرم کرتا رہا نہ ان کے جن پر غصے ہوتا رہا اور نہ گمراہوں کے۔",
            "د هغو کسانو لاره چې تا پرې انعام کړی دی، نه د هغو چې ستا غضب پرې شوی او نه د بې لارو.",
            "The path of those upon whom You have bestowed favor, not of those who have evoked [Your] anger or of those who are astray."
        ),

        // Surah 112: Al-Ikhlas (6222..6225)
        ayah(
            112, 1, 6222,
            "قُلْ هُوَ ٱللَّهُ أَحَدٌ",
            "کہو کہ وہ (ذات پاک جس کا نام) الله (ہے) ایک ہے۔",
            "ووایه چې هغه الله یو دی.",
            "Say, \"He is Allah, [who is] One,"
        ),
        ayah(
            112, 2, 6223,
            "ٱللَّهُ ٱلصَّمَدُ",
            "معبود برحق جو بےنیاز ہے۔",
            "الله بې پروا دی (او ټول ورته اړ دي).",
            "Allah, the Eternal Refuge."
        ),
        ayah(
            112, 3, 6224,
            "لَمْ يَلِدْ وَلَمْ يُولَدْ",
            "نہ کسی کا باپ ہے اور نہ کسی کا بیٹا۔",
            "نه له چا زېږېدلی او نه یې څوک زېږولي دي.",
            "He neither begets nor is born,"
        ),
        ayah(
            112, 4, 6225,
            "وَلَمْ يَكُن لَّهُۥ كُفُوًا أَحَدٌۢ",
            "اور کوئی اس کا ہمسر نہیں۔",
            "او هېڅوک د هغه سیال (برابر) نه دی.",
            "Nor is there to Him any equivalent.\""
        ),

        // Surah 113: Al-Falaq (6226..6230)
        ayah(
            113, 1, 6226,
            "قُلْ أَعُوذُ بِرَبِّ ٱلْفَلَقِ",
            "کہو کہ میں صبح کے پروردگار کی پناہ مانگتا ہوں۔",
            "ووایه چې زه د سهار د پالونکي پناه غواړم.",
            "Say, \"I seek refuge in the Lord of daybreak"
        ),
        ayah(
            113, 2, 6227,
            "مِن شَرِّ مَا خَلَقَ",
            "ہر چیز کی برائی سے جو اس نے پیدا کی۔",
            "د هر هغه شي له شر څخه چې هغه پیدا کړي دي.",
            "From the evil of that which He created"
        ),
        ayah(
            113, 3, 6228,
            "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ",
            "اور شب تاریک کی برائی سے جب اس کا اندھیرا چھا جائے۔",
            "او د تیاره شپې له شر څخه کله چې تیاره یې خپره شي.",
            "And from the evil of darkness when it settles"
        ),
        ayah(
            113, 4, 6229,
            "وَمِن شَرِّ ٱلنَّفَّـٰثَـٰتِ فِى ٱلْعُقَدِ",
            "اور گنڈوں پر پڑھ پڑھ کر پھونکنے والیوں کی برائی سے۔",
            "او په غوټو کې د چف کوونکو (جادوګرانو) له شر څخه.",
            "And from the evil of the blowers in knots"
        ),
        ayah(
            113, 5, 6230,
            "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ",
            "اور حسد کرنے والے کی برائی سے جب حسد کرنے لگے۔",
            "او د حسد کوونکي له شر څخه کله چې حسد وکړي.",
            "And from the evil of an envier when he envies.\""
        ),

        // Surah 114: An-Nas (6231..6236)
        ayah(
            114, 1, 6231,
            "قُلْ أَعُوذُ بِرَبِّ ٱلنَّاسِ",
            "کہو کہ میں لوگوں کے پروردگار کی پناہ مانگتا ہوں۔",
            "ووایه چې زه د انسانانو د پالونکي پناه غواړم.",
            "Say, \"I seek refuge in the Lord of mankind,"
        ),
        ayah(
            114, 2, 6232,
            "مَلِكِ ٱلنَّاسِ",
            "(یعنی) لوگوں کے حقیقی بادشاہ کی۔",
            "د انسانانو پاچا.",
            "The Sovereign of mankind,"
        ),
        ayah(
            114, 3, 6233,
            "إِلَـٰهِ ٱلنَّاسِ",
            "لوگوں کے معبود برحق کی۔",
            "د انسانانو معبود.",
            "The God of mankind,"
        ),
        ayah(
            114, 4, 6234,
            "مِن شَرِّ ٱلْوَسْوَاسِ ٱلْخَنَّاسِ",
            "(شیطان) وسوسہ انداز کی برائی سے جو (خدا کا نام سن کر) پیچھے ہٹ جاتا ہے۔",
            "د پټېدونکي وسوسه اچوونکي (شیطان) له شر څخه.",
            "From the evil of the retreating whisperer—"
        ),
        ayah(
            114, 5, 6235,
            "ٱلَّذِى يُوَسْوِسُ فِى صُدُورِ ٱلنَّاسِ",
            "جو لوگوں کے دلوں میں وسوسے ڈالتا ہے۔",
            "هغه چې د خلکو په زړونو کې وسوسې اچوي.",
            "Who whispers [evil] into the breasts of mankind—"
        ),
        ayah(
            114, 6, 6236,
            "مِنَ ٱلْجِنَّةِ وَٱلنَّاسِ",
            "خواہ وہ جنوں میں سے ہو یا انسانوں میں سے۔",
            "که هغه له پېریانو څخه وي او که له انسانانو څخه.",
            "From among the jinn and mankind.\""
        )
    )

    val dailyAyat: List<AyahEntity> = listOf(
        ayah(
            94, 6, 6096,
            "إِنَّ مَعَ ٱلْعُسْرِ يُسْرًا",
            "بے شک مشکل کے ساتھ آسانی بھی ہے۔",
            "بېشکه د سختۍ سره آسانتیا شته.",
            "Indeed, with hardship [will be] ease."
        ),
        ayah(
            2, 286, 293,
            "لَا يُكَلِّفُ ٱللَّهُ نَفْسًا إِلَّا وُسْعَهَا",
            "الله کسی شخص پر اس کی طاقت سے زیادہ بوجھ نہیں ڈالتا۔",
            "الله هېڅ نفس ته د هغه له وس نه زیات تکلیف نه ورکوي.",
            "Allah does not charge a soul except [with that within] its capacity."
        ),
        ayah(
            13, 28, 1735,
            "أَلَا بِذِكْرِ ٱللَّهِ تَطْمَئِنُّ ٱلْقُلُوبُ",
            "سن رکھو کہ الله کی یاد ہی سے دلوں کو اطمینان نصیب ہوتا ہے۔",
            "خبر اوسئ! یوازې د الله په یاد سره زړونه ډاډمن کېږي.",
            "Unquestionably, by the remembrance of Allah hearts are assured."
        ),
        ayah(
            2, 255, 262,
            "ٱللَّهُ لَآ إِلَـٰهَ إِلَّا هُوَ ٱلْحَىُّ ٱلْقَيُّومُ ۚ لَا تَأْخُذُهُۥ سِنَةٌ وَلَا نَوْمٌ",
            "الله وہ ہے جس کے سوا کوئی معبود نہیں، زندہ، سب کا تھامنے والا، اسے نہ اونگھ آتی ہے اور نہ نیند۔",
            "الله هغه ذات دی چې له هغه پرته بل معبود نشته، تل ژوندی او د کائنات سنبالوونکی دی؛ نه یې پرکالي نیسي او نه خوب.",
            "Allah — there is no deity except Him, the Ever-Living, the Sustainer of [all] existence. Neither drowsiness overtakes Him nor sleep."
        ),
        ayah(
            39, 53, 4111,
            "لَا تَقْنَطُوا۟ مِن رَّحْمَةِ ٱللَّهِ ۚ إِنَّ ٱللَّهَ يَغْفِرُ ٱلذُّنُوبَ جَمِيعًا",
            "الله کی رحمت سے ناامید نہ ہو۔ بے شک الله تمام گناہ معاف فرما دیتا ہے۔",
            "د الله له رحمت څخه مه ناهيلي کېږئ؛ بېشکه الله ټول ګناهونه بښي.",
            "Do not despair of the mercy of Allah. Indeed, Allah forgives all sins."
        )
    )

    private data class SurahSeed(
        val number: Int,
        val arabicName: String,
        val englishName: String,
        val englishTranslation: String,
        val revelationType: String,
        val ayahs: Int,
        val preCached: Boolean = false
    )
}
