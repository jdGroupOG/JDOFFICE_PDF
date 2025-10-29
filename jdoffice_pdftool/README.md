# jdoffice_pdftool

## Overview
jdoffice_pdftool is an Android application designed to perform a wide range of PDF operations offline. The application provides users with tools to manage and manipulate PDF files efficiently, including merging, splitting, compressing, converting between formats, editing, signing, watermarking, rotating, unlocking, protecting, organizing, repairing, adding page numbers, scanning, OCR, comparing, redacting, and cropping PDFs.

## Features
- **Merge PDF**: Combine multiple PDF files into a single document.
- **Split PDF**: Separate a PDF into individual pages or sets of pages.
- **Compress PDF**: Reduce the file size of PDFs while maintaining quality.
- **Convert PDF to Word**: Transform PDF files into editable DOC and DOCX formats.
- **Convert PDF to PowerPoint**: Create PPT and PPTX slideshows from PDF documents.
- **Convert PDF to Excel**: Extract data from PDFs into Excel spreadsheets.
- **Convert Word to PDF**: Convert DOC and DOCX files into PDF format.
- **Convert PowerPoint to PDF**: Change PPT and PPTX files into PDF documents.
- **Convert Excel to PDF**: Transform Excel spreadsheets into PDF format.
- **Edit PDF**: Add text, images, and annotations to PDF files.
- **Convert PDF to JPG**: Extract images from PDFs or convert each page to JPG.
- **Convert JPG to PDF**: Create PDF documents from JPG images.
- **Sign PDF**: Add electronic signatures to PDF documents.
- **Watermark PDF**: Apply text or image watermarks to PDFs.
- **Rotate PDF**: Change the orientation of PDF pages.
- **Unlock PDF**: Remove password protection from PDF files.
- **Protect PDF**: Add password protection to PDF documents.
- **Organize PDF**: Rearrange, delete, or add pages in a PDF file.
- **Repair PDF**: Fix corrupted PDF files and recover data.
- **Add Page Numbers**: Insert page numbers into PDF documents.
- **Scan to PDF**: Capture and convert document scans to PDF format.
- **OCR PDF**: Convert scanned PDFs into searchable and selectable text.
- **Compare PDF**: View side-by-side comparisons of different PDF versions.
- **Redact PDF**: Permanently remove sensitive information from PDFs.
- **Crop PDF**: Trim margins or select specific areas of PDF documents.

## Setup Instructions
1. **Clone the Repository**: 
   ```bash
   git clone https://github.com/yourusername/jdoffice_pdftool.git
   cd jdoffice_pdftool
   ```

2. **Open the Project**: Open the project in Android Studio.

3. **Build the Project**: Use Gradle to build the project and generate the APK.

4. **Run the Application**: Connect your Android device or use an emulator to run the application.

### Tesseract (OCR) data
This project uses `tess-two` for on-device OCR. You must provide Tesseract traineddata files in the app assets before using OCR features.

1. Run the helper script to download English traineddata (run locally and commit the resulting file - it's large ~20-60MB):

```bash
./tools/download_tessdata.sh
```

2. The script places `eng.traineddata` into `app/src/main/assets/tessdata/`. Commit and push that file if you intend to run OCR in CI or on devices without network access.

Note: traineddata files are large; consider storing them outside the repo or downloading them as part of your CI/release process.

## GitHub Actions
This project includes a GitHub Actions workflow to automatically build the APK whenever changes are pushed to the repository. The workflow is defined in `.github/workflows/android-build.yml`.

## Libraries Used
Refer to the `libs/README.md` file for information about the libraries integrated into the project.

## License
This project is licensed under the MIT License - see the LICENSE file for details.