package com.example.data.catalog

import com.example.data.model.PinAccent
import com.example.data.model.PinSpec
import com.example.data.model.Product
import com.example.data.model.ProductCategory
import com.example.data.model.ProductSpecRow

object HardwareCatalog {

    const val DEFAULT_SHIPPING_ADDRESS = "IIT Bombay Robotics Lab, Powai, Mumbai 400076"
    const val FEATURED_PRODUCT_ID = "esp32-wroom-32"

    const val HERO_IMAGE_URL =
        "https://lh3.googleusercontent.com/aida/ALJJyrDS6oQ1_uIugsOWAhRSK3BAw_rcseDDDxn0mAcZ7q84TTOXEBKh4ZgpJPaIuhsr84Z7HR-XNGVeQ6x8iGNNyz7Q6QmKZ1JTT2j2YVlVFFUL9IJzMtMFzzhfLCZwZYyVSxXMf47Kl6uh_xsR-ICrB6O1RcQhuZEqnapbCvleFb7qrKcJXuty2TXjBQW0i7cZQRuhGLvm8HH1UlCOhl1JccVPVkMsmgozilZezRh2F5Fcbszrf955QKlQ3LY"

    private const val ESP32_IMAGE_URL =
        "https://lh3.googleusercontent.com/aida/ALJJyrDY3gG08TCOyafFdShz-DMORiG1Usl_KwGAZZlKR1PDHLDBQq5GXT3vFe2PYrvNKiWeiduw7IcZzBXx6eT0cK1VnmvjYApLDAjVSHhdJJDqQNF36MxhnwKLsxKPbhJmeVtIuwrQVIYpMjYA-KBoZ8ufQpTqD80oKScZ_FuIl89nBnK1o0Ed9LhncsDaSTiJXTI7F_u9vZBk7GTSZAMDWoG8LRoaVbU5_tCydE1MEIexuUoZ-6Lr8tW6cgk"

    private const val ESP32_PINOUT_URL =
        "https://lh3.googleusercontent.com/aida/ALJJyrBM86w0YtTOaVj0R15awpwY4QGcfibW_pouifOfuxSYmqvFLn7w7q4_YNwa3ZHLHNAEBae9AU724BBTTIUisP6Hyo-9Er3Iqt8e7hyv-MUlJiZgArfpYMjuQWF-26wAdlXCxS2IHvGGHsNB-LbqF8bmprPfFJp_MwT0EnbP-05uP_zQkS8M12Hdtt0jDZd1eUdvKutXQUl_u5-hAfd3zpKk4zjqVqj9pXjFkNW2Z97rbthTx1XOoHKuBEM4_4Bw"

    private const val ARDUINO_IMAGE_URL =
        "https://lh3.googleusercontent.com/aida/ALJJyrB1WIAn73Z_gaUzanlPDlyC2PofWivLGNQbSwXihU72vLQSgDfrDnGFgpJDVeA4azMtzoT5oD-TXGeh24Fi7xiwYo5ycuGsoqUOSXEj5UCr_P_OphWF2D346m4E0QPl_SMRB0wbxG7UGQ_rRUdzjVS5ueRcBoQu-G1GHrSINw6EnpPsIFrJVyWahnScQY2E9cOY5eL8DleORnGznoFFTSoQ9P13oZpNTgoFo0UgzOoXogYvBdvotBcSdynAHeQ"

    private const val SERVO_IMAGE_URL =
        "https://lh3.googleusercontent.com/aida/ALJJyrCAqtdJtS7yRjr9meW6sRQbC6aJvL9J0abYQQiGf2KStEdvVQE6iM_wXA3QkchTsyzdGwtLqODfYMycHR2bCLIJqWG65naKzRyKRfFeb-m_j8a9uKpOekpnunpJhhnBVMWcc8wXafan5UyxtOZKNWzRQv_3Doe9Ck1_Pb3svcW6U5ASImVWE4sRL2uWuBmtBNIt1P2bQJTVqHE-RnfURezlWFM7A_1NW0Be2q8Yt3Mi42_wsNJ-6mtM"

    private const val PIEZO_IMAGE_URL =
        "https://lh3.googleusercontent.com/aida/ALJJyrDzBOFEC_yFsUgFbgSvn8pJLFugE9OKXd_IyvqRBQXx0CR1ik7_X4hrzXamTtc6QrH4usp9a4NNZ-4B-3OBLfkFWoMEeCLAjdfJSlZbTfKu4eA-ZhX2r10sbbxsys8DyW-XJTKxFJOWbYsXjNBsSYV8pBadt2FBOr9k2juXukz-fBMrdfxR1YwZniRFEl1RsMJxZ38DeVXSdT4KDt_Dq3-uUMC0HS0Gy_o6Ii6itqqtcegsNwVr1eyypA"

    private const val LCD_IMAGE_URL =
        "https://lh3.googleusercontent.com/aida/ALJJyrAIA-dLsLBlBl6Sh5HYYNBkdLO_Lydvh1DnjIgIDa_UitNNhwJnODzHLdWbnM8ouK0VfWptw-6ZDRcMwJfwGL2ZMDhyffcsR8NqODSH9SE9YphZK6weX5y6eGy04EKVM_axA7luNUxzQdOHBDaSnyoPCKBmS1hwpM3nFcsagKTGhGWthmAVtrSRGhpixWPoj82rm877kvqR3Xr4wGL60zjflrRV46VxfI-td1MXGGALe3cV6gubFQ"

    private const val IR_ARRAY_IMAGE_URL =
        "https://lh3.googleusercontent.com/aida/ALJJyrCCit37nvKADz-IyLp1LkSbN4OFA0I9J7TbntRjfppJilKc1NCqfXBeklRtmbjtCOLHTpshmIoSGw-5ZcUfZgNmq0_CJyQ4dO-CtRlNitb8Bz8YsLZjLLRjqBKDrLXiOvXkXA5fVL5eYIePnse6uWBzQlSGQVyj25Pn8SVaRDcCC8U_x-epm6RyuJceTempd31u2Bu_p1SYgygB6GcWT2AtvrblvnAdAXjT73wmZDoVOWOSuE7DkA"

    // Default initial cart matches the 3 items (₹1,409) in Cart___Checkout__Mobile_.html
    val initialCartProductIds: List<String> = listOf(
        "esp32-wroom-32",
        "servo-25kg",
        "lcd-16x2-i2c"
    )

    val products: List<Product> = listOf(
        Product(
            id = "esp32-wroom-32",
            sku = "RC-MCU-ESP32W",
            revision = "REV 3.1",
            titleMobile = "ESP32-WROOM-32 Dev Board",
            titleFull = "ESP32-WROOM-32 Dev Board",
            shortTitle = "ESP32-WROOM-32",
            category = ProductCategory.MICROCONTROLLERS,
            priceInr = 271,
            bulkPriceInr = 245,
            rating = 4.9,
            reviewCount = 128,
            stockUnits = 142,
            imageUrl = ESP32_IMAGE_URL,
            summaryMobile = "Dual-core Xtensa LX6 @ 240MHz with WiFi, BLE 5.0, USB-C bridge, and 38 exposed GPIOs.",
            summaryExpanded = "Dual-core Tensilica Xtensa LX6 microcontroller running up to 240MHz with integrated 2.4GHz WiFi, Bluetooth LE 4.2/5.0, CP2102 USB-C bridge, and 38 exposed GPIO pins.",
            chipsMobile = listOf("3.3V", "WiFi/BLE"),
            chipsExpanded = listOf("3.3V Logic", "WiFi / UART", "12g"),
            detailChips = listOf("3.3V Logic", "240MHz", "4MB Flash", "USB-C"),
            specs = listOf(
                ProductSpecRow(
                    parameterMobile = "MCU",
                    parameterExpanded = "Microcontroller",
                    valueMobile = "Xtensa LX6 Dual-Core",
                    valueExpanded = "ESP32-WROOM-32 (Xtensa LX6)",
                    notes = "Dual-core 32-bit @ 240MHz"
                ),
                ProductSpecRow(
                    parameterMobile = "Memory",
                    parameterExpanded = "Memory",
                    valueMobile = "4MB Flash / 520KB SRAM",
                    valueExpanded = "4MB SPI Flash / 520KB SRAM",
                    notes = "448KB ROM for boot & core"
                ),
                ProductSpecRow(
                    parameterMobile = "Voltage",
                    parameterExpanded = "Operating Voltage",
                    valueMobile = "3.3V Logic (5V USB-C)",
                    valueExpanded = "3.3V Logic (5V USB-C Input)",
                    notes = "AMS1117-3.3 LDO onboard",
                    highlightCyan = true
                ),
                ProductSpecRow(
                    parameterMobile = "Interfaces",
                    parameterExpanded = "Bus Interfaces",
                    valueMobile = "UART / SPI / I2C / PWM",
                    valueExpanded = "3x UART, 3x SPI, 2x I2C, 16x PWM",
                    notes = "12-bit SAR ADC (18 channels)"
                ),
                ProductSpecRow(
                    parameterMobile = "Dimensions",
                    parameterExpanded = "Dimensions & Weight",
                    valueMobile = "51.5 × 28.3 mm • 12g",
                    valueExpanded = "51.5 × 28.3 × 11.2 mm • 12g",
                    notes = "2.54mm breadboard-friendly pitch"
                )
            ),
            pinoutTitle = "38-Pin GPIO Mapping",
            pinoutSummaryMobile = "38-pin layout. Default I2C: SDA 21 / SCL 22.",
            pinoutSummaryExpanded = "All digital GPIOs operate strictly at 3.3V logic levels. Strapping pins (GPIO0, GPIO2, GPIO12, GPIO15) control boot mode; avoid pulling GPIO12 high during reset.",
            pinoutImageUrl = ESP32_PINOUT_URL,
            pinoutBadges = listOf(
                "I2C Default: SDA 21 / SCL 22" to false,
                "Input-Only: GPIO 34–39" to true
            )
        ),
        Product(
            id = "arduino-uno-r4",
            sku = "RC-MCU-UNOR4W",
            revision = "REV 4.0",
            titleMobile = "Arduino UNO R4 WiFi",
            titleFull = "Arduino UNO R4 WiFi",
            shortTitle = "UNO R4 WiFi",
            category = ProductCategory.MICROCONTROLLERS,
            priceInr = 2360,
            bulkPriceInr = 2150,
            rating = 4.9,
            reviewCount = 94,
            stockUnits = 58,
            imageUrl = ARDUINO_IMAGE_URL,
            summaryMobile = "32-bit Renesas RA4M1 MCU with ESP32-S3 co-processor, Qwiic header, CAN bus, and 12×8 LED matrix.",
            summaryExpanded = "32-bit ARM Cortex-M4 Renesas RA4M1 MCU at 48MHz paired with an ESP32-S3 WiFi/BLE co-processor, addressable 12×8 LED matrix, 12-bit DAC, CAN bus, and 6–24V barrel input.",
            chipsMobile = listOf("5V/24V", "Qwiic"),
            chipsExpanded = listOf("5V / 24V In", "Qwiic / CAN", "25g"),
            detailChips = listOf("5V Logic", "48MHz M4", "12×8 Matrix", "CAN Bus"),
            specs = listOf(
                ProductSpecRow("MCU", "Microcontroller", "Renesas RA4M1 M4", "Renesas RA4M1 + ESP32-S3", "48MHz Cortex-M4 + FPU"),
                ProductSpecRow("Memory", "Memory", "256KB Flash / 32KB RAM", "256KB Flash / 32KB SRAM", "8KB onboard EEPROM"),
                ProductSpecRow("Voltage", "Operating Voltage", "5V Logic (6–24V VIN)", "5V Logic (6–24V DC Barrel)", "Buck regulator onboard", true),
                ProductSpecRow("Interfaces", "Bus Interfaces", "UART / SPI / I2C / CAN", "UART, SPI, I2C, CAN, Qwiic", "14-bit ADC + 12-bit DAC"),
                ProductSpecRow("Dimensions", "Dimensions & Weight", "68.9 × 53.3 mm • 25g", "68.9 × 53.3 × 13.0 mm • 25g", "Classic UNO R3 shield footprint")
            ),
            pinoutTitle = "UNO R4 Header & Qwiic",
            pinoutSummaryMobile = "5V tolerant I/O header. Dedicated 3.3V Qwiic I2C port.",
            pinoutSummaryExpanded = "Maintains full mechanical compatibility with UNO shields. CAN bus is exposed on D4 (CANTX0) and D5 (CANRX0); Qwiic operates strictly at 3.3V on Wire1.",
            pinoutLeftPins = listOf(
                PinSpec("VIN", "6–24V DC In", PinAccent.CRIMSON),
                PinSpec("5V / 3V3", "Regulated Rail", PinAccent.CRIMSON),
                PinSpec("GND", "Common Ground", PinAccent.SLATE),
                PinSpec("A0–A3", "14-bit ADC / DAC", PinAccent.CYAN),
                PinSpec("A4 / A5", "SDA / SCL (Wire)", PinAccent.EMERALD)
            ),
            pinoutRightPins = listOf(
                PinSpec("D13–D11", "SCK / MISO / MOSI", PinAccent.CYAN),
                PinSpec("D10–D9", "PWM / SPI CS", PinAccent.CYAN),
                PinSpec("D5 / D4", "CANRX / CANTX", PinAccent.EMERALD),
                PinSpec("D1 / D0", "TX / RX (Serial1)", PinAccent.CYAN),
                PinSpec("QWIIC", "3.3V Wire1 I2C", PinAccent.EMERALD)
            ),
            pinoutBadges = listOf(
                "CAN Bus: D4 TX / D5 RX" to false,
                "Qwiic Rail: 3.3V Only" to true
            )
        ),
        Product(
            id = "servo-25kg",
            sku = "RC-ACT-DS3225",
            revision = "REV 2.4",
            titleMobile = "High-Torque 25kg Servo",
            titleFull = "High-Torque 25kg Servo",
            shortTitle = "25kg CNC Servo",
            category = ProductCategory.ACTUATORS,
            priceInr = 939,
            bulkPriceInr = 849,
            rating = 4.8,
            reviewCount = 76,
            stockUnits = 84,
            imageUrl = SERVO_IMAGE_URL,
            summaryMobile = "CNC aluminum brushless actuator with hardened steel gear train, 270° travel, and IP67 seals.",
            summaryExpanded = "CNC-machined anodized aluminum middle shell with hardened stainless steel gear train, dual ball bearings, waterproof IP67 rubber O-rings, and 25 kg·cm stall torque at 6.8V.",
            chipsMobile = listOf("6.0–8.4V", "270°"),
            chipsExpanded = listOf("6.0–8.4V", "PWM / 270°", "64g"),
            detailChips = listOf("25 kg·cm", "6.0–8.4V", "270° PWM", "IP67"),
            specs = listOf(
                ProductSpecRow("Torque", "Stall Torque", "24.5 kg·cm @ 6.8V", "21 kg·cm @ 5V / 25 kg·cm @ 6.8V", "±5% factory dynamometer tested"),
                ProductSpecRow("Speed", "Operating Speed", "0.13 s / 60° @ 6.8V", "0.15 s/60° (5V) • 0.13 s/60° (6.8V)", "No-load angular velocity"),
                ProductSpecRow("Voltage", "Operating Voltage", "6.0–8.4V DC (2S LiPo)", "4.8V–6.8V Nominal / 8.4V Max", "Use external BEC (≥3A peak)", true),
                ProductSpecRow("Control", "Control Signal", "PWM 500–2500 µs", "PWM 50–330Hz (500–2500 µs)", "270° proportional angle range"),
                ProductSpecRow("Dimensions", "Dimensions & Weight", "40 × 20 × 40.5 mm • 64g", "40.0 × 20.0 × 40.5 mm • 64g", "25T metal spline horn included")
            ),
            pinoutTitle = "3-Pin JR Servo Lead",
            pinoutSummaryMobile = "Standard 2.54mm JR plug. Dead band width: 3 µs.",
            pinoutSummaryExpanded = "Never power directly from an MCU 5V pin. Route VCC through a dedicated 2S LiPo or 6.8V/5A UBEC and tie servo GND to the controller GND reference.",
            pinoutLeftPins = listOf(
                PinSpec("WHITE", "PWM Signal (3.3–5V)", PinAccent.CYAN),
                PinSpec("RED", "VCC +6.0 to +8.4V", PinAccent.CRIMSON),
                PinSpec("BLACK", "GND Reference", PinAccent.SLATE)
            ),
            pinoutRightPins = listOf(
                PinSpec("500 µs", "0° Hard Stop", PinAccent.EMERALD),
                PinSpec("1500 µs", "135° Center", PinAccent.CYAN),
                PinSpec("2500 µs", "270° Max Travel", PinAccent.EMERALD)
            ),
            pinoutBadges = listOf(
                "Spline: 25T M3 Aluminum" to false,
                "Peak Stall: 3.2A (Use BEC)" to true
            )
        ),
        Product(
            id = "piezo-disc-35mm",
            sku = "RC-SEN-PZO35X",
            revision = "REV 1.2",
            titleMobile = "35mm Piezo Disc Pack (5x)",
            titleFull = "35mm Piezoelectric Disc Pack (5x)",
            shortTitle = "35mm Piezo (5x)",
            category = ProductCategory.SENSORS,
            priceInr = 145,
            bulkPriceInr = 125,
            rating = 4.7,
            reviewCount = 61,
            stockUnits = 310,
            imageUrl = PIEZO_IMAGE_URL,
            summaryMobile = "High-sensitivity acoustic & impact transducers with pre-soldered 100mm tinned copper leads.",
            summaryExpanded = "Pack of 5 precision brass-backed 35mm piezoelectric ceramic discs engineered for knock sensing, contact microphones, vibration telemetry, and low-current acoustic alerts.",
            chipsMobile = listOf("0–15V", "Analog"),
            chipsExpanded = listOf("0–15V Peak", "Analog ADC", "18g"),
            detailChips = listOf("35mm Brass", "0–15V Peak", "2.6 kHz", "Pack of 5"),
            specs = listOf(
                ProductSpecRow("Element", "Transducer Type", "35mm Brass / PZT", "35mm Brass Plate + PZT Ceramic", "0.52mm total disc thickness"),
                ProductSpecRow("Frequency", "Resonant Frequency", "2.6 ± 0.5 kHz", "2.6 kHz ± 0.5 kHz", "Capacitance 30 nF ± 30%"),
                ProductSpecRow("Voltage", "Output / Drive", "0–15V Peak (Analog)", "30Vpp Max Input / 0–15V Impact", "Clamp ADC with 1MΩ + Zener", true),
                ProductSpecRow("Leads", "Wire Termination", "100mm Pre-Soldered", "100mm 28AWG Red/Black Tinned", "Strain-relieved solder joint"),
                ProductSpecRow("Pack", "Pack Weight", "5 Discs • 18g", "5× Matched Elements • 18g total", "ESD anti-static pouch")
            ),
            pinoutTitle = "2-Lead Transducer Interface",
            pinoutSummaryMobile = "Red connects to ceramic center; Black connects to brass ring.",
            pinoutSummaryExpanded = "When sampling impacts on a 3.3V ESP32 ADC, place a 1MΩ resistor in parallel across the leads and a 3.3V Zener diode to clamp high-voltage transient spikes.",
            pinoutLeftPins = listOf(
                PinSpec("RED (+)", "Ceramic Center Disc", PinAccent.CRIMSON),
                PinSpec("BLK (−)", "Outer Brass Plate", PinAccent.SLATE)
            ),
            pinoutRightPins = listOf(
                PinSpec("R1", "1MΩ Parallel Bleed", PinAccent.CYAN),
                PinSpec("D1", "3.3V Zener Clamp", PinAccent.EMERALD)
            ),
            pinoutBadges = listOf(
                "ADC Protection Recommended" to true,
                "Resonance: 2.6 kHz" to false
            )
        ),
        Product(
            id = "lcd-16x2-i2c",
            sku = "RC-DSP-LCD162",
            revision = "REV 2.0",
            titleMobile = "I2C 16x2 Backlit LCD Module",
            titleFull = "I2C 16x2 Backlit LCD Module",
            shortTitle = "I2C 16x2 LCD",
            category = ProductCategory.POWER,
            priceInr = 199,
            bulkPriceInr = 175,
            rating = 4.8,
            reviewCount = 112,
            stockUnits = 205,
            imageUrl = LCD_IMAGE_URL,
            summaryMobile = "High-contrast cyan character display with pre-soldered PCF8574 I2C backpack and trimpot.",
            summaryExpanded = "16-column × 2-row HD44780-compatible alphanumeric LCD with high-contrast LED backlight, onboard PCF8574 I2C expander reducing wiring to 2 signal lines, and rear contrast potentiometer.",
            chipsMobile = listOf("5.0V", "I2C"),
            chipsExpanded = listOf("5.0V DC", "I2C (0x27)", "32g"),
            detailChips = listOf("5.0V DC", "I2C 0x27", "16×2 Chars", "Backlit"),
            specs = listOf(
                ProductSpecRow("Display", "Display Format", "16 × 2 Characters", "16 Columns × 2 Rows (5×8 Dots)", "HD44780 controller compatible"),
                ProductSpecRow("Expander", "I2C Controller", "PCF8574T (0x27)", "PCF8574T (0x27 default, 0x20–0x27)", "Solder pads A0/A1/A2 configurable"),
                ProductSpecRow("Voltage", "Operating Voltage", "5.0V DC (20mA)", "4.8V–5.2V DC • ~20mA Backlit", "Use level shifter for 3.3V I2C", true),
                ProductSpecRow("Interfaces", "Bus Interface", "2-Wire I2C (100kHz)", "4-Pin Header: GND/VCC/SDA/SCL", "Rear blue trimpot for contrast"),
                ProductSpecRow("Dimensions", "Dimensions & Weight", "80 × 36 mm • 32g", "80.0 × 36.0 × 18.5 mm • 32g", "4× M3 corner mounting holes")
            ),
            pinoutTitle = "4-Pin I2C Backpack Header",
            pinoutSummaryMobile = "Default I2C address 0x27. Jumper enables LED backlight.",
            pinoutSummaryExpanded = "Connect SDA and SCL directly to Arduino A4/A5. For ESP32 3.3V boards, use a bidirectional logic level shifter on SDA/SCL while supplying 5V to VCC for crisp contrast.",
            pinoutLeftPins = listOf(
                PinSpec("1 • GND", "Ground (0V)", PinAccent.SLATE),
                PinSpec("2 • VCC", "+5.0V Power", PinAccent.CRIMSON),
                PinSpec("3 • SDA", "I2C Data Line", PinAccent.CYAN),
                PinSpec("4 • SCL", "I2C Clock Line", PinAccent.CYAN)
            ),
            pinoutRightPins = listOf(
                PinSpec("A0–A2", "Addr Jumpers (0x27)", PinAccent.EMERALD),
                PinSpec("VR1", "Contrast Trimpot", PinAccent.SLATE),
                PinSpec("LED JP", "Backlight Enable", PinAccent.EMERALD),
                PinSpec("M3 ×4", "75 × 31 mm Mount", PinAccent.SLATE)
            ),
            pinoutBadges = listOf(
                "Default Addr: 0x27" to false,
                "5V Supply Required" to true
            )
        ),
        Product(
            id = "ir-sensor-array",
            sku = "RC-SEN-IR8CH",
            revision = "REV 3.0",
            titleMobile = "Infrared Obstacle Sensor Array",
            titleFull = "Infrared Obstacle Sensor Array",
            shortTitle = "8-Ch IR Array",
            category = ProductCategory.SENSORS,
            priceInr = 319,
            bulkPriceInr = 285,
            rating = 4.9,
            reviewCount = 83,
            stockUnits = 126,
            imageUrl = IR_ARRAY_IMAGE_URL,
            summaryMobile = "8-channel high-speed IR reflectance & proximity array with per-channel indicator LEDs.",
            summaryExpanded = "Precision 8-channel TCRT5000 infrared reflectance and edge-detection bar featuring 9.5mm emitter spacing, individual cyan status LEDs, emitter enable pin, and dual digital/analog output.",
            chipsMobile = listOf("3.3–5V", "8-Ch"),
            chipsExpanded = listOf("3.3–5.0V", "Digital 8-Ch", "14g"),
            detailChips = listOf("3.3–5.0V", "8-Channel", "9.5mm Pitch", "2–30mm"),
            specs = listOf(
                ProductSpecRow("Channels", "Sensor Elements", "8× 940nm IR Pairs", "8× TCRT5000 940nm Phototransistor", "9.525mm (0.375\") pitch"),
                ProductSpecRow("Range", "Detection Distance", "2–30 mm (Opt. 5mm)", "Optimal 3–8 mm • Max 30 mm", "High-speed line & edge tracking"),
                ProductSpecRow("Voltage", "Operating Voltage", "3.3V–5.0V DC", "3.3V–5.0V DC • 100mA all LEDs", "3.3V ESP32 & 5V UNO native", true),
                ProductSpecRow("Output", "Signal Output", "8× Digital (Active Low)", "8× Comparator Digital + IR EN", "PWM dimming via LEDON pin"),
                ProductSpecRow("Dimensions", "Dimensions & Weight", "74.9 × 12.7 mm • 14g", "74.9 × 12.7 × 4.2 mm • 14g", "2× M2.5 mounting slots")
            ),
            pinoutTitle = "10-Pin Sensor Bar Header",
            pinoutSummaryMobile = "8 digital outputs D1–D8 plus VCC, GND, and IR emitter enable.",
            pinoutSummaryExpanded = "Outputs pull LOW over reflective surfaces and HIGH over dark tracks. Leave IR_EN unconnected for continuous operation or pull LOW to save ~90mA in sleep mode.",
            pinoutLeftPins = listOf(
                PinSpec("VCC", "3.3V–5.0V Input", PinAccent.CRIMSON),
                PinSpec("GND", "Common Ground", PinAccent.SLATE),
                PinSpec("D1–D2", "Left Outer Pair", PinAccent.CYAN),
                PinSpec("D3–D4", "Left Inner Pair", PinAccent.CYAN)
            ),
            pinoutRightPins = listOf(
                PinSpec("D5–D6", "Right Inner Pair", PinAccent.CYAN),
                PinSpec("D7–D8", "Right Outer Pair", PinAccent.CYAN),
                PinSpec("LEDON", "Emitter PWM / EN", PinAccent.EMERALD),
                PinSpec("PITCH", "2.54mm Header", PinAccent.SLATE)
            ),
            pinoutBadges = listOf(
                "3.3V & 5V Native Logic" to false,
                "Active-Low Outputs" to false
            )
        )
    )

    fun getById(id: String): Product? = products.firstOrNull { it.id == id }
}
