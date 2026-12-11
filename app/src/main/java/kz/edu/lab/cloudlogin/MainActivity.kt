package kz.edu.lab.cloudlogin

import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import coil.load
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect

class MainActivity : ComponentActivity() {
    private val vm: AuthViewModel by viewModels()
    private fun dp(n: Int) = (n * resources.displayMetrics.density).toInt()
    private fun color(s: String) = Color.parseColor(s)
    private fun bg(s: String, r: Int = 20) = GradientDrawable().apply { setColor(color(s)); cornerRadius = dp(r).toFloat() }
    private fun label(s: String, size: Float, ink: String = "#172554", bold: Boolean = false) = TextView(this).apply {
        text = s; textSize = size; setTextColor(color(ink)); if (bold) setTypeface(null, Typeface.BOLD)
        setPadding(0, dp(8), 0, dp(8))
    }
    private fun button(s: String, fill: String, action: () -> Unit) = Button(this).apply {
        text = s; isAllCaps = false; textSize = 16f; setTextColor(Color.WHITE); background = bg(fill, 14)
        layoutParams = LinearLayout.LayoutParams(-1, dp(56)).apply { topMargin = dp(12) }; setOnClickListener { action() }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED) { vm.state.collect { render(it) } } }
    }
    private fun render(state: UiState) {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(24), dp(48), dp(24), dp(32)); setBackgroundColor(color("#F1F5F9")) }
        val scroll = ScrollView(this).apply { isFillViewport = true; addView(root) }
        setContentView(scroll)
        root.addView(label("CLOUD / ID", 15f, "#2563EB", true))
        root.addView(label("CloudLogin", 34f, bold = true))
        root.addView(label("Зертханалық жұмыс 09 • 2-нұсқа", 14f, "#64748B"))
        val card = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; background = bg("#FFFFFF"); setPadding(dp(24), dp(24), dp(24), dp(24)); layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(28) } }
        root.addView(card)
        if (state == UiState.Loading) { card.addView(ProgressBar(this)); card.addView(label("Сұраныс орындалуда…", 18f)); return }
        val profile = when (state) { is UiState.Success -> state.profile; is UiState.Error -> state.profile; else -> null }
        if (profile == null) {
            card.addView(label("Қош келдіңіз!", 26f, bold = true))
            card.addView(label("Google аккаунтыңыз арқылы қауіпсіз кіріңіз.", 16f, "#64748B"))
            card.addView(button("G  •  Google арқылы кіру", "#2563EB") { vm.login(this) })
        } else {
            val image = ImageView(this).apply { layoutParams = LinearLayout.LayoutParams(dp(96), dp(96)).apply { gravity = Gravity.CENTER }; background = bg("#DBEAFE", 48); clipToOutline = true; scaleType = ImageView.ScaleType.CENTER_CROP; contentDescription = "Профиль суреті" }
            image.load(profile.photo)
            card.addView(image)
            card.addView(label("Аккаунт профилі", 24f, bold = true))
            card.addView(label(profile.name, 20f, bold = true)); card.addView(label(profile.email, 16f, "#475569"))
            card.addView(label("● Google арқылы авторизацияланған", 14f, "#047857"))
            card.addView(button("Аккаунттан шығу", "#2563EB") { vm.logout(this) })
            card.addView(button("Аккаунтты жою", "#B91C1C") { AlertDialog.Builder(this).setTitle("Аккаунтты жою?").setMessage("Тек осы қолданбадағы Firebase аккаунты жойылады.").setNegativeButton("Болдырмау", null).setPositiveButton("Жою") { _, _ -> vm.delete(this) }.show() })
        }
        if (state is UiState.Error) card.addView(label(state.message, 15f, "#B91C1C"))
        root.addView(label("Firebase Authentication  •  Credential Manager", 13f, "#64748B"))
    }
}
