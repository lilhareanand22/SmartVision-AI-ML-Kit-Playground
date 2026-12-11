package android.ai.smartvisionaimlkitplayground.core.base

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BaseViewModelAndResultTest {

    @Test
    fun `MlKitResult operators transform and unwrap values safely`() {
        val success: MlKitResult<Int> = MlKitResult.Success(21)
        assertTrue(success.isSuccess)
        assertFalse(success.isLoading)
        assertFalse(success.isError)
        assertEquals(21, success.getOrNull())
        assertEquals(42, success.map { it * 2 }.getOrNull())

        var captured = 0
        success.onSuccess { captured = it }
        assertEquals(21, captured)

        val err = MlKitResult.Error(IllegalStateException("Boom"))
        assertTrue(err.isError)
        assertNull(err.getOrNull())
        assertEquals(99, err.getOrDefault(99))

        var capturedMsg = ""
        err.onError { _, msg -> capturedMsg = msg }
        assertEquals("Boom", capturedMsg)
    }

    @Test
    fun `BaseViewModel updates immutable state atomically via setState`() {
        val vm = CounterTestViewModel()
        assertEquals(0, vm.currentState.count)

        vm.sendIntent(CounterIntent.Increment)
        vm.sendIntent(CounterIntent.Increment)
        assertEquals(2, vm.uiState.value.count)
    }

    private data class CounterState(val count: Int = 0) : UiState

    private sealed interface CounterIntent : UiIntent {
        data object Increment : CounterIntent
    }

    private sealed interface CounterEffect : UiEffect

    private class CounterTestViewModel : BaseViewModel<CounterState, CounterIntent, CounterEffect>(
        initialState = CounterState()
    ) {
        override fun handleIntent(intent: CounterIntent) {
            when (intent) {
                CounterIntent.Increment -> setState { copy(count = count + 1) }
            }
        }
    }
}
