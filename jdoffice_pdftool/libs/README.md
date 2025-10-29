# jdoffice_pdftool Libraries

This project utilizes various libraries to perform a wide range of PDF operations offline. Below is a list of the key libraries used in the "jdoffice_pdftool" application along with their functionalities:

1. **PDFBox**: 
   - A Java library for working with PDF documents. It allows for creating, manipulating, and extracting content from PDF files.
   - Used for merging, splitting, and editing PDFs.

2. **iText**: 
   - A powerful library for creating and manipulating PDF documents in Java.
   - Used for converting between PDF and other formats, as well as adding watermarks and signatures.

3. **Apache Commons IO**: 
   - A library that provides utility classes for input and output operations.
   - Used for file handling and manipulation.

4. **Tesseract OCR**: 
   - An optical character recognition engine for various operating systems.
   - Used for converting scanned PDFs into searchable text.

5. **OkHttp**: 
   - A networking library for making HTTP requests.
   - Used for downloading files and accessing online resources if needed.

6. **AndroidX**: 
   - A set of libraries that provide backward-compatible features and components for Android development.
   - Used for UI components and lifecycle management.

7. **Gson**: 
   - A library for converting Java objects to JSON and vice versa.
   - Used for handling data serialization and deserialization.

## Installation

To include these libraries in your project, add the following dependencies to your `build.gradle` file:

```groovy
dependencies {
    implementation 'org.apache.pdfbox:pdfbox:2.0.24'
    implementation 'com.itextpdf:itext7-core:7.1.15'
    implementation 'commons-io:commons-io:2.8.0'
    implementation 'com.google.code.tesseract.android:tess-two:9.1.0'
    implementation 'com.squareup.okhttp3:okhttp:4.9.1'
    implementation 'androidx.appcompat:appcompat:1.3.1'
    implementation 'com.google.code.gson:gson:2.8.8'
}
```

## Usage

Refer to the documentation of each library for detailed usage instructions and examples. The application is designed to perform various PDF operations seamlessly, ensuring a smooth user experience.