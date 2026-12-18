package com.example.data.model

enum class ProductCategory(
    val id: String,
    val labelMobile: String,
    val labelExpanded: String,
    val subtitleExpanded: String,
    val skuCountBadge: String,
    val isCrimsonAccent: Boolean = false
) {
    MICROCONTROLLERS(
        id = "microcontrollers",
        labelMobile = "Microcontrollers",
        labelExpanded = "Microcontrollers",
        subtitleExpanded = "Arduino UNO, ESP32-S3, STM32F4",
        skuCountBadge = "42 SKUs"
    ),
    SENSORS(
        id = "sensors",
        labelMobile = "Sensors & Vision",
        labelExpanded = "Sensors & Vision",
        subtitleExpanded = "IR, LiDAR, Ultrasonic, Piezo",
        skuCountBadge = "36 SKUs"
    ),
    ACTUATORS(
        id = "actuators",
        labelMobile = "Actuators",
        labelExpanded = "Actuators & Servos",
        subtitleExpanded = "25kg Servos, Brushless, Stepper",
        skuCountBadge = "28 SKUs",
        isCrimsonAccent = true
    ),
    POWER(
        id = "power",
        labelMobile = "Power & LCDs",
        labelExpanded = "Power & Displays",
        subtitleExpanded = "I2C LCDs, LED Strips, LiPo Packs",
        skuCountBadge = "31 SKUs"
    )
}

enum class SortOption {
    POPULAR,
    PRICE_LOW_TO_HIGH,
    PRICE_HIGH_TO_LOW,
    RATING
}

enum class PaymentMethod(
    val id: String,
    val labelShort: String,
    val labelFull: String,
    val receiptLabel: String,
    val telemetryLabel: String
) {
    UPI(
        id = "upi",
        labelShort = "UPI / QR",
        labelFull = "UPI / QR",
        receiptLabel = "UPI / QR Instant",
        telemetryLabel = "UPI"
    ),
    CARD(
        id = "card",
        labelShort = "Card",
        labelFull = "Card",
        receiptLabel = "Credit / Debit Card",
        telemetryLabel = "Card"
    ),
    NETBANKING(
        id = "netbanking",
        labelShort = "NetBank",
        labelFull = "NetBanking",
        receiptLabel = "NetBanking NEFT / IMPS",
        telemetryLabel = "NetBanking"
    );

    companion object {
        fun fromId(id: String): PaymentMethod = entries.firstOrNull { it.id == id } ?: UPI
    }
}

enum class PinAccent {
    CYAN,
    CRIMSON,
    EMERALD,
    SLATE
}

data class PinSpec(
    val label: String,
    val function: String,
    val accent: PinAccent
)

data class ProductSpecRow(
    val parameterMobile: String,
    val parameterExpanded: String,
    val valueMobile: String,
    val valueExpanded: String,
    val notes: String,
    val highlightCyan: Boolean = false
)

data class Product(
    val id: String,
    val sku: String,
    val revision: String,
    val titleMobile: String,
    val titleFull: String,
    val shortTitle: String,
    val category: ProductCategory,
    val priceInr: Int,
    val bulkPriceInr: Int,
    val rating: Double,
    val reviewCount: Int,
    val stockUnits: Int,
    val imageUrl: String,
    val summaryMobile: String,
    val summaryExpanded: String,
    val chipsMobile: List<String>,
    val chipsExpanded: List<String>,
    val detailChips: List<String>,
    val specs: List<ProductSpecRow>,
    val pinoutTitle: String,
    val pinoutSummaryMobile: String,
    val pinoutSummaryExpanded: String,
    val pinoutImageUrl: String? = null,
    val pinoutLeftPins: List<PinSpec> = emptyList(),
    val pinoutRightPins: List<PinSpec> = emptyList(),
    val pinoutBadges: List<Pair<String, Boolean>> = emptyList() // label to isCrimson
) {
    fun unitPriceForQuantity(quantity: Int): Int = if (quantity >= 10) bulkPriceInr else priceInr
}

data class CartLineItem(
    val product: Product,
    val quantity: Int
) {
    val unitPriceInr: Int get() = product.unitPriceForQuantity(quantity)
    val lineTotalInr: Int get() = unitPriceInr * quantity
}

data class OrderLineSnapshot(
    val productId: String,
    val title: String,
    val sku: String,
    val imageUrl: String,
    val quantity: Int,
    val unitPriceInr: Int
) {
    val lineTotalInr: Int get() = unitPriceInr * quantity
}

data class OrderRecord(
    val orderId: String,
    val orderNumber: String,
    val awbCode: String,
    val placedTimeIst: String,
    val shippingAddress: String,
    val gstin: String,
    val paymentMethod: PaymentMethod,
    val totalInr: Int,
    val itemCount: Int,
    val items: List<OrderLineSnapshot>,
    val createdAtMillis: Long
)
