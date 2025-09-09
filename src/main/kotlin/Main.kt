package com.tourian

import kotlinx.serialization.*
import kotlinx.serialization.json.*
import java.io.File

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
data class FuelTank(val sizeGallons: UInt)

@Serializable
data class Chasis(
    var fuelTank: FuelTank,
    var wheels: UInt,
    var drivenWheels: UInt
) {
    override fun toString(): String {
        return """
            |    Fuel Capacity: ${fuelTank.sizeGallons} gallons
            |    Configuration: ${wheels}x${drivenWheels}
        """.trimMargin()
    }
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
    var chasis: Chasis? = null,
    val extras: MutableList<String> = mutableListOf()
) {
    override fun toString(): String {
        return """
            |$brand
            |Engine:
            |$engine
            |Transmission:
            |$transmission
            |Chasis:
            |$chasis
            |Paint: 
            |$paint
            |Wheels:
            |$wheel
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
    fun setChasis(chasis: Chasis) = apply { truck.chasis = chasis }
    fun addExtra(extra: String) = apply { truck.extras.add(extra) }
    fun build(): Truck = truck
}

class TruckDSLBuilder(private val brand: String) {
    var engine: Engine? = null
    var transmission: Transmission? = null
    var paint: Paint? = null
    var wheel: Wheel? = null
    var chasis: Chasis? = null
    var extras: MutableList<String> = mutableListOf()

    fun engine(id: String) {
        this.engine = EngineFactory.createEngine(id)
    }

    fun transmission(id: String) {
        this.transmission = TransmissionFactory.createTransmission(id)
    }

    fun paint(id: String) {
        this.paint = PaintFactory.createPaint(id)
    }

    fun wheel(id: String) {
        this.wheel = WheelFactory.createWheel(id)
    }

    fun chasis(id: String) {
        this.chasis = ChasisFactory.createChasis(id)
    }

    fun extras(block: MutableList<String>.() -> Unit) {
        extras.apply(block)
    }

    fun build(): Truck = Truck(
        brand = brand,
        engine = engine,
        transmission = transmission,
        paint = paint,
        wheel = wheel,
        chasis = chasis,
        extras = extras
    )
}

fun truck(brand: String, block: TruckDSLBuilder.() -> Unit): Truck {
    return TruckDSLBuilder(brand).apply(block).build()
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

object ChasisFactory {
    fun createChasis(id: String): Chasis {
        return when (id.uppercase()) {
            "MT01" -> Chasis(FuelTank(240u), 6u,4u)
            "MT02" -> Chasis(FuelTank(240u), 4u, 2u)
            else -> throw IllegalArgumentException("Unknown chasis id: $id")
        }
    }
}


fun main() {
//    val trucks = listOf(
//        TruckBuilder(TruckFactory.createTruck("Kenworth"))
//            .setEngine(EngineFactory.createEngine("cx15565"))
//            .setTransmission(TransmissionFactory.createTransmission("EUSFO20E3"))
//            .setPaint(PaintFactory.createPaint("MT02"))
//            .setWheels(WheelFactory.createWheel("MT02"))
//            .setChasis(ChasisFactory.createChasis("MT02"))
//            .addExtra("Bull Bar")
//            .addExtra("Roof Lights")
//            .build(),
//
//        TruckBuilder(TruckFactory.createTruck("FREIGHTLINER"))
//            .setEngine(EngineFactory.createEngine("cx15605"))
//            .setTransmission(TransmissionFactory.createTransmission("eusfo22E3"))
//            .setPaint(PaintFactory.createPaint("mt01"))
//            .setWheels(WheelFactory.createWheel("mt01"))
//            .setChasis(ChasisFactory.createChasis("mt01"))
//            .addExtra("Standard Sunshield")
//            .addExtra("Elite Side Mirrors")
//            .build(),
//
//        TruckBuilder(TruckFactory.createTruck("peterbilt"))
//            .setEngine(EngineFactory.createEngine("cx15605"))
//            .setTransmission(TransmissionFactory.createTransmission("eusfo22e3"))
//            .setPaint(PaintFactory.createPaint("mt01"))
//            .setWheels(WheelFactory.createWheel("mt01"))
//            .setChasis(ChasisFactory.createChasis("mt01"))
//            .addExtra("Exclusive Mud Flaps")
//            .build()
//    )
//
//    val json = Json { prettyPrint = true }
//
//    val jsonTrucks = json.encodeToString(trucks)
//
//    File("trucks.json").writeText(jsonTrucks)
//
//    println("Saved ${trucks.size} trucks to trucks.json")
//
//
//    val trucks2: List<Truck> = json.decodeFromString(File("trucks.json").readText())
//    println("Trucks 2:")
//    for( truck in trucks2) {
//        println(truck)
//    }

//    jsonTrucks.forEach { truck ->
//        println(truck)
//    }

    val kenworth = truck("kenworth") {
        engine("cx15565")
        transmission("EUSFO20E3")
        paint("MT01")
        wheel("MT01")
        chasis("MT01")
        extras {
            add("Bull Bar")
            add("Roof Lights")
        }
    }

    println(kenworth)

}