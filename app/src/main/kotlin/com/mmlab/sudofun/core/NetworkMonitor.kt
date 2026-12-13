package com.mmlab.sudofun.core // حزمة البنية الأساسية

import android.content.Context // السياق
import android.net.ConnectivityManager // مدير الاتصال
import android.net.Network // الشبكة
import android.net.NetworkCapabilities // قدرات الشبكة
import android.net.NetworkRequest // طلب المراقبة
import kotlinx.coroutines.channels.awaitClose // إغلاق التدفق
import kotlinx.coroutines.flow.Flow // تدفق
import kotlinx.coroutines.flow.callbackFlow // تدفق من نداءات راجعة
import kotlinx.coroutines.flow.distinctUntilChanged // تجاهل التكرار

/** يراقب توفر الإنترنت (لطي البانر وتعطيل أزرار الإعلانات بمكافأة دون اتصال). */
class NetworkMonitor(context: Context) {
    private val cm = context.getSystemService(ConnectivityManager::class.java) // مدير الاتصال

    /** هل يوجد اتصال الآن؟ */
    fun isOnline(): Boolean = cm.getNetworkCapabilities(cm.activeNetwork)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true // الفحص

    /** تدفق حالة الاتصال. */
    val online: Flow<Boolean> = callbackFlow { // التدفق
        val cb = object : ConnectivityManager.NetworkCallback() { // النداءات
            override fun onAvailable(network: Network) { trySend(isOnline()) } // توفر شبكة
            override fun onLost(network: Network) { trySend(isOnline()) } // فقدان شبكة
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) { trySend(isOnline()) } // تغير القدرات
        }
        trySend(isOnline()) // القيمة الأولى
        cm.registerNetworkCallback(NetworkRequest.Builder().addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET).build(), cb) // التسجيل
        awaitClose { cm.unregisterNetworkCallback(cb) } // إلغاء التسجيل
    }.distinctUntilChanged() // بلا تكرار
}
