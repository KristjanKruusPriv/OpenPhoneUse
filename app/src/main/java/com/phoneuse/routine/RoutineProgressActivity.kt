package com.phoneuse.routine

import android.app.PictureInPictureParams
import android.graphics.Color
import android.os.Bundle
import android.util.Rational
import android.view.Gravity
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.phoneuse.app.AppGraph
import com.phoneuse.i18n.tr
import kotlinx.coroutines.launch

/** Keep routine progress visible while switching apps on memory-constrained phones. */
class RoutineProgressActivity : ComponentActivity() {
    private var entered = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val status = TextView(this).apply {
            gravity = Gravity.CENTER
            setBackgroundColor(Color.BLACK)
            setTextColor(Color.WHITE)
            textSize = 18f
        }
        setContentView(status)
        lifecycleScope.launch {
            AppGraph.runner.liveSteps.collect { steps ->
                status.text = tr("Routine running", "루틴 실행 중") + "\n" + tr("Actions", "동작") + " · " + steps.size
            }
        }
        lifecycleScope.launch {
            AppGraph.runner.running.collect { if (!it) finishAndRemoveTask() }
        }
    }

    override fun onPostResume() {
        super.onPostResume()
        if (isFinishing || isInPictureInPictureMode) return
        if (entered) {
            finishAndRemoveTask()
            return
        }
        val params = PictureInPictureParams.Builder().setAspectRatio(Rational(2, 1)).build()
        entered = try {
            enterPictureInPictureMode(params)
        } catch (_: IllegalStateException) {
            false
        }
        if (!entered) finishAndRemoveTask()
    }
}
