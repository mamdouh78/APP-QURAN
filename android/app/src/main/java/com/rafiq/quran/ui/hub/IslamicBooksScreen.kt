package com.rafiq.quran.ui.hub

import android.content.Context
import android.media.AudioManager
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
                content = "قال الله تعالى: ﴿وَتُوبُوا إِلَى اللَّهِ جَمِيعًا أَيُّهَ الْمُؤْمِنُونَ لَعَلَّكُمْ تُفْلِحُونَ﴾.\n\nعن أبي هريرة رضي الله عنه قال: سمعت رسول الله ﷺ يقول: «والله إني لأستغفر الله وأتوب إليه في اليوم أكثر من سبعين مرة».\n\nوعن أبي موسى الأشعري رضي الله عنه عن النبي ﷺ قال: «إن الله تعالى يبسط يده بالليل ليتوب مسيء النهار، ويبسط يده بالنهار ليتوب مسيء الليل، حتى تطلع الشمس من مغربها».\n\nشروط التوبة النصوح: الإقلاع عن الذنب، والندم على فعله، والعزم الصادق على عدم العودة إليه، ورد الحقوق إلى أصحابها إن تعلقت بحقوق العباد."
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
                content = "قال الله تعالى: ﴿وَلَذِكْرُ اللَّهِ أَكْبَرُ﴾ وقال سبحانه: ﴿فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ﴾.\n\nعن أبي هريرة رضي الله عنه قال: قال رسول الله ﷺ: «كلمتان خفيفتان على اللسان، ثقيلتان في الميزان، حبيبتان إلى الرحمن: سبحان الله وبحمده، سبحان الله العظيم».\n\nوعن أبي موسى الأشعري رضي الله عنه عن النبي ﷺ قال: «مثل الذي يذكر ربه والذي لا يذكر ربه مثل الحي والميت»."
            ),
            IslamicBookSectionData(
                id = "riyad_6",
                title = "باب الصدق ومجانبة الكذب",
                reference = "متفق عليه (رواه البخاري ومسلم)",
                content = "قال الله تعالى: ﴿يَا أَيُّهَا الَّذِينَ آمَنُوا اتَّقُوا اللَّهَ وَكُونُوا مَعَ الصَّادِقِينَ﴾.\n\nعن عبد الله بن مسعود رضي الله عنه عن النبي ﷺ قال: «إن الصدق يهدي إلى البر، وإن البر يهدي إلى الجنة، وإن الرجل ليصدق حتى يُكتب عند الله صديقاً، وإن الكذب يهدي إلى الفجور، وإن الفجور يهدي إلى النار، وإن الرجل ليكذب حتى يُكتب عند الله كذاباً»."
            ),
            IslamicBookSectionData(
                id = "riyad_7",
                title = "باب التواضع وخفض الجناح للمؤمنين",
                reference = "رواه مسلم",
                content = "قال الله تعالى: ﴿وَاخْفِضْ جَنَاحَكَ لِمَنِ اتَّبَعَكَ مِنَ الْمُؤْمِنِينَ﴾.\n\nعن عياض بن حمار رضي الله عنه قال: قال رسول الله ﷺ: «إن الله أوحى إلي أن تواضعوا حتى لا يفخر أحد على أحد ولا يبغي أحد على أحد».\n\nوعن أبي هريرة رضي الله عنه أن رسول الله ﷺ قال: «ما نقصت صدقة من مال، وما زاد الله عبداً بعفو إلا عزاً، وما تواضع أحد لله إلا رفعه الله»."
            ),
            IslamicBookSectionData(
                id = "riyad_8",
                title = "باب الكرم والجود والإنفاق في الخير",
                reference = "متفق عليه",
                content = "قال الله تعالى: ﴿وَمَا أَنفَقْتُم مِّن شَيْءٍ فَهُوَ يُخْلِفُهُ وَهُوَ خَيْرُ الرَّازِقِينَ﴾.\n\nعن أبي هريرة رضي الله عنه أن النبي ﷺ قال: «ما من يوم يصبح العباد فيه إلا ملكان ينزلان، فيقول أحدهما: اللهم أعطِ منفقاً خلفاً، ويقول الآخر: اللهم أعطِ ممسكاً تلفاً»."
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
                content = "عن عمر بن الخطاب رضي الله عنه قال: سمعت رسول الله ﷺ يقول: «إنما الأعمال بالنيات، وإنما لكل امرئ ما نوى، فمن كانت هجرته إلى الله ورسوله فهجرته إلى الله ورسوله، ومن كانت هجرته لدنيا يصيبها أو امرأة ينكحها فهجرته إلى ما هاجر إليه».\n\nأصل عظيم يبين أن صلاح العمل وقبوله يدور على صحة القصد والنية الخالصة لله."
            ),
            IslamicBookSectionData(
                id = "arbaun_2",
                title = "الحديث الثاني: مراتب الدين (جبريل)",
                reference = "رواه مسلم",
                content = "جاء جبريل عليه السلام في صورة رجل شديد بياض الثياب شديد سواد الشعر فسأل النبي ﷺ عن الإسلام فأخبره بالأركان الخمسة، وسأله عن الإيمان فقال: «أن تؤمن بالله وملائكته وكتبه ورسله واليوم الآخر وتؤمن بالقدر خيره وشره»، وسأله عن الإحسان فقال: «أن تعبد الله كأنك تراه، فإن لم تكن تراه فإنه يراك»."
            ),
            IslamicBookSectionData(
                id = "arbaun_3",
                title = "الحديث الثالث: أركان الإسلام العظام",
                reference = "متفق عليه",
                content = "عن عبد الله بن عمر رضي الله عنهما قال: سمعت رسول الله ﷺ يقول: «بني الإسلام على خمس: شهادة أن لا إله إلا الله وأن محمداً رسول الله، وإقام الصلاة، وإيتاء الزكاة، وحج البيت، وصوم رمضان».\n\nوهذه الخمس هي الدعائم الكبرى التي يقوم عليها بناء دين المسلم."
            ),
            IslamicBookSectionData(
                id = "arbaun_4",
                title = "الحديث السادس: الحلال بيّن والحرام بيّن",
                reference = "متفق عليه",
                content = "عن النعمان بن بشير رضي الله عنهما قال: سمعت رسول الله ﷺ يقول: «إن الحلال بيّن وإن الحرام بيّن، وبينهما أمور مشتبهات لا يعلمهن كثير من الناس، فمن اتقى الشبهات فقد استبرأ لدينه وعرضه... ألا وإن في الجسد مضغة إذا صلحت صلح الجسد كله وإذا فسدت فسد الجسد كله ألا وهي القلب»."
            ),
            IslamicBookSectionData(
                id = "arbaun_5",
                title = "الحديث السابع: الدين النصيحة",
                reference = "رواه مسلم",
                content = "عن أبي رقية تميم بن أوس الداري رضي الله عنه أن النبي ﷺ قال: «الدين النصيحة». قلنا: لمن؟ قال: «لله ولكتابه ولرسوله ولأئمة المسلمين وعامتهم».\n\nفالنصيحة هي إرادة الخير للغير بالصدق والأدب والرفق، وهي قوام صلاح الفرد والمجتمع."
            ),
            IslamicBookSectionData(
                id = "arbaun_6",
                title = "الحديث الثاني عشر: ترك ما لا يعني المرء",
                reference = "رواه الترمذي وحسنه النووي",
                content = "عن أبي هريرة رضي الله عنه قال: قال رسول الله ﷺ: «من حسن إسلام المرء تركه ما لا يعنيه».\n\nإرشاد نبوي بليغ إلى حفظ الوقت واللسان والانشغال بما ينفع في الدين والدنيا والبعد عن الفضول."
            ),
            IslamicBookSectionData(
                id = "arbaun_7",
                title = "الحديث الخامس عشر: حفظ اللسان وإكرام الجار",
                reference = "متفق عليه",
                content = "عن أبي هريرة رضي الله عنه أن رسول الله ﷺ قال: «من كان يؤمن بالله واليوم الآخر فليقل خيراً أو ليصمت، ومن كان يؤمن بالله واليوم الآخر فليكرم جاره، ومن كان يؤمن بالله واليوم الآخر فليكرم ضيفه»."
            ),
            IslamicBookSectionData(
                id = "arbaun_8",
                title = "الحديث الثامن عشر: حسن الخلق ومراقبة الله",
                reference = "رواه الترمذي",
                content = "عن أبي ذر جندب بن جنادة ومعاذ بن جبل رضي الله عنهما عن رسول الله ﷺ قال: «اتق الله حيثما كنت، وأتبع السيئة الحسنة تمحها، وخالق الناس بخلق حسن».\n\nتجمع هذه الوصية النبوية حق الله بالتقوى في السر والعلن، وعلاج التقصير بالتوبة والحسنات، وحق الناس بالمعاملة الكريمة."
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
                content = "سُئلت أم المؤمنين عائشة رضي الله عنها عن خُلق رسول الله ﷺ فقالت: «كان خُلقه القرآن».\n\nوعن أنس بن مالك رضي الله عنه قال: «خدمت رسول الله ﷺ عشر سنين، والله ما قال لي: أفٍّ قط، ولا قال لي لشيء: لمَ فعلت كذا؟ وهلا فعلت كذا؟».\n\nوكان ﷺ أرحم الناس بالصغير والكبير، يبدأ من لقيه بالسلام، ولا ينتقم لنفسه إلا أن تُنتهك حرمة الله."
            ),
            IslamicBookSectionData(
                id = "shamail_2",
                title = "باب ما جاء في تواضع النبي ﷺ",
                reference = "صحيح البخاري",
                content = "كان رسول الله ﷺ أشد الناس تواضعاً مع علو قدره ومكانته؛ يجلس حيث انتهى به المجلس، ويجيب دعوة المملوك والفقير، ويعود المريض في أقصى المدينة، ويكون في مهنة أهله يخصف نعله ويرقع ثوبه، فإذا حضرت الصلاة قام إليها كأنه لا يعرف أحداً من تعظيم الله تعالى."
            ),
            IslamicBookSectionData(
                id = "shamail_3",
                title = "باب عبادته ﷺ وشكره",
                reference = "متفق عليه",
                content = "كان النبي ﷺ يقوم من الليل حتى تتفطر قدماه الشريفتان، فقالت له عائشة رضي الله عنها: لم تصنع هذا يا رسول الله وقد غُفر لك ما تقدم من ذنبك وما تأخر؟ فقال ﷺ: «أفلا أكون عبداً شكوراً!».\n\nفقد جمع ﷺ بين كمال العبودية والخشوع وبين الرفق بأمته وعدم المشقة عليها."
            ),
            IslamicBookSectionData(
                id = "shamail_4",
                title = "باب جوده ﷺ وكرمه لا يرد سائلاً",
                reference = "متفق عليه",
                content = "عن عبد الله بن عباس رضي الله عنهما قال: «كان رسول الله ﷺ أجود الناس، وكان أجود ما يكون في رمضان حين يلقاه جبريل، وكان يلقاه في كل ليلة من رمضان فيدارسه القرآن، فلرسول الله ﷺ أجود بالخير من الريح المرسلة».\n\nوعن جابر بن عبد الله رضي الله عنهما قال: «ما سُئل رسول الله ﷺ شيئاً قط فقال: لا»."
            ),
            IslamicBookSectionData(
                id = "shamail_5",
                title = "باب كلامه ﷺ وسمته وتبسمه",
                reference = "صحيح البخاري والشمائل للترمذي",
                content = "قالت أم المؤمنين عائشة رضي الله عنها: «ما كان رسول الله ﷺ يسرد كسردكم هذا، ولكنه كان يتكلم بكلام بيّن فصل يحفظه من جلس إليه».\n\nوعن جرير بن عبد الله رضي الله عنه قال: «ما حجبني رسول الله ﷺ منذ أسلمت، ولا رآني إلا تبسم في وجهي»."
            ),
            IslamicBookSectionData(
                id = "shamail_6",
                title = "باب رحمته ﷺ بالصغار والضعفاء",
                reference = "متفق عليه",
                content = "كان رسول الله ﷺ يسمع بكاء الصبي وهو في الصلاة فيتجوز في صلاته رحمةً بأمه ألا يشق عليها، وكان يحمل الحسن والحسين ويمسح على رؤوس الصبيان ويدعو لهم بالبركة، وقال ﷺ: «الراحمون يرحمهم الرحمن، ارحموا من في الأرض يرحمكم من في السماء»."
            ),
            IslamicBookSectionData(
                id = "shamail_7",
                title = "باب حلمه ﷺ وعفوه عند المقدرة",
                reference = "متفق عليه",
                content = "عن أنس بن مالك رضي الله عنه قال: كنت أمشي مع رسول الله ﷺ وعليه برد نجراني غليظ الحاشية، فأدركه أعرابي فجبذه بردائه جبذة شديدة ثم قال: يا محمد مر لي من مال الله الذي عندك، فالتفت إليه رسول الله ﷺ وضحك، ثم أمر له بعطاء.\n\nفقد كان ﷺ يقابل الجهل بالحلم والإساءة بالإحسان والصفح الجميل."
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
                content = "عن عائشة رضي الله عنها عن النبي ﷺ قال: «ما زال جبريل يوصيني بالجار حتى ظننت أنه سيورثه».\n\nوعن أبي شريح رضي الله عنه أن النبي ﷺ قال: «والله لا يؤمن، والله لا يؤمن، والله لا يؤمن»، قيل: من يا رسول الله؟ قال: «الذي لا يأمن جاره بوائقه».\n\nفالإحسان إلى الجار وكف الأذى عنه علامة صادقة على كمال الإيمان."
            ),
            IslamicBookSectionData(
                id = "adab_2",
                title = "باب الرفق واللين في القول والعمل",
                reference = "الأدب المفرد — البخاري",
                content = "عن عائشة رضي الله عنها أن رسول الله ﷺ قال: «إن الله رفيق يحب الرفق في الأمر كله»، وفي رواية مسلم: «إن الرفق لا يكون في شيء إلا زانه، ولا يُنزع من شيء إلا شانه».\n\nالرفق مفتاح القلوب وسبب للبركة والقبول في الأسرة والدعوة والعمل."
            ),
            IslamicBookSectionData(
                id = "adab_3",
                title = "باب فضل صلة الرحم وما ينهى عن قطيعتها",
                reference = "الأدب المفرد — البخاري",
                content = "عن عبد الله بن عمرو رضي الله عنهما عن النبي ﷺ قال: «ليس الواصل بالمكافئ، ولكن الواصل الذي إذا قُطعت رحمه وصلها».\n\nوعن جبير بن مطعم رضي الله عنه قال: سمعت رسول الله ﷺ يقول: «لا يدخل الجنة قاطع رحم»."
            ),
            IslamicBookSectionData(
                id = "adab_4",
                title = "باب حق الضيف وبشاشة الوجه",
                reference = "الأدب المفرد — البخاري",
                content = "عن أبي ذر رضي الله عنه قال: قال لي النبي ﷺ: «لا تحقرن من المعروف شيئاً، ولو أن تلقى أخاك بوجه طلق».\n\nفالتبسم في وجوه الناس وحسن استقبال الضيف وإكرامه من أجلّ سنن الإسلام وأسباب المودة."
            ),
            IslamicBookSectionData(
                id = "adab_5",
                title = "باب ستر المسلم وإصلاح ذات البين",
                reference = "الأدب المفرد — البخاري",
                content = "عن أبي هريرة رضي الله عنه عن النبي ﷺ قال: «لا يستر عبد عبداً في الدنيا إلا ستره الله يوم القيامة».\n\nوعن أم كلثوم بنت عقبة رضي الله عنها أنها سمعت رسول الله ﷺ يقول: «ليس الكذاب الذي يصلح بين الناس فينمي خيراً أو يقول خيراً»."
            ),
            IslamicBookSectionData(
                id = "adab_6",
                title = "باب النهي عن التباغض والحسد",
                reference = "الأدب المفرد — البخاري",
                content = "عن أنس بن مالك رضي الله عنه أن رسول الله ﷺ قال: «لا تباغضوا، ولا تحاسدوا، ولا تدابروا، وكونوا عباد الله إخواناً، ولا يحل لمسلم أن يهجر أخاه فوق ثلاث ليال»."
            ),
            IslamicBookSectionData(
                id = "adab_7",
                title = "باب شكر الناس والدعاء للمحسن",
                reference = "الأدب المفرد — البخاري",
                content = "عن أبي هريرة رضي الله عنه عن النبي ﷺ قال: «لا يشكر الله من لا يشكر الناس».\n\nوقال ﷺ: «من صنع إليكم معروفاً فكافئوه، فإن لم تجدوا ما تكافئونه فادعوا له حتى تروا أنكم قد كافأتموه»."
            )
        )
    ),
    IslamicBookData(
        id = "hisn_al_muslim",
        title = "حصن المسلم (مختصر)",
        author = "أذكار الكتاب والسنة — على منهج أهل السنة",
        category = "الأذكار والأدعية",
        summary = "خلاصة الأذكار النبوية الصحيحة للصباح والمساء والنوم وتفريج الكروب.",
        sections = listOf(
            IslamicBookSectionData(
                id = "hisn_1",
                title = "سيد الاستغفار وأذكار الصباح والمساء",
                reference = "صحيح البخاري",
                content = "قال النبي ﷺ: «سيد الاستغفار أن يقول العبد: اللهم أنت ربي لا إله إلا أنت، خلقتني وأنا عبدك، وأنا على عهدك ووعدك ما استطعت، أعوذ بك من شر ما صنعت، أبوء لك بنعمتك علي، وأبوء بذنبي فاغفر لي فإنه لا يغفر الذنوب إلا أنت».\n\nمن قالها من النهار موقناً بها فمات من يومه قبل أن يمسي فهو من أهل الجنة، ومن قالها من الليل وهو موقن بها فمات قبل أن يصبح فهو من أهل الجنة."
            ),
            IslamicBookSectionData(
                id = "hisn_2",
                title = "دعاء الكرب وتفريج الهم",
                reference = "متفق عليه وأحمد",
                content = "كان النبي ﷺ يقول عند الكرب: «لا إله إلا الله العظيم الحليم، لا إله إلا الله رب العرش العظيم، لا إله إلا الله رب السماوات ورب الأرض ورب العرش الكريم».\n\nوقال ﷺ: «ما أصاب أحداً قط هم ولا حزن فقال: اللهم إني عبدك وابن عبدك وابن أمتك ناصيتي بيدك ماضٍ فيَّ حكمك عدل فيَّ قضاؤك... إلا أذهب الله همه وحزنه وأبدله مكانه فرجاً»."
            ),
            IslamicBookSectionData(
                id = "hisn_3",
                title = "أذكار النوم والاستيقاظ",
                reference = "متفق عليه",
                content = "كان النبي ﷺ إذا أوى إلى فراشه كل ليلة جمع كفيه ثم نفث فيهما فقرأ فيهما: قل هو الله أحد، وقل أعوذ برب الفلق، وقل أعوذ برب الناس، ثم مسح بهما ما استطاع من جسده ثلاث مرات، وقرأ آية الكرسي.\n\nوكان يقول: «باسمك ربي وضعت جنبي وبك أرفعه»، وإذا استيقظ قال: «الحمد لله الذي أحيانا بعد ما أماتنا وإليه النشور»."
            ),
            IslamicBookSectionData(
                id = "hisn_4",
                title = "أذكار المسجد والأذان",
                reference = "صحيح مسلم والبخاري",
                content = "إذا دخل المسلم المسجد قال: «اللهم افتح لي أبواب رحمتك»، وإذا خرج قال: «اللهم إني أسألك من فضلك».\n\nوإذا سمع المؤذن قال مثل ما يقول، ثم صلى على النبي ﷺ وقال: «اللهم رب هذه الدعوة التامة والصلاة القائمة، آتِ محمداً الوسيلة والفضيلة، وابعثه مقاماً محموداً الذي وعدته»."
            ),
            IslamicBookSectionData(
                id = "hisn_5",
                title = "أذكار الخروج من المنزل والدخول إليه",
                reference = "سنن أبي داود والترمذي",
                content = "عن أنس بن مالك رضي الله عنه أن النبي ﷺ قال: «إذا خرج الرجل من بيته فقال: بسم الله، توكلت على الله، لا حول ولا قوة إلا بالله، يقال له حينئذ: هُديت وكُفيت ووُقيت، وتنحى عنه الشيطان».\n\nوعند دخول البيت يذكر الله ويسلّم على أهله لتحل البركة."
            ),
            IslamicBookSectionData(
                id = "hisn_6",
                title = "دعاء الاستخارة والتوفيق في الأمور",
                reference = "صحيح البخاري",
                content = "كان رسول الله ﷺ يعلم أصحابه الاستخارة في الأمور كلها كما يعلمهم السورة من القرآن: «اللهم إني أستخيرك بعلمك وأستقدرك بقدرتك وأسألك من فضلك العظيم، فإنك تقدر ولا أقدر وتعلم ولا أعلم وأنت علام الغيوب، اللهم إن كنت تعلم أن هذا الأمر خير لي في ديني ومعاشي وعاقبة أمري فاقدره لي ويسره لي ثم بارك لي فيه، وإن كنت تعلم أنه شر لي فاصرفه عني واصرفني عنه واقدر لي الخير حيث كان ثم أرضني به»."
            ),
            IslamicBookSectionData(
                id = "hisn_7",
                title = "الرقية الشرعية وتحصين النفس والأهل",
                reference = "متفق عليه",
                content = "الرقية الشرعية الثابتة في السنة تكون بقراءة الفاتحة وآية الكرسي وخواتيم سورة البقرة والإخلاص والمعوذتين مع التدبر واليقين بأن الشفاء بيد الله وحده.\n\nومن أدعية التحصين النبوية: «أعوذ بكلمات الله التامات من شر ما خلق»، و«أعيذكما بكلمات الله التامة من كل شيطان وهامة ومن كل عين لامة»."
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
                content = "فرائض الوضوء المذكورة في آية المائدة ﴿يَا أَيُّهَا الَّذِينَ آمَنُوا إِذَا قُمْتُمْ إِلَى الصَّلَاةِ...﴾ هي: غسل الوجه، وغسل اليدين إلى المرفقين، ومسح الرأس، وغسل الرجلين إلى الكعبين، مع النية والترتيب والموالاة.\n\nومن سننه المؤكدة: التسمية في أوله، والسواك، وغسل الكفين ثلاثاً، والمضمضة والاستنشاق، وتخليل الأصابع، والدعاء بعد الفراغ: «أشهد أن لا إله إلا الله وحده لا شريك له وأشهد أن محمداً عبده ورسوله، اللهم اجعلني من التوابين واجعلني من المتطهرين»."
            ),
            IslamicBookSectionData(
                id = "fiqh_2",
                title = "الخشوع وأركان الصلاة",
                reference = "حديث المسيء صلاته — متفق عليه",
                content = "الطُمأنينة ركن أساسي من أركان الصلاة لا تصح بدونه، كما علّم النبي ﷺ الرجل المسيء صلاته أن يعتدل في قيامه وركوعه وسجوده حتى يطمئن كل عضو.\n\nومن أعظم أسباب الخشوع: استحضار عظمة الله في تكبيرة الإحرام، وتدبر الفاتحة وآيات القرآن، والنظر إلى موضع السجود، والإقبال على الصلاة كأنها صلاة مودّع."
            ),
            IslamicBookSectionData(
                id = "fiqh_3",
                title = "أحكام صلاة الجماعة والجمعة",
                reference = "متفق عليه",
                content = "صلاة الجماعة تفضل صلاة الفذ بسبع وعشرين درجة، وتُسن تسوية الصفوف والتبكير إلى المسجد بسكينة ووقار.\n\nوفي يوم الجمعة يستحب الغسل والتطيب ولبس أحسن الثياب والتبكير لسماع الخطبة، والإكثار من الصلاة على النبي ﷺ وتحري ساعة الإجابة."
            ),
            IslamicBookSectionData(
                id = "fiqh_4",
                title = "أحكام المسح على الخفين والتيمم",
                reference = "السنة الصحيحة وآية النساء",
                content = "من تيسير الشريعة الإسلامية إباحة المسح على الخفين أو الجوربين السميكين إذا لبسهما المسلم على طهارة كاملة، ويمسح المقيم يوماً وليلة والمسافر ثلاثة أيام بلياليها.\n\nويُشرع التيمم بالتراب الطهور عند فقد الماء أو العجز عن استعماله لمرض ونحوه بضربة واحدة للوجه والكفين."
            ),
            IslamicBookSectionData(
                id = "fiqh_5",
                title = "أحكام الزكاة ومصارفها الثمانية",
                reference = "سورة التوبة آية 60",
                content = "الزكاة ركن من أركان الإسلام وطُهرة للمال والنفوس، وتجب في المال إذا بلغ النصاب وحال عليه الحول الهجري بمقدار ربع العشر (2.5%).\n\nومصارفها الثمانية محددة في القرآن: الفقراء، والمساكين، والعاملون عليها، والمؤلفة قلوبهم، وفي الرقاب، والغارمون، وفي سبيل الله، وابن السبيل."
            ),
            IslamicBookSectionData(
                id = "fiqh_6",
                title = "أحكام الصيام والاعتكاف",
                reference = "سورة البقرة ومتفق عليه",
                content = "يقوم الصيام على ركنين: النية من الليل في صوم الفريضة، والإمساك عن المفطرات من طلوع الفجر الصادق إلى غروب الشمس.\n\nويستحب السحور وتأخيره وتعجيل الفطر على رطب أو تمر أو ماء، ويجتهد المسلم في العشر الأواخر من رمضان تحرياً لليلة القدر."
            ),
            IslamicBookSectionData(
                id = "fiqh_7",
                title = "نبذة ميسرة في أركان الحج والعمرة",
                reference = "السنة الصحيحة — حجة الوداع",
                content = "أركان الحج أربعة: الإحرام بالنية من الميقات، والوقوف بعرفة ولو لحظة بعد الزوال، وطواف الإفاضة بالبيت الحرام، والسعي بين الصفا والمروة.\n\nأما العمرة فأركانها: الإحرام، والطواف بالبيت سبعة أشواط، والسعي بين الصفا والمروة، ثم الحلق أو التقصير."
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
                title = "باب حلاوة الإيمان",
                reference = "صحيح البخاري — حديث رقم 16",
                content = "عن أنس بن مالك رضي الله عنه عن النبي ﷺ قال: «ثلاث من كن فيه وجد حلاوة الإيمان: أن يكون الله ورسوله أحب إليه مما سواهما، وأن يحب المرء لا يحبه إلا لله، وأن يكره أن يعود في الكفر كما يكره أن يُقذف في النار»."
            ),
            IslamicBookSectionData(
                id = "bukhari_4",
                title = "باب علامات المنافق والتحذير منها",
                reference = "صحيح البخاري — حديث رقم 33",
                content = "عن أبي هريرة رضي الله عنه عن النبي ﷺ قال: «آية المنافق ثلاث: إذا حدّث كذب، وإذا وعد أخلف، وإذا اؤتمن خان».\n\nتحذير نبوي عظيم للمسلم أن يلتزم الصدق والوفاء بالعهود وأداء الأمانات في تعاملاته كلها."
            ),
            IslamicBookSectionData(
                id = "bukhari_5",
                title = "باب فضل صيام رمضان واحتسابه",
                reference = "صحيح البخاري — حديث رقم 38",
                content = "عن أبي هريرة رضي الله عنه عن النبي ﷺ قال: «من صام رمضان إيماناً واحتساباً غُفر له ما تقدم من ذنبه».\n\nمعنى إيماناً: تصديقاً بفرضيتها واعترافاً بفضلها، واحتساباً: طلباً للأجر والثواب وحده من الله سبحانه."
            ),
            IslamicBookSectionData(
                id = "bukhari_6",
                title = "باب التماس الرزق الحلال والعمل باليد",
                reference = "صحيح البخاري — حديث رقم 2072",
                content = "عن المقدام بن معدي كرب رضي الله عنه عن رسول الله ﷺ قال: «ما أكل أحد طعاماً قط خيراً من أن يأكل من عمل يده، وإن نبي الله داود عليه السلام كان يأكل من عمل يده»."
            ),
            IslamicBookSectionData(
                id = "bukhari_7",
                title = "باب حفظ اللسان والعفة",
                reference = "صحيح البخاري — حديث رقم 6474",
                content = "عن سهل بن سعد رضي الله عنه عن رسول الله ﷺ قال: «من يضمن لي ما بين لحييه وما بين رجليه أضمن له الجنة».\n\nوفيه تنبيه بليغ على أن صيانة اللسان عن الكذب والغيبة والبهتان طريق موصل إلى الجنة."
            ),
            IslamicBookSectionData(
                id = "bukhari_8",
                title = "باب رحمة الأولاد والعيال",
                reference = "صحيح البخاري — حديث رقم 5997",
                content = "عن أبي هريرة رضي الله عنه قال: قبّل رسول الله ﷺ الحسن بن علي وعنده الأقرع بن حابس جالساً، فقال الأقرع: إن لي عشرة من الولد ما قبلت منهم أحداً، فنظر إليه رسول الله ﷺ ثم قال: «من لا يَرحم لا يُرحم»."
            ),
            IslamicBookSectionData(
                id = "bukhari_9",
                title = "باب استجابة الدعاء ما لم يعجل العبد",
                reference = "صحيح البخاري — حديث رقم 6340",
                content = "عن أبي هريرة رضي الله عنه أن رسول الله ﷺ قال: «يُستجاب لأحدكم ما لم يعجل، يقول: دعوت فلم يُستجب لي».\n\nفالمؤمن يدعو ربه بيقين وحسن ظن وصبر، والله يدخر له الخير أو يصرف عنه السوء."
            ),
            IslamicBookSectionData(
                id = "bukhari_10",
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
                title = "باب بر المسلم وكف الأذى وإفشاء السلام",
                reference = "صحيح مسلم — حديث رقم 54",
                content = "عن أبي هريرة رضي الله عنه قال: قال رسول الله ﷺ: «لا تدخلون الجنة حتى تؤمنوا، ولا تؤمنوا حتى تحابوا، أولا أدلكم على شيء إذا فعلتموه تحاببتم؟ أفشوا السلام بينكم»."
            ),
            IslamicBookSectionData(
                id = "muslim_3",
                title = "باب فضل الطهور والحمد والصلاة والصدقة",
                reference = "صحيح مسلم — حديث رقم 223",
                content = "عن أبي مالك الأشعري رضي الله عنه قال: قال رسول الله ﷺ: «الطهور شطر الإيمان، والحمد لله تملأ الميزان، وسبحان الله والحمد لله تملآن ما بين السماوات والأرض، والصلاة نور، والصدقة برهان، والصبر ضياء، والقرآن حجة لك أو عليك»."
            ),
            IslamicBookSectionData(
                id = "muslim_4",
                title = "باب فضل الصلاة على النبي ﷺ",
                reference = "صحيح مسلم — حديث رقم 408",
                content = "عن عبد الله بن عمرو بن العاص رضي الله عنهما أنه سمع رسول الله ﷺ يقول: «من صلّى عليّ صلاة صلّى الله عليه بها عشراً».\n\nوعن أبي هريرة رضي الله عنه أن رسول الله ﷺ قال: «رغم أنف رجل ذُكرتُ عنده فلم يصلِّ عليَّ»."
            ),
            IslamicBookSectionData(
                id = "muslim_5",
                title = "باب فضل قراءة سورة البقرة وآل عمران",
                reference = "صحيح مسلم — حديث رقم 804",
                content = "عن أبي أمامة الباهلي رضي الله عنه قال: سمعت رسول الله ﷺ يقول: «اقرؤوا القرآن فإنه يأتي يوم القيامة شفيعاً لأصحابه، اقرؤوا الزهراوين البقرة وسورة آل عمران»."
            ),
            IslamicBookSectionData(
                id = "muslim_6",
                title = "باب تفريج الكرب وطلب العلم وقضاء الحوائج",
                reference = "صحيح مسلم — حديث رقم 2699",
                content = "عن أبي هريرة رضي الله عنه قال: قال رسول الله ﷺ: «من نفّس عن مؤمن كربة من كرب الدنيا نفّس الله عنه كربة من كرب يوم القيامة، ومن يسّر على معسر يسّر الله عليه في الدنيا والآخرة، ومن ستر مسلماً ستره الله في الدنيا والآخرة، والله في عون العبد ما كان العبد في عون أخيه، ومن سلك طريقاً يلتمس فيه علماً سهّل الله له به طريقاً إلى الجنة»."
            ),
            IslamicBookSectionData(
                id = "muslim_7",
                title = "باب فضل المحبة في الله وعظم ثوابها",
                reference = "صحيح مسلم — حديث رقم 2566",
                content = "عن أبي هريرة رضي الله عنه قال: قال رسول الله ﷺ: «إن الله يقول يوم القيامة: أين المتحابون بجلالي؟ اليوم أظلهم في ظلي يوم لا ظل إلا ظلي»."
            ),
            IslamicBookSectionData(
                id = "muslim_8",
                title = "باب القناعة والنظر إلى من هو أسفل في الدنيا",
                reference = "صحيح مسلم — حديث رقم 2963",
                content = "عن أبي هريرة رضي الله عنه قال: قال رسول الله ﷺ: «انظروا إلى من أسفل منكم، ولا تنظروا إلى من هو فوقكم، فهو أجدر ألا تزدروا نعمة الله عليكم»."
            ),
            IslamicBookSectionData(
                id = "muslim_9",
                title = "باب فرح الله بتوبة عبده المؤمن",
                reference = "صحيح مسلم — حديث رقم 2747",
                content = "عن أنس بن مالك رضي الله عنه قال: قال رسول الله ﷺ: «لله أشد فرحاً بتوبة عبده حين يتوب إليه من أحدكم كان على راحلته بأرض فلاة، فانفلتت منه وعليها طعامه وشرابه... حتى وجدها»."
            ),
            IslamicBookSectionData(
                id = "muslim_10",
                title = "باب فضل الذكر والدعاء والتقرب إلى الله",
                reference = "صحيح مسلم — حديث رقم 2675",
                content = "عن أبي هريرة رضي الله عنه قال: قال رسول الله ﷺ: «يقول الله عز وجل: أنا عند ظن عبدي بي، وأنا معه حذو ما يذكرني، فإن ذكرني في نفسه ذكرته في نفسي، وإن ذكرني في ملأ ذكرته في ملأ خير منهم، وإن تقرب إلي شبراً تقربت إليه ذراعاً، وإن تقرب إلي ذراعاً تقربت إليه باعاً، وإن أتاني يمشي أتيته هرولة»."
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
                    val (supported, errMsg) = AudioBoostController.configureArabicMaleTts(it)
                    if (!supported) {
                        ttsError = errMsg
                    }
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
        AudioBoostController.ensureAudibleStreamFloor(context, AudioManager.STREAM_MUSIC, 0.90f)
        AudioBoostController.configureArabicMaleTts(tts)
        tts.setSpeechRate(0.96f)
        val speechText = AudioBoostController.prepareArabicSpeechText("${section.title}. ${section.content}")
        val result = tts.speak(
            speechText,
            TextToSpeech.QUEUE_FLUSH,
            AudioBoostController.createTtsFullVolumeParams(),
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
                                Text(if (isSpeaking) "إيقاف القراءة" else "استماع للباب")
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
