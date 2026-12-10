package dev.toby.trove.data

import androidx.compose.runtime.mutableStateMapOf
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.io.IOException
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import javax.net.ssl.SSLException

enum class SiteStatus(val label: String) {
    UNKNOWN("Unchecked"),
    CHECKING("Checking"),
    UP("Up"),
    UNSURE("Unsure"),
    DOWN("Down"),
}

/**
 * Checks one URL per domain with a tiny ranged GET and keeps the result in a
 * snapshot map, so cards can show a live dot without any polling UI.
 *
 * Green  = the server answered with a normal response.
 * Amber  = it answered but the answer is inconclusive (bot wall, 5xx, timeout).
 * Red    = the host does not resolve, refuses connections, or returns 404/410.
 */
object SiteStatusStore {

    private const val TTL_MS = 30 * 60 * 1000L
    private const val UA =
        "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/126.0 Mobile Safari/537.36"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val gate = Semaphore(5)
    private val statuses = mutableStateMapOf<String, SiteStatus>()
    private val checkedAt = HashMap<String, Long>()
    private val inFlight = HashSet<String>()

    @Volatile
    var enabled: Boolean = true

    fun status(domain: String): SiteStatus = statuses[domain] ?: SiteStatus.UNKNOWN

    fun checkedAt(domain: String): Long? = synchronized(this) { checkedAt[domain] }

    fun ensure(domain: String, url: String, force: Boolean = false) {
        if (!enabled || domain.isBlank() || url.isBlank()) return
        val now = System.currentTimeMillis()
        synchronized(this) {
            if (domain in inFlight) return
            val known = statuses[domain]
            val fresh = now - (checkedAt[domain] ?: 0L) < TTL_MS
            if (!force && fresh && (known == SiteStatus.UP || known == SiteStatus.UNSURE || known == SiteStatus.DOWN)) {
                return
            }
            inFlight += domain
            statuses[domain] = SiteStatus.CHECKING
        }
        scope.launch {
            val result = gate.withPermit { probe(url) }
            synchronized(this@SiteStatusStore) {
                statuses[domain] = result
                checkedAt[domain] = System.currentTimeMillis()
                inFlight -= domain
            }
        }
    }

    fun clear() {
        synchronized(this) {
            statuses.clear()
            checkedAt.clear()
        }
    }

    private fun probe(url: String): SiteStatus {
        var connection: HttpURLConnection? = null
        return try {
            connection = URL(url).openConnection() as? HttpURLConnection ?: return SiteStatus.UNSURE
            connection.apply {
                requestMethod = "GET"
                connectTimeout = 7_000
                readTimeout = 7_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", UA)
                setRequestProperty(
                    "Accept",
                    "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8",
                )
                setRequestProperty("Accept-Language", "en-GB,en;q=0.9")
                setRequestProperty("Range", "bytes=0-2048")
                setRequestProperty("Cache-Control", "no-cache")
            }
            when (val code = connection.responseCode) {
                in 200..399 -> SiteStatus.UP
                401, 402, 403, 405, 429, 451 -> SiteStatus.UNSURE
                in 400..499 -> SiteStatus.DOWN
                in 500..599 -> SiteStatus.UNSURE
                else -> SiteStatus.UNSURE
            }
        } catch (e: UnknownHostException) {
            SiteStatus.DOWN
        } catch (e: ConnectException) {
            SiteStatus.DOWN
        } catch (e: SocketTimeoutException) {
            SiteStatus.UNSURE
        } catch (e: SSLException) {
            SiteStatus.UNSURE
        } catch (e: IOException) {
            SiteStatus.UNSURE
        } finally {
            connection?.disconnect()
        }
    }
}
