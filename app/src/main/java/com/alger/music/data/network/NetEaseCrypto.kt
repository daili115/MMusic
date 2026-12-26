package com.alger.music.data.network

import java.math.BigInteger
import java.security.KeyFactory
import java.security.MessageDigest
import java.security.PublicKey
import java.security.SecureRandom
import java.security.spec.RSAPublicKeySpec
import java.security.spec.X509EncodedKeySpec
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * 网易云音乐 API 加密工具
 *
 * 与 Windows 桌面版内置的 netease-cloud-music-api 本地服务使用完全相同的加密方式：
 * - weapi：AES-CBC 双重加密 + RSA(NONE) 加密随机密钥
 * - eapi：AES-ECB 加密 + MD5 摘要
 */
object NetEaseCrypto {

    private const val IV = "0102030405060708"
    private const val PRESET_KEY = "0CoJUm6Qyw8W8jud"
    private const val EAPI_KEY = "e82ckenh8dichen8"
    private const val BASE62 =
        "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"

    /**
     * 桌面版 fork（netease-cloud-music-api-alger）使用的 RSA 公钥（SPKI DER，Base64）
     */
    private const val PUBLIC_KEY_BASE64 =
        "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDgtQn2JZ34ZC28NWYpAUd98iZ37BUrX/aKzmFbt7clFSs6sXqHauqKWqdtLkF2KexO40H1YTX8z2lSgBBOAxLsvaklV8k4cBFK9snQXE9/DDaFt6Rr7iVZMldczhC0JNgTz+SHXT6CBHuX3e9SdB1Ua44oncaTWz7OBGLbCiK45wIDAQAB"

    private val publicKey: PublicKey by lazy {
        val der = Base64.getDecoder().decode(PUBLIC_KEY_BASE64)
        KeyFactory.getInstance("RSA").generatePublic(X509EncodedKeySpec(der))
    }

    private val random = SecureRandom()

    private fun aesCbcEncrypt(text: String, key: String): String {
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        cipher.init(
            Cipher.ENCRYPT_MODE,
            SecretKeySpec(key.toByteArray(Charsets.UTF_8), "AES"),
            IvParameterSpec(IV.toByteArray(Charsets.UTF_8))
        )
        return Base64.getEncoder().encodeToString(cipher.doFinal(text.toByteArray(Charsets.UTF_8)))
    }

    private fun aesEcbEncryptHex(text: String, key: String): String {
        val cipher = Cipher.getInstance("AES/ECB/PKCS5Padding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key.toByteArray(Charsets.UTF_8), "AES"))
        return cipher.doFinal(text.toByteArray(Charsets.UTF_8)).toHexString().uppercase()
    }

    /**
     * RSA 加密（无填充，与 node-forge encrypt(str, 'NONE') 一致）
     */
    private fun rsaNoPadding(input: ByteArray): String {
        val spec = publicKey as java.security.interfaces.RSAPublicKey
        val m = BigInteger(1, input)
        val e = spec.publicExponent
        val n = spec.modulus
        val encrypted = m.modPow(e, n)
        val bytes = encrypted.toByteArray()
        val result = ByteArray(spec.modulus.bitLength() / 8)
        // BigInteger.toByteArray() 可能带符号位或多出前导0，这里右对齐复制
        val offset = if (bytes.isNotEmpty() && bytes[0] == 0.toByte()) 1 else 0
        System.arraycopy(bytes, offset, result, result.size - (bytes.size - offset), bytes.size - offset)
        return result.toHexString()
    }

    private fun ByteArray.toHexString(): String =
        joinToString("") { "%02x".format(it) }

    /**
     * weapi 加密
     * @return 表单参数 (params, encSecKey)
     */
    fun weapi(json: String): Map<String, String> {
        val secretKey = buildString {
            repeat(16) { append(BASE62[random.nextInt(BASE62.length)]) }
        }
        val first = aesCbcEncrypt(json, PRESET_KEY)
        val params = aesCbcEncrypt(first, secretKey)
        val encSecKey = rsaNoPadding(secretKey.reversed().toByteArray(Charsets.UTF_8))
        return mapOf("params" to params, "encSecKey" to encSecKey)
    }

    /**
     * eapi 加密
     * @return 表单参数 (params)
     */
    fun eapi(url: String, json: String): Map<String, String> {
        val message = "nobody${url}use${json}md5forencrypt"
        val digest = md5Hex(message)
        val data = "$url-36cd479b6b5-$json-36cd479b6b5-$digest"
        return mapOf("params" to aesEcbEncryptHex(data, EAPI_KEY))
    }

    fun md5Hex(text: String): String {
        val bytes = MessageDigest.getInstance("MD5").digest(text.toByteArray(Charsets.UTF_8))
        return bytes.toHexString()
    }

    /** 随机十六进制字符串 */
    fun randomHex(length: Int): String {
        val bytes = ByteArray((length + 1) / 2)
        random.nextBytes(bytes)
        return bytes.toHexString().take(length)
    }
}
