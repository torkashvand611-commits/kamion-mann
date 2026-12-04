package com.example.domain

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.StatusDueOrange
import com.example.ui.theme.StatusNormalGreen
import com.example.ui.theme.StatusOverdueRed
import com.example.ui.theme.StatusSoonYellow
import kotlinx.serialization.Serializable

enum class TruckPartType(val persianTitle: String, val shortTitle: String) {
    ENGINE("موتور و فیلترها", "موتور"),
    DRIVETRAIN("گیربکس و دیفرانسیل", "گیربکس"),
    BRAKES("سیستم ترمز", "ترمز"),
    TIRES("لاستیک‌ها", "لاستیک"),
    FUEL("سیستم سوخت و باک", "سوخت"),
    CABIN_DOCS("کابین، برق و مدارک", "کابین")
}

enum class TrailerType(
    val persianTitle: String,
    val englishTitle: String
) {
    TRANSIT("ترانزیت (چادری)", "Transit"),
    REEFER("یخچالی", "Reefer"),
    DUMP("کمپرسی", "Tipper"),
    TANKER("تانکر", "Tanker"),
    FLATBED("کفی", "Flatbed"),
    CONTAINER("تیغه / کانتینربر", "Container");

    @DrawableRes
    fun heroDrawableRes(): Int = when (this) {
        TRANSIT -> R.drawable.img_truck_transit
        REEFER -> R.drawable.img_truck_reefer
        DUMP -> R.drawable.img_truck_dump
        TANKER -> R.drawable.img_truck_tanker
        FLATBED, CONTAINER -> R.drawable.img_truck_flatbed
    }

    companion object {
        fun fromString(raw: String?): TrailerType {
            if (raw.isNullOrBlank()) return TRANSIT
            return entries.firstOrNull {
                it.name.equals(raw, ignoreCase = true) ||
                    it.persianTitle == raw ||
                    it.englishTitle.equals(raw, ignoreCase = true)
            } ?: TRANSIT
        }
    }
}

enum class PartStatus(val persianLabel: String, val color: Color, val priority: Int) {
    OVERDUE("عقب‌افتاده", StatusOverdueRed, 0),
    DUE("رسیده", StatusDueOrange, 1),
    SOON("نزدیک موعد", StatusSoonYellow, 2),
    NORMAL("عادی", StatusNormalGreen, 3)
}

enum class ExpenseCategory(val persianTitle: String) {
    PARTS("قطعات"),
    LABOR("دستمزد"),
    SERVICE("سرویس"),
    REPAIR("تعمیر"),
    OIL_FILTER("روغن و فیلتر"),
    TIRES("لاستیک"),
    FUEL("سوخت"),
    SALARY("حقوق"),
    OTHER("سایر")
}

enum class TirePosition(val persianTitle: String) {
    FRONT_LEFT("جلو چپ"),
    FRONT_RIGHT("جلو راست"),
    DRIVE_LEFT_OUTER("دوبل عقب چپ بیرون"),
    DRIVE_LEFT_INNER("دوبل عقب چپ داخل"),
    DRIVE_RIGHT_OUTER("دوبل عقب راست بیرون"),
    DRIVE_RIGHT_INNER("دوبل عقب راست داخل"),
    REAR_AXLE_LEFT("اکسل عقب چپ"),
    REAR_AXLE_RIGHT("اکسل عقب راست")
}

@Serializable
data class TruckCatalogPreset(
    val brand: String,
    val models: List<String>
)

data class ServiceTemplatePreset(
    val name: String,
    val partType: TruckPartType,
    val defaultIntervalKm: Long
)

object TruckCatalog {
    val presets = listOf(
        TruckCatalogPreset("ولوو", listOf("FH500", "FH480", "FH460", "FH440", "FH420", "FM460", "NH12", "F12")),
        TruckCatalogPreset("اسکانیا", listOf("R500", "R450", "R440", "R420", "S500", "G410", "G400", "P380")),
        TruckCatalogPreset("مرسدس بنز", listOf("Actros 1844", "Actros 1848", "Actros 1851", "Actros 3344", "Axor 1843", "بنز مایلر کشنده ۱۹۲۴")),
        TruckCatalogPreset("داف", listOf("XF480", "XF530", "XF105.460")),
        TruckCatalogPreset("مان", listOf("TGX 18.480", "TGX 18.500", "TGS 18.440")),
        TruckCatalogPreset("رنو", listOf("T480", "Premium 460", "Magnum")),
        TruckCatalogPreset("ایویکو", listOf("Stralis 440", "Stralis 480", "Stralis 500")),
        TruckCatalogPreset("فاو (FAW)", listOf("J6 460 (جفت محور)", "J6 420", "J6P (تک محور)")),
        TruckCatalogPreset("دانگ‌فنگ", listOf("Alborz (تک محور)", "Alborz (جفت محور)", "KX480", "KX520")),
        TruckCatalogPreset("فوتون", listOf("Auman H4 430", "Auman H4 460", "Auman H5 490")),
        TruckCatalogPreset("جک (JAC)", listOf("K7 490")),
        TruckCatalogPreset("امپاور", listOf("BD500")),
        TruckCatalogPreset("دیما", listOf("HT490")),
        TruckCatalogPreset("شک‌موتو", listOf("X5000 520")),
        TruckCatalogPreset("دایون", listOf("N8V 430")),
        TruckCatalogPreset("سی‌اندسی (C&C)", listOf("U480", "U+ 480", "سایر"))
    )

    val defaultDocuments = listOf(
        "بیمه شخص ثالث",
        "بیمه بدنه",
        "معاینه فنی",
        "کارت هوشمند",
        "گواهینامه",
        "کارت سلامت",
        "سررسید چک",
        "قسط"
    )

    val serviceTemplates = listOf(
        ServiceTemplatePreset(
            name = "سرویس کامل روغن و فیلترها (موتور + روغن + گازوئیل + آب‌گیر)",
            partType = TruckPartType.ENGINE,
            defaultIntervalKm = 20_000L
        ),
        ServiceTemplatePreset("تعویض روغن موتور", TruckPartType.ENGINE, 20_000L),
        ServiceTemplatePreset("فیلتر روغن و هوا", TruckPartType.ENGINE, 20_000L),
        ServiceTemplatePreset("فیلتر گازوئیل و آب‌گیر", TruckPartType.FUEL, 25_000L),
        ServiceTemplatePreset("روغن گیربکس", TruckPartType.DRIVETRAIN, 100_000L),
        ServiceTemplatePreset("روغن دیفرانسیل", TruckPartType.DRIVETRAIN, 100_000L),
        ServiceTemplatePreset("لنت و سرویس ترمز", TruckPartType.BRAKES, 50_000L),
        ServiceTemplatePreset("تسمه، پولی و ضدیخ", TruckPartType.ENGINE, 60_000L),
        ServiceTemplatePreset("باتری و برق کابین", TruckPartType.CABIN_DOCS, 80_000L),
        ServiceTemplatePreset("بازدید و تعویض لاستیک", TruckPartType.TIRES, 120_000L)
    )
}
