package com.movtery.zalithlauncher.ui.fragment.download.resource

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.movtery.zalithlauncher.utils.path.PathManager
import org.json.JSONArray
import java.io.File

class ControlDownloadFragment(private val parentFragment: Fragment? = null) : Fragment() {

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

        try {
            val jsonText = context.assets.open("controls_store.json").bufferedReader().use { it.readText() }
            val jsonArray = JSONArray(jsonText)

            for (i in 0 until jsonArray.length()) {
                val item = jsonArray.getJSONObject(i)
                val name = item.getString("name")
                val author = item.optString("author", "Mobile Client")
                val desc = item.optString("description", "")
                val fileName = item.getString("fileName")
                val layoutJson = item.getJSONObject("layout").toString(2)

                val card = LinearLayout(context).apply {
                    orientation = LinearLayout.VERTICAL
                    setPadding(32, 28, 32, 28)
                    val params = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        bottomMargin = 24
                    }
                    layoutParams = params
                    background = GradientDrawable().apply {
                        setColor(Color.parseColor("#16202A"))
                        cornerRadius = 24f
                        setStroke(2, Color.parseColor("#00E5FF"))
                    }
                }

                val titleView = TextView(context).apply {
                    text = name
                    textSize = 18f
                    setTextColor(Color.WHITE)
                }

                val authorView = TextView(context).apply {
                    text = "By: $author"
                    textSize = 13f
                    setTextColor(Color.parseColor("#00E5FF"))
                    setPadding(0, 4, 0, 10)
                }

                val descView = TextView(context).apply {
                    text = desc
                    textSize = 14f
                    setTextColor(Color.LTGRAY)
                    setPadding(0, 0, 0, 18)
                }

                val targetDir = File(PathManager.DIR_CTRLMAP_PATH)
                val targetFile = File(targetDir, fileName)

                val installBtn = Button(context).apply {
                    text = if (targetFile.exists()) "Installed ✓" else "Install Layout"
                    isEnabled = !targetFile.exists()
                    setOnClickListener {
                        try {
                            if (!targetDir.exists()) targetDir.mkdirs()
                            targetFile.writeText(layoutJson)
                            text = "Installed ✓"
                            isEnabled = false
                            Toast.makeText(context, "$name installed!", Toast.LENGTH_SHORT).show()
                        } catch (e: Exception) {
                            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                card.addView(titleView)
                card.addView(authorView)
                card.addView(descView)
                card.addView(installBtn)
                rootLayout.addView(card)
            }
        } catch (e: Exception) {
            val errorText = TextView(context).apply {
                text = "Failed to load store: ${e.message}"
                setTextColor(Color.RED)
            }
            rootLayout.addView(errorText)
        }

        return scrollView
    }
}
