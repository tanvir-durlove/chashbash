package com.tanvir.chashbash.domain.location

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * A Bangladesh district. [latitude]/[longitude] are approximate district-town
 * coordinates, used only to suggest the nearest district after auto-detect;
 * the user always confirms or changes the selection manually.
 */
data class District(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val divisionBn: String,
    val divisionEn: String,
    val latitude: Double,
    val longitude: Double,
)

object Districts {
    val all: List<District> = listOf(
        // ঢাকা বিভাগ
        District("dhaka", "ঢাকা", "Dhaka", "ঢাকা", "Dhaka", 23.81, 90.41),
        District("gazipur", "গাজীপুর", "Gazipur", "ঢাকা", "Dhaka", 23.99, 90.42),
        District("narayanganj", "নারায়ণগঞ্জ", "Narayanganj", "ঢাকা", "Dhaka", 23.62, 90.50),
        District("tangail", "টাঙ্গাইল", "Tangail", "ঢাকা", "Dhaka", 24.25, 89.92),
        District("kishoreganj", "কিশোরগঞ্জ", "Kishoreganj", "ঢাকা", "Dhaka", 24.43, 90.78),
        District("manikganj", "মানিকগঞ্জ", "Manikganj", "ঢাকা", "Dhaka", 23.86, 90.00),
        District("munshiganj", "মুন্সীগঞ্জ", "Munshiganj", "ঢাকা", "Dhaka", 23.54, 90.53),
        District("narsingdi", "নরসিংদী", "Narsingdi", "ঢাকা", "Dhaka", 23.92, 90.72),
        District("faridpur", "ফরিদপুর", "Faridpur", "ঢাকা", "Dhaka", 23.61, 89.84),
        District("gopalganj", "গোপালগঞ্জ", "Gopalganj", "ঢাকা", "Dhaka", 23.01, 89.83),
        District("madaripur", "মাদারীপুর", "Madaripur", "ঢাকা", "Dhaka", 23.16, 90.19),
        District("rajbari", "রাজবাড়ী", "Rajbari", "ঢাকা", "Dhaka", 23.76, 89.65),
        District("shariatpur", "শরীয়তপুর", "Shariatpur", "ঢাকা", "Dhaka", 23.24, 90.43),
        // চট্টগ্রাম বিভাগ
        District("chattogram", "চট্টগ্রাম", "Chattogram", "চট্টগ্রাম", "Chattogram", 22.36, 91.78),
        District("coxs_bazar", "কক্সবাজার", "Cox's Bazar", "চট্টগ্রাম", "Chattogram", 21.45, 92.01),
        District("cumilla", "কুমিল্লা", "Cumilla", "চট্টগ্রাম", "Chattogram", 23.46, 91.18),
        District("brahmanbaria", "ব্রাহ্মণবাড়িয়া", "Brahmanbaria", "চট্টগ্রাম", "Chattogram", 23.96, 91.11),
        District("chandpur", "চাঁদপুর", "Chandpur", "চট্টগ্রাম", "Chattogram", 23.23, 90.67),
        District("feni", "ফেনী", "Feni", "চট্টগ্রাম", "Chattogram", 23.02, 91.40),
        District("khagrachhari", "খাগড়াছড়ি", "Khagrachhari", "চট্টগ্রাম", "Chattogram", 23.12, 91.98),
        District("lakshmipur", "লক্ষ্মীপুর", "Lakshmipur", "চট্টগ্রাম", "Chattogram", 22.94, 90.83),
        District("noakhali", "নোয়াখালী", "Noakhali", "চট্টগ্রাম", "Chattogram", 22.87, 91.10),
        District("rangamati", "রাঙ্গামাটি", "Rangamati", "চট্টগ্রাম", "Chattogram", 22.73, 92.30),
        District("bandarban", "বান্দরবান", "Bandarban", "চট্টগ্রাম", "Chattogram", 22.20, 92.22),
        // রাজশাহী বিভাগ
        District("rajshahi", "রাজশাহী", "Rajshahi", "রাজশাহী", "Rajshahi", 24.37, 88.60),
        District("bogura", "বগুড়া", "Bogura", "রাজশাহী", "Rajshahi", 24.85, 89.37),
        District("joypurhat", "জয়পুরহাট", "Joypurhat", "রাজশাহী", "Rajshahi", 25.10, 89.02),
        District("naogaon", "নওগাঁ", "Naogaon", "রাজশাহী", "Rajshahi", 24.81, 88.94),
        District("natore", "নাটোর", "Natore", "রাজশাহী", "Rajshahi", 24.42, 89.00),
        District("chapainawabganj", "চাঁপাইনবাবগঞ্জ", "Chapainawabganj", "রাজশাহী", "Rajshahi", 24.60, 88.27),
        District("pabna", "পাবনা", "Pabna", "রাজশাহী", "Rajshahi", 24.01, 89.24),
        District("sirajganj", "সিরাজগঞ্জ", "Sirajganj", "রাজশাহী", "Rajshahi", 24.45, 89.71),
        // খুলনা বিভাগ
        District("khulna", "খুলনা", "Khulna", "খুলনা", "Khulna", 22.85, 89.54),
        District("bagerhat", "বাগেরহাট", "Bagerhat", "খুলনা", "Khulna", 22.65, 89.79),
        District("chuadanga", "চুয়াডাঙ্গা", "Chuadanga", "খুলনা", "Khulna", 23.64, 88.84),
        District("jashore", "যশোর", "Jashore", "খুলনা", "Khulna", 23.17, 89.21),
        District("jhenaidah", "ঝিনাইদহ", "Jhenaidah", "খুলনা", "Khulna", 23.54, 89.17),
        District("kushtia", "কুষ্টিয়া", "Kushtia", "খুলনা", "Khulna", 23.90, 89.12),
        District("magura", "মাগুরা", "Magura", "খুলনা", "Khulna", 23.49, 89.42),
        District("meherpur", "মেহেরপুর", "Meherpur", "খুলনা", "Khulna", 23.76, 88.63),
        District("narail", "নড়াইল", "Narail", "খুলনা", "Khulna", 23.17, 89.51),
        District("satkhira", "সাতক্ষীরা", "Satkhira", "খুলনা", "Khulna", 22.72, 89.07),
        // বরিশাল বিভাগ
        District("barishal", "বরিশাল", "Barishal", "বরিশাল", "Barishal", 22.70, 90.35),
        District("barguna", "বরগুনা", "Barguna", "বরিশাল", "Barishal", 22.16, 90.13),
        District("bhola", "ভোলা", "Bhola", "বরিশাল", "Barishal", 22.69, 90.65),
        District("jhalokati", "ঝালকাঠি", "Jhalokati", "বরিশাল", "Barishal", 22.64, 90.20),
        District("patuakhali", "পটুয়াখালী", "Patuakhali", "বরিশাল", "Barishal", 22.36, 90.33),
        District("pirojpur", "পিরোজপুর", "Pirojpur", "বরিশাল", "Barishal", 22.58, 89.97),
        // সিলেট বিভাগ
        District("sylhet", "সিলেট", "Sylhet", "সিলেট", "Sylhet", 24.90, 91.87),
        District("habiganj", "হবিগঞ্জ", "Habiganj", "সিলেট", "Sylhet", 24.37, 91.42),
        District("moulvibazar", "মৌলভীবাজার", "Moulvibazar", "সিলেট", "Sylhet", 24.48, 91.78),
        District("sunamganj", "সুনামগঞ্জ", "Sunamganj", "সিলেট", "Sylhet", 25.07, 91.40),
        // রংপুর বিভাগ
        District("rangpur", "রংপুর", "Rangpur", "রংপুর", "Rangpur", 25.74, 89.24),
        District("dinajpur", "দিনাজপুর", "Dinajpur", "রংপুর", "Rangpur", 25.63, 88.64),
        District("gaibandha", "গাইবান্ধা", "Gaibandha", "রংপুর", "Rangpur", 25.33, 89.54),
        District("kurigram", "কুড়িগ্রাম", "Kurigram", "রংপুর", "Rangpur", 25.81, 89.64),
        District("lalmonirhat", "লালমনিরহাট", "Lalmonirhat", "রংপুর", "Rangpur", 25.92, 89.45),
        District("nilphamari", "নীলফামারী", "Nilphamari", "রংপুর", "Rangpur", 25.93, 88.86),
        District("panchagarh", "পঞ্চগড়", "Panchagarh", "রংপুর", "Rangpur", 26.34, 88.55),
        District("thakurgaon", "ঠাকুরগাঁও", "Thakurgaon", "রংপুর", "Rangpur", 26.03, 88.47),
        // ময়মনসিংহ বিভাগ
        District("mymensingh", "ময়মনসিংহ", "Mymensingh", "ময়মনসিংহ", "Mymensingh", 24.75, 90.42),
        District("jamalpur", "জামালপুর", "Jamalpur", "ময়মনসিংহ", "Mymensingh", 24.94, 89.94),
        District("netrokona", "নেত্রকোণা", "Netrokona", "ময়মনসিংহ", "Mymensingh", 24.88, 90.73),
        District("sherpur", "শেরপুর", "Sherpur", "ময়মনসিংহ", "Mymensingh", 25.02, 90.02),
    )

    fun byId(id: String?): District? = all.firstOrNull { it.id == id }

    /** Nearest district town to a coordinate; null outside a sane BD bounding box. */
    fun nearest(latitude: Double, longitude: Double): District? {
        if (latitude !in 20.0..27.0 || longitude !in 88.0..93.0) return null
        return all.minByOrNull { haversineKm(latitude, longitude, it.latitude, it.longitude) }
    }

    fun search(query: String): List<District> {
        val q = query.trim()
        if (q.isEmpty()) return all
        return all.filter {
            it.nameBn.contains(q) || it.nameEn.contains(q, ignoreCase = true) ||
                it.divisionBn.contains(q) || it.divisionEn.contains(q, ignoreCase = true)
        }
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        return 6371.0 * 2 * atan2(sqrt(a), sqrt(1 - a))
    }
}
