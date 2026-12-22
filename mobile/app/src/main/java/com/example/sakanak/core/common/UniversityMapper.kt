package com.example.sakanak.core.common

object UniversityMapper {
    private val wireToDisplayName = mapOf(
        "du_nuba" to "Nuba University",
        "du_coll" to "Dominican University College",
        "du_nati" to "National University",
        "cairo_univ" to "Cairo University",
        "ain_shams" to "Ain Shams University",
        "alex_univ" to "Alexandria University",
        "mansoura_univ" to "Mansoura University",
        "tanta_univ" to "Tanta University",
        "zagazig_univ" to "Zagazig University",
        "assiut_univ" to "Assiut University",
        "menoufia_univ" to "Menoufia University",
        "benha_univ" to "Benha University",
        "helwan_univ" to "Helwan University",
        "suez_canal" to "Suez Canal University",
        "minia_univ" to "Minia University",
        "fayoum_univ" to "Fayoum University",
        "beni_suef" to "Beni-Suef University",
        "sohag_univ" to "Sohag University",
        "aswan_univ" to "Aswan University",
        "port_said" to "Port Said University",
        "suez_univ" to "Suez University",
        "damietta_univ" to "Damietta University",
        "kafr_el_sheikh" to "Kafr El-Sheikh University",
        "sadat_city" to "University of Sadat City",
        "matrouh_univ" to "Matrouh University",
        "new_valley" to "New Valley University",
        "luxor_univ" to "Luxor University",
        "south_valley" to "South Valley University",
        "arish_univ" to "Arish University",
        "other" to "Other"
    )

    private val displayNameToWire = wireToDisplayName.entries.associate { (wire, label) ->
        label.lowercase() to wire
    }

    fun toWire(value: String?): String? {
        val normalized = value?.trim()?.lowercase().orEmpty()
        if (normalized.isEmpty()) return null
        if (wireToDisplayName.containsKey(normalized)) return normalized
        return displayNameToWire[normalized]
    }
}
