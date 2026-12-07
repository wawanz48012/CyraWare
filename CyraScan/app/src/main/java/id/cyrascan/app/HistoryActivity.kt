package id.cyrascan.app

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class HistoryActivity : AppCompatActivity() {

    private lateinit var items: MutableList<HistoryItem>
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)
        val list = findViewById<ListView>(R.id.listHistory)
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf())
        list.adapter = adapter
        reload()

        list.setOnItemClickListener { _, _, position, _ ->
            val item = items[position]
            startActivity(
                Intent(this, PreviewActivity::class.java)
                    .putExtra("path", HistoryStore.file(this, item).absolutePath)
                    .putExtra("historyId", item.id)
            )
        }
        list.setOnItemLongClickListener { _, _, position, _ ->
            showItemMenu(items[position])
            true
        }
    }

    private fun reload() {
        items = HistoryStore.list(this)
        adapter.clear()
        adapter.addAll(items.map { it.name })
        adapter.notifyDataSetChanged()
    }

    private fun showItemMenu(item: HistoryItem) {
        AlertDialog.Builder(this)
            .setTitle(item.name)
            .setItems(arrayOf("Rename", "Hapus Permanen")) { _, which ->
                if (which == 0) showRename(item) else confirmDelete(item)
            }
            .show()
    }

    private fun showRename(item: HistoryItem) {
        val input = EditText(this).apply { setText(item.name) }
        AlertDialog.Builder(this)
            .setTitle("Rename")
            .setView(input)
            .setPositiveButton("Simpan") { _, _ ->
                val name = input.text.toString().trim()
                if (name.isNotEmpty()) {
                    HistoryStore.rename(this, item, name)
                    reload()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun confirmDelete(item: HistoryItem) {
        AlertDialog.Builder(this)
            .setTitle("Hapus permanen?")
            .setMessage("Base scan ini akan dihapus dari app dan tidak bisa dikembalikan. File yang sudah diekspor ke Downloads tidak ikut terhapus.")
            .setPositiveButton("Hapus") { _, _ ->
                HistoryStore.delete(this, item)
                reload()
                Toast.makeText(this, "Terhapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
