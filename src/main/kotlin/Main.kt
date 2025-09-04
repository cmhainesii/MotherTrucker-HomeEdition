package com.tourian

import kotlinx.serialization.*
import kotlinx.serialization.json.*

// Helper functions
fun Int.red() = (this shr 16) and 0xFF
fun Int.green() = (this shr 8) and 0xFF
fun Int.blue() = this and 0xFF
fun Int.alpha() = (this shr 24) and 0xFF
fun Int.toHexRgb(): String {
    return String.format("#%06X", this and 0xFFFFFF)
}
fun argb(a: Int, r: Int, g: Int, b: Int): Int {
    return (a shl 24) or
            (r shl 16) or
            (g shl 8) or
            b
}


@Serializable
data class Engine(
    val brand: String,
    val power: Int
) {
    override fun toString(): String {
        return """
            |    Brand: $brand
            |    Power: $power
            """.trimMargin()
    }
}

@Serializable
data class Wheel(
    val tireBrand: String,
    val tireSize: Double,
    val rimStyle: String
) {
    override fun toString(): String {
        return """
            |    Tire Brand: $tireBrand
            |    Tire Size: $tireSize"
            |    Rim Style: $rimStyle
        """.trimMargin()
    }
}

@Serializable
data class Transmission(
    val brand: String,
    val manual: Boolean,
    val speeds: Int,
    val retarder: Boolean,
    val gearRatios: Pair<Double, Double>,
    val differential: Double
) {
    override fun toString(): String {
        return """
            |    Brand: $brand
            |    Type: ${if(manual) "Manual" else "Automatic"}
            |    Speeds: $speeds
            |    Retarder: ${if (retarder) "Yes" else "No"}
            |    First Gear Ratio: ${gearRatios.first}
            |    Last Gear Ratio: ${gearRatios.second}
            |    Differential: $differential
        """.trimMargin()
    }
}

@Serializable
data class FuelTank(
    val sizeGallons: Int
) {
    override fun toString(): String = "    Size: $sizeGallons gallons"
}

@Serializable
data class Paint(
    val design: String,
    val colors: MutableList<Int> = mutableListOf()
) {
    override fun toString(): String {

        var result = ""
        colors.forEachIndexed { index, color ->
            result = "$result${color.toHexRgb()}\n        "
        }

        return """
            |    Design: $design
            |    Colors: 
            |        $result
        """.trimMargin()
    }
}

@Serializable
data class Truck(
    val brand: String,
    var engine: Engine? = null,
    var transmission: Transmission? = null,
    var paint: Paint? = null,
    var wheel: Wheel? = null,
    var fuelTank: FuelTank? = null,
    val extras: MutableList<String> = mutableListOf()
) {
    override fun toString(): String {
        return """
            |$brand
            |Engine:
            |$engine
            |Transmission:
            |$transmission
            |Paint: 
            |$paint
            |Wheels:
            |$wheel
            |Fuel Tank:
            |$fuelTank
            |Extras:
            |    ${if (extras.isEmpty()) "None" else extras.joinToString("\n    ")}
            """.trimMargin()
    }
}

class TruckBuilder(private val truck: Truck) {
    fun setEngine(engine: Engine) = apply { truck.engine = engine }
    fun setTransmission(transmission: Transmission) = apply { truck.transmission = transmission }
    fun setPaint(paint: Paint) = apply { truck.paint = paint }
    fun setWheels(wheel: Wheel) = apply { truck.wheel = wheel }
    fun setFuelTank(sizeGallons: Int) = apply { truck.fuelTank = FuelTank(sizeGallons) }
    fun addExtra(extra: String) = apply { truck.extras.add(extra) }
    fun build(): Truck = truck
}

object TruckFactory {
    fun createTruck(brand: String): Truck {
        return when (brand.lowercase()) {
            "freightliner" -> Truck("Freightliner Cascadia")
            "peterbilt" -> Truck("Peterbilt 579")
            "kenworth" -> Truck("Kenworth W900")
            else -> throw IllegalArgumentException("Unknown truck brand: $brand")
        }
    }
}

object TransmissionFactory {
    fun createTransmission(id: String): Transmission {
        return when(id.uppercase()) {
            "EUSFO22E3" -> Transmission("Eaton", false, 18, true, 14.40 to 0.73, 3.25)
            "EUSFO20E3" -> Transmission("Eaton", false, 13, true, 12.29 to 0.73, 3.55)
            else -> throw IllegalArgumentException("Unknown transmission id: $id")
        }
    }
}

object WheelFactory {
    fun createWheel(id: String): Wheel {
        return when(id.uppercase()) {
            "MT01" -> Wheel("Vortex", 22.5, "Chrome")
            "MT02" -> Wheel("Standard", 24.0, "Standard")
            else -> throw IllegalArgumentException("Unknown wheel id: $id")
        }
    }
}

object EngineFactory {
    fun createEngine(id: String): Engine {
        return when(id.uppercase()) {
            "CX15605" -> Engine("Cummins", 605)
            "CX15565" -> Engine("Cummins", 565)
            else -> throw IllegalArgumentException("Unknown engine id: $id")
        }
    }
}

object PaintFactory {
    fun createPaint(id: String): Paint {
        return when (id.uppercase()) {
            "MT01" -> Paint("Solid", mutableListOf( argb(255,8,15, 141), argb(255, 185, 188, 21), argb(255, 164, 188, 41)))
            "MT02" -> Paint("Solid", mutableListOf( argb(255, 188, 0, 0)))
            else -> throw IllegalArgumentException("Unknown paint id: $id")
        }
    }
}


fun main() {
    val trucks = listOf(
        TruckBuilder(TruckFactory.createTruck("Kenworth"))
            .setEngine(EngineFactory.createEngine("cx15565"))
            .setTransmission(TransmissionFactory.createTransmission("EUSFO20E3"))
            .setPaint(PaintFactory.createPaint("MT02"))
            .setWheels(WheelFactory.createWheel("MT02"))
            .setFuelTank(275)
            .addExtra("Bull Bar")
            .addExtra("Roof Lights")
            .build(),

        TruckBuilder(TruckFactory.createTruck("FREIGHTLINER"))
            .setEngine(EngineFactory.createEngine("cx15605"))
            .setTransmission(TransmissionFactory.createTransmission("eusfo22E3"))
            .setPaint(PaintFactory.createPaint("mt01"))
            .setWheels(WheelFactory.createWheel("mt01"))
            .setFuelTank(275)
            .addExtra("Standard Sunshield")
            .addExtra("Elite Side Mirrors")
            .build()
    )

    val json = Json { prettyPrint = true }

    val jsonTrucks: MutableList<String> = mutableListOf()
    trucks.forEachIndexed { index, truck ->
        println("#${index + 1}: $truck\n")
        jsonTrucks.add(json.encodeToString(truck))
    }


    jsonTrucks.forEach { truck ->
        println(truck)
    }

}