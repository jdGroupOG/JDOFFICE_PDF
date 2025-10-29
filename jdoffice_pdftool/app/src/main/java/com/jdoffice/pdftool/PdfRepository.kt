package com.jdoffice.pdftool

import android.content.Context
import java.io.File

/**
 * Thin repository layer that delegates to PdfProcessor for implemented operations.
 * Non-implemented operations throw [UnsupportedOperationException] with a clear message.
 */
class PdfRepository(private val context: Context) {
    private val processor = PdfProcessor(context)

    fun mergePdfs(pdfFiles: List<File>, outFile: File): File {
        processor.mergePdfs(pdfFiles, outFile)
        return outFile
    }

    fun splitPdf(pdfFile: File, outDir: File): List<File> {
        return processor.splitPdf(pdfFile, outDir)
    }

    fun pdfToJpg(pdfFile: File, outDir: File): List<File> {
        return processor.pdfToJpg(pdfFile, outDir)
    }

    fun jpgsToPdf(images: List<File>, outFile: File): File {
        processor.jpgsToPdf(images, outFile)
        return outFile
    }

    fun addWatermark(pdfFile: File, outFile: File, watermark: String): File {
        processor.addTextWatermarkSafe(pdfFile, outFile, watermark)
        return outFile
    }

    fun protectPdf(pdfFile: File, outFile: File, ownerPass: String, userPass: String? = null): File {
        processor.protectPdfSafe(pdfFile, outFile, ownerPass, userPass)
        return outFile
    }

    fun ocrPdf(pdfFile: File, pageIndex: Int, tessDataPath: String, language: String = "eng"): String {
        return processor.ocrPdfPageSafe(pdfFile, pageIndex, tessDataPath, language)
    }

    // Not implemented: these operations require additional heavy libraries or large extra code.
    private fun notImplemented(name: String): Nothing = throw UnsupportedOperationException("$name is not implemented in PdfRepository. Use PdfProcessor or add implementation.")

    fun compressPdf(pdfFile: File, outFile: File): File {
        processor.compressPdf(pdfFile, outFile)
        return outFile
    }

    fun pdfToWord(pdfFile: File, outFile: File): File {
        processor.pdfToDocx(pdfFile, outFile)
        return outFile
    }

    fun pdfToPowerPoint(pdfFile: File, outFile: File): File {
        processor.pdfToPptx(pdfFile, outFile)
        return outFile
    }

    fun pdfToExcel(pdfFile: File, outFile: File): File {
        processor.pdfToXlsx(pdfFile, outFile)
        return outFile
    }
    fun editPdf(pdfFile: File, outFile: File): File = notImplemented("editPdf")
    fun signPdf(pdfFile: File, outFile: File): File = notImplemented("signPdf")
    fun rotatePdf(pdfFile: File, outFile: File): File = notImplemented("rotatePdf")
    fun unlockPdf(pdfFile: File, outFile: File): File = notImplemented("unlockPdf")
    fun organizePdf(pdfFile: File, outFile: File): File = notImplemented("organizePdf")
    fun repairPdf(pdfFile: File, outFile: File): File = notImplemented("repairPdf")
    fun addPageNumbers(pdfFile: File, outFile: File): File = notImplemented("addPageNumbers")
}