package net.rsprox.observer.jvm

public data class FieldAnchor(
    public val owner: String,
    public val name: String,
    public val descriptor: String,
    public val multiplier: Int,
)

public data class ScalarField(
    public val name: String,
    public val multiplier: Int,
)

public data class CipherLayout(
    public val className: String,
    public val memory: String,
    public val results: String,
    public val accumulator: ScalarField,
    public val lastResult: ScalarField,
    public val counter: ScalarField,
    public val remaining: ScalarField,
)

public data class ClientPlan(
    public val cipher: CipherLayout,
    public val world: FieldAnchor?,
    public val properties: FieldAnchor?,
    public val state: FieldAnchor?,
    public val host: FieldAnchor?,
    public val roots: List<FieldAnchor> = emptyList(),
)
