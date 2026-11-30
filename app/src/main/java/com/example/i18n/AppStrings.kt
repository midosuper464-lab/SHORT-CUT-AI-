package com.example.i18n

import com.example.model.AppLanguage

data class AppStrings(
    val appTitle: String,
    val splashSubtitle: String,
    val charityBadge: String,
    val langToggleLabel: String,
    val aboutContentDesc: String,
    val backContentDesc: String,

    // Step 1: Video Upload
    val stepPickVideo: String,
    val pickVideoTitle: String,
    val pickVideoSubtitle: String,
    val pickVideoButton: String,
    val changeVideoButton: String,
    val videoSelectedTag: String,

    // Step 2: Smart Content Modes
    val stepChooseMode: String,
    val gamingTitle: String,
    val gamingSubtitle: String,
    val gamingTag: String,
    val eduTitle: String,
    val eduSubtitle: String,
    val eduTag: String,
    val viralTitle: String,
    val viralSubtitle: String,
    val viralTag: String,

    // Step 3: Aspect Ratio & Framing
    val stepAspectRatio: String,
    val landscapeTitle: String,
    val landscapeSubtitle: String,
    val portraitTitle: String,
    val portraitSubtitle: String,
    val framingLabel: String,
    val framingCenterCrop: String,
    val framingBlurredBg: String,

    // Primary Action
    val autoCutCta: String,
    val selectVideoFirstHint: String,

    // Processing State
    val processingTitle: String,
    val stageExtractingAudio: String,
    val stageAnalyzingMoments: String,
    val stageRenderingVideo: String,
    val stageSavingGallery: String,
    val cancelProcessing: String,
    val processingAutoNote: String,

    // Result Screen
    val resultSuccessTitle: String,
    val resultSavedGallery: String,
    val resultSavedAppFolder: String,
    val statOriginal: String,
    val statFinalCut: String,
    val statClips: String,
    val timelineHighlightsTitle: String,
    val hookFirstBadge: String,
    val shareVideoButton: String,
    val cutAnotherButton: String,

    // Error & Empty States
    val errorTitle: String,
    val dismissButton: String,
    val errorNoAudioTrack: String,
    val errorNoMomentsFound: String,
    val errorTimeout: String,
    val errorVideoRead: String,

    // About Screen
    val aboutScreenTitle: String,
    val aboutCharityTitle: String,
    val aboutCharityBody: String,
    val aboutDeveloperLabel: String,
    val aboutDeveloperValue: String,
    val aboutInstituteLabel: String,
    val aboutInstituteValue: String,
    val aboutPrivacyTitle: String,
    val aboutPrivacyBody: String,
    val aboutZeroAdsChip: String,
    val aboutZeroSubChip: String,
    val aboutFreeChip: String
)

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.ENGLISH -> EnglishStrings
    AppLanguage.ARABIC -> ArabicStrings
}

private val EnglishStrings = AppStrings(
    appTitle = "ShortCut AI ✂️",
    splashSubtitle = "Smart Instant Video Highlights",
    charityBadge = "100% Free Charity Tool • Zero Ads",
    langToggleLabel = "عربي",
    aboutContentDesc = "About ShortCut AI",
    backContentDesc = "Go back",

    stepPickVideo = "1. Select Video",
    pickVideoTitle = "Import from Phone Gallery",
    pickVideoSubtitle = "Pick any gaming clip, lecture, or raw footage. Duration is detected automatically.",
    pickVideoButton = "Choose Video",
    changeVideoButton = "Change Video",
    videoSelectedTag = "Ready",

    stepChooseMode = "2. Smart Content Mode",
    gamingTitle = "Gaming Highlights",
    gamingSubtitle = "Captures high-energy action, excitement, laughter, and clutch moments.",
    gamingTag = "ENERGY + ACTION",
    eduTitle = "Educational Summary",
    eduSubtitle = "Extracts core definitions and key takeaways in chronological order without pauses.",
    eduTag = "CHRONOLOGICAL",
    viralTitle = "Viral Reels / TikTok",
    viralSubtitle = "Finds punchy moments and puts the strongest 3-second hook first.",
    viralTag = "3S HOOK FIRST",

    stepAspectRatio = "3. Aspect Ratio & Framing",
    landscapeTitle = "YouTube Landscape",
    landscapeSubtitle = "16:9 Widescreen",
    portraitTitle = "TikTok / Reels",
    portraitSubtitle = "9:16 Vertical",
    framingLabel = "Framing Style",
    framingCenterCrop = "Smart Center Crop",
    framingBlurredBg = "Blurred Background",

    autoCutCta = "Auto-Cut & Save to Gallery",
    selectVideoFirstHint = "Pick a video above to start auto-cutting",

    processingTitle = "Crafting Your Cut",
    stageExtractingAudio = "Extracting audio track locally...",
    stageAnalyzingMoments = "Selecting top moments & removing silences...",
    stageRenderingVideo = "Cutting, merging & formatting MP4...",
    stageSavingGallery = "Saving directly to your gallery...",
    cancelProcessing = "Cancel",
    processingAutoNote = "No manual trimming needed — silences are removed automatically.",

    resultSuccessTitle = "Highlight Reel Ready!",
    resultSavedGallery = "Saved to Movies / ShortCut AI",
    resultSavedAppFolder = "Saved to App Movies folder",
    statOriginal = "Original",
    statFinalCut = "Final Cut",
    statClips = "Clips",
    timelineHighlightsTitle = "Extracted Highlights",
    hookFirstBadge = "3s Hook",
    shareVideoButton = "Share MP4",
    cutAnotherButton = "Cut Another Video",

    errorTitle = "Couldn't Process Video",
    dismissButton = "Try Again",
    errorNoAudioTrack = "This video has no audio track to analyze for speech or energy moments.",
    errorNoMomentsFound = "No distinct highlight moments were detected in this clip. Try another video.",
    errorTimeout = "Analysis timed out. Please check your internet connection and try again.",
    errorVideoRead = "Could not read the selected video file.",

    aboutScreenTitle = "About ShortCut AI",
    aboutCharityTitle = "100% Free Charity Project",
    aboutCharityBody = "ShortCut AI ✂️ is built as an open-hearted charity utility for creators, students, and gamers — completely free forever with zero ads, zero watermarks, and zero subscriptions.",
    aboutDeveloperLabel = "Developed By",
    aboutDeveloperValue = "Computer Science & Information Systems Student",
    aboutInstituteLabel = "Academic Institute",
    aboutInstituteValue = "Abu Qir High Institute (معهد أبو قير العالي)",
    aboutPrivacyTitle = "Fast & On-Device Rendering",
    aboutPrivacyBody = "Only compact audio is analyzed to find the best timestamps while cutting, merging, and aspect-ratio formatting happen rapidly right on your phone.",
    aboutZeroAdsChip = "Zero Ads",
    aboutZeroSubChip = "No Subscriptions",
    aboutFreeChip = "100% Free"
)

private val ArabicStrings = AppStrings(
    appTitle = "ShortCut AI ✂️",
    splashSubtitle = "قص وتلخيص الفيديو بالذكاء الاصطناعي",
    charityBadge = "أداة خيرية مجانية 100% • بدون إعلانات",
    langToggleLabel = "EN",
    aboutContentDesc = "حول التطبيق",
    backContentDesc = "رجوع",

    stepPickVideo = "١. اختيار الفيديو",
    pickVideoTitle = "استيراد من معرض الهاتف",
    pickVideoSubtitle = "اختر أي فيديو جيمينج أو محاضرة أو تصوير خام، وسيتم ضبط المدة تلقائياً.",
    pickVideoButton = "اختر فيديو",
    changeVideoButton = "تغيير الفيديو",
    videoSelectedTag = "جاهز",

    stepChooseMode = "٢. وضع المحتوى الذكي",
    gamingTitle = "لقطات الجيمنج",
    gamingSubtitle = "يلتقط لحظات الحماس العالي، الضحك، التفاعل، والأكشن القوي.",
    gamingTag = "حماس + أكشن",
    eduTitle = "ملخص تعليمي",
    eduSubtitle = "يستخرج التعريفات الأساسية والشرح والنتائج بالترتيب الزمني مع حذف الصمت.",
    eduTag = "ترتيب زمني",
    viralTitle = "لقطات سريعة",
    viralSubtitle = "يختار أقوى اللقطات ويضع أقوى جملة جذب في أول ٣ ثوانٍ تلقائياً.",
    viralTag = "أول ٣ ثوانٍ جذب",

    stepAspectRatio = "٣. أبعاد الفيديو والإطار",
    landscapeTitle = "يوتيوب أفقي",
    landscapeSubtitle = "16:9 شاشة عريضة",
    portraitTitle = "تيك توك / ريلز",
    portraitSubtitle = "9:16 عمودي",
    framingLabel = "طريقة ضبط الإطار",
    framingCenterCrop = "قص ذكي للمنتصف",
    framingBlurredBg = "خلفية ضبابية",

    autoCutCta = "قص تلقائي وحفظ في المعرض",
    selectVideoFirstHint = "اختر فيديو أولاً لبدء القص التلقائي",

    processingTitle = "جارٍ تجهيز المقطع",
    stageExtractingAudio = "جارٍ استخراج الصوت محلياً على جهازك...",
    stageAnalyzingMoments = "جارٍ اختيار أهم اللحظات وحذف الصمت...",
    stageRenderingVideo = "جارٍ القص والدمج وتنسيق MP4...",
    stageSavingGallery = "جارٍ الحفظ مباشرة في المعرض...",
    cancelProcessing = "إلغاء",
    processingAutoNote = "لا حاجة لتحديد المدة — يتم حذف السكتات والفراغات تلقائياً.",

    resultSuccessTitle = "المقطع جاهز ومُحفظ!",
    resultSavedGallery = "تم الحفظ في Movies / ShortCut AI",
    resultSavedAppFolder = "تم الحفظ في مجلد أفلام التطبيق",
    statOriginal = "الأصلي",
    statFinalCut = "بعد القص",
    statClips = "المقاطع",
    timelineHighlightsTitle = "اللقطات المختارة",
    hookFirstBadge = "جذب ٣ ث",
    shareVideoButton = "مشاركة MP4",
    cutAnotherButton = "قص فيديو آخر",

    errorTitle = "تعذّر معالجة الفيديو",
    dismissButton = "حاول مرة أخرى",
    errorNoAudioTrack = "هذا الفيديو لا يحتوي على مسار صوتي لتحليل الكلام أو الحماس.",
    errorNoMomentsFound = "لم يتم العثور على لحظات مميزة واضحة في هذا المقطع. جرّب فيديو آخر.",
    errorTimeout = "انتهت مهلة التحليل. تأكد من اتصال الإنترنت وحاول مرة أخرى.",
    errorVideoRead = "تعذّر قراءة ملف الفيديو المحدد.",

    aboutScreenTitle = "حول ShortCut AI",
    aboutCharityTitle = "مشروع خيري مجاني 100%",
    aboutCharityBody = "تم تصميم ShortCut AI ✂️ كأداة خيرية مجانية بالكامل لصنّاع المحتوى والطلاب واللاعبين — مجاني للأبد بدون أي إعلانات أو علامات مائية أو اشتراكات.",
    aboutDeveloperLabel = "تطوير",
    aboutDeveloperValue = "طالب علوم الحاسب ونظم المعلومات",
    aboutInstituteLabel = "المؤسسة التعليمية",
    aboutInstituteValue = "معهد أبو قير العالي (Abu Qir High Institute)",
    aboutPrivacyTitle = "معالجة سريعة على جهازك",
    aboutPrivacyBody = "يتم استخراج الصوت محلياً لتحديد أفضل اللقطات بدقة، بينما يتم قص الفيديو ودمجه وتغيير أبعاده بسرعة مباشرة على هاتفك.",
    aboutZeroAdsChip = "بدون إعلانات",
    aboutZeroSubChip = "بدون اشتراكات",
    aboutFreeChip = "مجاني 100%"
)
