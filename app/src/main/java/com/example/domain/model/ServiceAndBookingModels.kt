package com.example.domain.model

enum class BookingStatus {
    REQUESTED,
    SCREENING,
    AWAITING_MATCH,
    ACCEPTED,
    EN_ROUTE,
    ARRIVED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED,
    DISPUTED,
}

enum class RiskSeverity {
    LOW,
    MODERATE,
    HIGH_CLINICAL_REVIEW,
    EMERGENCY_CALL_1122,
}

// Core Entity 19: ServiceCatalogueItem
data class ServiceCatalogueItem(
    val id: String,
    val titleEn: String,
    val titleUr: String,
    val activityClass: HomigoActivityClass,
    val isClinicalNursing: Boolean,
    val requiredRole: ProfessionalRole,
    val requiredTaskCode: String,
    val inclusions: List<String>,
    val exclusions: List<String>,
    val prerequisites: List<String>,
    val basePricePkr: Double,
    val durationMinutes: Int,
    val emergencyLimitationNotice: String,
    val isP0GatedDisabled: Boolean = true,
    val isDemo: Boolean = true,
)

// Core Entity 20: ServiceZone
data class ServiceZone(
    val id: String,
    val cityName: String,
    val provinceOrTerritory: String, // e.g., "ICT", "Punjab"
    val regulatorCode: String, // "IHRA", "PHC"
    val emergencyNumber: String = "1122",
    val isActiveZone: Boolean,
)

// Core Entity 21: Availability
data class Availability(
    val id: String,
    val professionalId: String,
    val dayOfWeekIso: Int,
    val startHour24: Int,
    val endHour24: Int,
    val maxTravelRadiusKm: Int,
    val minRestMinutesBetweenShifts: Int = 60,
    val blackoutDateIsos: Set<String> = emptySet(),
    val isDemo: Boolean = true,
)

// Core Entity 22: Assessment
data class Assessment(
    val id: String,
    val patientId: String,
    val bookingId: String?,
    val assessorAccountId: String,
    val isPreServiceTriage: Boolean,
    val symptoms: List<String>,
    val redFlagsDetected: List<String>,
    val allergiesReviewed: Boolean,
    val riskSeverity: RiskSeverity,
    val notes: String,
    val version: Int = 1,
    val recordedAtUtc: Long,
    val isDemo: Boolean = true,
)

// Core Entity 23: Booking
data class Booking(
    val id: String,
    val patientId: String,
    val bookedByAccountId: String,
    val assignedProfessionalId: String?,
    val partnerOrganisationId: String?,
    val serviceCatalogueItemId: String,
    val serviceZoneId: String,
    val status: BookingStatus,
    val scheduledStartUtc: Long,
    val scheduledEndUtc: Long,
    val packageType: String, // VISIT, HOURLY, FULL_DAY, OVERNIGHT, MULTIDAY, RECURRING
    val maskedAddressSummary: String,
    val arrivalOtpCode: String?,
    val twoIdentifierVerified: Boolean = false,
    val isDemo: Boolean = true,
    val createdAtUtc: Long,
)

// Core Entity 24: BookingEvent (Append-only state transition timeline)
data class BookingEvent(
    val id: String,
    val bookingId: String,
    val previousStatus: BookingStatus?,
    val newStatus: BookingStatus,
    val actorAccountId: String,
    val reasonCode: String,
    val explanation: String,
    val timestampUtc: Long,
    val isDemo: Boolean = true,
)
