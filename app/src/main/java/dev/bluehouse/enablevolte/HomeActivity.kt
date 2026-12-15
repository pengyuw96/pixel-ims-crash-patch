package dev.bluehouse.enablevolte

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.telephony.CarrierConfigManager
import android.telephony.SubscriptionInfo
import android.view.Gravity
import android.view.ViewGroup
import android.view.WindowInsets
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import org.lsposed.hiddenapibypass.HiddenApiBypass
import rikka.shizuku.Shizuku

class HomeActivity : Activity() {
    private lateinit var body: LinearLayout
    private val handler = Handler(Looper.getMainLooper())
    private val ink = Color.rgb(24, 35, 50)
    private val accent = Color.rgb(0, 100, 91)
    private val muted = Color.rgb(75, 91, 109)
    private val refresh = Runnable { render() }
    private val received = Shizuku.OnBinderReceivedListener { handler.post(refresh) }
    private val died = Shizuku.OnBinderDeadListener { handler.post(refresh) }
    private val permission =
        Shizuku.OnRequestPermissionResultListener { _, _ ->
            if (isShizukuPermissionGranted()) ConfigReapplier.requestReapply(this, "permission granted")
            handler.post(refresh)
        }

    private fun dp(n: Int) = (n * resources.displayMetrics.density).toInt()

    private fun column() = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }

    private fun card(): LinearLayout =
        column().apply {
            background =
                GradientDrawable().apply {
                    setColor(Color.WHITE)
                    cornerRadius = dp(20).toFloat()
                }
            setPadding(dp(20), dp(16), dp(20), dp(16))
            body.addView(this, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(16) })
        }

    private fun LinearLayout.label(
        value: String,
        size: Int = 15,
        tint: Int = muted,
    ) {
        addView(
            TextView(this@HomeActivity).apply {
                text = value
                textSize = size.toFloat()
                setTextColor(tint)
                if (size >= 18) setTypeface(typeface, Typeface.BOLD)
                setPadding(0, dp(5), 0, dp(5))
            },
        )
    }

    private fun LinearLayout.action(
        title: String,
        click: () -> Unit,
    ) {
        addView(
            Button(this@HomeActivity).apply {
                text = title
                isAllCaps = false
                setOnClickListener { click() }
            },
        )
    }

    private fun LinearLayout.toggle(
        title: String,
        enabledNow: Boolean,
        available: Boolean,
        change: (Boolean) -> Unit,
    ) {
        addView(
            Switch(this@HomeActivity).apply {
                text = title
                textSize = 17f
                setTextColor(ink)
                gravity = Gravity.CENTER_VERTICAL
                minimumHeight = dp(58)
                isEnabled = available
                isChecked = enabledNow
                setOnClickListener {
                    val next = isChecked
                    isChecked = enabledNow
                    change(next)
                }
            },
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        HiddenApiBypass.addHiddenApiExemptions("L", "I")
        window.setDecorFitsSystemWindows(false)
        body = column()
        val scroll = ScrollView(this)
        scroll.setBackgroundColor(Color.rgb(241, 245, 248))
        scroll.setOnApplyWindowInsetsListener { view, insets ->
            val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
            view.setPadding(bars.left + dp(20), bars.top + dp(22), bars.right + dp(20), bars.bottom + dp(16))
            insets
        }
        scroll.addView(body, ViewGroup.LayoutParams(-1, -2))
        setContentView(scroll)
    }

    override fun onStart() {
        super.onStart()
        Shizuku.addBinderReceivedListenerSticky(received)
        Shizuku.addBinderDeadListener(died)
        Shizuku.addRequestPermissionResultListener(permission)
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    override fun onStop() {
        Shizuku.removeBinderReceivedListener(received)
        Shizuku.removeBinderDeadListener(died)
        Shizuku.removeRequestPermissionResultListener(permission)
        handler.removeCallbacksAndMessages(null)
        super.onStop()
    }

    private fun render() {
        if (isFinishing || isDestroyed) return
        handler.removeCallbacks(refresh)
        body.removeAllViews()
        body.label("Pixel IMS Lite", 28, ink)
        if (!isShizukuPermissionGranted()) {
            card().apply {
                label("需要 Shizuku 授权", 19, ink)
                label("请先启动 Shizuku，再允许 Pixel IMS Lite 管理 SIM 卡配置。")
                action("检查并授权") {
                    runCatching {
                        if (!Shizuku.pingBinder()) {
                            message("请先启动 Shizuku")
                        } else if (isShizukuPermissionGranted()) {
                            render()
                        } else {
                            Shizuku.requestPermission(0)
                        }
                    }.onFailure { message("请在 Shizuku 中检查授权") }
                }
            }
            return
        }
        body.label("Shizuku 已连接", 15, accent)
        runCatching {
            val sims = CarrierModer(this).subscriptions.sortedBy { it.simSlotIndex }
            if (sims.isEmpty()) card().label("未发现已启用的 SIM 卡")
            for (sim in sims) {
                runCatching { showSim(sim) }.onFailure {
                    card().label("SIM ${sim.simSlotIndex + 1} 读取失败 · " + it.javaClass.simpleName)
                }
            }
        }.onFailure { card().label("读取 SIM 卡失败 · " + it.javaClass.simpleName) }
        card().apply {
            toggle("自动恢复配置", isReapplyEnabled(this@HomeActivity), true) {
                setReapplyEnabled(this@HomeActivity, it)
                render()
            }
            label("系统重启或运营商配置变化后，等待 Shizuku 可用再恢复。")
        }
        body.action("刷新状态") { render() }
        body.label("开关显示运营商配置。实际联网及通话取决于套餐、覆盖和系统设置。", 13)
    }

    private fun showSim(sim: SubscriptionInfo) {
        val id = sim.subscriptionId
        val mod = SubscriptionModer(applicationContext, id)
        val current = mod.configSnapshot()
        val status = ApplyResultTracker.statuses[id]
        val busy = ApplyResultTracker.isApplying(id)
        card().apply {
            label("SIM ${sim.simSlotIndex + 1}   ${sim.displayName}", 19, ink)
            if (current == null || current.isEmpty) {
                label("暂时无法读取运营商配置，请稍后刷新")
                return@apply
            }
            val ims = runCatching { mod.isIMSRegistered }.getOrNull()
            label(
                if (ims == true) {
                    "IMS 已注册"
                } else if (ims == false) {
                    "IMS 未注册"
                } else {
                    "IMS 状态未知"
                },
                14,
                accent,
            )
            val nrKey = CarrierConfigManager.KEY_CARRIER_NR_AVAILABILITIES_INT_ARRAY
            val voiceKey = CarrierConfigManager.KEY_CARRIER_VOLTE_AVAILABLE_BOOL
            val modes = current.getIntArray(nrKey)
            toggle("5G  ·  SA + NSA", RadioPolicy.hasBoth(modes), !busy) { enable ->
                confirm(sim, if (enable) "启用 5G" else "关闭 5G") {
                    mod.updateCarrierConfig(nrKey, RadioPolicy.modes(enable))
                }
            }
            if (modes != null && modes.isNotEmpty() && !RadioPolicy.hasBoth(modes)) label("当前仅启用了部分 5G 模式", 13)
            toggle("VoLTE  ·  高清通话", current.getBoolean(voiceKey), !busy) { enable ->
                confirm(sim, if (enable) "启用 VoLTE" else "关闭 VoLTE") {
                    mod.updateCarrierConfig(voiceKey, enable)
                    if (enable && ApplyResultTracker.statuses[id]?.applyState != ApplyState.FAILED) mod.restartIMSRegistration()
                }
            }
            when (status?.applyState) {
                ApplyState.APPLYING -> label("正在应用…")
                ApplyState.FAILED -> label("应用失败 · ${status.error}", 14, Color.rgb(160, 40, 30))
                ApplyState.APPLIED -> label(if (status.imsState == ImsCheckState.CHECKING) "正在检查 IMS 注册…" else "配置已写入", 14, accent)
                null -> Unit
            }
            if (busy || status?.imsState == ImsCheckState.CHECKING) {
                handler.removeCallbacks(refresh)
                handler.postDelayed(refresh, 1800)
            }
        }
    }

    private fun confirm(
        sim: SubscriptionInfo,
        title: String,
        applyChange: () -> Unit,
    ) {
        AlertDialog
            .Builder(this)
            .setTitle(title)
            .setMessage("仅修改 SIM ${sim.simSlotIndex + 1} 的配置。网络或通话可能短暂中断，请避开通话期间操作。")
            .setNegativeButton("取消", null)
            .setPositiveButton("确认") { _, _ ->
                runCatching {
                    val live = CarrierModer(this).subscriptions.firstOrNull { it.simSlotIndex == sim.simSlotIndex }
                    check(live != null && live.subscriptionId == sim.subscriptionId && live.carrierId == sim.carrierId) { "SIM 卡已变化，请刷新" }
                    applyChange()
                }.onFailure { message(it.message ?: "配置失败") }
                render()
            }.show()
    }

    private fun message(text: String) = Toast.makeText(this, text, Toast.LENGTH_LONG).show()
}
