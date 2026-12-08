package net.rsprox.shared.symbols

import net.rsprox.cache.api.rs3.Rs3Gameval
import net.rsprox.shared.ScriptVarType

/** Maps transcript field types to RS3's dictionary categories. */
public fun ScriptVarType.rs3Gameval(): Rs3Gameval? {
    return when (this) {
        ScriptVarType.OBJ, ScriptVarType.NAMEDOBJ -> Rs3Gameval.OBJ
        ScriptVarType.LOC -> Rs3Gameval.LOC
        ScriptVarType.NPC -> Rs3Gameval.NPC
        ScriptVarType.SEQ -> Rs3Gameval.SEQ
        ScriptVarType.BAS -> Rs3Gameval.BAS
        ScriptVarType.MODEL -> Rs3Gameval.MODEL
        ScriptVarType.GRAPHIC -> Rs3Gameval.GRAPHIC
        ScriptVarType.STRUCT -> Rs3Gameval.STRUCT
        ScriptVarType.MAPELEMENT -> Rs3Gameval.MAPELEMENT
        ScriptVarType.CURSOR -> Rs3Gameval.CURSOR
        ScriptVarType.FONTMETRICS -> Rs3Gameval.FONTMETRICS
        ScriptVarType.QUEST -> Rs3Gameval.QUEST
        ScriptVarType.CATEGORY -> Rs3Gameval.CATEGORY
        ScriptVarType.DBROW -> Rs3Gameval.DBROW
        ScriptVarType.DBTABLE -> Rs3Gameval.DBTABLE
        ScriptVarType.ENUM -> Rs3Gameval.ENUM
        ScriptVarType.HEADBAR -> Rs3Gameval.HEADBAR
        ScriptVarType.HITMARK -> Rs3Gameval.HITMARK
        ScriptVarType.MATERIAL -> Rs3Gameval.MATERIAL
        ScriptVarType.INV, ScriptVarType.WRITEINV -> Rs3Gameval.INV
        ScriptVarType.MIDI -> Rs3Gameval.MIDI
        ScriptVarType.SYNTH -> Rs3Gameval.SOUND
        ScriptVarType.INTERFACE, ScriptVarType.TOPLEVELINTERFACE,
        ScriptVarType.OVERLAYINTERFACE, ScriptVarType.CLIENTINTERFACE,
        -> Rs3Gameval.INTERFACE
        ScriptVarType.COMPONENT -> Rs3Gameval.COMPONENT
        else -> null
    }
}
