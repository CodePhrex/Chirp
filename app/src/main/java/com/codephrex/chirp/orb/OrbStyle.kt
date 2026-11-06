package com.codephrex.chirp.orb

enum class OrbCategory(val id: String, val title: String, val description: String) {
    WATER("water", "Water", "Droplets, waves and liquid forms"),
    FIRE("fire", "Fire", "Flame, smoke and vapor"),
    HYPERCUBE("hypercube", "Hypercube", "Dimensional geometry and frequencies"),
    PLASMA("plasma", "Plasma", "Electrical energy and magnetic fields"),
    WIND("wind", "Wind", "Vortices and atmospheric ribbons"),
    CRYSTAL("crystal", "Crystal", "Prisms, facets and refractive shards")
}

enum class OrbStyle(val id: String, val category: OrbCategory, val title: String, val description: String) {
    LIQUID_DROP("liquid_drop", OrbCategory.WATER, "Liquid Drop", "Signature asymmetric liquid-glass droplet"),
    WATER_WAVE("water_wave", OrbCategory.WATER, "Wave Form", "Layered liquid wave contours"),
    FLAME("flame", OrbCategory.FIRE, "Flame Core", "Sculpted responsive flame silhouette"),
    SMOKE("smoke", OrbCategory.FIRE, "Smoke Spiral", "Flowing vapor ribbons around a luminous core"),
    TESSERACT("tesseract", OrbCategory.HYPERCUBE, "Tesseract", "Nested dimensional hypercube geometry"),
    FREQUENCY_GRID("frequency_grid", OrbCategory.HYPERCUBE, "Frequency Grid", "Geometric frequency lattice"),
    PLASMA_CORE("plasma_core", OrbCategory.PLASMA, "Plasma Core", "Charged luminous core with electric arcs"),
    MAGNETIC_FIELD("magnetic_field", OrbCategory.PLASMA, "Magnetic Field", "Concentric magnetic field structures"),
    WIND_VORTEX("wind_vortex", OrbCategory.WIND, "Wind Vortex", "Rotating atmospheric vortex"),
    AIR_RIBBON("air_ribbon", OrbCategory.WIND, "Air Ribbon", "Intertwining flowing energy ribbons"),
    PRISM("prism", OrbCategory.CRYSTAL, "Prism", "Faceted refractive crystal form"),
    CRYSTAL_SHARD("crystal_shard", OrbCategory.CRYSTAL, "Crystal Shards", "Floating glass-like geometric fragments");

    companion object {
        fun fromId(id: String?): OrbStyle = entries.firstOrNull { it.id == id } ?: LIQUID_DROP
        fun inCategory(category: OrbCategory): List<OrbStyle> = entries.filter { it.category == category }
    }
}
