package com.jdoffice.pdftool.ui

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

/**
 * Simple ViewModel that exposes operation status. The heavy PDF logic lives in PdfProcessor/PdfRepository
 * and is invoked from Activities/Fragments. Keeping the ViewModel minimal avoids unnecessary coupling.
 */
class MainViewModel : ViewModel() {
    val status = MutableLiveData<String>()
}