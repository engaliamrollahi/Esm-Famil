package com.example.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.net.NetworkInterface
import java.util.concurrent.atomic.AtomicBoolean

data class VpnStatusInfo(
    val isConnected: Boolean,
    val detailFa: String,
    val detailEn: String,
)

object VpnStatusMonitor {

    fun checkVpnStatus(context: Context): VpnStatusInfo {
        val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        if (cm != null) {
            val activeCaps = cm.activeNetwork?.let { runCatching { cm.getNetworkCapabilities(it) }.getOrNull() }
            if (activeCaps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true) {
                return VpnStatusInfo(
                    isConnected = true,
                    detailFa = "اتصال VPN فعال است — ارتباط با Gemini آماده است.",
                    detailEn = "VPN is active — ready for Gemini AI requests.",
                )
            }

            @Suppress("DEPRECATION")
            val anyVpnNetwork = runCatching {
                cm.allNetworks.any { net ->
                    cm.getNetworkCapabilities(net)?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true
                }
            }.getOrDefault(false)
            if (anyVpnNetwork) {
                return VpnStatusInfo(
                    isConnected = true,
                    detailFa = "تونل VPN فعال شناسایی شد — ارتباط با Gemini آماده است.",
                    detailEn = "Active VPN tunnel detected — ready for Gemini AI.",
                )
            }
        }

        val tunInterfaceActive = runCatching {
            val interfaces = NetworkInterface.getNetworkInterfaces() ?: return@runCatching false
            while (interfaces.hasMoreElements()) {
                val iface = interfaces.nextElement()
                if (!iface.isUp || iface.isLoopback) continue
                val name = iface.name.orEmpty().lowercase()
                if (name.startsWith("tun") ||
                    name.startsWith("tap") ||
                    name.startsWith("ppp") ||
                    name.startsWith("wg") ||
                    name.startsWith("pptp") ||
                    name.startsWith("l2tp")
                ) {
                    return@runCatching true
                }
            }
            false
        }.getOrDefault(false)

        return if (tunInterfaceActive) {
            VpnStatusInfo(
                isConnected = true,
                detailFa = "ابزار تحریم‌شکن (VPN) فعال است.",
                detailEn = "VPN tunnel interface is active.",
            )
        } else {
            VpnStatusInfo(
                isConnected = false,
                detailFa = "VPN خاموش است! در منطقه شما هوش مصنوعی به درستی کار نمی‌کند؛ از ابزارهای تحریم‌شکن استفاده نمایید.",
                detailEn = "VPN is OFF! Gemini AI does not work reliably in restricted regions—please enable a VPN / bypass tool.",
            )
        }
    }
}

private fun createVpnRefreshCallback(onChange: () -> Unit): ConnectivityManager.NetworkCallback {
    return object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) = onChange()
        override fun onLost(network: Network) = onChange()
        override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) = onChange()
    }
}

@Composable
fun rememberVpnStatus(): Pair<VpnStatusInfo, () -> Unit> {
    val context = LocalContext.current
    val appContext = remember(context) { context.applicationContext }
    var status by remember(appContext) {
        mutableStateOf(VpnStatusMonitor.checkVpnStatus(appContext))
    }

    val refresh: () -> Unit = remember(appContext) {
        { status = VpnStatusMonitor.checkVpnStatus(appContext) }
    }

    DisposableEffect(appContext) {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        if (cm == null) {
            onDispose { }
        } else {
            val mainHandler = Handler(Looper.getMainLooper())
            val disposed = AtomicBoolean(false)
            val notifyOnMain: () -> Unit = {
                mainHandler.post {
                    if (!disposed.get()) {
                        status = VpnStatusMonitor.checkVpnStatus(appContext)
                    }
                }
            }
            // ConnectivityManager forbids registering the same NetworkCallback instance more than once.
            val vpnCallback = createVpnRefreshCallback(notifyOnMain)
            val defaultCallback = createVpnRefreshCallback(notifyOnMain)
            val vpnRequest = NetworkRequest.Builder()
                .addTransportType(NetworkCapabilities.TRANSPORT_VPN)
                .removeCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
                .build()
            val registeredVpn = runCatching {
                cm.registerNetworkCallback(vpnRequest, vpnCallback)
                true
            }.getOrDefault(false)
            val registeredDefault = runCatching {
                cm.registerDefaultNetworkCallback(defaultCallback)
                true
            }.getOrDefault(false)

            onDispose {
                disposed.set(true)
                mainHandler.removeCallbacksAndMessages(null)
                if (registeredVpn) {
                    runCatching { cm.unregisterNetworkCallback(vpnCallback) }
                }
                if (registeredDefault) {
                    runCatching { cm.unregisterNetworkCallback(defaultCallback) }
                }
            }
        }
    }

    return status to refresh
}
