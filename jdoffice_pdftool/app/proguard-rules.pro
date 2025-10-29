# ProGuard rules for jdoffice_pdftool application

# Keep the main application class
-keep class com.jdoffice.pdftool.MainActivity { *; }

# Keep the ViewModel classes
-keep class com.jdoffice.pdftool.ui.MainViewModel { *; }

# Keep the PdfRepository class
-keep class com.jdoffice.pdftool.PdfRepository { *; }

# Keep the PdfProcessor class
-keep class com.jdoffice.pdftool.PdfProcessor { *; }

# Keep all public methods in the classes
-keepclassmembers public class * {
    public *;
}

# Keep all annotations
-keepattributes *Annotation*

# Keep the PDF related libraries
-keep class com.itextpdf.** { *; }
-keep class org.apache.pdfbox.** { *; }

# Keep the Tesseract OCR classes
-keep class com.googlecode.tesseract.android.** { *; }

# Prevent obfuscation of the classes used for reflection
-keep class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Keep the Parcelable interface
-keep class * implements android.os.Parcelable {
    public static final ** CREATOR;
}