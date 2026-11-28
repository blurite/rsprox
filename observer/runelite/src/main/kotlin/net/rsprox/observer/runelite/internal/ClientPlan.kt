package net.rsprox.observer.runelite.internal

internal data class FieldAnchor(
    val owner: String,
    val name: String,
    val descriptor: String,
    val multiplier: Int,
)

internal data class ScalarField(
    val name: String,
    val multiplier: Int,
)

internal data class CipherLayout(
    val className: String,
    val memory: String,
    val results: String,
    val accumulator: ScalarField,
    val lastResult: ScalarField,
    val counter: ScalarField,
    val remaining: ScalarField,
)

internal data class ClientPlan(
    val cipher: CipherLayout,
    val world: FieldAnchor,
    val properties: FieldAnchor,
    val state: FieldAnchor,
    val host: FieldAnchor?,
)
