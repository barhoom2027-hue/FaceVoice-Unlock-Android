package com.facevoice.unlock

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import java.util.concurrent.Executor

class MainActivity : AppCompatActivity() {
    private lateinit var status: TextView
    private lateinit var executor: Executor
    private var biometricPassed = false
    private val secretPhrase = "افتح يا هاتف"

    private val audioPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startSpeechCheck() else status.text = "يلزم السماح باستخدام الميكروفون للتحقق الصوتي."
    }

    private val speechLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.trim().orEmpty()
        if (spoken.equals(secretPhrase, ignoreCase = true)) {
            status.text = "نجح التحقق من العبارة. اكتمل التحقق داخل التطبيق."
            Toast.makeText(this, "تم التحقق بنجاح", Toast.LENGTH_LONG).show()
        } else {
            status.text = "لم تتطابق العبارة. حاول مرة أخرى."
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        executor = ContextCompat.getMainExecutor(this)
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 72, 48, 48)
            setBackgroundColor(0xFF0B1715.toInt())
        }
        val title = TextView(this).apply {
            text = "FaceVoice Unlock"
            textSize = 28f
            setTextColor(0xFFFFFFFF.toInt())
        }
        val subtitle = TextView(this).apply {
            text = "تحقق مزدوج للوصول إلى التطبيق"
            textSize = 18f
            setTextColor(0xFFB7D4CC.toInt())
            setPadding(0, 20, 0, 32)
        }
        status = TextView(this).apply {
            text = "ابدأ بالتحقق البيومتري باستخدام قفل جهازك."
            textSize = 16f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 12, 0, 32)
        }
        val biometricButton = Button(this).apply {
            text = "التحقق من الوجه / البصمة"
            setOnClickListener { startBiometricCheck() }
        }
        val voiceButton = Button(this).apply {
            text = "التحقق من العبارة الصوتية"
            setOnClickListener {
                if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) startSpeechCheck()
                else audioPermission.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
        root.addView(title)
        root.addView(subtitle)
        root.addView(status)
        root.addView(biometricButton)
        root.addView(voiceButton)
        setContentView(root)
    }

    private fun startBiometricCheck() {
        val authenticators = BiometricManager.Authenticators.BIOMETRIC_STRONG
        val manager = BiometricManager.from(this)
        if (manager.canAuthenticate(authenticators) != BiometricManager.BIOMETRIC_SUCCESS) {
            status.text = "لا تتوفر مصادقة بيومترية قوية. سجّل وجهاً أو بصمة آمنة من إعدادات أندرويد."
            return
        }
        val prompt = BiometricPrompt(this, executor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                biometricPassed = true
                status.text = "نجح التحقق البيومتري. أكمل التحقق الصوتي."
            }
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                biometricPassed = false
                status.text = "تعذر التحقق: $errString"
            }
            override fun onAuthenticationFailed() {
                status.text = "لم يتم التعرف على الوجه أو البصمة. حاول مجدداً."
            }
        })
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("FaceVoice Unlock")
            .setSubtitle("تحقق باستخدام وسيلة الأمان المسجلة في الهاتف")
            .setNegativeButtonText("إلغاء")
            .setAllowedAuthenticators(authenticators)
            .build()
        prompt.authenticate(info)
    }

    private fun startSpeechCheck() {
        if (!biometricPassed) {
            status.text = "تحقق بيومترياً أولاً قبل العبارة الصوتية."
            return
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "قل العبارة السرية")
        }
        try { speechLauncher.launch(intent) }
        catch (_: Exception) { status.text = "خدمة التعرف على الكلام غير متاحة على هذا الهاتف." }
    }
}
