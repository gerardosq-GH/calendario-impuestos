package com.example

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.TaxCalendarScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.TaxViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    
    val crashPrefs = getSharedPreferences("crash_diagnostics", Context.MODE_PRIVATE)
    
    // Set a custom uncaught exception handler to prevent hard crashes and enable auto-healing
    Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
      val stackTrace = android.util.Log.getStackTraceString(throwable)
      crashPrefs.edit()
        .putString("last_crash_trace", stackTrace)
        .putBoolean("has_crash", true)
        .commit()
        
      // Self-heal: If database exception is detected, trigger pre-emptive reset of database
      if (stackTrace.contains("sqlite", ignoreCase = true) || 
          stackTrace.contains("room", ignoreCase = true) || 
          stackTrace.contains("database", ignoreCase = true)) {
          try {
              deleteDatabase("tax_database")
          } catch (e: Exception) {}
      }
      
      // RestartMainActivity self-contained intent launch
      val intent = packageManager.getLaunchIntentForPackage(packageName)?.apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
      }
      startActivity(intent)
      
      android.os.Process.killProcess(android.os.Process.myPid())
      System.exit(10)
    }

    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        var crashTrace by remember { mutableStateOf(crashPrefs.getString("last_crash_trace", null)) }
        var hasCrash by remember { mutableStateOf(crashPrefs.getBoolean("has_crash", false)) }

        if (hasCrash && crashTrace != null) {
          Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color(0xFF121212)
          ) { innerPadding ->
            Column(
              modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
              verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
              Text(
                text = "⚠️ AUTO-RECUPERACIÓN DE ERRORES",
                color = Color(0xFFFF5252),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
              )
              
              Text(
                text = "La aplicación se reinició tras detectar un problema de compatibilidad. A continuación se presentan los detalles del error:",
                color = Color.LightGray,
                style = MaterialTheme.typography.bodyMedium
              )
              
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(max = 300.dp)
                  .background(Color(0xFF1E1E1E), shape = MaterialTheme.shapes.medium)
                  .padding(12.dp)
                  .verticalScroll(rememberScrollState())
              ) {
                Text(
                  text = crashTrace ?: "",
                  color = Color(0xFFFFB74D),
                  fontFamily = FontFamily.Monospace,
                  fontSize = 11.sp
                )
              }
              
              Spacer(modifier = Modifier.height(8.dp))
              
              Button(
                onClick = {
                  try {
                    deleteDatabase("tax_database")
                  } catch (e: Exception) {}
                  
                  getSharedPreferences("user_prefs", Context.MODE_PRIVATE).edit().clear().commit()
                  crashPrefs.edit().clear().commit()
                  
                  val intent = packageManager.getLaunchIntentForPackage(packageName)?.apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                  }
                  startActivity(intent)
                  finish()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252)),
                modifier = Modifier.fillMaxWidth()
              ) {
                Text("Restaurar base de datos y limpiar datos", color = Color.White, fontWeight = FontWeight.Bold)
              }
              
              OutlinedButton(
                onClick = {
                  crashPrefs.edit().clear().commit()
                  hasCrash = false
                  crashTrace = null
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
              ) {
                Text("Continuar de todas formas")
              }
            }
          }
        } else {
          val viewModel: TaxViewModel = viewModel()
          TaxCalendarScreen(viewModel = viewModel)
        }
      }
    }
  }
}
