package com.itesca.edu.alzheimer.data.model

enum class InstrumentType(val label: String, val maxScore: Int) {
    MMSE("MMSE", 30),
    TINETTI("Tinetti", 28)
}

data class InstrumentItem(
    val id: String,
    val section: String,
    val description: String,
    val maxPoints: Int,
    val options: List<Pair<String, Int>> = emptyList()
)

val mmseItems: List<InstrumentItem> = listOf(
    InstrumentItem("m01", "Orientación temporal", "¿En qué año estamos?", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m02", "Orientación temporal", "¿En qué estación del año?", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m03", "Orientación temporal", "¿En qué mes?", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m04", "Orientación temporal", "¿Qué día del mes es hoy?", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m05", "Orientación temporal", "¿Qué día de la semana?", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m06", "Orientación espacial", "¿En qué país estamos?", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m07", "Orientación espacial", "¿En qué estado?", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m08", "Orientación espacial", "¿En qué ciudad?", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m09", "Orientación espacial", "¿Cómo se llama este lugar?", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m10", "Orientación espacial", "¿En qué piso / área estamos?", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m11", "Registro", "Repite: ÁRBOL (1er intento)", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m12", "Registro", "Repite: MESA (1er intento)", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m13", "Registro", "Repite: CASA (1er intento)", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m14", "Atención y cálculo", "100 − 7 = 93", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m15", "Atención y cálculo", "93 − 7 = 86", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m16", "Atención y cálculo", "86 − 7 = 79", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m17", "Atención y cálculo", "79 − 7 = 72", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m18", "Atención y cálculo", "72 − 7 = 65", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m19", "Recuerdo diferido", "¿Recuerda: ÁRBOL?", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m20", "Recuerdo diferido", "¿Recuerda: MESA?", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m21", "Recuerdo diferido", "¿Recuerda: CASA?", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m22", "Lenguaje – Denominación", "Nombra: lápiz", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m23", "Lenguaje – Denominación", "Nombra: reloj", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m24", "Lenguaje – Repetición", "Repite: \"Ni sí, ni no, ni pero\"", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m25", "Lenguaje – Comprensión", "Coge el papel con la mano derecha", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m26", "Lenguaje – Comprensión", "Dóblalo por la mitad", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m27", "Lenguaje – Comprensión", "Ponlo en el suelo", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m28", "Lenguaje – Lectura", "Lee y obedece: \"CIERRE LOS OJOS\"", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m29", "Lenguaje – Escritura", "Escribe una frase con sujeto y verbo", 1, listOf("Correcto" to 1, "Incorrecto" to 0)),
    InstrumentItem("m30", "Lenguaje – Copia", "Copia el dibujo de los pentágonos", 1, listOf("Correcto" to 1, "Incorrecto" to 0))
)

fun interpretMMSE(score: Int): String = when {
    score >= 27 -> "Normal"
    score >= 21 -> "Deterioro cognitivo leve"
    score >= 11 -> "Demencia moderada"
    else -> "Demencia severa"
}

val tinettiItems: List<InstrumentItem> = listOf(
    InstrumentItem("t01", "Equilibrio – Sentado", "Equilibrio sentado", 1, listOf("Se inclina o se desliza" to 0, "Firme y seguro" to 1)),
    InstrumentItem("t02", "Equilibrio – Levantarse", "Levantarse de la silla", 2, listOf("Incapaz" to 0, "Capaz pero usa los brazos o realiza movimientos bruscos" to 1, "Capaz sin usar los brazos" to 2)),
    InstrumentItem("t03", "Equilibrio – Intentos", "Intentos para levantarse", 2, listOf("Incapaz" to 0, "Más de un intento" to 1, "Capaz en un intento" to 2)),
    InstrumentItem("t04", "Equilibrio – Bipedestación inmediata", "Equilibrio de pie (primeros 5 s)", 2, listOf("Inestable (tambalea)" to 0, "Estable con ayuda" to 1, "Estable sin ayuda" to 2)),
    InstrumentItem("t05", "Equilibrio – Bipedestación", "Equilibrio en bipedestación", 2, listOf("Inestable" to 0, "Estable con apoyo amplio o bastón" to 1, "Estable sin apoyo" to 2)),
    InstrumentItem("t06", "Equilibrio – Empujón", "Empujón esternal (3 veces)", 2, listOf("Cae" to 0, "Se tambalea pero se estabiliza" to 1, "Firme" to 2)),
    InstrumentItem("t07", "Equilibrio – Ojos cerrados", "Equilibrio con ojos cerrados", 1, listOf("Inestable" to 0, "Estable" to 1)),
    InstrumentItem("t08", "Equilibrio – Giro 360° pasos", "Giro de 360° – continuidad de pasos", 1, listOf("Pasos discontinuos" to 0, "Pasos continuos" to 1)),
    InstrumentItem("t09", "Equilibrio – Giro 360° estabilidad", "Giro de 360° – estabilidad", 1, listOf("Inestable (se agarra)" to 0, "Estable" to 1)),
    InstrumentItem("t10", "Equilibrio – Sentarse", "Sentarse en la silla", 2, listOf("Inseguro (cae, mal calcula)" to 0, "Usa los brazos o movimiento brusco" to 1, "Seguro y suave" to 2)),
    InstrumentItem("t11", "Marcha – Iniciación", "Iniciación de la marcha", 1, listOf("Vacilación o múltiples intentos" to 0, "Sin vacilación" to 1)),
    InstrumentItem("t12", "Marcha – Paso derecho: longitud", "Longitud del paso derecho (no sobrepasa pie izquierdo)", 1, listOf("No sobrepasa" to 0, "Sobrepasa" to 1)),
    InstrumentItem("t13", "Marcha – Paso derecho: elevación", "Elevación del paso derecho (pie derecho no se eleva bien)", 1, listOf("Pie roza el suelo" to 0, "Pie se eleva completamente" to 1)),
    InstrumentItem("t14", "Marcha – Paso izquierdo: longitud", "Longitud del paso izquierdo", 1, listOf("No sobrepasa" to 0, "Sobrepasa" to 1)),
    InstrumentItem("t15", "Marcha – Paso izquierdo: elevación", "Elevación del paso izquierdo", 1, listOf("Pie roza el suelo" to 0, "Pie se eleva completamente" to 1)),
    InstrumentItem("t16", "Marcha – Simetría", "Simetría del paso", 1, listOf("Longitud desigual derecha/izquierda" to 0, "Pasos simétricos" to 1)),
    InstrumentItem("t17", "Marcha – Continuidad", "Continuidad del paso", 1, listOf("Detenciones o discontinuidad" to 0, "Pasos continuos" to 1)),
    InstrumentItem("t18", "Marcha – Trayectoria", "Trayectoria (3 m)", 2, listOf("Desviación marcada" to 0, "Desviación leve o usa ayuda" to 1, "Sin desviación y sin ayuda" to 2)),
    InstrumentItem("t19", "Marcha – Tronco", "Estabilidad del tronco", 2, listOf("Balanceo marcado o usa ayuda" to 0, "Sin balanceo pero flexiona rodillas o la espalda" to 1, "Sin balanceo, sin flexión, sin ayuda" to 2)),
    InstrumentItem("t20", "Marcha – Postura", "Postura al caminar", 1, listOf("Talones separados" to 0, "Talones casi juntos" to 1))
)

fun interpretTinetti(score: Int): String = when {
    score >= 25 -> "Riesgo bajo de caídas"
    score >= 19 -> "Riesgo moderado de caídas"
    else -> "Riesgo alto de caídas"
}
