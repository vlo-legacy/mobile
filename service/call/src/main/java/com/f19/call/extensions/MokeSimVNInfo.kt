package com.f19.call.extensions

enum class VnCarrier { VIETTEL, VINAPHONE, MOBIFONE, VIETNAMOBILE, GMOBILE, ITELECOM, UNKNOWN }

fun guessVnCarrierByPrefix(rawNumber: String): VnCarrier {
    // Chuẩn hoá: +84XXXXXXXXX -> 0XXXXXXXXX ; bỏ khoảng trắng, dấu chấm, dấu gạch
    val n = rawNumber
        .replace("\\D".toRegex(), "")
        .let { if (it.startsWith("84")) "0" + it.removePrefix("84") else it }
        .let { if (it.startsWith("0")) it else "0$it" }

    // Bảng đầu số VN (viết gọn, bạn có thể mở rộng)
    val viettel = setOf("086","096","097","098","032","033","034","035","036","037","038","039")
    val vina    = setOf("088","091","094","081","082","083","084","085")
    val mobi    = setOf("089","090","093","070","076","077","078","079","071","072","073","074","075") // 07x chính
    val vnm     = setOf("092","056","058")
    val gmobile = setOf("099","059")
    val itel    = setOf("087")

    val p3 = if (n.length >= 3) n.substring(0,3) else ""
    return when {
        p3 in viettel  -> VnCarrier.VIETTEL
        p3 in vina     -> VnCarrier.VINAPHONE
        p3 in mobi     -> VnCarrier.MOBIFONE
        p3 in vnm      -> VnCarrier.VIETNAMOBILE
        p3 in gmobile  -> VnCarrier.GMOBILE
        p3 in itel     -> VnCarrier.ITELECOM
        else           -> VnCarrier.UNKNOWN
    }
}