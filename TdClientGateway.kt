package com.nebula.telegram.core

/**
 * Boundary between UI/domain code and the real TDLib implementation.
 * Replace UnavailableTdClientGateway after adding official TDLib Android JNI artifacts.
 */
interface TdClientGateway {
    val status: String
    suspend fun initialize()
}

class UnavailableTdClientGateway : TdClientGateway {
    override val status: String =
        "Демо-режим: добавь официальные TDLib JNI-библиотеки и адаптер."
    override suspend fun initialize() = Unit
}
