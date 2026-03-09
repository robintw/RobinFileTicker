package com.example.robinfileviewer

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray
import org.json.JSONObject

class FileAdapter(private val context: Context, private val fileList: List<FileData>) :
    RecyclerView.Adapter<FileAdapter.FileViewHolder>() {

    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("FileBrowserPrefs", Context.MODE_PRIVATE)

    class FileViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val fileName: TextView = itemView.findViewById(R.id.fileNameTextView)
        val tickMark: ImageView = itemView.findViewById(R.id.tickMarkImageView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FileViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_file, parent, false)
        return FileViewHolder(view)
    }

    override fun onBindViewHolder(holder: FileViewHolder, position: Int) {
        val fileData = fileList[position]
        holder.fileName.text = fileData.name

        // Show or hide tickmark based on file open state
        holder.tickMark.visibility = if (fileData.hasBeenOpened) View.VISIBLE else View.GONE

        // Handle normal tap to open the file
        holder.itemView.setOnClickListener {
            openFile(context, fileData)
        }

        // Handle long press to reset tickmark
        holder.itemView.setOnLongClickListener {
            fileData.hasBeenOpened = false
            saveOpenedFiles(context, fileList)
            notifyDataSetChanged()
            Toast.makeText(context, "Tickmark reset for ${fileData.name}", Toast.LENGTH_SHORT).show()
            true // Return true to indicate the event was handled
        }
    }

    override fun getItemCount(): Int {
        return fileList.size
    }

    private fun getMimeType(fileName: String): String {
        return when {
            fileName.endsWith(".pdf", ignoreCase = true) -> "application/pdf"
            fileName.endsWith(".jpg", ignoreCase = true) || fileName.endsWith(".jpeg", ignoreCase = true) -> "image/jpeg"
            fileName.endsWith(".png", ignoreCase = true) -> "image/png"
            fileName.endsWith(".txt", ignoreCase = true) -> "text/plain"
            fileName.endsWith(".mp4", ignoreCase = true) -> "video/mp4"
            fileName.endsWith(".mp3", ignoreCase = true) -> "audio/mpeg"
            fileName.endsWith(".m4a", ignoreCase = true) -> "audio/mp4" // Correct MIME type for .m4a
            fileName.endsWith(".wav", ignoreCase = true) -> "audio/wav"
            fileName.endsWith(".html", ignoreCase = true) -> "text/html"
            fileName.endsWith(".doc", ignoreCase = true) || fileName.endsWith(".docx", ignoreCase = true) -> "application/msword"
            fileName.endsWith(".xls", ignoreCase = true) || fileName.endsWith(".xlsx", ignoreCase = true) -> "application/vnd.ms-excel"
            fileName.endsWith(".ppt", ignoreCase = true) || fileName.endsWith(".pptx", ignoreCase = true) -> "application/vnd.ms-powerpoint"
            else -> "*/*" // Default: Let the system choose the best app
        }
    }



    private fun openFile(context: Context, fileData: FileData) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(fileData.uri, getMimeType(fileData.name))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(Intent.createChooser(intent, "Open with"))

            // Mark file as opened
            fileData.hasBeenOpened = true
            saveOpenedFiles(context, fileList)
            notifyDataSetChanged() // Update UI

        } catch (e: Exception) {
            Toast.makeText(context, "Error opening file: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    fun resetAllFiles() {
        for (file in fileList) {
            file.hasBeenOpened = false
        }
        saveOpenedFiles(context, fileList)
        notifyDataSetChanged()
    }

    private fun saveOpenedFiles(context: Context, fileList: List<FileData>) {
        // Keep entries from other folders, only replace entries for the current folder
        val currentUris = fileList.map { it.uri.toString() }.toSet()
        val existing = JSONArray(sharedPreferences.getString("opened_files", "[]"))

        val merged = JSONArray()
        for (i in 0 until existing.length()) {
            val obj = existing.getJSONObject(i)
            if (obj.getString("uri") !in currentUris) {
                merged.put(obj)
            }
        }
        for (file in fileList) {
            merged.put(JSONObject().apply {
                put("uri", file.uri.toString())
                put("hasBeenOpened", file.hasBeenOpened)
            })
        }
        sharedPreferences.edit().putString("opened_files", merged.toString()).apply()
    }
}
