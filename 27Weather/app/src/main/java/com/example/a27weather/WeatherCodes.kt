package com.example.a27weather

fun weatherDescription(code: Int): String {
    return when (code) {
        0 -> " ☀\uFE0F Ясно"
        1, 2 -> "\uD83C\uDF24\uFE0F Малооблачно"
        3 -> "☁\uFE0F Пасмурно"
        45, 48 -> "\uD83C\uDF2B\uFE0F Туман"
        51, 53, 55, 56, 57 -> "\uD83C\uDF26\uFE0F Морось"
        61, 63, 65, 66, 67, 80, 81, 82 -> "\uD83C\uDF27\uFE0F Дождь"
        71, 73, 75, 77, 85, 86 -> "\uD83C\uDF28\uFE0F Снег"
        95, 96, 99 -> "⛈\uFE0F Гроза"
        else -> "\uD83C\uDF21\uFE0F Код $code"
    }
}


