package com.example.wechat

import android.util.Log
import androidx.compose.material3.SnackbarHostState
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

/** Uses the project's real Material3 implementation on the emulator, not a mock. */
@RunWith(AndroidJUnit4::class)
class SnackbarInvestigationTest {
    private suspend fun settle() = delay(50)
    private fun current(host: SnackbarHostState) = host.currentSnackbarData?.visuals?.message
    private fun record(message: String) { Log.i("SnackbarInvestigation", message) }

    @Test fun originalTwoLaunchesWithDismissKeepsUpWithFastClicks() = runBlocking {
        val host = SnackbarHostState()
        val outer = CoroutineScope(SupervisorJob() + Dispatchers.Main)
        val inner = CoroutineScope(SupervisorJob() + Dispatchers.Main)
        val requests = mutableListOf<Job>()
        var job: Job? = null
        try {
            for (n in 1..20) {
                withContext(Dispatchers.Main) {
                    host.currentSnackbarData?.dismiss()
                    job = outer.launch {
                        inner.launch { host.showSnackbar("$n") }.also { requests.add(it) }
                        Unit
                    }
                }
                settle()
                withContext(Dispatchers.Main) {
                    val active = requests.count { it.isActive }
                    record("click=$n current=${current(host)} activeSnackbarCalls=$active outerCompleted=${job!!.isCompleted}")
                    assertEquals("$n", current(host))
                    assertEquals(1, active)
                    assertTrue(job!!.isCompleted)
                }
            }
        } finally { outer.cancel(); inner.cancel() }
    }

    @Test fun cancellingOuterJobDoesNotCancelSnackbarCaller() = runBlocking {
        val host = SnackbarHostState()
        val outer = CoroutineScope(SupervisorJob() + Dispatchers.Main)
        val inner = CoroutineScope(SupervisorJob() + Dispatchers.Main)
        var job: Job? = null
        try {
            for (n in 1..3) {
                withContext(Dispatchers.Main) {
                    job?.cancel()
                    job = outer.launch { inner.launch { host.showSnackbar("$n") }; Unit }
                }
                settle()
            }
            withContext(Dispatchers.Main) {
                record("outer cancel only: current=${current(host)}")
                assertEquals("1", current(host))
                host.currentSnackbarData?.dismiss()
            }
            settle()
            withContext(Dispatchers.Main) { assertEquals("2", current(host)) }
        } finally { outer.cancel(); inner.cancel() }
    }

    @Test fun dismissDoesNotClearAnExistingQueue() = runBlocking {
        val host = SnackbarHostState()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
        try {
            for (n in 1..3) {
                withContext(Dispatchers.Main) { scope.launch { host.showSnackbar("$n") }; Unit }
                settle()
            }
            withContext(Dispatchers.Main) {
                assertEquals("1", current(host))
                host.currentSnackbarData?.dismiss()
            }
            settle()
            withContext(Dispatchers.Main) {
                record("existing queue after dismiss: current=${current(host)} (2, not 3)")
                assertEquals("2", current(host))
                host.currentSnackbarData?.dismiss()
            }
            settle()
            withContext(Dispatchers.Main) { assertEquals("3", current(host)) }
        } finally { scope.cancel() }
    }

    @Test fun cancellingActualCallerRemovesVisibleAndQueuedMessages() = runBlocking {
        val host = SnackbarHostState()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
        try {
            val first = scope.launch { host.showSnackbar("1") }
            settle()
            val second = scope.launch { host.showSnackbar("2") }
            settle()
            second.cancelAndJoin()
            first.cancelAndJoin()
            withContext(Dispatchers.Main) {
                record("cancel actual callers: current=${current(host)}")
                assertNull(current(host))
            }
        } finally { scope.cancel() }
    }

    @Test fun replacingActualCallerNeedsNoDismiss() = runBlocking {
        val host = SnackbarHostState()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
        var job: Job? = null
        try {
            for (n in 1..20) {
                withContext(Dispatchers.Main) {
                    job?.cancel()
                    job = scope.launch { host.showSnackbar("$n") }
                }
                settle()
                withContext(Dispatchers.Main) { assertEquals("$n", current(host)) }
            }
            record("single launch cancel only: 20 fast replacements passed")
        } finally { scope.cancel() }
    }
}
