package com.jdoffice.pdftool

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.multipdf.PDFMergerUtility
import com.tom_roush.pdfbox.multipdf.Splitter
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.encryption.AccessPermission
import com.tom_roush.pdfbox.pdmodel.encryption.StandardProtectionPolicy
import com.tom_roush.pdfbox.pdmodel.graphics.image.JPEGFactory
import com.tom_roush.pdfbox.pdmodel.PDPageContentStream
import com.tom_roush.pdfbox.rendering.PDFRenderer
import com.googlecode.tesseract.android.TessBaseAPI
import java.io.*

data class EditAction(val type: String, val content: Any)
data class PageNumberPosition(val position: String)
data class Change(val description: String, val page: Int)
data class Rect(val left: Int, val top: Int, val right: Int, val bottom: Int)

class PdfProcessor(private val ctx: Context) {

    private fun loadDocumentSafe(file: File): PDDocument {
        return PDDocument.load(file, MemoryUsageSetting.setupTempFileOnly())
    }

    fun mergePdfs(inputs: List<File>, output: File) {
        val merger = PDFMergerUtility()
        inputs.forEach { merger.addSource(it) }
        merger.destinationFileName = output.absolutePath
        merger.mergeDocuments(MemoryUsageSetting.setupTempFileOnly())
    }

    fun splitPdf(input: File, outDir: File): List<File> {
        var doc: PDDocument? = null
        try {
            doc = loadDocumentSafe(input)
            val splitter = Splitter()
            val pages = splitter.split(doc)
            val outFiles = mutableListOf<File>()
            var idx = 1
            for (pdoc in pages) {
                val f = File(outDir, "${input.nameWithoutExtension}_page_$idx.pdf")
                pdoc.save(f)
                pdoc.close()
                outFiles.add(f)
                idx++
            }
            return outFiles
        } finally {
            doc?.close()
        }
    }

    fun rotatePdf(input: File, output: File, degrees: Int) {
        var doc: PDDocument? = null
        try {
            doc = loadDocumentSafe(input)
            for (page in doc.pages) {
                val current = page.rotation
                page.rotation = (current + degrees) % 360
            }
            doc.save(output)
        } finally {
            doc?.close()
        }
    }

    fun compressPdf(input: File, output: File) {
        var doc: PDDocument? = null
        try {
            doc = loadDocumentSafe(input)
            doc.documentInformation = null
            doc.save(output)
        } finally {
            doc?.close()
        }
    }

    fun pdfToJpg(input: File, outDir: File, dpi: Float = 150f): List<File> {
        var doc: PDDocument? = null
        val outFiles = mutableListOf<File>()
        try {
            doc = loadDocumentSafe(input)
            val renderer = PDFRenderer(doc)
            for (i in 0 until doc.numberOfPages) {
                val bmp = renderer.renderImageWithDPI(i, dpi)
                val out = File(outDir, "${input.nameWithoutExtension}_page_${i + 1}.jpg")
                FileOutputStream(out).use { it.write(bitmapToJpeg(bmp)) }
                outFiles.add(out)
            }
            return outFiles
        } finally {
            doc?.close()
        }
    }

    private fun bitmapToJpeg(b: Bitmap): ByteArray {
        val baos = ByteArrayOutputStream()
        b.compress(Bitmap.CompressFormat.JPEG, 85, baos)
        return baos.toByteArray()
    }

    fun jpgsToPdf(images: List<File>, output: File) {
        val doc = PDDocument()
        try {
            for (imgFile in images) {
                val bitmap = BitmapFactory.decodeFile(imgFile.absolutePath)
                val page = PDPage(PDRectangle(bitmap.width.toFloat(), bitmap.height.toFloat()))
                doc.addPage(page)
                val pdImage = JPEGFactory.createFromImage(doc, bitmap)
                val content = PDPageContentStream(doc, page)
                content.drawImage(pdImage, 0f, 0f, page.mediaBox.width, page.mediaBox.height)
                content.close()
            }
            doc.save(output)
        } finally {
            doc.close()
        }
    }

    fun addTextWatermark(input: File, output: File, watermark: String) {
        var doc: PDDocument? = null
        try {
            doc = loadDocumentSafe(input)
            for (page in doc.pages) {
                val content = PDPageContentStream(doc, page, PDPageContentStream.AppendMode.APPEND, true, true)
                content.beginText()
                content.setFont(com.tom_roush.pdfbox.pdmodel.font.PDType1Font.HELVETICA_BOLD, 36f)
                content.newLineAtOffset(50f, 50f)
                content.showText(watermark)
                content.endText()
                content.close()
            }
            doc.save(output)
        } finally {
            doc?.close()
        }
    }

    fun protectPdf(input: File, output: File, ownerPass: String, userPass: String? = null) {
        var doc: PDDocument? = null
        try {
            doc = loadDocumentSafe(input)
            val access = AccessPermission()
            val policy = StandardProtectionPolicy(ownerPass, userPass, access)
            policy.encryptionKeyLength = 128
            doc.protect(policy)
            doc.save(output)
        } finally {
            doc?.close()
        }
    }

    fun unlockPdf(input: File, output: File, ownerPass: String) {
        var doc: PDDocument? = null
        try {
            doc = PDDocument.load(input, ownerPass, MemoryUsageSetting.setupTempFileOnly())
            doc.setAllSecurityToBeRemoved(true)
            doc.save(output)
        } finally {
            doc?.close()
        }
    }

    fun extractImages(input: File, outDir: File): List<File> {
        var doc: PDDocument? = null
        try {
            doc = loadDocumentSafe(input)
            val renderer = PDFRenderer(doc)
            val list = mutableListOf<File>()
            for (i in 0 until doc.numberOfPages) {
                val bmp = renderer.renderImageWithDPI(i, 150f)
                val out = File(outDir, "${input.nameWithoutExtension}_img_page_${i + 1}.jpg")
                FileOutputStream(out).use { it.write(bitmapToJpeg(bmp)) }
                list.add(out)
            }
            return list
        } finally {
            doc?.close()
        }
    }

    private fun ensureTessdata(tessDirPath: String) {
        val tessDir = File(tessDirPath)
        if (tessDir.exists() && tessDir.list()?.isNotEmpty() == true) return
        tessDir.mkdirs()
        try {
            val assetManager = ctx.assets
            val list = assetManager.list("tessdata") ?: return
            for (name in list) {
                val out = File(tessDir, name)
                assetManager.open("tessdata/$name").use { ins ->
                    FileOutputStream(out).use { os -> ins.copyTo(os) }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun ocrPdfPage(input: File, pageIndex: Int, tessDataPath: String, language: String = "eng"): String {
        var doc: PDDocument? = null
        try {
            ensureTessdata(tessDataPath)
            doc = loadDocumentSafe(input)
            val renderer = PDFRenderer(doc)
            val bitmap = renderer.renderImageWithDPI(pageIndex, 200f)
            val tess = TessBaseAPI()
            if (!tess.init(tessDataPath, language)) {
                tess.end()
                throw RuntimeException("Tess initialization failed (missing traineddata?). Ensure tessdata is present.")
            }
            tess.setImage(bitmap)
            val text = tess.utF8Text
            tess.end()
            return text ?: ""
        } finally {
            doc?.close()
        }
    }

    // Basic PDF -> DOCX (text-only, per-page paragraphs)
    fun pdfToDocx(input: File, outDocx: File) {
        var doc: PDDocument? = null
        try {
            doc = loadDocumentSafe(input)
            val stripper = com.tom_roush.pdfbox.text.PDFTextStripper()
            val xdoc = org.apache.poi.xwpf.usermodel.XWPFDocument()
            for (i in 0 until doc.numberOfPages) {
                stripper.startPage = i + 1
                stripper.endPage = i + 1
                val text = stripper.getText(doc)
                val p = xdoc.createParagraph()
                p.createRun().setText(text ?: "")
            }
            FileOutputStream(outDocx).use { xdoc.write(it) }
            xdoc.close()
        } finally {
            doc?.close()
        }
    }

    // Basic PDF -> PPTX (text-only: one slide per page)
    fun pdfToPptx(input: File, outPptx: File) {
        var doc: PDDocument? = null
        try {
            doc = loadDocumentSafe(input)
            val stripper = com.tom_roush.pdfbox.text.PDFTextStripper()
            val ppt = org.apache.poi.xslf.usermodel.XMLSlideShow()
            for (i in 0 until doc.numberOfPages) {
                stripper.startPage = i + 1
                stripper.endPage = i + 1
                val text = stripper.getText(doc)
                val slide = ppt.createSlide()
                val box = slide.createTextBox()
                box.text = text ?: ""
            }
            FileOutputStream(outPptx).use { ppt.write(it) }
            ppt.close()
        } finally {
            doc?.close()
        }
    }

    // Basic PDF -> XLSX (text-only: each page in its own row)
    fun pdfToXlsx(input: File, outXlsx: File) {
        var doc: PDDocument? = null
        try {
            doc = loadDocumentSafe(input)
            val stripper = com.tom_roush.pdfbox.text.PDFTextStripper()
            val wb = org.apache.poi.xssf.usermodel.XSSFWorkbook()
            val sheet = wb.createSheet("PDF Extract")
            var rowIndex = 0
            for (i in 0 until doc.numberOfPages) {
                stripper.startPage = i + 1
                stripper.endPage = i + 1
                val text = stripper.getText(doc)
                val row = sheet.createRow(rowIndex++)
                row.createCell(0).setCellValue(text ?: "")
            }
            FileOutputStream(outXlsx).use { wb.write(it) }
            wb.close()
        } finally {
            doc?.close()
        }
    }

    // Safe wrappers
    fun ocrPdfPageSafe(input: File, pageIndex: Int, tessDataPath: String, language: String = "eng"): String {
        try {
            return ocrPdfPage(input, pageIndex, tessDataPath, language)
        } catch (e: Exception) {
            throw RuntimeException("OCR failed: ${e.message}", e)
        }
    }

    fun addTextWatermarkSafe(input: File, output: File, watermark: String) {
        try {
            addTextWatermark(input, output, watermark)
        } catch (e: Exception) {
            throw RuntimeException("Watermark failed: ${e.message}", e)
        }
    }

    fun protectPdfSafe(input: File, output: File, ownerPass: String, userPass: String? = null) {
        try {
            protectPdf(input, output, ownerPass, userPass)
        } catch (e: Exception) {
            throw RuntimeException("Protect failed: ${e.message}", e)
        }
    }
}