package com.calmperson.cellular_engine.rule.compiler.api

sealed interface RuleDiagnostic {

    val line: Int
    val column: Int
    val start: Int
    val endExclusive: Int
    val message: String


    data class Syntax(
        override val line: Int,
        override val column: Int,
        override val start: Int,
        override val endExclusive: Int,
        override val message: String,
        val offendingText: String? = null,
    ) : RuleDiagnostic {
        override fun toString(): String {
            val token = offendingText?.let { " [$it]" } ?: ""
            return "$line:$column: syntax error$token: $message"
        }
    }

    sealed class Analization : RuleDiagnostic {
        final override fun toString(): String {
            return "$line:$column: validation error: $message"
        }
    }

    data class ForbiddenWordError(
        override val line: Int,
        override val column: Int,
        override val start: Int,
        override val endExclusive: Int,
        val word: String,
    ) : Analization() {
        override val message: String
            get() = "Word '$word' cannot be used as an identifier."
    }

    data class ForbiddenIdentifierError(
        override val line: Int,
        override val column: Int,
        override val start: Int,
        override val endExclusive: Int,
        val identifier: String,
    ) : Analization() {
        override val message: String
            get() = "Identifier '$identifier' cannot be used."
    }

    data class EmptyStructError(
        override val line: Int,
        override val column: Int,
        override val start: Int,
        override val endExclusive: Int,
    ) : Analization() {
        override val message: String
            get() = "At least one field must be defined."
    }

    data class InvalidFieldBitSizeError(
        override val line: Int,
        override val column: Int,
        override val start: Int,
        override val endExclusive: Int,
        val fieldName: String,
        val bits: Int,
    ) : Analization() {
        override val message: String
            get() = "Field '$fieldName': bits must be in range 1..8."
    }

    data class InvalidStructBitSizeError(
        override val line: Int,
        override val column: Int,
        override val start: Int,
        override val endExclusive: Int,
        val totalBits: Int,
    ) : Analization() {
        override val message: String
            get() = "The total size of all fields must be in range 1..8 bits (current total: $totalBits)."
    }

    data class DuplicateStructFieldError(
        override val line: Int,
        override val column: Int,
        override val start: Int,
        override val endExclusive: Int,
        val fieldName: String,
    ) : Analization() {
        override val message: String
            get() = "Duplicate struct field '$fieldName'."
    }



    data class DuplicateDefinitionError(
        override val line: Int,
        override val column: Int,
        override val start: Int,
        override val endExclusive: Int,
        val definitionName: String
    ) : Analization() {
        override val message: String
            get() = "Duplicate definition '$definitionName'."
    }


    data class DuplicateStateError(
        override val line: Int,
        override val column: Int,
        override val start: Int,
        override val endExclusive: Int,
        val stateName: String,
    ) : Analization() {
        override val message: String
            get() = "Duplicate state '$stateName'."
    }
    data class DuplicateStateFieldError(
        override val line: Int,
        override val column: Int,
        override val start: Int,
        override val endExclusive: Int,
        val fieldName: String,
    ) : Analization() {
        override val message: String
            get() = "Duplicate state definition. $fieldName is defined multiple times in the same block."
    }

    data class UnknownSateError(
        override val line: Int,
        override val column: Int,
        override val start: Int,
        override val endExclusive: Int,
        val stateName: String
    ) : Analization() {
        override val message: String
            get() = "Unknown state '$stateName'."
    }



    data class TooManyColorIndicesError(
        override val line: Int,
        override val column: Int,
        override val start: Int,
        override val endExclusive: Int,
        val count: Int,
    ) : Analization() {
        override val message: String
            get() = "Too many color indices: $count."
    }

    data class ColorIndexOutOfRangeError(
        override val line: Int,
        override val column: Int,
        override val start: Int,
        override val endExclusive: Int,
        val fieldName: String,
        val value: Int,
        val max: Int,
    ) : Analization() {
        override val message: String
            get() = "Color index $value is out of range for '$fieldName': expected 0..$max."
    }

    data class InvalidColorAccessDepthError(
        override val line: Int,
        override val column: Int,
        override val start: Int,
        override val endExclusive: Int,
        val depth: Int,
    ) : Analization() {
        override val message: String
            get() = "Invalid color access depth: $depth."
    }

    data class ColorAssignmentRequiresCellError(
        override val line: Int,
        override val column: Int,
        override val start: Int,
        override val endExclusive: Int,
    ) : Analization() {
        override val message: String
            get() = "Color assignment requires a complete cell index."
    }

    data class ColorOperationRequiresSliceError(
        override val line: Int,
        override val column: Int,
        override val start: Int,
        override val endExclusive: Int,
        val operation: String,
    ) : Analization() {
        override val message: String
            get() = "$operation() requires a color slice."
    }



    data class UnknownStructFieldError(
        override val line: Int,
        override val column: Int,
        override val start: Int,
        override val endExclusive: Int,
        val fieldName: String
    ) : Analization() {
        override val message: String
            get() = "Unknown struct field '$fieldName'."
    }

    data class ArgumentCountMismatchError(
        override val line: Int,
        override val column: Int,
        override val start: Int,
        override val endExclusive: Int,
        val functionName: String,
        val expectedCount: Int,
        val actualCount: Int
    ) : Analization() {
        override val message: String
            get() = "Function '$functionName' expects $expectedCount arguments, but $actualCount were provided."
    }

    data class UnknownFunctionError(
        override val line: Int,
        override val column: Int,
        override val start: Int,
        override val endExclusive: Int,
        val functionName: String
    ) : Analization() {
        override val message: String
            get() = "Unknown function '$functionName'."
    }

    data class UndefinedIdentifierError(
        override val line: Int,
        override val column: Int,
        override val start: Int,
        override val endExclusive: Int,
        val name: String
    ) : Analization() {
        override val message: String
            get() = "Undefined identifier '$name'."
    }
}