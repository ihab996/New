package com.example.data.model

object RomanceAndQuizData {
    val romanceCategories: List<RomanceCategory> = listOf(
        RomanceCategory("all", "الكل"),
        RomanceCategory("love", "الحب والمشاعر"),
        RomanceCategory("compliments", "المغازلة والمديح"),
        RomanceCategory("dates", "اللحظات الرومانسية"),
        RomanceCategory("married", "الحياة الزوجية"),
        RomanceCategory("apology", "الاعتذار والمصالحة"),
        RomanceCategory("petnames", "أسماء الدلع"),
        RomanceCategory("intimacy", "التواصل الحميمي"),
        
    )

    val romancePhrases: List<RomancePhrase> = listOf(
        // 1. التعبير عن الحب والمشاعر
        RomancePhrase("r1", "love", "Σ' αγαπώ", "ساغابو", "أحبك"),
        RomancePhrase("r2", "love", "Σ' αγαπώ πολύ", "ساغابو بولي", "أحبك كثيراً"),
        RomancePhrase("r3", "love", "Μου λείπεις", "مو ليبيس", "أشتاق إليك / أفتقدك"),
        RomancePhrase("r4", "love", "Είσαι τα πάντα μου", "إيسي تا باندا مو", "أنتَ / أنتِ كل شيء بالنسبة لي"),
        RomancePhrase("r5", "love", "Είσαι η ζωή μου", "إيسي إي زوي مو", "أنتَ / أنتِ حياتي"),
        RomancePhrase("r6", "love", "Σε λατρεύω", "سي لاتريفو", "أعشقك"),
        // 2. المغازلة والمديح
        RomancePhrase("r7", "compliments", "Είσαι πανέμορφη", "إيسي بانيمورفي", "أنتِ فائقة الجمال (للمؤنث)"),
        RomancePhrase("r8", "compliments", "Είσαι πανέμορφος", "إيسي بانيمورفوس", "أنتَ وسيم جداً (للمذكر)"),
        RomancePhrase("r9", "compliments", "Έχεις υπέροχο χαμόγελο", "إيخيس إيبيروخو خاموغيلو", "لديك ابتسامة رائعة"),
        RomancePhrase("r10", "compliments", "Σου πάει πολύ αυτό", "سو باي بولي أفتو", "هذا يليق بك كثيراً"),
        RomancePhrase("r11", "compliments", "Με κάνεις ευτυχισμένο", "مي كانيس إفتيخيزمينو", "تجعلينني سعيداً (للمذكر)"),
        RomancePhrase("r12", "compliments", "Με κάνεις ευτυχισμένη", "مي كانيس إفتيخيزميني", "تجعلني سعيدة (للمؤنث)"),
        // 3. الدعوات واللحظات الرومانسية
        RomancePhrase("r13", "dates", "Θέλεις να βγούμε μαζί;", "ثيليس نا فغومي مازي؟", "هل تريد أن نخرج معاً؟"),
        RomancePhrase("r14", "dates", "Ας πάμε για δείπνο", "أس بامي يا ذيبنو", "لنذهب لتناول العشاء"),
        RomancePhrase("r15", "dates", "Ένα ρομαντικό βράδυ", "إينا رومانديكو فراذي", "أمسية رومانسية"),
        RomancePhrase("r16", "dates", "Κράτα μου το χέρι", "كراتا مو تو خيري", "أمسك بيدي"),
        RomancePhrase("r17", "dates", "Θέλω να είμαι μαζί σου", "ثيلو نا إيمي مازي سو", "أريد أن أكون معك"),
        // 4. الحياة الزوجية اليومية
        RomancePhrase("r18", "married", "Ας μαγειρέψουμε μαζί", "أس ماغيريبسومي مازي", "لنطبخ معاً"),
        RomancePhrase("r19", "married", "Πώς πέρασε η μέρα σου αγάπη μου;", "بوس بيراسي إي ميرا سو أغابي مو؟", "كيف مرّ يومك يا حبيبي/حبيبتي؟"),
        RomancePhrase("r20", "married", "Σ' ευχαριστώ που είσαι δίπλα μου", "سيفخاريستو بو إيسي ذيبلا مو", "شكراً لك لوجودك بجانبي"),
        RomancePhrase("r21", "married", "Θα το λύσουμε μαζί", "ثا تو ليسومي مازي", "سنحلّها معاً"),
        RomancePhrase("r22", "married", "Καληνύχτα, όνειρα γλυκά", "كالينيختا، أونيرا غليكا", "تصبح على خير، أحلاماً سعيدة"),
        // 5. الاعتذار والمصالحة
        RomancePhrase("r23", "apology", "Συγγνώμη αγάπη μου", "سيغـنومي أغابي مو", "آسف / آسفة يا حبيبي/حبيبتي"),
        RomancePhrase("r24", "apology", "Δεν ήθελα να σε στενοχωρήσω", "ذين إيثيلا نا سي ستينوخوريسو", "لم أقصد أن أحزنك أو أضايقك"),
        RomancePhrase("r25", "apology", "Μην θυμώνεις μαζί μου", "مين ثيمونيس مازي مو", "لا تغضب مني"),
        RomancePhrase("r26", "apology", "Ας τα βρούμε", "أس تا فرومي", "دعنا نتصالح"),
        RomancePhrase("r27", "apology", "Σου υπόσχομαι να προσέχω περισσότερο", "سو إيبوسخومي نا بروسخو بيريسوتيرو", "أعدك بأن أنتبه أكثر"),
        // 6. أسماء الدلع والتدليل
        RomancePhrase("r28", "petnames", "Αγάπη μου", "أغابي مو", "حبيبي / حبيبتي"),
        RomancePhrase("r29", "petnames", "Καρδιά μου", "كارذيا مو", "يا قلبي"),
        RomancePhrase("r30", "petnames", "Μωρό μου", "مورو مو", "يا طفلي / يا عزيزي"),
        RomancePhrase("r31", "petnames", "Ψυχή μου", "بسيخي مو", "يا روحي"),
        RomancePhrase("r32", "petnames", "Γλυκέ μου / Γλυκιά μου", "غليكي مو / غليكيا مو", "يا حلوي / يا حلوتي"),
        RomancePhrase("r33", "petnames", "Μάτια μου", "ماتيا مو", "يا عيوني"),
        // عبارات إضافية للحب والحياة الزوجية والتواصل اليومي
        RomancePhrase("r100", "love", "Θέλω να σε βλέπω χαρούμενη", "ثيلو نا سي فليبو خاروميني", "أريد أن أراك سعيدة"),
        RomancePhrase("r101", "love", "Είσαι πολύ σημαντική για μένα", "إيسي بولي سيماندiki يا مينا", "أنتِ مهمة جداً بالنسبة لي"),
        RomancePhrase("r102", "love", "Κάθε μέρα σ' αγαπώ περισσότερο", "كاثي ميرا ساغابو بيريسوتيرو", "كل يوم أحبك أكثر"),
        RomancePhrase("r103", "love", "Η αγκαλιά σου με ηρεμεί", "إي أنغاليا سو مي إيريمي", "عناقك يهدئني"),
        RomancePhrase("r104", "love", "Νιώθω τυχερός που σε έχω", "نيوثو تيخيروس بو سي إخو", "أشعر أنني محظوظ لأنك في حياتي"),
        RomancePhrase("r105", "compliments", "Τα μάτια σου είναι υπέροχα", "تا ماتيا سو إيني إيبيروخا", "عيناك رائعتان"),
        RomancePhrase("r106", "compliments", "Μου αρέσει το χαμόγελό σου", "مو أريسي تو خاموغيلو سو", "تعجبني ابتسامتك"),
        RomancePhrase("r107", "compliments", "Είσαι πολύ γλυκιά", "إيسي بولي غلي كيا", "أنتِ لطيفة جداً"),
        RomancePhrase("r108", "compliments", "Έχεις υπέροχη καρδιά", "إيخيس إيبيروخي كارذيا", "لديك قلب رائع"),
        RomancePhrase("r109", "dates", "Θέλεις να πιούμε έναν καφέ;", "ثيليس نا بيومي إينان كافي؟", "هل تريدين أن نشرب قهوة؟"),
        RomancePhrase("r110", "dates", "Να περπατήσουμε δίπλα στη θάλασσα;", "نا بيرباتيسومي ذيبلا ستي ثالاسا؟", "هل نتمشى بجانب البحر؟"),
        RomancePhrase("r111", "dates", "Αυτή η βραδιά είναι ξεχωριστή", "أفتي إي فراذيا إيني كسيفوريستي", "هذه الأمسية مميزة"),
        RomancePhrase("r112", "married", "Πώς μπορώ να σε βοηθήσω;", "بوس بورو نا سي فويثيسو؟", "كيف يمكنني مساعدتك؟"),
        RomancePhrase("r113", "married", "Θα ετοιμάσω το φαγητό σήμερα", "ثا إيتيماسو تو فاييتو سيميرا", "سأحضّر الطعام اليوم"),
        RomancePhrase("r114", "married", "Ας συζητήσουμε ήρεμα", "أس سيزيتيسومي إيرِيما", "لنتحدث بهدوء"),
        RomancePhrase("r115", "married", "Είμαι εδώ για σένα", "إيمي إيدو يا سينا", "أنا هنا من أجلك"),
        RomancePhrase("r116", "apology", "Έχεις δίκιο, συγγνώμη", "إخيس ذيكيو، سيغنومي", "أنت على حق، أنا آسف"),
        RomancePhrase("r117", "apology", "Δεν θέλω να μαλώνουμε", "ذين ثيلو نا مالونومي", "لا أريد أن نتشاجر"),
        RomancePhrase("r118", "apology", "Μπορούμε να μιλήσουμε;", "بورومي نا ميليسومي؟", "هل يمكننا التحدث؟"),
        RomancePhrase("r119", "petnames", "Αστεράκι μου", "أستيرaki مو", "يا نجمتي الصغيرة"),
        RomancePhrase("r120", "petnames", "Φως μου", "فوس مو", "يا نوري"),
        RomancePhrase("r121", "petnames", "Θησαυρέ μου", "ثيسافري مو", "يا كنزي"),
    )

    val grammarQuizBank: List<QuizQuestion> = listOf(
        QuizQuestion(
            prompt = "أي أداة تعريف تُستخدم مع الاسم المحايد مثل νερό (ماء)؟",
            target = "___ νερό",
            isTargetGreek = true,
            speakText = "το νερό",
            options = listOf(
                QuizOption("το (تو)", true),
                QuizOption("ο (أو)", false),
                QuizOption("η (إي)", false),
                QuizOption("δεν (ذين)", false),
            ),
            explanation = "كلمة νερό محايدة، لذا تأخذ أداة التعريف το (تو).",
        ),
        QuizQuestion(
            prompt = "كيف نترجم «أنا أكون» (مع الضمير εγώ)؟",
            target = "εγώ ___",
            isTargetGreek = true,
            speakText = "εγώ είμαι",
            options = listOf(
                QuizOption("είμαι (إيمي)", true),
                QuizOption("είσαι (إيسي)", false),
                QuizOption("είμαστε (إيماستي)", false),
                QuizOption("έχω (إيخو)", false),
            ),
            explanation = "تصريف الفعل «είμαι» (يكون) مع الضمير εγώ هو είμαι.",
        ),
        QuizQuestion(
            prompt = "ما هي الكلمة المستخدمة لنفي الفعل في المضارع؟",
            target = "___ καταλαβαίνω",
            isTargetGreek = true,
            speakText = "Δεν καταλαβαίνω",
            options = listOf(
                QuizOption("Δεν (ذين)", true),
                QuizOption("Ναι (ني)", false),
                QuizOption("Πού (بو)", false),
                QuizOption("Το (تو)", false),
            ),
            explanation = "نضع كلمة δεν قبل الفعل لنفيه: Δεν καταλαβαίνω (لا أفهم).",
        ),
        QuizQuestion(
            prompt = "ما هي علامة الاستفهام المستخدمة في اللغة اليونانية؟",
            target = "Τι κάνεις ___",
            isTargetGreek = true,
            speakText = "Τι κάνεις;",
            options = listOf(
                QuizOption("; (الفاصلة المنقوطة)", true),
                QuizOption("? (علامة السؤال اللاتينية)", false),
                QuizOption("؟ (علامة السؤال العربية)", false),
                QuizOption("! (علامة التعجب)", false),
            ),
            explanation = "في اليونانية تُستخدم علامة (;) كعلامة استفهام في نهاية السؤال.",
        ),
        QuizQuestion(
            prompt = "أي نهاية تدل غالباً على أن الاسم مؤنث؟",
            target = "η φίλ__",
            isTargetGreek = true,
            speakText = "η φίλη",
            options = listOf(
                QuizOption("-η أو -α", true),
                QuizOption("-ος", false),
                QuizOption("-μα", false),
                QuizOption("-ι", false),
            ),
            explanation = "الأسماء المؤنثة تنتهي غالباً بـ -α أو -η وتأخذ الأداة η.",
        ),
        QuizQuestion(
            prompt = "أي أداة تعريف تُستخدم مع الاسم المذكر مثل καφές (قهوة)؟",
            target = "___ καφές",
            isTargetGreek = true,
            speakText = "ο καφές",
            options = listOf(
                QuizOption("ο (أو)", true),
                QuizOption("η (إي)", false),
                QuizOption("το (تو)", false),
                QuizOption("δεν (ذين)", false),
            ),
            explanation = "كلمة καφές تنتهي بـ -ης وهي مذكرة في اليونانية، لذا تأخذ الأداة ο.",
        ),
        QuizQuestion(
            prompt = "ما معنى «Έχω μια ερώτηση»؟",
            target = "Έχω μια ερώτηση",
            isTargetGreek = true,
            speakText = "Έχω μια ερώτηση",
            options = listOf(
                QuizOption("لديّ سؤال", true),
                QuizOption("أنا أفهم الآن", false),
                QuizOption("هل لديك ماء؟", false),
                QuizOption("نحن نكون هنا", false),
            ),
            explanation = "الفعل έχω يعني «أملك / لديّ»، وερώτηση تعني «سؤال».",
        ),
        QuizQuestion(
            prompt = "كيف نصرف الفعل «يكون» (είμαι) مع الضمير εμείς (نحن)؟",
            target = "εμείς ___",
            isTargetGreek = true,
            speakText = "εμείς είμαστε",
            options = listOf(
                QuizOption("είμαστε (إيماستي)", true),
                QuizOption("είμαι (إيمي)", false),
                QuizOption("είστε (إيستي)", false),
                QuizOption("είναι (إيني)", false),
            ),
            explanation = "مع εμείς (نحن) يكون تصريف الفعل είμαι هو είμαστε.",
        ),
    )

    fun buildQuizQuestions(mode: QuizMode): List<QuizQuestion> {
        val alphabetQuestions = AlphabetData.letters.shuffled().map { letter ->
            val distractors = AlphabetData.letters.filter { it.id != letter.id }.shuffled().take(3)
            val options = (listOf(QuizOption("${letter.nameArabic} (${letter.soundArabic})", true)) +
                distractors.map { QuizOption("${it.nameArabic} (${it.soundArabic})", false) }).shuffled()
            QuizQuestion(
                prompt = "ما اسم وصوت هذا الحرف اليوناني؟",
                target = "${letter.upper}  ${letter.lower}",
                isTargetGreek = true,
                speakText = letter.exampleGreek,
                options = options,
                explanation = "الحرف ${letter.upper} ${letter.lower} يُسمّى «${letter.nameArabic}» ويُنطق: ${letter.soundArabic}. مثال: ${letter.exampleGreek} (${letter.exampleArabic}).",
            )
        }

        val vocabQuestions = VocabData.items.shuffled().mapIndexed { idx, item ->
            val distractors = VocabData.items.filter { it.id != item.id }.shuffled().take(3)
            if (idx % 2 == 0) {
                val options = (listOf(QuizOption(item.arabic, true)) +
                    distractors.map { QuizOption(it.arabic, false) }).shuffled()
                QuizQuestion(
                    prompt = "ما معنى هذه الكلمة اليونانية؟",
                    target = item.greek,
                    isTargetGreek = true,
                    speakText = item.greek,
                    options = options,
                    explanation = "«${item.greek}» (${item.translit}) تعني بالعربية: ${item.arabic}.",
                )
            } else {
                val options = (listOf(QuizOption(item.greek, true, isGreek = true)) +
                    distractors.map { QuizOption(it.greek, false, isGreek = true) }).shuffled()
                QuizQuestion(
                    prompt = "كيف نقول هذه العبارة باليونانية؟",
                    target = item.arabic,
                    isTargetGreek = false,
                    speakText = item.greek,
                    options = options,
                    explanation = "«${item.arabic}» باليونانية هي: ${item.greek} (${item.translit}).",
                )
            }
        }

        val grammarQuestions = grammarQuizBank.shuffled().map { q ->
            q.copy(options = q.options.shuffled())
        }

        val workQuestions = WorkData.buildWorkQuizQuestions()

        return when (mode) {
            QuizMode.ALPHABET -> alphabetQuestions.take(8)
            QuizMode.GRAMMAR -> grammarQuestions.take(8)
            QuizMode.WORK -> workQuestions.take(8)
            QuizMode.ALL -> (alphabetQuestions.take(2) + vocabQuestions.take(2) + grammarQuestions.take(2) + workQuestions.take(2)).shuffled()
        }
    }
}
