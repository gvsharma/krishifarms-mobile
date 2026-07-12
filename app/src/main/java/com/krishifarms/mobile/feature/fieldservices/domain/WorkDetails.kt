package com.krishifarms.mobile.feature.fieldservices.domain

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Vehicle-type-specific work details stored in field-service comments — mirrors web
 * `frontend/src/features/field-services/work-details.ts` (`[kf:work]` marker).
 */
@Serializable
data class VehicleWorkDetails(
    val profile: String,
    @SerialName("crop_code") val cropCode: String? = null,
    @SerialName("crop_name") val cropName: String? = null,
    @SerialName("area_acres") val areaAcres: String? = null,
    @SerialName("cultivation_stage") val cultivationStage: String? = null,
    val trips: String? = null,
    val purpose: String? = null,
    val material: String? = null,
    val locality: String? = null,
    @SerialName("distance_km") val distanceKm: String? = null,
    @SerialName("weight_kg") val weightKg: String? = null,
    @SerialName("goods_type") val goodsType: String? = null,
    val tonnes: String? = null,
    @SerialName("loading_point") val loadingPoint: String? = null,
    @SerialName("unloading_point") val unloadingPoint: String? = null,
    val litres: String? = null,
    @SerialName("spray_type") val sprayType: String? = null,
)

enum class VehicleWorkProfile(val code: String) {
    TRACTOR("tractor"),
    TROLLEY("trolley"),
    BOLERO("bolero"),
    DCM("dcm"),
    PUMP("pump"),
    DRONE("drone"),
}

object WorkDetailsCodec {
    const val MARKER_START = "[kf:work]"
    const val MARKER_END = "[/kf:work]"

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = false
    }

    val CULTIVATION_STAGE_OPTIONS = listOf(
        "land_preparation" to "Land preparation",
        "sowing" to "Sowing",
        "intercultivation" to "Intercultivation",
        "weeding" to "Weeding",
        "harvesting" to "Harvesting",
        "other" to "Other",
    )

    val TROLLEY_PURPOSE_OPTIONS = listOf(
        "grain_haul" to "Grain haul",
        "fertilizer" to "Fertilizer",
        "seed" to "Seed",
        "soil" to "Soil",
        "other" to "Other",
    )

    val TROLLEY_MATERIAL_OPTIONS = listOf(
        "paddy" to "Paddy",
        "corn" to "Corn",
        "fertilizer" to "Fertilizer",
        "soil" to "Soil",
        "bags" to "Bags",
        "other" to "Other",
    )

    val LOCALITY_OPTIONS = listOf(
        "local" to "Local",
        "non_local" to "Non-local",
    )

    val GOODS_TYPE_OPTIONS = listOf(
        "grain" to "Grain",
        "fertilizer" to "Fertilizer",
        "seeds" to "Seeds",
        "tools" to "Tools",
        "other" to "Other",
    )

    val SPRAY_TYPE_OPTIONS = listOf(
        "pesticide" to "Pesticide",
        "fertilizer" to "Fertilizer",
        "growth_regulator" to "Growth regulator",
        "other" to "Other",
    )

    private val TRACTOR_PROFILE_CODES = setOf(
        "TRACTOR", "JD_TRACTOR_2W", "JD_TRACTOR_4W",
        "CULTIVATOR", "ROTAVATOR", "BALER", "WEEDER", "HARVESTER",
    )
    private val TROLLEY_PROFILE_CODES = setOf("TROLLEY")
    private val BOLERO_PROFILE_CODES = setOf("BOLERO", "MAHINDRA_BOLERO")
    private val DCM_PROFILE_CODES = setOf("DCM", "EICHER_DCM")
    private val PUMP_PROFILE_CODES = setOf("FERTILIZER_PUMP", "PUMP")
    private val DRONE_PROFILE_CODES = setOf("DRONE")

    private val TRACTOR_WORK_VEHICLE_CODES = setOf(
        "TRACTOR", "CULTIVATOR", "ROTAVATOR", "BALER", "TROLLEY", "WEEDER",
        "FERTILIZER_PUMP", "HARVESTER", "DRONE", "PUMP",
        "JD_TRACTOR_2W", "JD_TRACTOR_4W",
    )
    private val TRANSPORT_VEHICLE_CODES = setOf(
        "BOLERO", "DCM", "MAHINDRA_BOLERO", "EICHER_DCM",
    )

    fun resolveVehicleWorkProfile(code: String?): VehicleWorkProfile? {
        if (code.isNullOrBlank()) return null
        val c = code.uppercase()
        return when {
            c in TRACTOR_PROFILE_CODES -> VehicleWorkProfile.TRACTOR
            c in TROLLEY_PROFILE_CODES -> VehicleWorkProfile.TROLLEY
            c in BOLERO_PROFILE_CODES -> VehicleWorkProfile.BOLERO
            c in DCM_PROFILE_CODES -> VehicleWorkProfile.DCM
            c in PUMP_PROFILE_CODES -> VehicleWorkProfile.PUMP
            c in DRONE_PROFILE_CODES -> VehicleWorkProfile.DRONE
            else -> null
        }
    }

    fun categoryShowsVehiclePicker(category: String): Boolean =
        category in setOf("tractor_work", "transport", "vehicle_ops")

    fun filterVehiclesForCategory(
        category: String,
        vehicles: List<VehicleTypeOption>,
    ): List<VehicleTypeOption> {
        val active = vehicles.filter { it.isActive }
        return when (category) {
            "transport" -> active.filter { it.code.uppercase() in TRANSPORT_VEHICLE_CODES }
            "tractor_work" -> active.filter { it.code.uppercase() in TRACTOR_WORK_VEHICLE_CODES }
            else -> active
        }
    }

    fun parseFromComments(comments: String?): Pair<VehicleWorkDetails?, String> {
        if (comments.isNullOrBlank()) return null to ""
        val start = comments.indexOf(MARKER_START)
        val end = comments.indexOf(MARKER_END)
        if (start == -1 || end == -1 || end <= start) return null to comments
        val raw = comments.substring(start + MARKER_START.length, end).trim()
        val free = (comments.substring(0, start) + comments.substring(end + MARKER_END.length)).trim()
        return try {
            val details = json.decodeFromString<VehicleWorkDetails>(raw)
            if (details.profile.isBlank()) null to comments else details to free
        } catch (_: Exception) {
            null to comments
        }
    }

    fun mergeIntoComments(freeComments: String, details: VehicleWorkDetails?): String? {
        val free = freeComments.trim()
        if (details == null) return free.ifBlank { null }
        val block = "$MARKER_START${json.encodeToString(details)}$MARKER_END"
        return if (free.isBlank()) block else "$block\n$free"
    }
}

data class VehicleTypeOption(
    val id: String,
    val name: String,
    val code: String,
    val isActive: Boolean = true,
)

data class CropTypeOption(
    val id: String,
    val name: String,
    val code: String,
)
