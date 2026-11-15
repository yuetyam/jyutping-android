package org.jyutping.jyutping.search

data class CantoDict1877(
        val word: String,
        val romanization: String,
        val pronunciation: String,
        val interpretation: String?,
        val homophones: List<String>
) {
        override fun equals(other: Any?): Boolean {
                if (this === other) return true
                if (other !is CantoDict1877) return false
                return this.word == other.word && this.romanization == other.romanization
        }
        override fun hashCode(): Int {
                return word.hashCode() * 31 + romanization.hashCode()
        }
}
