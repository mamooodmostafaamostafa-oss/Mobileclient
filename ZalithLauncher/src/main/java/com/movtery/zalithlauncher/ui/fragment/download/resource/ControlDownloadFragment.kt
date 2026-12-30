package com.movtery.zalithlauncher.ui.fragment.download.resource

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.movtery.zalithlauncher.utils.path.PathManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File
import java.net.URL

class ControlDownloadFragment(private val parentFragment: Fragment? = null) : Fragment() {

      private val baseUrl = "https://raw." + "githubusercontent.com" + "/mamooodmostafaamostafa-oss/Mobileclient-control/main/"
  
  

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val context = requireContext()
        val scrollView = ScrollView(context)
        val rootLayout = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }
        scrollView.addView(rootLayout)

        val progressBar = ProgressBar(context)
        rootLayout.addView(progressBar)

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val jsonText = URL(baseUrl + "index.json").readText()
                val jsonArray = JSONArray(jsonText)

                withContext(Dispatchers.Main) {
                    rootLayout.removeView(progressBar)
                    for (i in 0 until jsonArray.length()) {
                        val item = jsonArray.getJSONObject(i)
                        val name = item.getString("name")
                        val author = item.optString("author", "Mobile Client")
                        val desc = item.optString("description", "")
                        val fileName = item.getString("file")

                        val card = LinearLayout(context).apply {
                            orientation = LinearLayout.VERTICAL
                            setPadding(24, 24, 24, 24)
                        }

                        val titleView = TextView(context).apply {
                            text = "$name  (by $author)"
                            textSize = 18f
                        }

                        val descView = TextView(context).apply {
                            text = desc
                            textSize = 14f
                        }

                        val downloadBtn = Button(context).apply {
                            text = "Download Layout"
                            setOnClickListener {
                                isEnabled = false
                                text = "Downloading..."
                                lifecycleScope.launch(Dispatchers.IO) {
                                    try {
                                        val content = URL(baseUrl + fileName).readText()
                                        val targetDir = File(PathManager.DIR_CTRLMAP_PATH)
                                        if (!targetDir.exists()) targetDir.mkdirs()
                                        File(targetDir, fileName).writeText(content)
                                        withContext(Dispatchers.Main) {
                                            text = "Installed ✓"
                                            Toast.makeText(context, "$name installed!", Toast.LENGTH_SHORT).show()
                                        }
                                    } catch (e: Exception) {
                                        withContext(Dispatchers.Main) {
                                            isEnabled = true
                                            text = "Retry Download"
                                            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            }
                        }

                        card.addView(titleView)
                        card.addView(descView)
                        card.addView(downloadBtn)
                        rootLayout.addView(card)
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    rootLayout.removeView(progressBar)
                    val errorText = TextView(context).apply {
                        text = "Failed to load layouts: ${e.message}"
                    }
                    rootLayout.addView(errorText)
                }
            }
        }

        return scrollView
    }
}
