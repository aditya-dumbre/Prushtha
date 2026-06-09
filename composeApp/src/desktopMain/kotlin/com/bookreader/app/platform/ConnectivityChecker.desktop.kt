package com.bookreader.app.platform

import java.net.InetAddress

actual fun isNetworkAvailable(): Boolean = runCatching {
    InetAddress.getByName("8.8.8.8").isReachable(300)
}.getOrDefault(false)
