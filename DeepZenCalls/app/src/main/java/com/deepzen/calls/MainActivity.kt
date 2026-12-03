package com.deepzen.calls

import android.app.ActivityManager
import android.content.Context
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.deepzen.calls.databinding.ActivityMainBinding
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var selectedMinutes = 60
    private var countDownTimer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBackBlocker()
        setupSetupUi()
        setupLockedUi()
    }

    override fun onResume() {
        super.onResume()
        refreshState()
    }

    override fun onDestroy() {
        countDownTimer?.cancel()
        super.onDestroy()
    }

    private fun setupBackBlocker() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!ZenPrefs.isSessionActive(this@MainActivity)) {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    private fun setupSetupUi() {
        binding.btn15m.setOnClickListener { setDuration(15) }
        binding.btn30m.setOnClickListener { setDuration(30) }
        binding.btn60m.setOnClickListener { setDuration(60) }
        binding.btn120m.setOnClickListener { setDuration(120) }

        binding.sliderMinutes.addOnChangeListener { _, value, _ ->
            selectedMinutes = value.toInt()
            updateDurationLabel()
        }

        binding.cardAdminStatus.setOnClickListener {
            showAdbSetupDialog()
        }

        binding.btnStartZen.setOnClickListener {
            if (!LockManager.isDeviceOwner(this)) {
                showAdbSetupDialog()
                return@setOnClickListener
            }
            AlertDialog.Builder(this)
                .setTitle("Start Deep Zen?")
                .setMessage(
                    "Your phone will be locked for ${formatDurationLabel(selectedMinutes)}.\n\n" +
                        "• There is NO password or early exit.\n" +
                        "• Restarting the phone will NOT unlock it.\n" +
                        "• You CAN answer and make phone calls."
                )
                .setPositiveButton("Lock Now") { _, _ ->
                    beginZenSession()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun setupLockedUi() {
        binding.btnOpenDialer.setOnClickListener {
            DialerHelper.openDialer(this)
        }
    }

    private fun setDuration(minutes: Int) {
        selectedMinutes = minutes
        binding.sliderMinutes.value = minutes.toFloat()
        updateDurationLabel()
    }

    private fun updateDurationLabel() {
        binding.tvSelectedDuration.text = formatDurationLabel(selectedMinutes)
    }

    private fun formatDurationLabel(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h > 0 && m > 0 -> "${h}h ${m}m"
            h > 0 -> "${h}h"
            else -> "${m} min"
        }
    }

    private fun beginZenSession() {
        ZenPrefs.startSession(this, selectedMinutes)
        LockManager.applyLockPolicies(this)
        refreshState()
    }

    private fun refreshState() {
        updateAdminCard()

        if (ZenPrefs.isSessionActive(this)) {
            binding.layoutSetup.visibility = View.GONE
            binding.layoutLocked.visibility = View.VISIBLE
            LockManager.applyLockPolicies(this)
            ensureLockTaskActive()
            startCountdown()
        } else {
            countDownTimer?.cancel()
            exitLockTaskIfNeeded()
            LockManager.clearLockPolicies(this)
            binding.layoutLocked.visibility = View.GONE
            binding.layoutSetup.visibility = View.VISIBLE
        }
    }

    private fun updateAdminCard() {
        val isOwner = LockManager.isDeviceOwner(this)
        if (isOwner) {
            binding.tvAdminStatus.text = "Device Owner: Active"
            binding.tvAdminStatus.setTextColor(ContextCompat.getColor(this, R.color.zen_success))
            binding.tvAdminHint.text = "Ready for unbreakable lockdown + calls"
            binding.btnStartZen.isEnabled = true
        } else {
            binding.tvAdminStatus.text = "Device Owner: Not Activated"
            binding.tvAdminStatus.setTextColor(ContextCompat.getColor(this, R.color.zen_danger))
            binding.tvAdminHint.text = "Tap here for the one-time ADB activation command"
            binding.btnStartZen.isEnabled = true
        }
    }

    private fun startCountdown() {
        countDownTimer?.cancel()
        val remainingMs = ZenPrefs.getEndTimeMs(this) - System.currentTimeMillis()
        if (remainingMs <= 0L) {
            refreshState()
            return
        }

        countDownTimer = object : CountDownTimer(remainingMs, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                val totalSec = millisUntilFinished / 1000L
                val hours = totalSec / 3600L
                val mins = (totalSec % 3600L) / 60L
                val secs = totalSec % 60L
                binding.tvCountdown.text = String.format(
                    Locale.US,
                    "%02d:%02d:%02d",
                    hours,
                    mins,
                    secs
                )
            }

            override fun onFinish() {
                Toast.makeText(
                    this@MainActivity,
                    "Deep Zen complete!",
                    Toast.LENGTH_LONG
                ).show()
                refreshState()
            }
        }.start()
    }

    private fun ensureLockTaskActive() {
        val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        if (am.lockTaskModeState == ActivityManager.LOCK_TASK_MODE_NONE) {
            try {
                startLockTask()
            } catch (_: Exception) {
            }
        }
    }

    private fun exitLockTaskIfNeeded() {
        val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        if (am.lockTaskModeState != ActivityManager.LOCK_TASK_MODE_NONE) {
            try {
                stopLockTask()
            } catch (_: Exception) {
            }
        }
    }

    private fun showAdbSetupDialog() {
        AlertDialog.Builder(this)
            .setTitle("One-Time Setup (realme 11)")
            .setMessage(
                "1. Temporarily remove all Google/realme accounts from Settings > Users & accounts.\n" +
                    "2. Enable Wireless Debugging in Developer Options.\n" +
                    "3. Run via Termux or PC:\n\n" +
                    "adb shell dpm set-device-owner com.deepzen.calls/.ZenDeviceAdminReceiver\n\n" +
                    "4. Re-add your Google account."
            )
            .setPositiveButton("OK", null)
            .show()
    }
}
