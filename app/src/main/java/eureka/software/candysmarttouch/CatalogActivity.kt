package eureka.software.candysmarttouch

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.core.view.isVisible
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import eureka.software.candysmarttouch.databinding.SheetCycleBinding
import eureka.software.candysmarttouch.databinding.ActivityCatalogBinding
import eureka.software.candysmarttouch.databinding.CatalogRowBinding

class CatalogActivity : AppCompatActivity() {
    private val localText = LocalText { id, args -> getString(id, *args) }
    private lateinit var ui: ActivityCatalogBinding
    private val catalog by lazy { assets.open("candy-catalog.json").bufferedReader().use { Catalog.read(it, localText) } }
    private val prefs by lazy { getSharedPreferences("catalog-v1", MODE_PRIVATE) }
    private var visible = emptyList<Cycle>()
    private var launchButton: Button? = null
    private var needsUpload = false

    private fun current(c: Cycle): Settings {
        val values = prefs.getString(c.id, null)?.split(',')?.mapNotNull { it.toIntOrNull() }
        if (values?.size != 3) return c.defaults
        return Settings(values[0], values[1], values[2]).takeIf(c::valid) ?: c.defaults
    }

    private val rows = object : BaseAdapter() {
        override fun getCount() = visible.size
        override fun getItem(position: Int) = visible[position]
        override fun getItemId(position: Int) = position.toLong()
        override fun getView(position: Int, recycled: View?, parent: ViewGroup): View {
            val row = recycled?.let { CatalogRowBinding.bind(it) }
                ?: CatalogRowBinding.inflate(layoutInflater, parent, false)
            val c = getItem(position)
            val settings = current(c)
            row.title.text = c.title
            row.bookmark.isVisible = prefs.contains(c.id)
            row.symbol.setImageResource(c.icon())
            row.info.text = c.summary(settings)
            row.duration.text = c.duration(settings) ?: getString(R.string.extra_short)
            return row.root
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val oldCare = "extra.NFC_CARE_AUTO_CLEAN"
        if (prefs.contains(oldCare)) {
            val clean = catalog.cycles.single { it.care }
            val s = clean.defaults
            prefs.edit().remove(oldCare).putString(clean.id, "${s.temperature},${s.spin},${s.soil}").apply()
        }
        ui = ActivityCatalogBinding.inflate(layoutInflater)
        setContentView(ui.root)
        ViewCompat.setOnApplyWindowInsetsListener(ui.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or
                WindowInsetsCompat.Type.displayCutout() or WindowInsetsCompat.Type.ime())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        ui.model.text = getString(R.string.machine_model, catalog.model)
        ui.nfc.setOnClickListener { startActivity(Intent(this, DiagnosticsActivity::class.java)) }
        ui.list.adapter = rows
        ui.list.emptyView = ui.empty
        ui.list.setOnItemClickListener { _, _, index, _ -> details(visible[index]) }
        ui.filters.setOnCheckedStateChangeListener { _, _ -> refresh(true) }
        ui.search.doAfterTextChanged { refresh(true) }
        refresh(false)
    }

    override fun onResume() {
        super.onResume()
        ui.nfc.text = if (savedMachine() == null) getString(R.string.pair_short) else "NFC"
        launchButton?.text = launchLabel()
    }

    private fun launchLabel() = getString(when {
        savedMachine() == null -> R.string.pair
        needsUpload -> R.string.upload_title
        else -> R.string.go_nfc
    })

    private fun refresh(reset: Boolean) {
        val query = ui.search.text.toString().trim().lowercase().replace('ё', 'е')
        visible = catalog.cycles.filter { c ->
            val match = when (ui.filters.checkedChipId) {
                R.id.wash -> !c.dry && !c.care
                R.id.dry -> c.dry || c.combined
                R.id.extra -> c.profile != null
                R.id.saved -> prefs.contains(c.id)
                else -> true
            }
            match && "${c.title} ${c.kind} ${c.name}".lowercase().replace('ё', 'е').contains(query)
        }
        ui.status.text = getString(R.string.program_count, visible.size)
        ui.empty.text = when {
            ui.filters.checkedChipId == R.id.saved && query.isEmpty() -> getString(R.string.empty_saved)
            else -> getString(R.string.no_results)
        }
        rows.notifyDataSetChanged()
        if (reset) ui.list.setSelection(0)
    }

    private fun details(c: Cycle) {
        var value = current(c)
        val dialog = BottomSheetDialog(this)
        val sheet = SheetCycleBinding.inflate(dialog.layoutInflater)
        dialog.setContentView(sheet.root)
        sheet.title.text = c.title
        sheet.kind.text = if (c.extra) getString(R.string.extra_kind, c.kind) else c.kind
        fun update() {
            sheet.time.text = c.duration(value)?.let { getString(R.string.estimated, it) } ?: c.summary(value)
        }
        update()
        fun picker(field: View, input: MaterialAutoCompleteTextView, codes: List<Int>,
                   selected: Int, format: (Int) -> String, set: (Int) -> Unit) {
            field.isVisible = codes.size > 1
            if (!field.isVisible) return
            input.setSimpleItems(codes.map(format).toTypedArray())
            input.setText(format(selected), false)
            input.setOnItemClickListener { _, _, index, _ ->
                set(codes[index])
                update()
            }
        }
        picker(sheet.temperatureField, sheet.temperature, c.temperatures, value.temperature, { temperatureLabel(it, localText) }) {
            value = value.copy(temperature = it)
        }
        picker(sheet.spinField, sheet.spin, c.speeds, value.spin, { spinLabel(it, localText) }) { value = value.copy(spin = it) }
        picker(sheet.soilField, sheet.soil, c.levels, value.soil, {
            when (it) { 1 -> getString(R.string.light); 2 -> getString(R.string.medium); else -> getString(R.string.heavy) }
        }) { value = value.copy(soil = it) }
        needsUpload = c.profile != null
        sheet.note.isVisible = needsUpload
        sheet.note.text = when {
            c.care -> getString(R.string.care_note)
            else -> getString(R.string.extra_note)
        }
        val launch = sheet.launch.root
        launch.isVisible = c.canStart || needsUpload
        if (launch.isVisible) {
            launchButton = launch
            launch.text = launchLabel()
            launch.setOnClickListener {
                if (savedMachine() == null) {
                    startActivity(Intent(this, DiagnosticsActivity::class.java))
                } else if (c.valid(value)) {
                    startActivity(Intent(this, StartCycleActivity::class.java).apply {
                        putExtra("cycle", c.id)
                        putExtra("settings", intArrayOf(value.temperature, value.spin, value.soil))
                    })
                }
            }
        }
        sheet.save.setOnClickListener {
            if (c.valid(value)) {
                prefs.edit().putString(c.id, "${value.temperature},${value.spin},${value.soil}").apply()
                dialog.dismiss()
                refresh(false)
                Snackbar.make(ui.root, getString(R.string.saved_local), Snackbar.LENGTH_SHORT).show()
            }
        }
        sheet.reset.isVisible = prefs.contains(c.id)
        sheet.reset.setOnClickListener {
            prefs.edit().remove(c.id).apply()
            dialog.dismiss()
            refresh(false)
            Snackbar.make(ui.root, getString(R.string.reset_done), Snackbar.LENGTH_SHORT).show()
        }
        dialog.setOnDismissListener { launchButton = null }
        dialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED
        dialog.show()
    }
}

internal fun Cycle.icon() = when {
    dry -> R.drawable.ic_dry
    name.contains("RAPID") -> R.drawable.ic_quick
    else -> R.drawable.ic_wash
}
