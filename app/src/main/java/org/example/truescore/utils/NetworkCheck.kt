package org.example.truescore.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket

import kotlinx.coroutines.*
import java.net.HttpURLConnection
import java.net.URL

fun checkInternetAsync(onResult: (Boolean) -> Unit) {
    CoroutineScope(Dispatchers.IO).launch {
        val result = try {
            hasInternetAccess()
        } catch (e: Exception) {
            false
        }
        withContext(Dispatchers.Main) {
            onResult(result)
        }
    }
}


fun hasInternetAccess(): Boolean {
    return try {
        val url = URL("https://clients3.google.com/generate_204")
        val urlc = url.openConnection() as HttpURLConnection
        urlc.setRequestProperty("User-Agent", "Android")
        urlc.setRequestProperty("Connection", "close")
        urlc.connectTimeout = 1500
        urlc.connect()
        urlc.responseCode == 204
    } catch (e: IOException) {
        false
    }
}




 fun isNetworkAvailable(context: Context): Boolean {
    val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val capabilities = connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)
    return capabilities != null && (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                                     capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                                     capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))
 }





