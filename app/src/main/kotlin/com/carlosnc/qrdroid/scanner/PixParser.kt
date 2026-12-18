package com.carlosnc.qrdroid.scanner

import java.nio.charset.Charset
import java.text.NumberFormat
import java.util.Locale

/** Type of a PIX key (DICT), inferred from its shape following the BCB key formats. */
enum class PixKeyType { CPF, CNPJ, PHONE, EMAIL, RANDOM, UNKNOWN }

/**
 * A single EMV® TLV field from a BR Code payload.
 * [start] is the index of the 2-char tag inside the original payload.
 */
data class EmvField(
    val tag: String,
    val length: Int,
    val value: String,
    val start: Int
) {
    val valueStart: Int get() = start + 4
    val end: Int get() = valueStart + length
}

data class PixData(
    val pixKey: String? = null,
    val merchantName: String? = null,
    val merchantCity: String? = null,
    val amount: Double? = null,
    val txId: String? = null,
    val description: String? = null,
    /** Payload location (tag 26.25) of a dynamic PIX charge, without scheme. */
    val locationUrl: String? = null,
    /** Point of initiation method "12": QR code is meant to be paid only once. */
    val isOneTime: Boolean = false,
    val crc: String? = null,
    val isCrcValid: Boolean = false,
    /** Top-level TLV fields, in payload order (used for syntax highlighting). */
    val fields: List<EmvField> = emptyList()
) {
    val isDynamic: Boolean get() = !locationUrl.isNullOrBlank()
    val hasAmount: Boolean get() = amount != null && amount > 0.0
    val hasTxId: Boolean get() = !txId.isNullOrBlank() && txId != "***"
    val keyType: PixKeyType? get() = pixKey?.let { PixParser.detectKeyType(it) }
    val formattedKey: String? get() = pixKey?.let { PixParser.formatKey(it) }
}

object PixParser {

    private const val PIX_GUI = "br.gov.bcb.pix"
    private val UUID_REGEX =
        Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")
    private val brlFormat: NumberFormat
        get() = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"))

    /**
     * Parses an EMVCo BR Code (Pix Copy & Paste / QR Code string), supporting both
     * static (key based) and dynamic (location URL based) charges.
     */
    fun parse(raw: String): PixData {
        val payload = raw.trim()
        if (!payload.startsWith("000201")) {
            return PixData()
        }

        val fields = parseTlv(payload)
        val byTag = fields.associateBy { it.tag }

        // Merchant Account Information lives in templates 26..51; pick the one carrying the PIX GUI.
        val accountTemplates = fields.filter { it.tag.toIntOrNull() in 26..51 }
        val pixAccount = accountTemplates
            .map { parseTlv(it.value) }
            .firstOrNull { subFields ->
                subFields.any { it.tag == "00" && it.value.equals(PIX_GUI, ignoreCase = true) }
            }
            ?: byTag["26"]?.let { parseTlv(it.value) }
            ?: emptyList()

        val pixKey = pixAccount.valueOf("01")
        val description = pixAccount.valueOf("02")
        val locationUrl = pixAccount.valueOf("25")

        val additionalData = byTag["62"]?.let { parseTlv(it.value) }.orEmpty()
        val txId = additionalData.valueOf("05")

        val crcField = byTag["63"]
        // Issuers differ on byte encoding for non-ASCII names, so accept either UTF-8 or Latin-1.
        val isCrcValid = crcField != null && crcField.length == 4 && run {
            val signed = payload.substring(0, crcField.valueStart)
            listOf(Charsets.UTF_8, Charsets.ISO_8859_1).any { charset ->
                calculateCrc16(signed, charset).equals(crcField.value, ignoreCase = true)
            }
        }

        return PixData(
            pixKey = pixKey,
            merchantName = byTag["59"]?.value?.trim()?.ifBlank { null },
            merchantCity = byTag["60"]?.value?.trim()?.ifBlank { null },
            amount = byTag["54"]?.value?.toDoubleOrNull(),
            txId = txId,
            description = description,
            locationUrl = locationUrl,
            isOneTime = byTag["01"]?.value == "12",
            crc = crcField?.value,
            isCrcValid = isCrcValid,
            fields = fields
        )
    }

    /** Detects the DICT key type following BCB formatting rules. */
    fun detectKeyType(key: String): PixKeyType {
        val trimmed = key.trim()
        val digits = trimmed.filter { it.isDigit() }
        return when {
            trimmed.contains('@') -> PixKeyType.EMAIL
            UUID_REGEX.matches(trimmed) -> PixKeyType.RANDOM
            trimmed.startsWith("+") && digits.length in 10..15 -> PixKeyType.PHONE
            trimmed.all { it.isDigit() || it in ".-/" } && digits.length == 11 -> PixKeyType.CPF
            trimmed.all { it.isDigit() || it in ".-/" } && digits.length == 14 -> PixKeyType.CNPJ
            else -> PixKeyType.UNKNOWN
        }
    }

    /** Formats a key for human reading (CPF/CNPJ masks, Brazilian phone grouping). */
    fun formatKey(key: String): String {
        val trimmed = key.trim()
        val digits = trimmed.filter { it.isDigit() }
        return when (detectKeyType(trimmed)) {
            PixKeyType.CPF ->
                "${digits.substring(0, 3)}.${digits.substring(3, 6)}.${digits.substring(6, 9)}-${digits.substring(9)}"
            PixKeyType.CNPJ ->
                "${digits.substring(0, 2)}.${digits.substring(2, 5)}.${digits.substring(5, 8)}/" +
                    "${digits.substring(8, 12)}-${digits.substring(12)}"
            PixKeyType.PHONE -> formatPhone(digits) ?: trimmed
            PixKeyType.RANDOM -> trimmed.lowercase()
            PixKeyType.EMAIL -> trimmed.lowercase()
            PixKeyType.UNKNOWN -> trimmed
        }
    }

    /** Formats an amount in Brazilian Real, e.g. `R$ 1.234,50`. */
    fun formatAmount(amount: Double): String =
        brlFormat.format(amount).replace('\u00A0', ' ')

    /**
     * BR Code names/cities are upper-case ASCII ("JOAO DA SILVA LTDA"). Converts them to a
     * readable title case ("Joao da Silva LTDA"), keeping connectors lower-case and company
     * suffixes upper-case. Mixed-case input is returned untouched.
     */
    fun prettifyName(name: String): String {
        val trimmed = name.trim().replace(Regex("\\s+"), " ")
        if (trimmed.any { it.isLowerCase() }) return trimmed
        return trimmed.split(' ').mapIndexed { index, word ->
            val lower = word.lowercase(Locale.ROOT)
            when {
                word.uppercase(Locale.ROOT) in COMPANY_SUFFIXES -> word.uppercase(Locale.ROOT)
                index > 0 && lower in NAME_CONNECTORS -> lower
                else -> lower.replaceFirstChar { it.titlecase(Locale.ROOT) }
            }
        }.joinToString(" ")
    }

    private val NAME_CONNECTORS = setOf("de", "da", "do", "das", "dos", "e")
    private val COMPANY_SUFFIXES = setOf("LTDA", "ME", "MEI", "EPP", "EIRELI", "SA", "S/A", "S.A.")

    private fun formatPhone(digits: String): String? {
        if (!digits.startsWith("55")) return null
        val national = digits.removePrefix("55")
        return when (national.length) {
            11 -> "+55 (${national.substring(0, 2)}) ${national.substring(2, 7)}-${national.substring(7)}"
            10 -> "+55 (${national.substring(0, 2)}) ${national.substring(2, 6)}-${national.substring(6)}"
            else -> null
        }
    }

    /** Splits an EMV TLV string into fields. Stops gracefully on malformed input. */
    internal fun parseTlv(data: String): List<EmvField> {
        val result = mutableListOf<EmvField>()
        var index = 0
        while (index + 4 <= data.length) {
            val tag = data.substring(index, index + 2)
            val len = data.substring(index + 2, index + 4).toIntOrNull() ?: break
            val valueStart = index + 4
            val valueEnd = valueStart + len
            if (valueEnd > data.length) break
            result += EmvField(tag = tag, length = len, value = data.substring(valueStart, valueEnd), start = index)
            index = valueEnd
        }
        return result
    }

    private fun List<EmvField>.valueOf(tag: String): String? =
        firstOrNull { it.tag == tag }?.value?.trim()?.ifBlank { null }

    /**
     * Builds a valid EMVCo static Pix payload (QR Code copia e cola)
     */
    fun buildPayload(
        key: String,
        merchantName: String = "RECEBEDOR",
        merchantCity: String = "BRASIL",
        amount: Double? = null,
        txId: String = "***"
    ): String {
        fun tlv(id: String, value: String): String {
            val len = String.format(Locale.US, "%02d", value.length)
            return "$id$len$value"
        }

        // Clean merchant name and city (no accents, max 25 chars for name, 15 for city)
        val cleanName = normalizeString(merchantName).take(25).uppercase().ifBlank { "RECEBEDOR" }
        val cleanCity = normalizeString(merchantCity).take(15).uppercase().ifBlank { "BRASIL" }
        val cleanTxId = txId.filter { it.isLetterOrDigit() || it == '*' }.take(25).ifBlank { "***" }

        val sb = StringBuilder()
        sb.append(tlv("00", "01")) // Payload Format Indicator

        // 26: Merchant Account Information
        val gui = tlv("00", "BR.GOV.BCB.PIX")
        val pixKeyField = tlv("01", key.trim())
        val mai = gui + pixKeyField
        sb.append(tlv("26", mai))

        sb.append(tlv("52", "0000")) // Merchant Category Code
        sb.append(tlv("53", "986"))  // Transaction Currency (BRL = 986)

        if (amount != null && amount > 0.0) {
            val amountFormatted = String.format(Locale.US, "%.2f", amount)
            sb.append(tlv("54", amountFormatted))
        }

        sb.append(tlv("58", "BR"))
        sb.append(tlv("59", cleanName))
        sb.append(tlv("60", cleanCity))

        // 62: Additional Data Field (txId)
        val txIdTlv = tlv("05", cleanTxId)
        sb.append(tlv("62", txIdTlv))

        // 63: CRC16 placeholder
        val partial = sb.toString() + "6304"
        val crc = calculateCrc16(partial)

        return partial + crc
    }

    private fun normalizeString(input: String): String {
        val accents = "ÀÁÂÃÄÅàáâãäåÈÉÊËèéêëÌÍÎÏìíîïÒÓÔÕÖØòóôõöøÙÚÛÜùúûüÇçÑñ"
        val normalized = "AAAAAAaaaaaaEEEEeeeeIIIIiiiiOOOOOOooooooUUUUuuuuCcNn"
        var result = input
        for (i in accents.indices) {
            result = result.replace(accents[i], normalized[i])
        }
        return result
    }

    internal fun calculateCrc16(input: String, charset: Charset = Charsets.ISO_8859_1): String {
        var crc = 0xFFFF
        val polynomial = 0x1021

        val bytes = input.toByteArray(charset)
        for (b in bytes) {
            for (i in 0 until 8) {
                val bit = (b.toInt() shr (7 - i) and 1) == 1
                val c15 = (crc shr 15 and 1) == 1
                crc = crc shl 1
                if (c15 xor bit) {
                    crc = crc xor polynomial
                }
            }
        }
        crc = crc and 0xFFFF
        return String.format(Locale.US, "%04X", crc)
    }
}
