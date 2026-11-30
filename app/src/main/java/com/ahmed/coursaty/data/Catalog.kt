package com.ahmed.coursaty.data

/**
 * Bundled offline catalog. Every link was verified live (HTTP 200) on
 * 2026-11-30 before shipping: the 8 roadmap.sh pages, the freeCodeCamp
 * certification pages, and the YouTube channel pages. Links point to
 * official pages only — no invented video IDs.
 */
object Catalog {

    val ROADMAPS: List<Roadmap> = listOf(
        Roadmap(
            id = "frontend",
            titleAr = "تطوير الواجهات",
            titleEn = "Frontend",
            description = "بناء واجهات المواقع التي يراها المستخدم: من HTML وCSS حتى React والنشر.",
            link = "https://roadmap.sh/frontend",
            accent = 0xFF1D6FB8.toInt(),
            steps = listOf(
                "كيف يعمل الإنترنت و HTTP و DNS",
                "HTML وبناء هيكل الصفحات",
                "CSS والتنسيق المرن Flexbox و Grid",
                "JavaScript أساسيات اللغة والتعامل مع DOM",
                "Git و GitHub وإدارة النسخ",
                "مدير الحزم npm والمكتبات",
                "TypeScript",
                "إطار عمل React",
                "Tailwind CSS",
                "اختبار الموقع ونشره"
            )
        ),
        Roadmap(
            id = "backend",
            titleAr = "تطوير الخوادم",
            titleEn = "Backend",
            description = "المنطق والبيانات خلف الكواليس: قواعد بيانات وواجهات برمجية وخوادم.",
            link = "https://roadmap.sh/backend",
            accent = 0xFF009688.toInt(),
            steps = listOf(
                "كيف يعمل الإنترنت والخوادم",
                "أساسيات HTML و CSS للمطور الخلفي",
                "اختيار لغة واحدة: Node.js أو Python",
                "Git و GitHub",
                "قواعد البيانات العلائقية و SQL",
                "بناء واجهات REST APIs",
                "المصادقة والتوثيق JWT",
                "التخزين المؤقت Redis",
                "اختبار الواجهات البرمجية",
                "Docker والحاويات",
                "النشر وإدارة الخادم"
            )
        ),
        Roadmap(
            id = "fullstack",
            titleAr = "المطور الشامل",
            titleEn = "Full Stack",
            description = "واجهات وخوادم معًا، بنقاط تحقق عملية بعد كل مرحلة كما في roadmap.sh.",
            link = "https://roadmap.sh/full-stack",
            accent = 0xFF7C4DFF.toInt(),
            steps = listOf(
                "HTML + CSS — نقطة تحقق: صفحات ثابتة",
                "JavaScript — نقطة تحقق: صفحات تفاعلية",
                "npm — نقطة تحقق: استخدام حزم خارجية",
                "Git + GitHub — نقطة تحقق: عمل جماعي",
                "React + Tailwind — نقطة تحقق: تطبيق واجهات كامل",
                "Node.js — نقطة تحقق: أدوات سطر أوامر",
                "PostgreSQL — نقطة تحقق: تطبيق CRUD بسيط",
                "REST APIs + JWT + Redis — نقطة تحقق: تطبيق متكامل",
                "مشروع كامل ونشره على خادم"
            )
        ),
        Roadmap(
            id = "python",
            titleAr = "لغة بايثون",
            titleEn = "Python",
            description = "اللغة الأوسع استخدامًا: أتمتة وبيانات وذكاء اصطناعي وتطوير خلفي.",
            link = "https://roadmap.sh/python",
            accent = 0xFFFFA726.toInt(),
            steps = listOf(
                "أساسيات اللغة والمتغيرات وأنواع البيانات",
                "الشروط والحلقات",
                "الدوال وتنظيم الكود",
                "هياكل البيانات: القوائم والقواميس",
                "البرمجة كائنية التوجه OOP",
                "التعامل مع الملفات والأخطاء",
                "المكتبات القياسية الشائعة",
                "البيئات الافتراضية و pip",
                "أساسيات قواعد البيانات مع بايثون",
                "مشروع عملي كامل من اختيارك"
            )
        ),
        Roadmap(
            id = "android",
            titleAr = "تطوير أندرويد",
            titleEn = "Android",
            description = "بناء تطبيقات أندرويد أصيلة بلغة Kotlin من الصفر حتى النشر.",
            link = "https://roadmap.sh/android",
            accent = 0xFF43A047.toInt(),
            steps = listOf(
                "أساسيات لغة Kotlin",
                "واجهات XML والـ Views",
                "الأنشطة ودورة حياتها",
                "القوائم و RecyclerView",
                "التنقل بين الشاشات وتمرير البيانات",
                "الاتصال بالشبكات وواجهات REST",
                "التخزين المحلي وقواعد البيانات",
                "الكوروتينات والعمل في الخلفية",
                "بنية MVVM وتنظيم المشروع",
                "اختبار التطبيق",
                "نشر التطبيق على Google Play"
            )
        ),
        Roadmap(
            id = "flutter",
            titleAr = "فلاتر",
            titleEn = "Flutter",
            description = "تطبيقات أندرويد و iOS من قاعدة كود واحدة بلغة Dart.",
            link = "https://roadmap.sh/flutter",
            accent = 0xFF0296DC.toInt(),
            steps = listOf(
                "أساسيات لغة Dart",
                "إعداد بيئة Flutter وأول تطبيق",
                "الودجت الأساسية والتخطيطات",
                "التنقل بين الشاشات",
                "إدارة الحالة State Management",
                "الاتصال بواجهات REST",
                "التخزين المحلي",
                "ربط Firebase",
                "اختبار التطبيق",
                "نشر التطبيق على المتاجر"
            )
        ),
        Roadmap(
            id = "devops",
            titleAr = "ديف أوبس",
            titleEn = "DevOps",
            description = "نشر البرمجيات وتشغيلها بثبات: Linux وحاويات وسحابة وأتمتة.",
            link = "https://roadmap.sh/devops",
            accent = 0xFFE57373.toInt(),
            steps = listOf(
                "أساسيات نظام Linux",
                "سطر الأوامر وسكربتات Bash",
                "الشبكات والخوادم والبروتوكولات",
                "Git و GitHub",
                "مفاهيم النشر المستمر CI/CD",
                "Docker والحاويات",
                "أساسيات Kubernetes",
                "الحوسبة السحابية وأهم خدماتها",
                "البنية التحتية ككود Terraform",
                "المراقبة والسجلات",
                "مشروع نشر كامل من الصفر"
            )
        ),
        Roadmap(
            id = "ai-engineer",
            titleAr = "هندسة الذكاء الاصطناعي",
            titleEn = "AI Engineer",
            description = "بناء منتجات فوق نماذج الذكاء الاصطناعي. يحتاج أساسًا في البرمجة أولًا — ليس مسارًا للمبتدئ تمامًا.",
            link = "https://roadmap.sh/ai-engineer",
            accent = 0xFFAB47BC.toInt(),
            steps = listOf(
                "أساسيات Python",
                "الرياضيات اللازمة: جبر خطي وإحصاء",
                "تحليل البيانات مع Pandas",
                "أساسيات تعلم الآلة",
                "الشبكات العصبية والتعلم العميق",
                "نماذج اللغة الكبيرة LLMs وكيف تعمل",
                "هندسة الأوامر Prompt Engineering",
                "بناء تطبيقات بواجهات نماذج الذكاء الاصطناعي",
                "تقنية RAG والبحث في بياناتك",
                "نشر تطبيقات الذكاء الاصطناعي ومراقبتها",
                "مشروع تخرج كامل"
            )
        )
    )

    fun roadmapById(id: String): Roadmap? = ROADMAPS.firstOrNull { it.id == id }

    val SUGGESTIONS: List<Suggestion> = listOf(
        // ---- roadmap.sh paths ----
        Suggestion("sug-frontend", "مسار Frontend كامل", Platforms.ROADMAP, "مبتدئ", 180,
            "https://roadmap.sh/frontend", "خريطة الطريق الرسمية لتطوير الواجهات بترتيب صحيح. المدة تقديرية.", 10),
        Suggestion("sug-backend", "مسار Backend كامل", Platforms.ROADMAP, "متوسط", 220,
            "https://roadmap.sh/backend", "خريطة تطوير الخوادم: قواعد بيانات وواجهات برمجية ونشر. المدة تقديرية.", 11),
        Suggestion("sug-fullstack", "مسار Full Stack بنقاط تحقق", Platforms.ROADMAP, "متوسط", 300,
            "https://roadmap.sh/full-stack", "المسار الشامل من أول صفحة حتى تطبيق منشور. المدة تقديرية.", 9),
        Suggestion("sug-python", "مسار Python", Platforms.ROADMAP, "مبتدئ", 120,
            "https://roadmap.sh/python", "خريطة تعلم بايثون من الأساسيات حتى المشاريع. المدة تقديرية.", 10),
        Suggestion("sug-android", "مسار Android بـ Kotlin", Platforms.ROADMAP, "متوسط", 240,
            "https://roadmap.sh/android", "خريطة تطوير تطبيقات أندرويد الأصيلة. المدة تقديرية.", 11),
        Suggestion("sug-flutter", "مسار Flutter", Platforms.ROADMAP, "مبتدئ", 200,
            "https://roadmap.sh/flutter", "خريطة بناء تطبيقات لمنصتين من كود واحد. المدة تقديرية.", 10),
        Suggestion("sug-devops", "مسار DevOps", Platforms.ROADMAP, "متقدم", 260,
            "https://roadmap.sh/devops", "خريطة النشر والتشغيل: Docker وسحابة وأتمتة. المدة تقديرية.", 11),
        Suggestion("sug-ai", "مسار AI Engineer", Platforms.ROADMAP, "متقدم", 320,
            "https://roadmap.sh/ai-engineer", "خريطة بناء منتجات الذكاء الاصطناعي — بعد أساس برمجي. المدة تقديرية.", 11),

        // ---- freeCodeCamp certifications (~300 hours each, per freeCodeCamp) ----
        Suggestion("sug-fcc-rwd", "شهادة تصميم الويب المتجاوب", Platforms.FREECODECAMP, "مبتدئ", 300,
            "https://www.freecodecamp.org/learn/2022/responsive-web-design/",
            "HTML و CSS من الصفر مع مشاريع عملية وشهادة مجانية."),
        Suggestion("sug-fcc-js", "شهادة JavaScript والخوارزميات", Platforms.FREECODECAMP, "مبتدئ", 300,
            "https://www.freecodecamp.org/learn/javascript-algorithms-and-data-structures-v8/",
            "لغة JavaScript وهياكل البيانات والخوارزميات مع شهادة مجانية."),
        Suggestion("sug-fcc-fe", "شهادة مكتبات الواجهات", Platforms.FREECODECAMP, "متوسط", 300,
            "https://www.freecodecamp.org/learn/front-end-development-libraries/",
            "React و Redux وأدوات الواجهات الحديثة مع شهادة مجانية."),
        Suggestion("sug-fcc-be", "شهادة الخوادم والواجهات البرمجية", Platforms.FREECODECAMP, "متوسط", 300,
            "https://www.freecodecamp.org/learn/back-end-development-and-apis/",
            "Node.js و Express وقواعد البيانات وبناء APIs مع شهادة مجانية."),
        Suggestion("sug-fcc-py", "شهادة الحوسبة العلمية مع Python", Platforms.FREECODECAMP, "مبتدئ", 300,
            "https://www.freecodecamp.org/learn/scientific-computing-with-python/",
            "بايثون من الأساسيات حتى مشاريع حقيقية مع شهادة مجانية."),
        Suggestion("sug-fcc-da", "شهادة تحليل البيانات مع Python", Platforms.FREECODECAMP, "متوسط", 300,
            "https://www.freecodecamp.org/learn/data-analysis-with-python/",
            "NumPy و Pandas وتحليل البيانات مع شهادة مجانية."),
        Suggestion("sug-fcc-ml", "شهادة تعلم الآلة مع Python", Platforms.FREECODECAMP, "متقدم", 300,
            "https://www.freecodecamp.org/learn/machine-learning-with-python/",
            "تعلم الآلة و TensorFlow مع شهادة مجانية."),

        // ---- YouTube channels / course hubs ----
        Suggestion("sug-yt-fcc", "قناة freeCodeCamp على يوتيوب", Platforms.YOUTUBE, "كل المستويات", 0,
            "https://www.youtube.com/@freecodecamp",
            "كورسات كاملة مجانية من ساعات في كل التقنيات تقريبًا."),
        Suggestion("sug-yt-elzero", "قناة الزيرو ويب سكول — بالعربي", Platforms.YOUTUBE, "مبتدئ", 0,
            "https://www.youtube.com/@ElzeroWebSchool",
            "سلاسل عربية منظمة: HTML و CSS و JavaScript و Python من الصفر."),
        Suggestion("sug-yt-codezilla", "قناة كودزيلا — Python بالعربي", Platforms.YOUTUBE, "مبتدئ", 0,
            "https://www.youtube.com/@Codezilla",
            "شرح بايثون بالعربي بأسلوب مبسط ومشاريع صغيرة."),
        Suggestion("sug-yt-traversy", "قناة Traversy Media", Platforms.YOUTUBE, "كل المستويات", 0,
            "https://www.youtube.com/@TraversyMedia",
            "كورسات ويب عملية ومشاريع كاملة خطوة بخطوة."),
        Suggestion("sug-yt-netninja", "قناة The Net Ninja", Platforms.YOUTUBE, "مبتدئ", 0,
            "https://www.youtube.com/@NetNinja",
            "سلاسل قصيرة مرتبة لكل تقنية: React و Flutter و Node وغيرها."),
        Suggestion("sug-yt-mosh", "قناة Programming with Mosh", Platforms.YOUTUBE, "مبتدئ", 0,
            "https://www.youtube.com/@programmingwithmosh",
            "شرح هادئ وواضح لأساسيات لغات البرمجة للمبتدئين."),
        Suggestion("sug-yt-wds", "قناة Web Dev Simplified", Platforms.YOUTUBE, "متوسط", 0,
            "https://www.youtube.com/@WebDevSimplified",
            "تبسيط مفاهيم JavaScript والويب الصعبة في فيديوهات مركزة."),
        Suggestion("sug-yt-kevin", "قناة Kevin Powell — CSS", Platforms.YOUTUBE, "كل المستويات", 0,
            "https://www.youtube.com/@KevinPowell",
            "أفضل شرح عملي لـ CSS وتنسيق الواجهات الحديثة.")
    )

    fun suggestionById(id: String): Suggestion? = SUGGESTIONS.firstOrNull { it.id == id }
}
