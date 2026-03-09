package com.example.robinfileviewer

import android.net.Uri

data class FileData(
    val name: String,
    val uri: Uri,
    var hasBeenOpened: Boolean = false  // Track if the file has been opened
)
