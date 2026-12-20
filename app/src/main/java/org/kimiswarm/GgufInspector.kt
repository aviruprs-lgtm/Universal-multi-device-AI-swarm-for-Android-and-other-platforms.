package org.kimiswarm

import android.content.ContentResolver
import android.net.Uri
import java.io.BufferedInputStream
import java.io.DataInputStream
import java.io.EOFException
import java.nio.ByteOrder

data class GgufReport(
    val fileName: String,
    val sizeBytes: Long,
    val version: Long,
    val tensorCount: Long,
    val metadataCount: Long,
    val status: String,
    val detail: String
)

/**
 * Reads only the fixed GGUF header. This deliberately does not claim that a model
 * is runnable: architecture metadata, tensor mappings, backend kernels and memory
 * requirements still need deeper validation.
 */
object GgufInspector {
    fun inspect(resolver: ContentResolver, uri: Uri, displayName: String, size: Long): GgufReport {
        val input = resolver.openInputStream(uri)
            ?: throw IllegalArgumentException("Android could not open the selected file.")
        DataInputStream(BufferedInputStream(input)).use { data ->
            val magic = ByteArray(4)
            data.readFully(magic)
            if (!magic.contentEquals(byteArrayOf(0x47, 0x47, 0x55, 0x46))) {
                throw IllegalArgumentException("This file does not have the GGUF magic header.")
            }
            val version = readLittleEndianInt(data)
            val tensors = readLittleEndianLong(data)
            val metadata = readLittleEndianLong(data)
            if (version !in 1..3 || tensors < 0 || metadata < 0 ||
                tensors > 10_000_000 || metadata > 1_000_000) {
                throw IllegalArgumentException("GGUF header values are invalid or unsupported.")
            }
            return GgufReport(
                fileName = displayName,
                sizeBytes = size,
                version = version.toLong(),
                tensorCount = tensors,
                metadataCount = metadata,
                status = "GGUF header recognised",
                detail = "Container format detected. Model architecture and runtime compatibility have not yet been verified."
            )
        } 
    }

    private fun readLittleEndianInt(input: DataInputStream): Int {
        val b0 = input.readUnsignedByte()
        val b1 = input.readUnsignedByte()
        val b2 = input.readUnsignedByte()
        val b3 = input.readUnsignedByte()
        return b0 or (b1 shl 8) or (b2 shl 16) or (b3 shl 24)
    }

    private fun readLittleEndianLong(input: DataInputStream): Long {
        var result = 0L
        for (i in 0..7) result = result or (input.readUnsignedByte().toLong() shl (8 * i))
        return result
    }
}
