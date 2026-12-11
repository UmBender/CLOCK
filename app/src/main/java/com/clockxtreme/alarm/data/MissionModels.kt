package com.clockxtreme.alarm.data

enum class MissionType(val displayName: String, val description: String) {
    MATH(
        displayName = "Matemática",
        description = "Resolva contas matemáticas para provar que está acordado"
    ),
    SHAKE(
        displayName = "Sacudir o Celular",
        description = "Balance o celular com força até completar a meta"
    ),
    BARCODE(
        displayName = "Código de Barras / QR",
        description = "Escaneie um código de barras ou QR Code cadastrado"
    ),
    CAPTCHA(
        displayName = "Digitar Texto",
        description = "Digite exatamente o código exibido na tela"
    ),
    STEPS(
        displayName = "Dar Passos",
        description = "Levante da cama e caminhe a quantidade de passos definida"
    ),
    MEMORY(
        displayName = "Jogo da Memória",
        description = "Memorize e repita o padrão de blocos iluminados"
    )
}

enum class MissionDifficulty(val displayName: String) {
    EASY("Fácil"),
    MEDIUM("Médio"),
    HARD("Difícil")
}

data class MissionConfig(
    val type: MissionType,
    val difficulty: MissionDifficulty = MissionDifficulty.MEDIUM,
    val count: Int = defaultCountFor(type),
    val barcodeValue: String = ""
) {
    companion object {
        fun defaultCountFor(type: MissionType): Int = when (type) {
            MissionType.MATH -> 3
            MissionType.SHAKE -> 25
            MissionType.BARCODE -> 1
            MissionType.CAPTCHA -> 2
            MissionType.STEPS -> 20
            MissionType.MEMORY -> 3
        }
    }
}
