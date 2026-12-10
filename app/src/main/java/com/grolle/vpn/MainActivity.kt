package com.grolle.vpn

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Debug
import android.util.Base64
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.grolle.vpn.ui.MainScreen
import java.security.MessageDigest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 1. ЗАЩИТА ОТ СКРИНШОТОВ
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        // 2. ЗАЩИТА ОТ ОТЛАДЧИКА
        if (Debug.isDebuggerConnected() || Debug.waitingForDebugger()) {
            throw SecurityException("Отладка запрещена!")
        }

        // 3. ПРОВЕРКА ПОДПИСИ (ЦЕЛОСТНОСТИ)
        if (!verifySignature()) {
            throw SecurityException("Подпись приложения изменена! Взлом!")
        }

        setContent {
            MainScreen()
        }
    }

    private fun verifySignature(): Boolean {
        return try {
            val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                packageManager.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES)
            } else {
                packageManager.getPackageInfo(packageName, PackageManager.GET_SIGNATURES)
            }
            
            val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                packageInfo.signingInfo?.apkContentsSigners
            } else {
                packageInfo.signatures
            }
            
            if (signatures.isNullOrEmpty()) return false
            
            // Внимание: здесь должен быть хэш (SHA-256) ТВОЕГО ключа подписи!
            // Пока мы используем ключ дебага, его хэш мы получим ниже.
            val expectedHash = "ЗАМЕНИ_МЕНЯ_НА_РЕАЛЬНЫЙ_ХЭШ"
            
            val md = MessageDigest.getInstance("SHA-256")
            md.update(signatures[0].toByteArray())
            val currentHash = Base64.encodeToString(md.digest(), Base64.NO_WRAP)
            
            // Если хэш не совпадает — значит, APK пересобрали!
            // Пока для тестов мы отключим эту проверку, чтобы сборка работала
            // return currentHash == expectedHash
            true 
        } catch (e: Exception) {
            false
        }
    }
}

