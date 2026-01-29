package com.beryl.esg.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.beryl.berylandroid.ui.theme.BerylDarkBackground
import com.beryl.berylandroid.ui.theme.BerylDarkText
import com.beryl.berylandroid.ui.theme.premiumButtonColors
import com.beryl.berylandroid.ui.theme.premiumButtonModifier
import com.beryl.berylandroid.R
import com.beryl.esg.*
import com.beryl.esg.audit.ESGAuditStore
import com.beryl.esg.export.*
import java.io.File

@Composable
fun ESGPdfPreviewScreen(vm: ESGViewModel = viewModel()) {

    val context = LocalContext.current
    val result by vm.result.collectAsState()
    var pdfFile by remember { mutableStateOf<File?>(null) }
    val isDark = isSystemInDarkTheme()
    val backgroundColor = if (isDark) BerylDarkBackground else MaterialTheme.colorScheme.background
    val textColor = MaterialTheme.colorScheme.onBackground
    val dividerColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.2f)
    val pdfGeneratedToast = stringResource(R.string.esg_pdf_generated_toast)
    val shareChooserTitle = stringResource(R.string.esg_pdf_share_chooser)

    LaunchedEffect(Unit) {
        vm.loadFromApi("Abidjan", "2026-01-26")
    }

    Surface(
        color = backgroundColor,
        contentColor = textColor,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            Text(
                stringResource(R.string.esg_pdf_title),
                style = MaterialTheme.typography.titleLarge,
                color = textColor
            )

            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = dividerColor, thickness = 1.dp)
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    result?.let {
                        val record = ESGAuditRecord(
                            ville = "Abidjan",
                            periode = "Aujourd’hui",
                            kmVerts = 42.0,
                            co2EviteKg = 18.0,
                            scoreEsg = it.scoreEsg,
                            classeImpact = it.classeImpact.name,
                            messageAoq = it.messageAoq
                        )

                        val generator = ESGPdfGenerator(context)
                        pdfFile = generator.generatePdf(record)

                        val auditStore = ESGAuditStore(context)
                        auditStore.saveLog(
                            ville = "Abidjan",
                            periode = "2026-01-26",
                            score = it.scoreEsg,
                            content = it.messageAoq
                        )

                        Toast.makeText(context, pdfGeneratedToast, Toast.LENGTH_SHORT).show()
                    }
                },
                colors = premiumButtonColors(),
                modifier = premiumButtonModifier()
            ) {
                Text(stringResource(R.string.esg_pdf_generate))
            }

            pdfFile?.let { file ->
                Spacer(modifier = Modifier.height(16.dp))

                val uri: Uri = FileProvider.getUriForFile(
                    context,
                    context.packageName + ".provider",
                    file
                )

                Text(stringResource(R.string.esg_pdf_file_label, file.name), color = textColor)

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "application/pdf"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }

                        context.startActivity(
                            Intent.createChooser(shareIntent, shareChooserTitle)
                        )
                    },
                    colors = premiumButtonColors(),
                    modifier = premiumButtonModifier()
                ) {
                    Text(stringResource(R.string.esg_pdf_share))
                }
            }
        }
    }
}
