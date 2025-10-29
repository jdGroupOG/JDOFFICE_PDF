package com.jdoffice.pdftool

import android.Manifest
import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class MainActivity : AppCompatActivity() {
    private lateinit var processor: PdfProcessor
    private val selectedUris = mutableListOf<Uri>()
    private lateinit var tvStatus: TextView
    private lateinit var progressBar: ProgressBar

    private val pickPdfs = registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris: List<Uri>? ->
        selectedUris.clear()
        if (uris != null) {
            selectedUris.addAll(uris)
            tvStatus.text = "Selected ${uris.size} files"
        }
    }

    private val pickImages = registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris: List<Uri>? ->
        if (!uris.isNullOrEmpty()) {
            lifecycleScope.launch { jpgsToPdfFromUris(uris) }
        }
    }

    private fun requestNecessaryPermissions() {
        val read = ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
        val write = ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
        val camera = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
        if (read != android.content.pm.PackageManager.PERMISSION_GRANTED || write != android.content.pm.PackageManager.PERMISSION_GRANTED || camera != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.CAMERA))
        }
    }

    private fun showProgress(show: Boolean, message: String? = null) {
        runOnUiThread {
            progressBar.visibility = if (show) View.VISIBLE else View.GONE
            tvStatus.text = message ?: if (show) "Working..." else "Idle"
        }
    }

    private fun showError(message: String) {
        runOnUiThread {
            tvStatus.text = message
            AlertDialog.Builder(this)
                .setTitle("Error")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        processor = PdfProcessor(this)
        tvStatus = findViewById(R.id.tvStatus)
        progressBar = findViewById(R.id.progressBar)

        // request storage/camera permissions up front
        requestNecessaryPermissions()

        findViewById<Button>(R.id.mergeButton).setOnClickListener { pickPdfs.launch(arrayOf("application/pdf")) }
        findViewById<Button>(R.id.mergeButton).setOnLongClickListener {
            if (selectedUris.size < 2) {
                Toast.makeText(this, "Select 2+ PDFs to merge (tap to pick)", Toast.LENGTH_SHORT).show()
                return@setOnLongClickListener true
            }
            lifecycleScope.launch { mergeSelected() }
            true
        }

        findViewById<Button>(R.id.splitButton).setOnClickListener {
            if (selectedUris.isEmpty()) { Toast.makeText(this, "Select a PDF (long-press Merge to pick)", Toast.LENGTH_SHORT).show(); return@setOnClickListener }
            lifecycleScope.launch { splitFirst() }
        }

        findViewById<Button>(R.id.convertButton).setOnClickListener {
            if (selectedUris.isEmpty()) { Toast.makeText(this, "Select a PDF", Toast.LENGTH_SHORT).show(); return@setOnClickListener }
            lifecycleScope.launch { pdfToJpgFirst() }
        }

        findViewById<Button>(R.id.editButton).setOnClickListener {
            pickImages.launch(arrayOf("image/*"))
        }

        findViewById<Button>(R.id.ocrButton).setOnClickListener {
            if (selectedUris.isEmpty()) { Toast.makeText(this, "Select a PDF", Toast.LENGTH_SHORT).show(); return@setOnClickListener }
            lifecycleScope.launch { ocrFirstPage() }
        }

        findViewById<Button>(R.id.watermarkButton).setOnClickListener {
            if (selectedUris.isEmpty()) { Toast.makeText(this, "Select a PDF", Toast.LENGTH_SHORT).show(); return@setOnClickListener }
            lifecycleScope.launch { addWatermarkFirst() }
        }

        findViewById<Button>(R.id.protectButton).setOnClickListener {
            if (selectedUris.isEmpty()) { Toast.makeText(this, "Select a PDF", Toast.LENGTH_SHORT).show(); return@setOnClickListener }
            lifecycleScope.launch { protectFirst() }
        }
    }

    private suspend fun uriToFile(uri: Uri, outFile: File): Boolean = withContext(Dispatchers.IO) {
        try {
            contentResolver.openInputStream(uri).use { input ->
                FileOutputStream(outFile).use { output ->
                    input?.copyTo(output)
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private suspend fun mergeSelected() = withContext(Dispatchers.IO) {
        showProgress(true, "Merging... (will save to app files)")
        try {
            val files = selectedUris.mapIndexed { idx, uri ->
                val f = File(cacheDir, "pick_${idx}_${nameForUri(uri)}.pdf")
                uriToFile(uri, f)
                f
            }
            val out = File(getExternalFilesDir(null), "merged_${System.currentTimeMillis()}.pdf")
            processor.mergePdfs(files, out)
            showProgress(false, "Merged -> ${out.absolutePath}")
        } catch (e: Exception) {
            e.printStackTrace()
            showProgress(false, "Merge failed: ${e.message}")
            showError("Merge failed: ${e.message}")
        }
    }

    private suspend fun splitFirst() = withContext(Dispatchers.IO) {
        showProgress(true, "Splitting...")
        try {
            val inFile = File(cacheDir, "pick_0_${nameForUri(selectedUris[0])}.pdf")
            uriToFile(selectedUris[0], inFile)
            val outDir = File(getExternalFilesDir(null), "split_${System.currentTimeMillis()}")
            outDir.mkdirs()
            val parts = processor.splitPdf(inFile, outDir)
            showProgress(false, "Split -> ${parts.size} files in ${outDir.absolutePath}")
        } catch (e: Exception) {
            e.printStackTrace()
            showProgress(false, "Split failed: ${e.message}")
            showError("Split failed: ${e.message}")
        }
    }

    private suspend fun pdfToJpgFirst() = withContext(Dispatchers.IO) {
        showProgress(true, "Converting PDF → JPG...")
        try {
            val inFile = File(cacheDir, "pick_0_${nameForUri(selectedUris[0])}.pdf")
            uriToFile(selectedUris[0], inFile)
            val outDir = File(getExternalFilesDir(null), "pdfjpg_${System.currentTimeMillis()}")
            outDir.mkdirs()
            val imgs = processor.pdfToJpg(inFile, outDir)
            showProgress(false, "PDF→JPG -> ${imgs.size} images at ${outDir.absolutePath}")
        } catch (e: Exception) {
            e.printStackTrace()
            showProgress(false, "PDF→JPG failed: ${e.message}")
            showError("PDF→JPG failed: ${e.message}")
        }
    }

    private suspend fun jpgsToPdfFromUris(uris: List<Uri>) {
        withContext(Dispatchers.IO) {
            showProgress(true, "Creating PDF from images...")
            try {
                val imgs = uris.mapIndexed { idx, uri ->
                    val ext = contentResolver.getType(uri)?.substringAfterLast("/") ?: "jpg"
                    val f = File(cacheDir, "img_${idx}.$ext")
                    uriToFile(uri, f)
                    f
                }
                val out = File(getExternalFilesDir(null), "imgs_to_pdf_${System.currentTimeMillis()}.pdf")
                processor.jpgsToPdf(imgs, out)
                showProgress(false, "JPG→PDF -> ${out.absolutePath}")
            } catch (e: Exception) {
                e.printStackTrace()
                showProgress(false, "JPG→PDF failed: ${e.message}")
                showError("JPG→PDF failed: ${e.message}")
            }
        }
    }

    private suspend fun ocrFirstPage() = withContext(Dispatchers.IO) {
        showProgress(true, "Running OCR (ensure tessdata is present in assets)")
        try {
            val inFile = File(cacheDir, "pick_0_${nameForUri(selectedUris[0])}.pdf")
            uriToFile(selectedUris[0], inFile)
            val tessPath = filesDir.absolutePath + "/tessdata"
            val text = processor.ocrPdfPageSafe(inFile, 0, tessPath, "eng")
            showProgress(false, "OCR result (first 200 chars): ${text.take(200)}")
        } catch (e: Exception) {
            e.printStackTrace()
            showProgress(false, "OCR failed: ${e.message}")
            showError("OCR failed: ${e.message}")
        }
    }

    private suspend fun addWatermarkFirst() = withContext(Dispatchers.IO) {
        showProgress(true, "Adding watermark...")
        try {
            val inFile = File(cacheDir, "pick_0_${nameForUri(selectedUris[0])}.pdf")
            uriToFile(selectedUris[0], inFile)
            val out = File(getExternalFilesDir(null), "watermarked_${System.currentTimeMillis()}.pdf")
            processor.addTextWatermarkSafe(inFile, out, "JDOffice")
            showProgress(false, "Watermark added -> ${out.absolutePath}")
        } catch (e: Exception) {
            e.printStackTrace()
            showProgress(false, "Watermark failed: ${e.message}")
            showError("Watermark failed: ${e.message}")
        }
    }

    private suspend fun protectFirst() = withContext(Dispatchers.IO) {
        showProgress(true, "Protecting PDF...")
        try {
            val inFile = File(cacheDir, "pick_0_${nameForUri(selectedUris[0])}.pdf")
            uriToFile(selectedUris[0], inFile)
            val out = File(getExternalFilesDir(null), "protected_${System.currentTimeMillis()}.pdf")
            processor.protectPdfSafe(inFile, out, ownerPass = "1234", userPass = "user")
            showProgress(false, "Protected -> ${out.absolutePath}")
        } catch (e: Exception) {
            e.printStackTrace()
            showProgress(false, "Protect failed: ${e.message}")
            showError("Protect failed: ${e.message}")
        }
    }

    private fun nameForUri(uri: Uri): String {
        var name = "file"
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && nameIndex >= 0) name = cursor.getString(nameIndex)
        }
        return name.replace("[^a-zA-Z0-9._-]".toRegex(), "_")
    }
}