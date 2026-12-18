package com.carlosnc.qrdroid.scanner

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PixParserTest {

    @Test
    fun buildPayload_generatesValidEmvCoPixString() {
        val payload = PixParser.buildPayload(
            key = "12345678900",
            merchantName = "Fulano de Tal",
            merchantCity = "Brasilia",
            amount = 150.50,
            txId = "PEDIDO123"
        )

        assertTrue("Payload should start with 000201", payload.startsWith("000201"))
        assertTrue("Payload should contain BR.GOV.BCB.PIX", payload.contains("BR.GOV.BCB.PIX"))
        assertTrue("Payload should contain the key", payload.contains("12345678900"))
        assertTrue("Payload should contain currency 986", payload.contains("5303986"))
        assertTrue("Payload should end with CRC tag", payload.contains("6304"))

        val parsed = PixParser.parse(payload)
        assertEquals("12345678900", parsed.pixKey)
        assertEquals("FULANO DE TAL", parsed.merchantName)
        assertEquals("BRASILIA", parsed.merchantCity)
        assertNotNull(parsed.amount)
        assertEquals(150.50, parsed.amount!!, 0.001)
        assertEquals("PEDIDO123", parsed.txId)
    }

    @Test
    fun buildPayload_withoutAmount_buildsPayloadSuccessfully() {
        val payload = PixParser.buildPayload(
            key = "user@test.com",
            merchantName = "Empresa ABC",
            merchantCity = "Sao Paulo"
        )

        assertTrue(payload.startsWith("000201"))
        val parsed = PixParser.parse(payload)
        assertEquals("user@test.com", parsed.pixKey)
        assertEquals("EMPRESA ABC", parsed.merchantName)
    }

    @Test
    fun parse_staticPayload_exposesKeyTypeAmountAndValidCrc() {
        val payload = PixParser.buildPayload(
            key = "+5511987654321",
            merchantName = "Cafe Central",
            merchantCity = "Sao Paulo",
            amount = 1234.5,
            txId = "PEDIDO42"
        )

        val parsed = PixParser.parse(payload)

        assertFalse(parsed.isDynamic)
        assertFalse(parsed.isOneTime)
        assertTrue(parsed.isCrcValid)
        assertTrue(parsed.hasAmount)
        assertTrue(parsed.hasTxId)
        assertEquals(PixKeyType.PHONE, parsed.keyType)
        assertEquals("+55 (11) 98765-4321", parsed.formattedKey)
        assertEquals("R$ 1.234,50", PixParser.formatAmount(parsed.amount!!))
        assertEquals("26", parsed.fields[1].tag)
    }

    @Test
    fun parse_dynamicPayload_exposesLocationUrlAndOneTimeFlag() {
        val payload = signed(
            tlv("00", "01") +
                tlv("01", "12") +
                tlv("26", tlv("00", "br.gov.bcb.pix") + tlv("25", "pix.example.com/qr/v2/cobv/9d36b84f")) +
                tlv("52", "0000") +
                tlv("53", "986") +
                tlv("54", "89.90") +
                tlv("58", "BR") +
                tlv("59", "LOJA EXEMPLO LTDA") +
                tlv("60", "CURITIBA") +
                tlv("62", tlv("05", "***"))
        )

        val parsed = PixParser.parse(payload)

        assertTrue(parsed.isDynamic)
        assertTrue(parsed.isOneTime)
        assertTrue(parsed.isCrcValid)
        assertNull(parsed.pixKey)
        assertFalse(parsed.hasTxId)
        assertEquals("pix.example.com/qr/v2/cobv/9d36b84f", parsed.locationUrl)
        assertEquals("LOJA EXEMPLO LTDA", parsed.merchantName)
        assertEquals(89.90, parsed.amount!!, 0.001)
    }

    @Test
    fun parse_tamperedPayload_flagsInvalidCrc() {
        val payload = PixParser.buildPayload(key = "user@test.com", amount = 10.0)
        val tampered = payload.replace("5405" + "10.00", "5405" + "99.00")

        assertTrue(PixParser.parse(payload).isCrcValid)
        assertFalse(PixParser.parse(tampered).isCrcValid)
    }

    @Test
    fun detectAndFormatKey_coversAllDictKeyTypes() {
        assertEquals(PixKeyType.CPF, PixParser.detectKeyType("12345678909"))
        assertEquals("123.456.789-09", PixParser.formatKey("12345678909"))

        assertEquals(PixKeyType.CNPJ, PixParser.detectKeyType("12345678000195"))
        assertEquals("12.345.678/0001-95", PixParser.formatKey("12345678000195"))

        assertEquals(PixKeyType.EMAIL, PixParser.detectKeyType("Contato@QRDroid.app"))
        assertEquals("contato@qrdroid.app", PixParser.formatKey("Contato@QRDroid.app"))

        val evp = "123E4567-E89B-12D3-A456-426614174000"
        assertEquals(PixKeyType.RANDOM, PixParser.detectKeyType(evp))
        assertEquals(evp.lowercase(), PixParser.formatKey(evp))

        assertEquals(PixKeyType.PHONE, PixParser.detectKeyType("+551133334444"))
        assertEquals("+55 (11) 3333-4444", PixParser.formatKey("+551133334444"))
    }

    @Test
    fun prettifyName_titleCasesUpperCaseBrCodeNames() {
        assertEquals("Joao da Silva", PixParser.prettifyName("JOAO DA SILVA"))
        assertEquals("Loja Exemplo LTDA", PixParser.prettifyName("LOJA  EXEMPLO LTDA"))
        assertEquals("Sao Paulo", PixParser.prettifyName("SAO PAULO"))
        assertEquals("Café Central", PixParser.prettifyName("Café Central"))
    }

    private fun tlv(tag: String, value: String) = tag + value.length.toString().padStart(2, '0') + value

    private fun signed(body: String): String {
        val partial = body + "6304"
        return partial + PixParser.calculateCrc16(partial)
    }
}
