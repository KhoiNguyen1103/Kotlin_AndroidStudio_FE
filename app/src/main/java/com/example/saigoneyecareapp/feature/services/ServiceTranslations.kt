package com.example.saigoneyecareapp.feature.services

object ServiceTranslations {
    private val vi = mapOf(
        "Phẫu thuật LASIK" to "Phẫu thuật LASIK",
        "Khám mắt tổng quát" to "Khám mắt tổng quát",
        "Điều trị khô mắt" to "Điều trị khô mắt",
        "Phẫu thuật Phaco điều trị đục thủy tinh thể" to "Phẫu thuật Phaco điều trị đục thủy tinh thể",
        "Đo nhãn áp và kiểm tra Glaucoma" to "Đo nhãn áp và kiểm tra Glaucoma",
        "Phẫu thuật LASIK điều trị cận thị" to "Phẫu thuật LASIK điều trị cận thị"
    )

    private val en = mapOf(
        "Phẫu thuật LASIK" to "LASIK Surgery",
        "Khám mắt tổng quát" to "Comprehensive Eye Exam",
        "Điều trị khô mắt" to "Dry Eye Treatment",
        "Phẫu thuật Phaco điều trị đục thủy tinh thể" to "Phaco Cataract Surgery",
        "Đo nhãn áp và kiểm tra Glaucoma" to "Tonometry & Glaucoma Screening",
        "Phẫu thuật LASIK điều trị cận thị" to "LASIK Surgery for Myopia"
    )

    fun translate(name: String, lang: String): String {
        return if (lang == "vi") vi[name] ?: name else en[name] ?: name
    }
}
