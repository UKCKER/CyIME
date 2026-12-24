package com.kingzcheung.xime.service

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 点了还在部署的方案：部署一停、键盘能打字就换上，不管部署是谁发起的（11-25 改完模糊音一直「正在准备」）。 */
class PendingSchemaSwitchTest {
    @Test fun resumesOnceEveryDeploymentHasStopped() {
        // 模糊音、自定义布局在输入队列里部署：没有「方案应用完」的通知，引擎停下就该换。
        assertTrue(pendingCanResume(applying = false, maintaining = false, deploying = false, inputReady = true))
    }

    @Test fun latestSelectionSupersedesQueuedAndResumedSwitches() {
        val gate = SchemaSwitchRequestGate()
        val first = gate.next()
        assertTrue(gate.isCurrent(first))
        // A deployment retry belongs to the original request, not a new selection.
        val resumed = gate.current()
        assertTrue(gate.isCurrent(resumed))
        val second = gate.next()
        assertFalse(gate.isCurrent(first))
        assertFalse(gate.isCurrent(resumed))
        assertTrue(gate.isCurrent(second))
    }

    @Test fun waitsWhileAnythingIsStillPreparing() {
        assertFalse(pendingCanResume(applying = true, maintaining = false, deploying = false, inputReady = true))
        assertFalse(pendingCanResume(applying = false, maintaining = true, deploying = false, inputReady = true))
        assertFalse(pendingCanResume(applying = false, maintaining = false, deploying = true, inputReady = true))
        assertFalse(pendingCanResume(applying = false, maintaining = false, deploying = false, inputReady = false))
    }
}
