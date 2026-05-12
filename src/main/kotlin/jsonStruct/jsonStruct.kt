package jsonStruct

data class Position(val line: UInt, val character:UInt)

data class Range(val start:Position, val end:Position)