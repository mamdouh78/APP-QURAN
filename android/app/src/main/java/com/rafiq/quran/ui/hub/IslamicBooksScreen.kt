package com.rafiq.quran.ui.hub

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafiq.quran.audio.AudioBoostController
import com.rafiq.quran.ui.theme.LocalHomePalette
import java.util.Locale
import java.util.UUID

data class IslamicBookSectionData(
    val id: String,
    val title: String,
    val reference: String,
    val content: String
)

data class IslamicBookData(
    val id: String,
    val title: String,
    val author: String,
    val category: String,
    val summary: String,
    val sections: List<IslamicBookSectionData>
)

private val islamicBooksCatalog = listOf(
    IslamicBookData(
        id = "riyad_al_salihin",
        title = "رياض الصالحين",
        author = "الإمام محيي الدين يحيى بن شرف النووي",
        category = "الحديث والأخلاق",
        summary = "من أعظم كتب التربية الروحية والأخلاق الإسلامية المستمدة من القرآن الكريم والسنة الصحيحة.",
        sections = listOf(
            IslamicBookSectionData(
                id = "riyad_1",
                title = "باب الإخلاص وإحضار النية",
                reference = "متفق عليه (رواه البخاري ومسلم)",
                content = "قال الله تعالى: ﴿وَمَا أُمِرُوا إِلَّا لِيَعْبُدُوا اللَّهَ مُخْلِصِينَ لَهُ الدِّينَ حُنَفَاءَ وَيُقِيمُوا الصَّلَاةَ وَيُؤْتُوا الزَّكَاةَ وَذَٰلِكَ دِينُ الْقَيِّمَةِ﴾.\n\nعن أمير المؤمنين أبي حفص عمر بن الخطاب رضي الله عنه قال: سمعت رسول الله ﷺ يقول: «إنما الأعمال بالنيات، وإنما لكل امرئ ما نوى، فمن كانت هجرته إلى الله ورسوله فهجرته إلى الله ورسوله، ومن كانت هجرته لدنيا يصيبها أو امرأة ينكحها فهجرته إلى ما هاجر إليه».\n\nالفائدة التربوية: استحضار الإخلاص لله وحده يرفع العمل العادي إلى درجة العبادة المقبولة، ويجعل المسلم مراقباً لقلبه قبل جوارحه."
            ),
            IslamicBookSectionData(
                id = "riyad_2",
                title = "باب التوبة والاستغفار",
                reference = "رواه مسلم",
                content = "قال الله تعالى: ﴿وَتُوبُوا إِلَى اللَّهِ جَمِيعًا أَيُّهَ الْمُؤْمِنُونَ لَعَلَّكُمْ تُفْلِحُونَ﴾.\n\nعن أبي هريرة رضي الله عنه قال: سمعت رسول الله ﷺ يقول: «والله إني لأستغفر الله وأتوب إليه في اليوم أكثر من سبعين مرة».\n\nوعن أبي موسى الأشعري رضي الله عنه عن النبي ﷺ قال: «إن الله تعالى يبسط يده بالليل ليتوب مسيء النهار، ويبسط يده بالنهار ليتوب مسيء الليل، حتى تطلع الشمس من مغربها»."
            ),
            IslamicBookSectionData(
                id = "riyad_3",
                title = "باب الصبر والرضا",
                reference = "متفق عليه",
                content = "قال الله تعالى: ﴿يَا أَيُّهَا الَّذِينَ آمَنُوا اصْبِرُوا وَصَابِرُوا وَرَابِطُوا وَاتَّقُوا اللَّهَ لَعَلَّكُمْ تُفْلِحُونَ﴾.\n\nعن أبي سعيد الخدري رضي الله عنه عن النبي ﷺ قال: «ما يصيب المسلم من نصب ولا وصب ولا هم ولا حزن ولا أذى ولا غم، حتى الشوكة يشاكها إلا كفر الله بها من خطاياه».\n\nوعن صهيب بن سنان رضي الله عنه قال: قال رسول الله ﷺ: «عجباً لأمر المؤمن إن أمره كله له خير، وليس ذلك لأحد إلا للمؤمن؛ إن أصابته سراء شكر فكان خيراً له، وإن أصابته ضراء صبر فكان خيراً له»."
            ),
            IslamicBookSectionData(
                id = "riyad_4",
                title = "باب بر الوالدين وصلة الأرحام",
                reference = "متفق عليه",
                content = "قال الله تعالى: ﴿وَاعْبُدُوا اللَّهَ وَلَا تُشْرِكُوا بِهِ شَيْئًا وَبِالْوَالِدَيْنِ إِحْسَانًا﴾.\n\nعن أبي هريرة رضي الله عنه قال: جاء رجل إلى رسول الله ﷺ فقال: يا رسول الله، من أحق الناس بحسن صحابتي؟ قال: «أمك»، قال: ثم من؟ قال: «أمك»، قال: ثم من؟ قال: «أمك»، قال: ثم من؟ قال: «أبوك».\n\nوعن أنس بن مالك رضي الله عنه أن رسول الله ﷺ قال: «من أحب أن يُبسط له في رزقه ويُنسأ له في أثره فليصل رحمه»."
            ),
            IslamicBookSectionData(
                id = "riyad_5",
                title = "باب فضل الذكر والحث عليه",
                reference = "متفق عليه",
                content = "قال الله تعالى: ﴿وَلَذِكْرُ اللَّهِ أَكْبَرُ﴾ وقال سبحانه: ﴿فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ﴾.\n\nعن أبي هريرة رضي الله عنه قال: قال رسول الله ﷺ: «كلمتان خفيفتان على اللسان، ثقيلتان في الميزان، حبيبتان إلى الرحمن: سبحان الله وبحمده، سبحان الله العظيم»."
            )
        )
    ),
    IslamicBookData(
        id = "arbaun_nawawiya",
        title = "الأربعون النووية",
        author = "الإمام يحيى بن شرف النووي",
        category = "جوامع الكلم",
        summary = "مختارات جامعة لأصول الإسلام وقواعد الأحكام والسلوك من صحاح الأحاديث النبوية.",
        sections = listOf(
            IslamicBookSectionData(
                id = "arbaun_1",
                title = "الحديث الأول: الأعمال بالنيات",
                reference = "رواه البخاري ومسلم",
                content = "عن عمر بن الخطاب رضي الله عنه قال: سمعت رسول الله ﷺ يقول: «إنما الأعمال بالنيات، وإنما لكل امرئ ما نوى، فمن كانت هجرته إلى الله ورسوله فهجرته إلى الله ورسوله، ومن كانت هجرته لدنيا يصيبها أو امرأة ينكحها فهجرته إلى ما هاجر إليه»."
            ),
            IslamicBookSectionData(
                id = "arbaun_2",
                title = "الحديث الثاني: مراتب الدين (جبريل)",
                reference = "رواه مسلم",
                content = "سأل جبريل عليه السلام النبي ﷺ عن الإسلام فأخبره بالأركان الخمسة، وسأله عن الإيمان فقال: «أن تؤمن بالله وملائكته وكتبه ورسله واليوم الآخر وتؤمن بالقدر خيره وشره»، وسأله عن الإحسان فقال: «أن تعبد الله كأنك تراه، فإن لم تكن تراه فإنه يراك»."
            ),
            IslamicBookSectionData(
                id = "arbaun_3",
                title = "الحديث الثامن عشر: حسن الخلق ومراقبة الله",
                reference = "رواه الترمذي",
                content = "عن أبي ذر ومعاذ بن جبل رضي الله عنهما عن رسول الله ﷺ قال: «اتق الله حيثما كنت، وأتبع السيئة الحسنة تمحها، وخالق الناس بخلق حسن»."
            )
        )
    ),
    IslamicBookData(
        id = "shamail_muhammadiyah",
        title = "الشمائل المحمدية",
        author = "الإمام أبو عيسى الترمذي",
        category = "السيرة والشمائل",
        summary = "وصف جامع لأخلاق النبي ﷺ وصفاته الجليلة وهديه في عبادته ومعاملته.",
        sections = listOf(
            IslamicBookSectionData(
                id = "shamail_1",
                title = "باب ما جاء في خُلُق رسول الله ﷺ",
                reference = "صحيح البخاري ومسلم",
                content = "سُئلت أم المؤمنين عائشة رضي الله عنها عن خُلق رسول الله ﷺ فقالت: «كان خُلقه القرآن».\n\nوعن أنس بن مالك رضي الله عنه قال: «خدمت رسول الله ﷺ عشر سنين، والله ما قال لي: أفٍّ قط، ولا قال لي لشيء: لمَ فعلت كذا؟ وهلا فعلت كذا؟»."
            ),
            IslamicBookSectionData(
                id = "shamail_2",
                title = "باب ما جاء في تواضع النبي ﷺ",
                reference = "صحيح البخاري",
                content = "كان رسول الله ﷺ أشد الناس تواضعاً مع علو قدره ومكانته؛ يجلس حيث انتهى به المجلس، ويجيب دعوة الفقير والمسكين، ويعود المريض، ويكون في مهنة أهله يخصف نعله ويرقع ثوبه."
            )
        )
    ),
    IslamicBookData(
        id = "adab_al_mufrad",
        title = "الأدب المفرد",
        author = "الإمام محمد بن إسماعيل البخاري",
        category = "الآداب والمعاملات",
        summary = "كتاب مفرد في الآداب الإسلامية والبر والصلة وحسن الجوار وإصلاح ذات البين.",
        sections = listOf(
            IslamicBookSectionData(
                id = "adab_1",
                title = "باب الإحسان إلى الجار",
                reference = "الأدب المفرد — البخاري",
                content = "عن عائشة رضي الله عنها عن النبي ﷺ قال: «ما زال جبريل يوصيني بالجار حتى ظننت أنه سيورثه».\n\nفالإحسان إلى الجار وكف الأذى عنه علامة صادقة على كمال الإيمان."
            ),
            IslamicBookSectionData(
                id = "adab_2",
                title = "باب الرفق واللين في القول والعمل",
                reference = "الأدب المفرد — البخاري",
                content = "عن عائشة رضي الله عنها أن رسول الله ﷺ قال: «إن الرفق لا يكون في شيء إلا زانه، ولا يُنزع من شيء إلا شانه»."
            )
        )
    ),
    IslamicBookData(
        id = "fiqh_al_sunnah",
        title = "فقه العبادات الميسر",
        author = "ملخص على منهج الأزهر وأهل السنة",
        category = "الفقه الميسر",
        summary = "عرض واضح ومختصر لأحكام الطهارة والصلاة والزكاة والصيام بأسلوب ميسر.",
        sections = listOf(
            IslamicBookSectionData(
                id = "fiqh_1",
                title = "فرائض الوضوء وسننه",
                reference = "القرآن والسنة — سورة المائدة",
                content = "فرائض الوضوء المذكورة في آية المائدة هي: غسل الوجه، وغسل اليدين إلى المرفقين، ومسح الرأس، وغسل الرجلين إلى الكعبين، مع النية والترتيب والموالاة.\n\nومن سننه المؤكدة: التسمية في أوله، والسواك، وغسل الكفين ثلاثاً، والمضمضة والاستنشاق، وتخليل الأصابع."
            ),
            IslamicBookSectionData(
                id = "fiqh_2",
                title = "الخشوع وأركان الصلاة",
                reference = "حديث المسيء صلاته — متفق عليه",
                content = "الطمأنينة ركن أساسي من أركان الصلاة لا تصح بدونه، كما علّم النبي ﷺ الرجل المسيء صلاته أن يعتدل في قيامه وركوعه وسجوده حتى يطمئن كل عضو."
            )
        )
    ),
    IslamicBookData(
        id = "sahih_al_bukhari",
        title = "صحيح البخاري (المختار)",
        author = "الإمام أمير المؤمنين في الحديث محمد بن إسماعيل البخاري",
        category = "الحديث الشريف",
        summary = "أصح كتاب بعد كتاب الله تعالى، يضم الأحاديث الصحاح المروية عن النبي صلى الله عليه وسلم بإسناد متصل.",
        sections = listOf(
            IslamicBookSectionData(
                id = "bukhari_1",
                title = "باب بدء الوحي كيف كان",
                reference = "صحيح البخاري — حديث رقم 1",
                content = "عن أمير المؤمنين عمر بن الخطاب رضي الله عنه قال: سمعت رسول الله ﷺ يقول: «إنما الأعمال بالنيات، وإنما لكل امرئ ما نوى، فمن كانت هجرته إلى الله ورسوله فهجرته إلى الله ورسوله، ومن كانت هجرته لدنيا يصيبها أو امرأة ينكحها فهجرته إلى ما هاجر إليه».\n\nهذا الحديث أصل عظيم من أصول الإسلام، وجزء ربع العلم كما قال الإمام الشافعي رحمه الله، لكونه معيار الأعمال القلبية."
            ),
            IslamicBookSectionData(
                id = "bukhari_2",
                title = "باب إيمان من أحب لأخيه ما يحب لنفسه",
                reference = "صحيح البخاري — حديث رقم 13",
                content = "عن أنس بن مالك رضي الله عنه عن النبي ﷺ قال: «لا يؤمن أحدكم حتى يحب لأخيه ما يحب لنفسه».\n\nيشير الحديث إلى كمال الإيمان وحسن الأخلاق، وأن صفة المسلم الحق تظهر في سلامة صدره وحبه الخير للمسلمين جميعاً."
            ),
            IslamicBookSectionData(
                id = "bukhari_3",
                title = "باب فضل صيام رمضان واحتسابه",
                reference = "صحيح البخاري — حديث رقم 38",
                content = "عن أبي هريرة رضي الله عنه عن النبي ﷺ قال: «من صام رمضان إيماناً واحتساباً غُفر له ما تقدم من ذنبه».\n\nمعنى إيماناً: تصديقاً بفرضيتها واعترافاً بفضلها، واحتسابه: طلباً للأجر والثواب وحده من الله سبحانه."
            ),
            IslamicBookSectionData(
                id = "bukhari_4",
                title = "باب علامات المنافق والتحذير منها",
                reference = "صحيح البخاري — حديث رقم 33",
                content = "عن أبي هريرة رضي الله عنه عن النبي ﷺ قال: «آية المنافق ثلاث: إذا حدّث كذب، وإذا وعد أخلف، وإذا اؤتمن خان».\n\nتحذير نبوي عظيم للمسلم أن يلتزم الصدق والوفاء بالعهود وأداء الأمانات في تعاملاته كلها."
            ),
            IslamicBookSectionData(
                id = "bukhari_5",
                title = "باب فضل القرآن وتعلّمه وتعليمه",
                reference = "صحيح البخاري — حديث رقم 5027",
                content = "عن عثمان بن عفان رضي الله عنه عن النبي ﷺ قال: «خيركم من تعلّم القرآن وعلّمه».\n\nوهو شرف عظيم لأهل القرآن العاملين به الداعين إلى هدايته وأخلاقه."
            )
        )
    ),
    IslamicBookData(
        id = "sahih_muslim",
        title = "صحيح مسلم (المختار)",
        author = "الإمام أبو الحسين مسلم بن الحجاج القشيري النيسابوري",
        category = "الحديث الشريف",
        summary = "ثاني أصح كتب الحديث الشريف، يتميز بدقة ترتيبه وجمع طرق الأحاديث في مواضعها.",
        sections = listOf(
            IslamicBookSectionData(
                id = "muslim_1",
                title = "باب بيان الإيمان والإسلام والقدر",
                reference = "صحيح مسلم — حديث جبريل الشهير",
                content = "عن عمر بن الخطاب رضي الله عنه قال: بينما نحن جلوس عند رسول الله ﷺ ذات يوم إذ طلع علينا رجل شديد بياض الثياب شديد سواد الشعر... إلى أن قال: فأخبرني عن الإسلام، فقال رسول الله ﷺ: «الإسلام أن تشهد أن لا إله إلا الله وأن محمداً رسول الله، وتقيم الصلاة، وتؤتي الزكاة، وتصوم رمضان، وتحج البيت إن استطعت إليه سبيلاً».\n\nثم سأله عن الإيمان والإحسان وعلامات الساعة، وكان في آخر المجلس أن النبي ﷺ قال: «فإنه جبريل أتاكم يعلمكم دينكم»."
            ),
            IslamicBookSectionData(
                id = "muslim_2",
                title = "باب فضل الذكر والدعاء والتقرب إلى الله",
                reference = "صحيح مسلم — حديث رقم 2675",
                content = "عن أبي هريرة رضي الله عنه قال: قال رسول الله ﷺ: «يقول الله عز وجل: أنا عند ظن عبدي بي، وأنا معه حذو ما يذكرني، فإن ذكرني في نفسه ذكرته في نفسي، وإن ذكرني في ملأ ذكرته في ملأ خير منهم، وإن تقرب إلي شبراً تقربت إليه ذراعاً، وإن تقرب إلي ذراعاً تقربت إليه باعاً، وإن أتاني يمشي أتيته هرولة»."
            ),
            IslamicBookSectionData(
                id = "muslim_3",
                title = "باب فضل الصلاة على النبي ﷺ",
                reference = "صحيح مسلم — حديث رقم 408",
                content = "عن عبد الله بن عمرو بن العاص رضي الله عنهما أنه سمع رسول الله ﷺ يقول: «من صلى عليّ صلاة صلى الله عليه بها عشراً».\n\nوعن أبي هريرة رضي الله عنه أن رسول الله ﷺ قال: «رغم أنف رجل ذُكرتُ عنده فلم يصلِّ عليَّ»."
            ),
            IslamicBookSectionData(
                id = "muslim_4",
                title = "باب بر المسلم وكف الأذى وإفشاء السلام",
                reference = "صحيح مسلم — حديث رقم 54",
                content = "عن أبي هريرة رضي الله عنه قال: قال رسول الله ﷺ: «لا تدخلون الجنة حتى تؤمنوا، ولا تؤمنوا حتى تحابوا، أولا أدلكم على شيء إذا فعلتموه تحاببتم؟ أفشوا السلام بينكم»."
            ),
            IslamicBookSectionData(
                id = "muslim_5",
                title = "باب فضل قراءة سورة البقرة وآل عمران",
                reference = "صحيح مسلم — حديث رقم 804",
                content = "عن أبي أمامة الباهلي رضي الله عنه قال: سمعت رسول الله ﷺ يقول: «اقرؤوا القرآن فإنه يأتي يوم القيامة شفيعاً لأصحابه، اقرؤوا الزهراوين البقرة وسورة آل عمران»."
            )
        )
    )
)

@Composable
fun IslamicBooksScreen() {
    val homePalette = LocalHomePalette.current
    val context = LocalContext.current
    val prefs = remember(context) {
        context.getSharedPreferences("rafiq_islamic_books_prefs", Context.MODE_PRIVATE)
    }

    var searchQuery by remember { mutableStateOf("") }
    var activeBook by remember { mutableStateOf<IslamicBookData?>(null) }
    var activeSectionIndex by remember { mutableIntStateOf(0) }
    var readerFontSize by remember { mutableIntStateOf(16) }
    var isSpeaking by remember { mutableStateOf(false) }
    var ttsError by remember { mutableStateOf<String?>(null) }

    val bookmarks = remember {
        mutableStateMapOf<String, String>().apply {
            islamicBooksCatalog.forEach { book ->
                val saved = prefs.getString("bookmark_${book.id}", null)
                if (saved != null) put(book.id, saved)
            }
        }
    }

    val tts = remember(context) {
        var engineRef: TextToSpeech? = null
        engineRef = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engineRef?.let {
                    AudioBoostController.configureTtsAudio(it)
                    val res = it.setLanguage(Locale("ar"))
                    if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                        ttsError = "حزمة النطق العربي غير مثبتة على الجهاز"
                    }
                    try {
                        val voices = it.voices
                        val maleVoice = voices?.firstOrNull { v ->
                            val locStr = v.locale?.language?.lowercase().orEmpty()
                            val nameStr = v.name?.lowercase().orEmpty()
                            locStr.startsWith("ar") && (
                                nameStr.contains("male") ||
                                    nameStr.contains("maged") ||
                                    nameStr.contains("tarik") ||
                                    nameStr.contains("hamed") ||
                                    nameStr.contains("fahd") ||
                                    nameStr.contains("naif") ||
                                    nameStr.contains("salim") ||
                                    nameStr.contains("mohamed") ||
                                    nameStr.contains("zayd") ||
                                    !nameStr.contains("female")
                                )
                        } ?: voices?.firstOrNull { v ->
                            v.locale?.language?.lowercase().orEmpty().startsWith("ar")
                        }
                        if (maleVoice != null) {
                            it.voice = maleVoice
                        }
                    } catch (_: Exception) {
                    }
                    it.setPitch(0.88f)
                }
            }
        }
        engineRef
    }

    DisposableEffect(tts) {
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) {
                isSpeaking = false
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                isSpeaking = false
            }
        })
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun speakSection(section: IslamicBookSectionData) {
        ttsError = null
        AudioBoostController.configureTtsAudio(tts)
        tts.setSpeechRate(1.0f)
        tts.setPitch(0.88f)
        val result = tts.speak(
            "${section.title}. ${section.content}",
            TextToSpeech.QUEUE_FLUSH,
            null,
            UUID.randomUUID().toString()
        )
        if (result == TextToSpeech.ERROR) {
            ttsError = "تعذر تشغيل القراءة الصوتية حالياً"
            isSpeaking = false
        } else {
            isSpeaking = true
        }
    }

    val selectedBook = activeBook
    if (selectedBook != null) {
        val safeIdx = activeSectionIndex.coerceIn(0, selectedBook.sections.lastIndex)
        val section = selectedBook.sections[safeIdx]
        val isBookmarked = bookmarks[selectedBook.id] == section.id

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, homePalette.goldBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    tts.stop()
                                    isSpeaking = false
                                    activeBook = null
                                }
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("كل الكتب")
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { readerFontSize = (readerFontSize - 1).coerceAtLeast(13) }
                                ) {
                                    Icon(Icons.Rounded.ZoomOut, contentDescription = "تصغير الخط")
                                }
                                IconButton(
                                    onClick = { readerFontSize = (readerFontSize + 1).coerceAtMost(26) }
                                ) {
                                    Icon(Icons.Rounded.ZoomIn, contentDescription = "تكبير الخط")
                                }
                                IconButton(
                                    onClick = {
                                        bookmarks[selectedBook.id] = section.id
                                        prefs.edit().putString("bookmark_${selectedBook.id}", section.id).apply()
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = "حفظ علامة القراءة",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Text(
                            text = selectedBook.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = selectedBook.author,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            selectedBook.sections.forEachIndexed { idx, item ->
                                FilterChip(
                                    selected = idx == safeIdx,
                                    onClick = {
                                        tts.stop()
                                        isSpeaking = false
                                        activeSectionIndex = idx
                                    },
                                    label = { Text(item.title, maxLines = 1, softWrap = false) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, homePalette.goldBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = section.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = section.reference,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "${safeIdx + 1} / ${selectedBook.sections.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        HorizontalDivider()

                        Text(
                            text = section.content,
                            fontSize = readerFontSize.sp,
                            lineHeight = (readerFontSize * 1.75f).sp
                        )

                        ttsError?.let { err ->
                            Text(
                                text = err,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (isSpeaking) {
                                        tts.stop()
                                        isSpeaking = false
                                    } else {
                                        speakSection(section)
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isSpeaking) "إيقاف القراءة" else "استماع للباب (صوت رجل)")
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OutlinedButton(
                                enabled = safeIdx > 0,
                                onClick = {
                                    tts.stop()
                                    isSpeaking = false
                                    activeSectionIndex = (safeIdx - 1).coerceAtLeast(0)
                                }
                            ) {
                                Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("الباب السابق")
                            }

                            OutlinedButton(
                                enabled = safeIdx < selectedBook.sections.lastIndex,
                                onClick = {
                                    tts.stop()
                                    isSpeaking = false
                                    activeSectionIndex = (safeIdx + 1).coerceAtMost(selectedBook.sections.lastIndex)
                                }
                            ) {
                                Text("الباب التالي")
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(Icons.Rounded.ChevronLeft, contentDescription = null)
                            }
                        }
                    }
                }
            }
        }
    } else {
        val q = searchQuery.trim()
        val filtered = remember(q) {
            if (q.isEmpty()) islamicBooksCatalog
            else islamicBooksCatalog.filter { b ->
                b.title.contains(q) ||
                    b.author.contains(q) ||
                    b.category.contains(q) ||
                    b.sections.any { s -> s.title.contains(q) || s.content.contains(q) }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "المكتبة الإسلامية المقروءة والمسموعة",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "صحيح البخاري، صحيح مسلم، رياض الصالحين، الأربعون النووية، الشمائل المحمدية، الأدب المفرد، وفقه العبادات",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("ابحث في صحيح البخاري ومسلم وبقية الكتب...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    shape = RoundedCornerShape(14.dp)
                )
            }

            items(filtered, key = { it.id }) { book ->
                val savedSecId = bookmarks[book.id]
                val savedIdx = if (savedSecId != null) book.sections.indexOfFirst { it.id == savedSecId } else -1

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, homePalette.goldBorder, RoundedCornerShape(16.dp))
                        .clickable {
                            activeBook = book
                            activeSectionIndex = if (savedIdx >= 0) savedIdx else 0
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column {
                                    Text(
                                        text = book.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = book.author,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                            ) {
                                Text(
                                    text = book.category,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = book.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${book.sections.size} أبواب مقروءة ومسموعة",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (savedIdx >= 0) "متابعة القراءة" else "فتح الكتاب",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
