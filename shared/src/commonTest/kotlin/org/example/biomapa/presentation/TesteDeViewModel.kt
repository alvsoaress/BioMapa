package org.example.biomapa.presentation

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

// runTest com o Main trocado por um dispatcher de teste, que compartilha o relógio virtual do teste:
// o viewModelScope roda no Main, e as demoras dos dublês passam sem esperar de verdade.
@OptIn(ExperimentalCoroutinesApi::class)
fun testeDeViewModel(corpo: suspend TestScope.() -> Unit): TestResult =
    runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            corpo()
        } finally {
            Dispatchers.resetMain()
        }
    }
