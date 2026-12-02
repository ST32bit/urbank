package com.mebanking.app.ui.common

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

object LocationResolver {
    const val FALLBACK_CURRENT_DEVICE = "Thiết bị hiện tại"

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun isLocationServiceEnabled(context: Context): Boolean {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
        return runCatching {
            lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        }.getOrDefault(false)
    }

    @SuppressLint("MissingPermission")
    fun getBestLastKnownLocation(context: Context): Location? {
        if (!hasLocationPermission(context) || !isLocationServiceEnabled(context)) return null
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
        )
        return providers.mapNotNull { provider ->
            runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
        }.maxByOrNull { it.time }
    }

    suspend fun resolveLoginLocationLabel(context: Context): String = withContext(Dispatchers.IO) {
        val loc = getBestLastKnownLocation(context) ?: return@withContext FALLBACK_CURRENT_DEVICE
        val areaLabel = runCatching {
            if (!Geocoder.isPresent()) {
                null
            } else {
                val geocoder = Geocoder(context, Locale("vi", "VN"))
                val addresses: List<Address>? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    withTimeoutOrNull(2500L) {
                        suspendCancellableCoroutine { cont ->
                            geocoder.getFromLocation(loc.latitude, loc.longitude, 1) { list ->
                                if (cont.isActive) cont.resume(list)
                            }
                        }
                    }
                } else {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(loc.latitude, loc.longitude, 1)
                }
                val first = addresses?.firstOrNull()
                listOfNotNull(
                    first?.subAdminArea?.takeIf { it.isNotBlank() },
                    first?.adminArea?.takeIf { it.isNotBlank() },
                    first?.countryName?.takeIf { it.isNotBlank() },
                ).distinct().joinToString(", ").takeIf { it.isNotBlank() }
            }
        }.getOrNull()

        areaLabel ?: String.format(Locale.US, "%.4f, %.4f", loc.latitude, loc.longitude)
    }
}
