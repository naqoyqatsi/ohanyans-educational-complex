package io.github.naqoyqatsi.ohanyan.parent.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import io.github.naqoyqatsi.ohanyan.parent.data.settings.Language
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/** All UI copy, one implementation per language. */
interface Strings {
    val school: String
    val addChild: String
    val noChildrenTitle: String
    val noChildrenBody: String

    val newChild: String
    val newChildHint: String
    val fullName: String
    val userName: String
    val password: String
    val showPassword: String
    val hidePassword: String
    val add: String
    val editChild: String
    val save: String

    val back: String
    val more: String
    val schedule: String
    val homework: String
    val absences: String
    val journal: String
    val edit: String
    val remove: String
    val removeTitle: String
    fun removeBody(name: String): String
    val cancel: String
    val choose: String

    val today: String
    val pickDate: String
    val prevWeek: String
    val nextWeek: String
    val freePeriod: String
    val noLessons: String
    val emptySchedule: String
    val noHomework: String
    val share: String
    val shareTitle: String
    val shareSchedule: String

    val noAbsences: String
    val absencesTotal: String
    /** A short semester filter title; the portal sends long Armenian ones. */
    fun semester(title: String): String = title

    val noJournal: String
    /** The legend under the journal: what the absence mark means. */
    val absentMark: String
    /** A three-letter month filter title; [id] is the calendar month number, [title] the portal's name for it. */
    fun month(id: String, title: String): String
    /** A journal mark as shown; the portal writes absences as "Բ". */
    fun mark(mark: String): String = mark
    /** The kind written after a grade, such as "ընթացիկ". */
    fun gradeKind(kind: String): String = kind

    val notifications: String
    val noNotifications: String
    fun showAll(count: Int): String
    val shareNotification: String

    /** Banner over data shown from the device cache because the refresh failed. */
    fun offlineSince(at: LocalDateTime, today: LocalDate): String

    val settings: String
    val language: String
    val theme: String
    val mainScreen: String
    val childrenList: String
    val themeSystem: String
    val themeLight: String
    val themeDark: String
    val themeSolarized: String

    val about: String
    val version: String
    val packageId: String
    val server: String
    val installed: String
    val updated: String
    val sourceCode: String
    val aboutNote: String

    val retry: String
    val fillAll: String
    val wrongCredentials: String
    val duplicate: String
    val noNetwork: String
    val noToken: String
    val unknownError: String
    fun serverError(code: Int): String
    fun httpError(code: Int): String

    /** Monday first, indexed by java.time DayOfWeek.value - 1. */
    val weekdayFull: List<String>
    val weekdayShort: List<String>
    fun dayMonth(date: LocalDate, today: LocalDate): String
    /** As [dayMonth], with the month cut to three letters. */
    fun dayMonthShort(date: LocalDate, today: LocalDate): String

    fun weekday(date: LocalDate): String = weekdayFull[date.dayOfWeek.value - 1]

    fun message(error: AppError): String = when (error) {
        AppError.WrongCredentials -> wrongCredentials
        AppError.FillAll -> fillAll
        AppError.Duplicate -> duplicate
        AppError.NoNetwork -> noNetwork
        AppError.NoToken -> noToken
        AppError.Unknown -> unknownError
        is AppError.Server -> serverError(error.code)
        is AppError.Http -> httpError(error.code)
    }
}

object EnStrings : Strings {
    override val school = "Ohanyan Educational Complex"
    override val addChild = "Add child"
    override val noChildrenTitle = "No children yet"
    override val noChildrenBody = "Add your child with the username and password they use on the school website."

    override val newChild = "New child"
    override val newChildHint =
        "Enter the details your child uses to sign in to the school website. They are stored only on this device, encrypted."
    override val fullName = "Full name"
    override val userName = "Username"
    override val password = "Password"
    override val showPassword = "Show password"
    override val hidePassword = "Hide password"
    override val add = "Add"
    override val editChild = "Edit child"
    override val save = "Save"

    override val back = "Back"
    override val more = "More options"
    override val schedule = "Schedule"
    override val homework = "Homework"
    override val absences = "Absences"
    override val journal = "Journal"
    override val edit = "Edit"
    override val remove = "Remove"
    override val removeTitle = "Remove child?"
    override fun removeBody(name: String) = "$name's sign-in details will be deleted from this device."
    override val cancel = "Cancel"
    override val choose = "Select"

    override val today = "Today"
    override val pickDate = "Pick a date"
    override val prevWeek = "Previous week"
    override val nextWeek = "Next week"
    override val freePeriod = "Free period"
    override val noLessons = "No lessons on this day"
    override val emptySchedule = "The schedule is empty"
    override val noHomework = "No homework for this day"
    override val share = "Share"
    override val shareTitle = "Share homework"
    override val shareSchedule = "Share schedule"

    override val noAbsences = "No absences"
    override val absencesTotal = "Missed lessons"
    override fun semester(title: String) = when (title.trim()) {
        "Առաջին կիսամյակ" -> "1st semester"
        "Երկրորդ կիսամյակ" -> "2nd semester"
        "Տարեկան" -> "Full year"
        else -> title
    }

    override val noJournal = "No entries this month"
    override val absentMark = "A — absent"
    override fun month(id: String, title: String) =
        id.toIntOrNull()?.takeIf { it in 1..12 }?.let { months[it - 1].take(3) } ?: title
    override fun mark(mark: String) = if (mark == "Բ") "A" else mark
    override fun gradeKind(kind: String) = when (kind) {
        "ընթացիկ" -> "current"
        "թեմատիկ" -> "unit test"
        "բանավոր" -> "oral"
        "գործնական" -> "practical"
        else -> kind
    }

    override val notifications = "Notifications"
    override val noNotifications = "No notifications yet"
    override fun showAll(count: Int) = "Show all ($count)"
    override val shareNotification = "Share notification"

    override fun offlineSince(at: LocalDateTime, today: LocalDate): String {
        val day = if (at.toLocalDate() == today) "today" else dayMonth(at.toLocalDate(), today)
        return "Offline · updated $day, ${at.format(Clock)}"
    }

    override val settings = "Settings"
    override val language = "Language"
    override val theme = "Theme"
    override val mainScreen = "Main screen"
    override val childrenList = "Children list"
    override val themeSystem = "System"
    override val themeLight = "Light"
    override val themeDark = "Dark"
    override val themeSolarized = "Solarized"

    override val about = "About"
    override val version = "Version"
    override val packageId = "Package"
    override val server = "Server"
    override val installed = "Installed"
    override val updated = "Updated"
    override val sourceCode = "Source code on GitHub"
    override val aboutNote =
        "This app is open source, made by a parent for parents. Good luck to you and your children!"

    override val retry = "Retry"
    override val fillAll = "Please fill in all fields"
    override val wrongCredentials = "Wrong username or password"
    override val duplicate = "This child has already been added"
    override val noNetwork = "No connection. Check the internet and try again."
    override val noToken = "The server did not return a sign-in token"
    override val unknownError = "Something went wrong"
    override fun serverError(code: Int) = "Server error ($code)"
    override fun httpError(code: Int) = "Error ($code)"

    override val weekdayFull = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    override val weekdayShort = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    private val months = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December",
    )

    override fun dayMonth(date: LocalDate, today: LocalDate): String {
        val base = "${months[date.monthValue - 1]} ${date.dayOfMonth}"
        return if (date.year == today.year) base else "$base, ${date.year}"
    }

    override fun dayMonthShort(date: LocalDate, today: LocalDate): String {
        val base = "${months[date.monthValue - 1].take(3)} ${date.dayOfMonth}"
        return if (date.year == today.year) base else "$base, ${date.year}"
    }
}

object HyStrings : Strings {
    override val school = "Օհանյան կրթահամալիր"
    override val addChild = "Ավելացնել երեխա"
    override val noChildrenTitle = "Դեռ երեխա չկա"
    override val noChildrenBody = "Ավելացրեք երեխային՝ դպրոցի կայքի նրա օգտանունով և գաղտնաբառով։"

    override val newChild = "Նոր երեխա"
    override val newChildHint =
        "Մուտքագրեք այն տվյալները, որոնցով երեխան մտնում է դպրոցի կայք։ Դրանք պահվում են միայն այս սարքում՝ գաղտնագրված։"
    override val fullName = "Անուն Ազգանուն"
    override val userName = "Օգտանուն"
    override val password = "Գաղտնաբառ"
    override val showPassword = "Ցույց տալ գաղտնաբառը"
    override val hidePassword = "Թաքցնել գաղտնաբառը"
    override val add = "Ավելացնել"
    override val editChild = "Խմբագրել երեխային"
    override val save = "Պահպանել"

    override val back = "Հետ"
    override val more = "Այլ գործողություններ"
    override val schedule = "Դասացուցակ"
    override val homework = "Տնային"
    override val absences = "Բացականեր"
    override val journal = "Մատյան"
    override val edit = "Խմբագրել"
    override val remove = "Հեռացնել"
    override val removeTitle = "Հեռացնե՞լ երեխային"
    override fun removeBody(name: String) = "«$name» — մուտքի տվյալները կջնջվեն այս սարքից։"
    override val cancel = "Չեղարկել"
    override val choose = "Ընտրել"

    override val today = "Այսօր"
    override val pickDate = "Ընտրել ամսաթիվ"
    override val prevWeek = "Նախորդ շաբաթ"
    override val nextWeek = "Հաջորդ շաբաթ"
    override val freePeriod = "Ազատ ժամ"
    override val noLessons = "Այս օրը դասեր չկան"
    override val emptySchedule = "Դասացուցակը դատարկ է"
    override val noHomework = "Այս օրվա համար տնային աշխատանք չկա"
    override val share = "Կիսվել"
    override val shareTitle = "Կիսվել տնային աշխատանքով"
    override val shareSchedule = "Կիսվել դասացուցակով"

    override val noAbsences = "Բացականեր չկան"
    override val absencesTotal = "Բաց թողնված դասեր"
    override fun semester(title: String) = when (title.trim()) {
        "Առաջին կիսամյակ" -> "Ա կիսամյակ"
        "Երկրորդ կիսամյակ" -> "Բ կիսամյակ"
        else -> title
    }

    override val noJournal = "Այս ամսում գրառումներ չկան"
    override val absentMark = "Բ — բացակա"

    override val notifications = "Ծանուցումներ"
    override val noNotifications = "Դեռ ծանուցումներ չկան"
    override fun showAll(count: Int) = "Ցույց տալ բոլորը ($count)"
    override val shareNotification = "Կիսվել ծանուցումով"

    override fun offlineSince(at: LocalDateTime, today: LocalDate): String {
        val day = if (at.toLocalDate() == today) "այսօր" else dayMonth(at.toLocalDate(), today)
        return "Անցանց · թարմացվել է $day, ${at.format(Clock)}"
    }

    override val settings = "Կարգավորումներ"
    override val language = "Լեզու"
    override val theme = "Թեմա"
    override val mainScreen = "Գլխավոր էկրան"
    override val childrenList = "Երեխաների ցուցակ"
    override val themeSystem = "Համակարգային"
    override val themeLight = "Լուսավոր"
    override val themeDark = "Մութ"
    override val themeSolarized = "Solarized"

    override val about = "Հավելվածի մասին"
    override val version = "Տարբերակ"
    override val packageId = "Փաթեթ"
    override val server = "Սերվեր"
    override val installed = "Տեղադրվել է"
    override val updated = "Թարմացվել է"
    override val sourceCode = "Ելակետային կոդը GitHub-ում"
    override val aboutNote =
        "Այս հավելվածը բաց կոդով է՝ ստեղծված ծնողի կողմից ծնողների համար։ Հաջողություն ձեզ և ձեր երեխաներին։"

    override val retry = "Կրկնել"
    override val fillAll = "Լրացրեք բոլոր դաշտերը"
    override val wrongCredentials = "Սխալ օգտանուն կամ գաղտնաբառ"
    override val duplicate = "Այս երեխան արդեն ավելացված է"
    override val noNetwork = "Կապ չկա։ Ստուգեք ինտերնետը և փորձեք կրկին։"
    override val noToken = "Սերվերը մուտքի բանալի չվերադարձրեց"
    override val unknownError = "Ինչ-որ բան սխալ ստացվեց"
    override fun serverError(code: Int) = "Սերվերի սխալ ($code)"
    override fun httpError(code: Int) = "Սխալ ($code)"

    override val weekdayFull = listOf("Երկուշաբթի", "Երեքշաբթի", "Չորեքշաբթի", "Հինգշաբթի", "Ուրբաթ", "Շաբաթ", "Կիրակի")
    override val weekdayShort = listOf("Երկ", "Երք", "Չրք", "Հնգ", "Ուրբ", "Շբթ", "Կիր")
    private val monthGenitive = listOf(
        "հունվարի", "փետրվարի", "մարտի", "ապրիլի", "մայիսի", "հունիսի",
        "հուլիսի", "օգոստոսի", "սեպտեմբերի", "հոկտեմբերի", "նոյեմբերի", "դեկտեմբերի",
    )

    override fun dayMonth(date: LocalDate, today: LocalDate): String {
        val base = "${date.dayOfMonth} ${monthGenitive[date.monthValue - 1]}"
        return if (date.year == today.year) base else "$base ${date.year}"
    }

    /** The standard Armenian three-letter month abbreviations. */
    private val monthShort = listOf("հնվ", "փտվ", "մրտ", "ապր", "մյս", "հնս", "հլս", "օգս", "սեպ", "հոկ", "նոյ", "դեկ")

    override fun month(id: String, title: String) =
        id.toIntOrNull()?.takeIf { it in 1..12 }?.let { monthShort[it - 1].replaceFirstChar(Char::uppercaseChar) } ?: title

    override fun dayMonthShort(date: LocalDate, today: LocalDate): String {
        val base = "${date.dayOfMonth} ${monthShort[date.monthValue - 1]}"
        return if (date.year == today.year) base else "$base ${date.year}"
    }
}

private val Clock = DateTimeFormatter.ofPattern("HH:mm")

fun stringsFor(language: Language): Strings = when (language) {
    Language.English -> EnStrings
    Language.Armenian -> HyStrings
}

val LocalLanguage = staticCompositionLocalOf { Language.Armenian }

/** The current language's copy. */
val Str: Strings
    @Composable get() = stringsFor(LocalLanguage.current)
