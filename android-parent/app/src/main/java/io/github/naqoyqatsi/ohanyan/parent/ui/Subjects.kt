package io.github.naqoyqatsi.ohanyan.parent.ui

import androidx.compose.runtime.Composable
import io.github.naqoyqatsi.ohanyan.parent.data.settings.Language

private val GradeSuffix = Regex("""^(.*?)\s+([IVX]+)$""")
private val Spaces = Regex("""\s+""")

private fun normalize(name: String) = name.trim().replace(Spaces, " ").lowercase()

/**
 * English names for the subject titles the portal sends in Armenian.
 *
 * Titles look like "Մաթեմատիկա VI": a subject name, then the grade as a Roman
 * numeral. The name is looked up case-insensitively with whitespace collapsed;
 * the grade is kept as is. Unknown names are shown in Armenian unchanged.
 */
private val SubjectsEn: Map<String, String> = mapOf(
    // Seen on the portal (grades IV and VI).
    "Անգլերեն" to "English",
    "Բնություն" to "Nature",
    "Երգարվեստ" to "Music",
    "ԹԳՀԳ" to "Digital Literacy & CS",
    "Իմ հայրենիքն ու աշխարհը" to "My Homeland and the World",
    "Խաղի և ընդմիջման ժամ" to "Play & Break",
    "Կերպարվեստ" to "Fine Arts",
    "Կիրառական և դեկորատիվ արվեստ" to "Applied & Decorative Arts",
    "Մաթեմատիկա" to "Mathematics",
    "Մայրենի" to "Armenian",
    "Մարզարվեստ" to "Physical Education",
    "Շախմատ" to "Chess",
    "Ռոբոտաշինություն / ինժեներիա" to "Robotics / Engineering",
    "Ռուսաց լեզու" to "Russian",
    "Սինգապուրյան գիտություն" to "Singapore Science",
    "Սինգապուրյան մաթեմատիկա" to "Singapore Math",
    // Common Armenian school subjects in other grades.
    "Հայոց լեզու" to "Armenian Language",
    "Գրականություն" to "Literature",
    "Հայ գրականություն" to "Armenian Literature",
    "Հանրահաշիվ" to "Algebra",
    "Երկրաչափություն" to "Geometry",
    "Ֆիզիկա" to "Physics",
    "Քիմիա" to "Chemistry",
    "Կենսաբանություն" to "Biology",
    "Աշխարհագրություն" to "Geography",
    "Պատմություն" to "History",
    "Հայոց պատմություն" to "Armenian History",
    "Համաշխարհային պատմություն" to "World History",
    "Հասարակագիտություն" to "Social Studies",
    "Ինֆորմատիկա" to "Computer Science",
    "Ֆիզկուլտուրա" to "Physical Education",
    "Ֆիզիկական դաստիարակություն" to "Physical Education",
    "Երաժշտություն" to "Music",
    "Տեխնոլոգիա" to "Technology",
    "Գերմաներեն" to "German",
    "Ֆրանսերեն" to "French",
    "Իսպաներեն" to "Spanish",
    "Չինարեն" to "Chinese",
    "Պար" to "Dance",
    "Հայրենագիտություն" to "Homeland Studies",
    "Ես և շրջակա աշխարհը" to "Me and the World Around Me",
    "Բնագիտություն" to "Natural Science",
    "Առողջ ապրելակերպ" to "Healthy Lifestyle",
    "Հայ եկեղեցու պատմություն" to "History of the Armenian Church",
    "Նախնական զինվորական պատրաստություն" to "Pre-military Training",
    "Ընթերցանություն" to "Reading",
    "Գրագիտություն" to "Literacy",
).mapKeys { normalize(it.key) }

fun localizeSubject(title: String, language: Language): String {
    if (language == Language.Armenian) return title.trim().replace(Spaces, " ")
    val clean = title.trim().replace(Spaces, " ")
    val match = GradeSuffix.matchEntire(clean)
    val name = match?.groupValues?.get(1) ?: clean
    val grade = match?.groupValues?.get(2)
    val english = SubjectsEn[normalize(name)] ?: return clean
    return if (grade != null) "$english $grade" else english
}

@Composable
fun subject(title: String): String = localizeSubject(title, LocalLanguage.current)
