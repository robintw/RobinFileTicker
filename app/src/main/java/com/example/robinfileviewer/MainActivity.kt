package com.example.robinfileviewer

import android.Manifest
import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.DocumentsContract
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray
import android.content.Intent
import java.time.LocalDate
import java.time.Month


class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyStateButton: Button
    private lateinit var adapter: FileAdapter
    private val fileList = mutableListOf<FileData>()
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var folderPickerLauncher: ActivityResultLauncher<Uri?>

    private val datePattern = Regex(
        """(\d{1,2})(?:st|nd|rd|th)?\s+(January|February|March|April|May|June|July|August|September|October|November|December)\s+(\d{4})""",
        RegexOption.IGNORE_CASE
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setSupportActionBar(findViewById<Toolbar>(R.id.toolbar))

        sharedPreferences = getSharedPreferences("FileBrowserPrefs", Context.MODE_PRIVATE)
        emptyStateButton = findViewById(R.id.selectFolderEmptyButton)
        recyclerView = findViewById(R.id.recyclerView)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = FileAdapter(this, fileList)
        recyclerView.adapter = adapter

        folderPickerLauncher = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
            uri?.let {
                saveSelectedFolder(it)
                loadFilesFromFolder(it)
            }
        }

        emptyStateButton.setOnClickListener { launchFolderPicker() }

        val savedFolderUri = sharedPreferences.getString("SELECTED_FOLDER_URI", null)
        if (savedFolderUri != null) {
            loadFilesFromFolder(Uri.parse(savedFolderUri))
        } else {
            updateUiState(folderSelected = false)
        }
    }

    private fun launchFolderPicker() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            requestPermissions(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), 1)
        }
        folderPickerLauncher.launch(null)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_select_folder -> {
                launchFolderPicker()
                true
            }
            R.id.action_untick_all -> {
                adapter.resetAllFiles()
                Toast.makeText(this, "All ticks cleared", Toast.LENGTH_SHORT).show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun updateUiState(folderSelected: Boolean) {
        emptyStateButton.visibility = if (folderSelected) View.GONE else View.VISIBLE
        recyclerView.visibility = if (folderSelected) View.VISIBLE else View.GONE
    }

    private fun extractDate(fileName: String): LocalDate? {
        val match = datePattern.find(fileName) ?: return null
        return try {
            val day = match.groupValues[1].toInt()
            val month = Month.valueOf(match.groupValues[2].uppercase())
            val year = match.groupValues[3].toInt()
            LocalDate.of(year, month, day)
        } catch (e: Exception) {
            null
        }
    }

    private fun saveSelectedFolder(uri: Uri) {
        contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        sharedPreferences.edit().putString("SELECTED_FOLDER_URI", uri.toString()).apply()
        Toast.makeText(this, "Folder saved!", Toast.LENGTH_SHORT).show()
    }

    private fun loadFilesFromFolder(uri: Uri) {
        fileList.clear()

        val docId = DocumentsContract.getTreeDocumentId(uri)
        val treeUri = DocumentsContract.buildChildDocumentsUriUsingTree(uri, docId)

        val projection = arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME)
        val openedFiles = getOpenedFiles()

        contentResolver.query(treeUri, projection, null, null, null)?.use { cursor ->
            while (cursor.moveToNext()) {
                val documentId = cursor.getString(0)
                val displayName = cursor.getString(1)

                val fileUri = DocumentsContract.buildDocumentUriUsingTree(uri, documentId)
                val hasBeenOpened = openedFiles.contains(fileUri.toString())

                fileList.add(FileData(displayName, fileUri, hasBeenOpened))
            }
        }

        // Sort: dated files ascending by date, then undated files alphabetically
        fileList.sortWith(Comparator { a, b ->
            val dateA = extractDate(a.name)
            val dateB = extractDate(b.name)
            when {
                dateA != null && dateB != null -> dateA.compareTo(dateB)
                dateA != null -> -1
                dateB != null -> 1
                else -> a.name.compareTo(b.name, ignoreCase = true)
            }
        })

        updateUiState(folderSelected = true)
        adapter.notifyDataSetChanged()
    }

    private fun getOpenedFiles(): Set<String> {
        val openedFilesJson = sharedPreferences.getString("opened_files", "[]")
        val jsonArray = JSONArray(openedFilesJson)
        val openedFilesSet = mutableSetOf<String>()

        for (i in 0 until jsonArray.length()) {
            val jsonObject = jsonArray.getJSONObject(i)
            if (jsonObject.getBoolean("hasBeenOpened")) {
                openedFilesSet.add(jsonObject.getString("uri"))
            }
        }

        return openedFilesSet
    }
}
