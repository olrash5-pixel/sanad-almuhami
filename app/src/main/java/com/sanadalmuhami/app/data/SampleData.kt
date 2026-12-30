package com.sanadalmuhami.app.data

import com.sanadalmuhami.app.model.DelegationRequest
import com.sanadalmuhami.app.model.Lawyer
import com.sanadalmuhami.app.model.VerificationStatus

object SampleData {
    val sudanStates = listOf(
        "الكل",
        "الخرطوم",
        "البحر الأحمر",
        "نهر النيل",
        "الشمالية",
        "كسلا",
        "القضارف",
        "الجزيرة",
        "سنار",
        "النيل الأزرق",
        "النيل الأبيض",
        "شمال كردفان",
        "جنوب كردفان",
        "غرب كردفان",
        "شمال دارفور",
        "جنوب دارفور",
        "شرق دارفور",
        "وسط دارفور",
        "غرب دارفور"
    )

    val stateLocalities: Map<String, List<String>> = mapOf(
        "الخرطوم" to listOf("الخرطوم", "أم درمان", "بحري", "شرق النيل", "جبل أولياء", "كرري", "أم بدة"),
        "البحر الأحمر" to listOf("بورتسودان", "سواكن", "طوكر", "سنكات", "هيا", "جبيت المعادن", "حلايب", "عقيق"),
        "نهر النيل" to listOf("عطبرة", "الدامر", "شندي", "بربر", "المتمة", "أبو حمد", "البحيرة"),
        "الشمالية" to listOf("دنقلا", "مروي", "وادي حلفا", "الدبة", "البرقيق", "دلقو", "القولد"),
        "كسلا" to listOf("كسلا", "حلفا الجديدة", "خشم القربة", "نهر عطبرة", "تلكوك", "همشكوريب", "أروما"),
        "القضارف" to listOf("القضارف", "الفاو", "المفازة", "القريشة", "القلابات الشرقية", "القلابات الغربية", "الرهد"),
        "الجزيرة" to listOf("ود مدني", "المناقل", "الحصاحيصا", "رفاعة", "الكاملين", "أم القرى", "جنوب الجزيرة"),
        "سنار" to listOf("سنار", "سنجة", "السوكي", "الدندر", "أبو حجار", "الدالي والمزموم"),
        "النيل الأزرق" to listOf("الدمازين", "الروصيرص", "باو", "التضامن", "الكرمك", "قيسان"),
        "النيل الأبيض" to listOf("كوستي", "ربك", "الدويم", "القطينة", "تندلتي", "الجبلين", "السلام"),
        "شمال كردفان" to listOf("الأبيض", "الرهد", "أم روابة", "بارا", "جبرة الشيخ", "سودري", "شيكان"),
        "جنوب كردفان" to listOf("كادوقلي", "الدلنج", "أبو جبيهة", "العباسية", "رشاد", "تالودي"),
        "غرب كردفان" to listOf("الفولة", "النهود", "أبيي", "المجلد", "بابنوسة", "غبيش", "ود بندة"),
        "شمال دارفور" to listOf("الفاشر", "كبكابية", "كتم", "مليط", "الطينة", "اللعيت", "أم كدادة"),
        "جنوب دارفور" to listOf("نيالا", "برام", "رهيد البردي", "كاس", "تلس", "شعيرية"),
        "شرق دارفور" to listOf("الضعين", "بحر العرب", "عديلة", "عسلاية", "الفردوس", "ياسين"),
        "وسط دارفور" to listOf("زالنجي", "نيرتتي", "وادي صالح", "مكجر", "أم دخن", "بندسي"),
        "غرب دارفور" to listOf("الجنينة", "كرينك", "فوربرنقا", "سربا", "بيضة", "كلبس")
    )

    val specialties = listOf(
        "الكل",
        "مدني",
        "جنائي",
        "تجاري",
        "أحوال شخصية",
        "أراضٍ وعقارات"
    )

    val sampleLawyers = listOf(
        Lawyer(
            id = "1",
            fullName = "أ. محمد عثمان الحسن",
            barNumber = "SD-4120",
            state = "البحر الأحمر",
            city = "بورتسودان",
            courts = listOf("محكمة بورتسودان الجزئية", "المحكمة العامة البحر الأحمر", "محكمة الاستئناف"),
            specialties = listOf("مدني", "تجاري", "أراضٍ وعقارات"),
            phone = "0912345678",
            whatsapp = "249912345678",
            officeAddress = "بورتسودان - السوق الكبير - عمارة النيل",
            isAvailableForDelegation = true,
            isPro = true,
            verificationStatus = VerificationStatus.VERIFIED,
            completedDelegations = 14
        ),
        Lawyer(
            id = "2",
            fullName = "أ. سارة إبراهيم علي",
            barNumber = "SD-5893",
            state = "نهر النيل",
            city = "عطبرة",
            courts = listOf("محكمة عطبرة الجزئية", "محكمة الأحوال الشخصية عطبرة"),
            specialties = listOf("أحوال شخصية", "مدني"),
            phone = "0923456789",
            whatsapp = "249923456789",
            officeAddress = "عطبرة - حي المطار - قرب مجمع المحاكم",
            isAvailableForDelegation = true,
            verificationStatus = VerificationStatus.VERIFIED,
            completedDelegations = 9
        ),
        Lawyer(
            id = "3",
            fullName = "أ. خالد عبد الله الطيب",
            barNumber = "SD-3310",
            state = "كسلا",
            city = "كسلا",
            courts = listOf("محكمة كسلا الجزئية", "المحكمة الجنائية"),
            specialties = listOf("جنائي", "مدني"),
            phone = "0901122334",
            whatsapp = "249901122334",
            officeAddress = "كسلا - غرب السوق - شارع المحكمة",
            isAvailableForDelegation = true,
            verificationStatus = VerificationStatus.VERIFIED,
            completedDelegations = 21
        ),
        Lawyer(
            id = "4",
            fullName = "أ. فاطمة يوسف أحمد",
            barNumber = "SD-6204",
            state = "الشمالية",
            city = "دنقلا",
            courts = listOf("محكمة دنقلا الجزئية", "المحكمة العامة"),
            specialties = listOf("أحوال شخصية", "أراضٍ وعقارات"),
            phone = "0915566778",
            whatsapp = "249915566778",
            officeAddress = "دنقلا - وسط المدينة - مكتب العدالة",
            isAvailableForDelegation = false,
            verificationStatus = VerificationStatus.VERIFIED,
            completedDelegations = 6
        )
    )

    val sampleRequests = listOf(
        DelegationRequest(
            id = "r1",
            title = "إنابة لحضور جلسة مدنية",
            state = "البحر الأحمر",
            city = "بورتسودان",
            court = "محكمة بورتسودان الجزئية",
            taskType = "حضور جلسة",
            date = "الأحد القادم - 10:00 ص",
            details = "المطلوب حضور جلسة مرافعة وطلب تأجيل أو استلام صورة من محضر الجلسة وإرسالها واتساب.",
            requesterName = "أ. عمر صديق",
            requesterCity = "عطبرة",
            contactPhone = "0912000111",
            offeredFee = "حسب الاتفاق"
        ),
        DelegationRequest(
            id = "r2",
            title = "متابعة إعلان واستلام إيصال",
            state = "كسلا",
            city = "كسلا",
            court = "المحكمة العامة كسلا",
            taskType = "متابعة إجراء إداري",
            date = "الثلاثاء القادم",
            details = "مراجعة قلم المحكمة لاستخراج صورة طبق الأصل من حكم صادر في الدعوى رقم 215/2026.",
            requesterName = "أ. ندى حسن",
            requesterCity = "القضارف",
            contactPhone = "0922000333",
            offeredFee = "مجاني / تبادل منفعة"
        ),
        DelegationRequest(
            id = "r3",
            title = "إنابة في جلسة أحوال شخصية",
            state = "نهر النيل",
            city = "عطبرة",
            court = "محكمة الأحوال الشخصية عطبرة",
            taskType = "حضور جلسة",
            date = "الخميس القادم - 9:30 ص",
            details = "حضور جلسة صلح وإثبات حضور الموكل فقط، الأوراق جاهزة بصيغة PDF.",
            requesterName = "أ. ياسر بابكر",
            requesterCity = "بورتسودان",
            contactPhone = "0903000444",
            offeredFee = "حسب الاتفاق"
        )
    )

    val libraryCategories = listOf(
        "الكل",
        "نماذج ذكية (برو)",
        "قوانين سودانية",
        "نماذج عقود",
        "عرائض ومذكرات",
        "سوابق قضائية"
    )

    val sampleLibraryItems = listOf(
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib1",
            title = "قانون المعاملات المدنية السوداني لسنة 1984",
            category = "قوانين سودانية",
            summary = "النص الكامل المنظم للعقود، الالتزامات، البيع، الإيجار، والضمانات المدنية في السودان.",
            fileType = "PDF",
            url = "https://faolex.fao.org/docs/pdf/sud198614.pdf"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib2",
            title = "القانون الجنائي السوداني لسنة 1991 (معدّل حتى 2020)",
            category = "قوانين سودانية",
            summary = "المواد الجنائية الأساسية، الجرائم والعقوبات، وأحكام المسؤولية الجنائية.",
            fileType = "PDF",
            url = "https://sudantransparency.org/wp-content/uploads/2023/01/%D8%A7%D9%84%D9%82%D8%A7%D9%86%D9%88%D9%86-%D8%A7%D9%84%D8%AC%D9%86%D8%A7%D8%A6%D9%8A-%D9%84%D8%B3%D9%86%D8%A9-1991-%D8%AA%D8%B9%D8%AF%D9%8A%D9%84-%D9%84%D8%B3%D9%86%D8%A9-2020%D9%85.pdf"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib3",
            title = "قانون الإجراءات المدنية السوداني لسنة 1983",
            category = "قوانين سودانية",
            summary = "إجراءات رفع الدعوى، الإعلان، الجلسات، الطعون، والتنفيذ المدني (وزارة العدل).",
            fileType = "WEB",
            url = "https://moj.gov.sd/sudanlaws/epub/EPUB/xhtml/sjwkt5.html"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib9",
            title = "قانون الإجراءات الجنائية السوداني لسنة 1991",
            category = "قوانين سودانية",
            summary = "إجراءات التحري، القبض، الضمان، المحاكمة، الاستئناف، وتنفيذ الأحكام الجنائية (وزارة العدل).",
            fileType = "WEB",
            url = "https://moj.gov.sd/sudanlaws/epub/EPUB/xhtml/scjmfu.html"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib10",
            title = "قانون الأحوال الشخصية للمسلمين لسنة 1991",
            category = "قوانين سودانية",
            summary = "أحكام الزواج، الطلاق، النفقة، الحضانة، الوصية، والمواريث.",
            fileType = "WEB",
            url = "https://hoqoqi-sd.com/law/112"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib11",
            title = "قانون الإثبات السوداني لسنة 1994",
            category = "قوانين سودانية",
            summary = "وسائل الإثبات، الشهادة، الإقرار، المستندات، والقرينة القضائية.",
            fileType = "WEB",
            url = "https://www.meelawfirm.info/%D8%A7%D9%84%D8%B5%D9%81%D8%AD%D8%A9-%D8%A7%D9%84%D8%B1%D8%A6%D9%8A%D8%B3%D9%8A%D8%A9/%D9%82%D9%88%D8%A7%D9%86%D9%8A%D9%86/%D9%82%D8%A7%D9%86%D9%88%D9%86-%D8%A7%D9%84%D8%A5%D8%AB%D8%A8%D8%A7%D8%AA-%D9%84%D8%B3%D9%86%D8%A9-1994"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib13",
            title = "قانون العمل السوداني لسنة 1997",
            category = "قوانين سودانية",
            summary = "عقود العمل، الأجور، الإجازات، إنهاء الخدمة، ومكافأة نهاية الخدمة.",
            fileType = "PDF",
            url = "https://www.tanqeeb.com/career/wp-content/uploads/2020/03/%D9%82%D8%A7%D9%86%D9%88%D9%86-%D8%A7%D9%84%D8%B9%D9%85%D9%84-%D8%A7%D9%84%D8%B3%D9%88%D8%AF%D8%A7%D9%86%D9%8A-pdf.pdf"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib14",
            title = "قانون المحاماة السوداني لسنة 1983 وتعديلاته",
            category = "قوانين سودانية",
            summary = "شروط القيد، حقوق وواجبات المحامي، آداب المهنة، والمساءلة.",
            fileType = "WEB",
            url = "https://www.mohamah.net/law/%D9%86%D8%B5%D9%88%D8%B5-%D9%88-%D9%85%D9%88%D8%A7%D8%AF-%D9%82%D8%A7%D9%86%D9%88%D9%86-%D8%A7%D9%84%D9%85%D8%AD%D8%A7%D9%85%D8%A7%D8%A9-%D8%A7%D9%84%D8%B3%D9%88%D8%AF%D8%A7%D9%86%D9%8A/"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib15",
            title = "قانون تسوية الأراضي وتسجيلها لسنة 1925",
            category = "قوانين سودانية",
            summary = "أسس تسجيل الأراضي، نقل الملكية، الرهن، والمنازعات العقارية.",
            fileType = "PDF",
            url = "https://faolex.fao.org/docs/pdf/sud183731.pdf"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib16",
            title = "قانون التحكيم السوداني لسنة 2016",
            category = "قوانين سودانية",
            summary = "اتفاق التحكيم، تشكيل الهيئة، إصدار القرار، وتنفيذه.",
            fileType = "PDF",
            url = "https://alayamnews.net/wp-content/uploads/2023/08/%D9%82%D8%A7%D9%86%D9%88%D9%86-%D8%A7%D9%84%D8%AA%D8%AD%D9%83%D9%8A%D9%85-%D8%A7%D9%84%D8%B3%D9%88%D8%AF%D8%A7%D9%86%D9%8A.pdf"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib17",
            title = "أرشيف مجلدات قوانين السودان (بوابة شاملة)",
            category = "قوانين سودانية",
            summary = "مجموعة شاملة مرتبة حسب السنوات لمختلف القوانين واللوائح السودانية.",
            fileType = "WEB",
            url = "https://www.meelawfirm.info/%D8%A7%D9%84%D8%B5%D9%81%D8%AD%D8%A9-%D8%A7%D9%84%D8%B1%D8%A6%D9%8A%D8%B3%D9%8A%D8%A9/%D9%82%D9%88%D8%A7%D9%86%D9%8A%D9%86/%D9%85%D8%AC%D9%84%D8%AF%D8%A7%D8%AA-%D9%82%D9%88%D8%A7%D9%86%D9%8A%D9%86-%D8%A7%D9%84%D8%B3%D9%88%D8%AF%D8%A7%D9%86"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib18",
            title = "الفهرست الموضوعي لقوانين السودان (وزارة العدل)",
            category = "قوانين سودانية",
            summary = "الفهرس الرسمي لقوانين السودان — الطبعة التاسعة الصادر عن وزارة العدل السودانية.",
            fileType = "WEB",
            url = "https://moj.gov.sd/sudanlaws/epub/EPUB/xhtml/soqzw1.html"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib19",
            title = "قانون إيجار المباني لسنة 1991",
            category = "قوانين سودانية",
            summary = "تنظيم العلاقة الإيجارية، الإخلاء، استرداد الحيازة، وحقوق المؤجر والمستأجر (وزارة العدل).",
            fileType = "WEB",
            url = "https://moj.gov.sd/sudanlaws/epub/EPUB/xhtml/s9xzvu.html"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib20",
            title = "قانون جرائم المعلوماتية لسنة 2007",
            category = "قوانين سودانية",
            summary = "النص الكامل للجرائم الإلكترونية، الاختراق، التشهير، والاحتيال الإلكتروني (UNODC).",
            fileType = "PDF",
            url = "https://sherloc.unodc.org/cld/uploads/res/document/sdn/loi-2007_html/Sudan_e-crime-arabic.pdf"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib21",
            title = "قانون مكافحة جرائم المعلوماتية لسنة 2018",
            category = "قوانين سودانية",
            summary = "النصوص المحدّثة لمكافحة جرائم المعلوماتية وتعديلاتها.",
            fileType = "WEB",
            url = "https://www.meelawfirm.info/%D8%A7%D9%84%D8%B5%D9%81%D8%AD%D8%A9-%D8%A7%D9%84%D8%B1%D8%A6%D9%8A%D8%B3%D9%8A%D8%A9/%D9%82%D9%88%D8%A7%D9%86%D9%8A%D9%86/%D9%82%D8%A7%D9%86%D9%88%D9%86-%D9%85%D9%83%D8%A7%D9%81%D8%AD%D8%A9-%D8%AC%D8%B1%D8%A7%D8%A6%D9%85-%D8%A7%D9%84%D9%85%D8%B9%D9%84%D9%88%D9%85%D8%A7%D8%AA%D9%8A%D8%A9-%D9%84%D8%B3%D9%86%D8%A9-2018"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib22",
            title = "قانون الطفل السوداني لسنة 2010",
            category = "قوانين سودانية",
            summary = "حماية حقوق الطفل، الرعاية، المساءلة الجنائية للأطفال، ومحاكم الطفل.",
            fileType = "PDF",
            url = "https://redress.org/wp-content/uploads/2022/08/Child-Act-2010.pdf"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib23",
            title = "قانون الجنسية السودانية لسنة 1994",
            category = "قوانين سودانية",
            summary = "أحكام اكتساب الجنسية السودانية بالميلاد والتجنس وسحبها (وزارة العدل).",
            fileType = "WEB",
            url = "https://moj.gov.sd/sudanlaws/epub/EPUB/xhtml/stotdt.html"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib24",
            title = "قانون تنظيم مهنة القانون لسنة 1966",
            category = "قوانين سودانية",
            summary = "إنشاء مجلس تنظيم مهنة القانون، امتحانات المعادلة، وشروط الالتحاق بالمهنة.",
            fileType = "PDF",
            url = "https://redress.org/storage/2022/03/%D9%82%D8%A7%D9%86%D9%88%D9%86-%D8%AA%D9%86%D8%B8%D9%8A%D9%85-%D9%85%D9%87%D9%86%D8%A9-%D8%A7%D9%84%D9%82%D8%A7%D9%86%D9%88%D9%86-%D9%84%D8%B3%D9%86%D8%A9-1966.pdf"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib25",
            title = "قانون المناطق والأسواق الحرة لسنة 2009",
            category = "قوانين سودانية",
            summary = "تنظيم المناطق والأسواق الحرة والإعفاءات والرقابة الجمركية (وزارة العدل).",
            fileType = "WEB",
            url = "https://moj.gov.sd/sudanlaws/epub/EPUB/xhtml/s4n8ni.html"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib26",
            title = "قانون تشجيع الاستثمار السوداني",
            category = "قوانين سودانية",
            summary = "الضمانات، الحوافز، والإعفاءات للمشاريع الاستثمارية الوطنية والأجنبية.",
            fileType = "WEB",
            url = "https://www.mohamah.net/law/%D9%86%D8%B5%D9%88%D8%B5-%D9%88-%D9%85%D9%88%D8%A7%D8%AF-%D9%82%D8%A7%D9%86%D9%88%D9%86-%D8%AA%D8%B4%D8%AC%D9%8A%D8%B9-%D8%A7%D9%84%D8%A5%D8%B3%D8%AA%D8%AB%D9%85%D8%A7%D8%B1-%D8%A7%D9%84%D8%B3%D9%88/"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib4",
            title = "نموذج عقد إيجار عقار (قابل للتعديل)",
            category = "نماذج عقود",
            summary = "صيغة قانونية جاهزة لعقد إيجار سكني أو تجاري متوافقة مع القانون السوداني.",
            fileType = "DOCX"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib5",
            title = "نموذج عقد بيع ابتدائي لعقار / أرض",
            category = "نماذج عقود",
            summary = "صيغة متكاملة تشمل الثمن، التسليم، التزامات البائع والمشتري، والشرط الجزائي.",
            fileType = "DOCX"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib6",
            title = "نموذج عريضة دعوى مدنية / مطالبة مالية",
            category = "عرائض ومذكرات",
            summary = "هيكل جاهز لصياغة عريضة دعوى مطالبة بمبلغ مالي أو تنفيذ عقد أمام المحكمة الجزئية.",
            fileType = "DOCX"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib7",
            title = "نموذج مذكرة استئناف مدني",
            category = "عرائض ومذكرات",
            summary = "نموذج منظم لعرض الوقائع، أسباب الاستئناف، والطلبات الختامية.",
            fileType = "DOCX"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib8",
            title = "سوابق قضائية سودانية — قضايا العمل (مجلة الأحكام القضائية)",
            category = "سوابق قضائية",
            summary = "سوابق قضائية منشورة في مجلة الأحكام القضائية السودانية في منازعات العمل.",
            fileType = "WEB",
            url = "https://www.lawsofsudan.net/index.php/2011-10-18-03-39-14/2012-06-27-19-03-03"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib27",
            title = "سوابق المحكمة العليا في وقف الدعوى الجنائية",
            category = "سوابق قضائية",
            summary = "تحليل قضائي لأحكام المحكمة العليا والدائرة الدستورية حول المادة 58 إجراءات جنائية.",
            fileType = "WEB",
            url = "https://ljj.qa/ojs/index.php/MOJ/article/view/109"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib28",
            title = "أحكام المحكمة العليا في التكييف القانوني للوقائع (PDF)",
            category = "سوابق قضائية",
            summary = "دراسة موثّقة بسوابق من مجلة الأحكام القضائية السودانية (حكومة السودان ضد ...).",
            fileType = "PDF",
            url = "https://journals.ku.edu.kw/jol/index.php/jol/article/download/3173/2945/5971"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "lib29",
            title = "علامات مضيئة في أحكام القضاء السوداني (PDF)",
            category = "سوابق قضائية",
            summary = "مجموعة مختارة من الأحكام والسوابق القضائية السودانية وتطور النظام القضائي.",
            fileType = "PDF",
            url = "http://www.arabwomenorg.org/Content/IlluminatedSignsStudies/sudan.pdf"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "tpl1",
            title = "طلب اطلاع وتصوير مستندات وإعلان المتحري وتحديد جلسة (جنائي)",
            category = "نماذج ذكية (برو)",
            summary = "نموذج جاهز وقابل للتعديل بصيغة Google Docs للمحامين في القضايا الجنائية.",
            fileType = "Docs",
            url = "https://docs.google.com/document/d/1XCUcTo-zZUyjvBpfsTkTs4YtYT0tRbvzLXJndzGQd64/edit?usp=drivesdk"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "tpl2",
            title = "إنذار قانوني (استلام منقولات وإخلاء مسؤولية)",
            category = "نماذج ذكية (برو)",
            summary = "صيغة إنذار قانوني رسمي لاستلام منقولات وإخلاء المسؤولية.",
            fileType = "Docs",
            url = "https://docs.google.com/document/d/1m5WB1gtY91Nh8zLj8CciqK43XuFSIPpKhKrk_iQgPWc/edit?usp=drivesdk"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "tpl3",
            title = "عقد إيجار (مع بند الزيادة السنوية والصيانة والتوثيق)",
            category = "نماذج ذكية (برو)",
            summary = "نموذج عقد إيجار متكامل يشمل بنود الزيادة السنوية والصيانة والتوثيق.",
            fileType = "Docs",
            url = "https://docs.google.com/document/d/1tnPyhfXnwEk7XbFFw_ZJ03QvVyh-tuZCifRZ2UYB-_M/edit?usp=drivesdk"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "tpl4",
            title = "مذكرة استئناف جنائي (شق العقوبة والحق الخاص والكفالة)",
            category = "نماذج ذكية (برو)",
            summary = "مذكرة استئناف جنائي شاملة لشق العقوبة والحق الخاص وطلب الكفالة.",
            fileType = "Docs",
            url = "https://docs.google.com/document/d/1NGZLb-JQ0O4f2tF2epzDMtZm5Jz0h2oVJFweJeBz0Ls/edit?usp=drivesdk"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "tpl5",
            title = "طلب إذن مراجعة إداري (المحكمة القومية العليا)",
            category = "نماذج ذكية (برو)",
            summary = "نموذج طلب إذن مراجعة إداري مقدم للمحكمة القومية العليا.",
            fileType = "Docs",
            url = "https://docs.google.com/document/d/1JZxPnimXwUPR9sTE5btszF8OWUAPaT--DZzik-ZSiPw/edit?usp=drivesdk"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "tpl6",
            title = "عريضة دعوى إخلاء لفشل في سداد الأجرة (مدني)",
            category = "نماذج ذكية (برو)",
            summary = "نموذج عريضة دعوى إخلاء مدنية بسبب الإخلال بسداد الأجرة.",
            fileType = "Docs",
            url = "https://docs.google.com/document/d/1NNIdBZFCXllPxoEiHbQPk5yM3eiWxhpXKV5HMDbUBPk/edit?usp=drivesdk"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "tpl7",
            title = "مذكرة الرد على الدعوى (مدني - الدفوع القانونية والموضوعية)",
            category = "نماذج ذكية (برو)",
            summary = "مذكرة رد مدنية منظمة تشمل الدفوع القانونية والموضوعية.",
            fileType = "Docs",
            url = "https://docs.google.com/document/d/11MdXjArQKGf4gWju_EDXsmfKDepge1K8YrzsEcUTqCo/edit?usp=drivesdk"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "tpl8",
            title = "طلب معارضة في حكم غيابي (أحوال شخصية)",
            category = "نماذج ذكية (برو)",
            summary = "نموذج طلب معارضة في حكم غيابي أمام محاكم الأحوال الشخصية.",
            fileType = "Docs",
            url = "https://docs.google.com/document/d/1i3LRKNRaBJ5bYJMsWuu__KKyt7ABLIIDlBgCyKUCF28/edit?usp=drivesdk"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "tpl9",
            title = "مذكرة استئناف أحوال شخصية (نفقة)",
            category = "نماذج ذكية (برو)",
            summary = "نموذج مذكرة استئناف في قضايا النفقة والأحوال الشخصية.",
            fileType = "Docs",
            url = "https://docs.google.com/document/d/1JthQWWI5Og-TzSbHSsIGhiOodt9vVWnmlFMJ2KweYCY/edit?usp=drivesdk"
        ),
        com.sanadalmuhami.app.model.LegalResource(
            id = "tpl10",
            title = "مذكرة طعن بالنقض (المحكمة القومية العليا - مدني)",
            category = "نماذج ذكية (برو)",
            summary = "نموذج مذكرة طعن بالنقض أمام المحكمة القومية العليا (الدائرة المدنية).",
            fileType = "Docs",
            url = "https://docs.google.com/document/d/1Va3CXG5lUBm-3Peild1H1PIAHlLNfN9jYfQ9hWHPzjI/edit?usp=drivesdk"
        )
    )

    val sampleSessions = listOf(
        com.sanadalmuhami.app.model.SessionReminder(
            id = "s1",
            caseTitle = "دعوى مطالبة مالية رقم 104/2026",
            court = "محكمة بورتسودان الجزئية",
            date = "الأحد 2027-01-03",
            time = "10:00 ص",
            notes = "مرافعة ختامية وتجهيز حافظة المستندات."
        ),
        com.sanadalmuhami.app.model.SessionReminder(
            id = "s2",
            caseTitle = "نزاع عقاري - حي المطار",
            court = "محكمة عطبرة الجزئية",
            date = "الثلاثاء 2027-01-05",
            time = "09:30 ص",
            notes = "سماع شهود المدعي."
        )
    )
}
