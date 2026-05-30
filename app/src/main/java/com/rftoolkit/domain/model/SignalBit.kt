package com.rftoolkit.domain.model

enum class SignalBit {
    ONE, ZERO, F, X;

    companion object {
        fun fromString(s: String): SignalBit = when(s.uppercase()) {
            "1" -> ONE
            "0" -> ZERO
            "F" -> F
            else -> X
        }
    }

    fun toDisplayString(): String = when(this) {
        ONE -> "1"
        ZERO -> "0"
        F -> "F"
        X -> "X"
    }
}
