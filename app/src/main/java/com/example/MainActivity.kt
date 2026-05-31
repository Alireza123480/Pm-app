package com.example

import android.app.Application
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.security.CryptographyHelper
import com.example.ui.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // Initialize Room DB
                val context = LocalContext.current
                val db = SecureIntranetDatabase.getDatabase(context)
                val repository = SecureIntranetRepository(
                    db.privateMessageDao(),
                    db.secureFileDao(),
                    db.intranetLogDao()
                )
                val factory = SecureIntranetViewModelFactory(
                    context.applicationContext as Application,
                    repository
                )

                val vm: SecureIntranetViewModel = viewModel(factory = factory)

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CyberBg),
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(CyberBg)
                    ) {
                        val authorized by vm.isAuthorized.collectAsStateWithLifecycle()

                        if (!authorized) {
                            LockScreen(
                                vm = vm,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            IntranetDashboard(
                                vm = vm,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LockScreen(
    vm: SecureIntranetViewModel,
    modifier: Modifier = Modifier
) {
    var pinValue by remember { mutableStateOf("") }
    val authError by vm.authError.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollStateForPad())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Security,
            contentDescription = "Shield Lock Icon",
            tint = CyberPrimary,
            modifier = Modifier
                .size(72.dp)
                .background(CyberSurfaceVariant, shape = CircleShape)
                .padding(16.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "TITAN SECURE SYSTEM",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = CyberPrimary,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 2.sp
        )

        Text(
            text = "INTERNAL INTRANET ACCESS TERMINAL",
            fontSize = 11.sp,
            color = CyberTextSecondary,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Access PIN placeholder row
        Box(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(56.dp)
                .border(2.dp, CyberBorder, RoundedCornerShape(12.dp))
                .background(CyberSurface)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (pinValue.isEmpty()) {
                    Text(
                        text = "ENTER SYSTEM PIN",
                        color = CyberTextMuted,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 16.sp,
                        letterSpacing = 1.sp
                    )
                } else {
                    repeat(pinValue.length) {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 6.dp)
                                .size(14.dp)
                                .background(CyberSecondary, shape = CircleShape)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Error log
        AnimatedVisibility(
            visible = authError != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0x33FF1744)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .border(1.dp, CyberCritical, RoundedCornerShape(8.dp))
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = authError ?: "",
                    color = CyberCritical,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Numeric Keypad
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val keys = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("CLR", "0", "OK")
            )

            for (row in keys) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.wrapContentSize()
                ) {
                    for (key in row) {
                        val isSpecial = key == "CLR" || key == "OK"
                        val btnBg = if (isSpecial) CyberSurfaceVariant else CyberSurface
                        val borderCol = if (key == "OK") CyberSecondary else CyberBorder
                        val textCol = when {
                            key == "OK" -> CyberSecondary
                            key == "CLR" -> CyberCritical
                            else -> CyberTextPrimary
                        }

                        Box(
                            modifier = Modifier
                                .size(70.dp, 56.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(btnBg)
                                .border(1.dp, borderCol, RoundedCornerShape(8.dp))
                                .clickable {
                                    when (key) {
                                        "CLR" -> pinValue = ""
                                        "OK" -> {
                                            if (pinValue.isNotEmpty()) {
                                                vm.authenticate(pinValue)
                                            }
                                        }

                                        else -> {
                                            if (pinValue.length < 6) {
                                                pinValue += key
                                            }
                                        }
                                    }
                                }
                                .testTag("keypad_$key"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = key,
                                color = textCol,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Personalized bypass hint for User Alireza
        Text(
            text = "SYSTEM BYPASS CODE DEFINED: 3690",
            fontSize = 11.sp,
            color = CyberTextMuted,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .border(1.dp, CyberBorder, RoundedCornerShape(8.dp))
                .padding(8.dp)
        )
    }
}

@Composable
fun IntranetDashboard(
    vm: SecureIntranetViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) } // 0: PM Terminal, 1: CloudVault, 2: Audit Logs
    val context = LocalContext.current
    val isFirewall by vm.isFirewallActive.collectAsStateWithLifecycle()
    val isVpn by vm.isVpnTunnelEncrypted.collectAsStateWithLifecycle()
    val keyPassphrase by vm.securityKey.collectAsStateWithLifecycle()
    val gateIp by vm.intranetNode.collectAsStateWithLifecycle()

    Column(modifier = modifier) {
        // TOP SECURITY STATUS BAR
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .border(1.dp, CyberBorder, RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = CyberSurface),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(CyberSecondary, shape = CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "SECURE INTRA GATEWAY",
                            fontSize = 13.sp,
                            color = CyberTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    // Logout button
                    Row(
                        modifier = Modifier
                            .clickable { vm.logout() }
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = "Session Shutdown",
                            tint = CyberCritical,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "LOCK SESSION",
                            fontSize = 10.sp,
                            color = CyberCritical,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Network controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Firewall Status Widget
                    Button(
                        onClick = { vm.toggleFirewall() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFirewall) Color(0x2200E676) else Color(0x22FF1744)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                1.dp,
                                if (isFirewall) CyberSecondary else CyberCritical,
                                RoundedCornerShape(8.dp)
                            )
                            .height(42.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(
                            imageVector = if (isFirewall) Icons.Default.Shield else Icons.Default.Warning,
                            contentDescription = "Firewall state",
                            tint = if (isFirewall) CyberSecondary else CyberCritical,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isFirewall) "FIREWALL: ACTV" else "FIREWALL: BYPS",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = if (isFirewall) CyberSecondary else CyberCritical
                        )
                    }

                    // VPN Toggle Widget
                    Button(
                        onClick = { vm.toggleVpn() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isVpn) Color(0x2200E5FF) else Color(0x11546E7A)
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .border(
                                1.dp,
                                if (isVpn) CyberPrimary else CyberTextMuted,
                                RoundedCornerShape(8.dp)
                            )
                            .height(42.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(
                            imageVector = if (isVpn) Icons.Default.VpnLock else Icons.Default.LockOpen,
                            contentDescription = "VPN Tunnel status",
                            tint = if (isVpn) CyberPrimary else CyberTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isVpn) "E2EE TUNNEL" else "PLAINTEXT RISKS",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = if (isVpn) CyberTextPrimary else CyberTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Custom Key Input Section (demonstrates decryption keys mismatch securely)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Key,
                        contentDescription = "Encryption cipher parameter Key",
                        tint = CyberWarning,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "CIPHER KEY:",
                        fontSize = 11.sp,
                        color = CyberTextSecondary,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    TextField(
                        value = keyPassphrase,
                        onValueChange = { vm.updateSecurityKey(it) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("cipher_key_input"),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = CyberSurfaceVariant,
                            unfocusedContainerColor = CyberSurfaceVariant,
                            focusedTextColor = CyberPrimary,
                            unfocusedTextColor = CyberPrimary,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(6.dp),
                        placeholder = {
                            Text(
                                "Enter Crypt-Pass",
                                color = CyberTextMuted,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        },
                        textStyle = LocalTextStyle.current.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        singleLine = true
                    )
                }
            }
        }

        // NAVIGATION TABS
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val tabTitles = listOf("📩 MSG", "📁 VAULT", "☁️ DRIVE CLOUD", "🛡️ AUDIT")
            tabTitles.forEachIndexed { index, title ->
                val isSelected = selectedTab == index
                val activeBg = if (isSelected) CyberSurfaceVariant else CyberSurface
                val activeBorder = if (isSelected) CyberPrimary else CyberBorder
                val activeText = if (isSelected) CyberPrimary else CyberTextSecondary

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(activeBg)
                        .border(1.dp, activeBorder, RoundedCornerShape(8.dp))
                        .clickable { selectedTab = index }
                        .padding(vertical = 10.dp)
                        .testTag("tab_$index"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = activeText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // TAB SCREEN ROUTING
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
        ) {
            when (selectedTab) {
                0 -> PmSection(vm = vm)
                1 -> VaultSection(vm = vm)
                2 -> DriveSyncSection(vm = vm)
                3 -> LogsSection(vm = vm)
            }
        }
    }
}

@Composable
fun PmSection(
    vm: SecureIntranetViewModel
) {
    val messages by vm.messageList.collectAsStateWithLifecycle()
    val chatInput by vm.chatInput.collectAsStateWithLifecycle()
    val currentContact by vm.selectedContact.collectAsStateWithLifecycle()
    val masterKey by vm.securityKey.collectAsStateWithLifecycle()
    val contacts = vm.contactsList
    val scrollState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var contactMenuExpanded by remember { mutableStateOf(false) }
    var selectedClassification by remember { mutableStateOf("CONFIDENTIAL") }

    // Scroll to latest message on size change or insert
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            scrollState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // CONTACT PICKER & CLASSIFICATION ROW
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CyberBorder, RoundedCornerShape(10.dp)),
            colors = CardDefaults.cardColors(containerColor = CyberSurface),
            shape = RoundedCornerShape(10.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                // Dropdown line
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SECURE RECIPIENT:",
                        fontSize = 10.sp,
                        color = CyberTextSecondary,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )

                    Box {
                        Row(
                            modifier = Modifier
                                .background(CyberSurfaceVariant, RoundedCornerShape(6.dp))
                                .border(1.dp, CyberBorder, RoundedCornerShape(6.dp))
                                .clickable { contactMenuExpanded = true }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = currentContact,
                                color = CyberPrimary,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Recipient Dropdown",
                                tint = CyberPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = contactMenuExpanded,
                            onDismissRequest = { contactMenuExpanded = false },
                            modifier = Modifier
                                .background(CyberSurfaceVariant)
                                .border(1.dp, CyberBorder)
                        ) {
                            contacts.forEach { contact ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            contact,
                                            color = CyberTextPrimary,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 12.sp
                                        )
                                    },
                                    onClick = {
                                        vm.setSelectedContact(contact)
                                        contactMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Security Clearance Rating Selector Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SECURITY RATING:",
                        fontSize = 10.sp,
                        color = CyberTextSecondary,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 10.dp)
                    )

                    val ratings = listOf("CONFIDENTIAL", "SECRET", "TOP-SECRET")
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        ratings.forEach { rating ->
                            val isSelected = selectedClassification == rating
                            val ratingColor = when (rating) {
                                "CONFIDENTIAL" -> CyberSecondary
                                "SECRET" -> CyberWarning
                                else -> CyberCritical
                            }
                            val containerCol = if (isSelected) ratingColor.copy(alpha = 0.2f) else CyberSurfaceVariant
                            val borderCol = if (isSelected) ratingColor else CyberBorder
                            val textCol = if (isSelected) ratingColor else CyberTextSecondary

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(containerCol)
                                    .border(1.dp, borderCol, RoundedCornerShape(4.dp))
                                    .clickable { selectedClassification = rating }
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = rating,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = textCol
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // CHAT PACKET BALLOONS COLUMN
        val filteredMsgs = messages.filter {
            (it.senderName == "Alireza Admin" && it.recipientName == currentContact) ||
                    (it.senderName == currentContact && it.recipientName == "Alireza Admin")
        }

        Card(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .border(1.dp, CyberBorder, RoundedCornerShape(10.dp)),
            colors = CardDefaults.cardColors(containerColor = CyberSurface),
            shape = RoundedCornerShape(10.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (filteredMsgs.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChatBubbleOutline,
                            contentDescription = "Empty Private message channel",
                            tint = CyberTextMuted,
                            modifier = Modifier.size(42.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "NO SECURE REFRESH PACKETS",
                            color = CyberTextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Channel is securely encrypted using current cryptographic parameters. Send a packet to trigger bidirectional E2EE telemetry.",
                            color = CyberTextMuted,
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                } else {
                    LazyColumn(
                        state = scrollState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredMsgs) { msg ->
                            val isMe = msg.senderName == "Alireza Admin"
                            val bubbleAlign = if (isMe) Alignment.End else Alignment.Start
                            val bubbleColors = if (isMe) {
                                CardDefaults.cardColors(
                                    containerColor = CyberPrimary,
                                    contentColor = Color(0xFF00315C)
                                )
                            } else {
                                CardDefaults.cardColors(
                                    containerColor = CyberSurfaceVariant,
                                    contentColor = CyberTextPrimary
                                )
                            }
                            val textBorderCol = if (isMe) Color.Transparent else CyberBorder.copy(alpha = 0.4f)

                            val bubbleContentColor = if (isMe) Color(0xFF00315C) else CyberTextPrimary
                            val bubbleSecondaryColor = if (isMe) Color(0xFF00315C).copy(alpha = 0.7f) else CyberTextSecondary
                            val bubbleMutedColor = if (isMe) Color(0xFF00315C).copy(alpha = 0.6f) else CyberTextMuted
                            val bubbleStatusColor = if (isMe) Color(0xFF004B87) else CyberSecondary
                            val bubbleWarningColor = if (isMe) Color(0xFF7A5900) else CyberWarning
                            val bubbleCriticalColor = if (isMe) Color(0xFF8A1F1F) else CyberCritical

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = bubbleAlign
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = if (isMe) "ME (ALIREZA)" else msg.senderName.uppercase(),
                                        fontSize = 9.sp,
                                        color = if (isMe) CyberPrimary else CyberSecondary,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(msg.timestamp),
                                        fontSize = 8.sp,
                                        color = CyberTextMuted,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    // Classification Badge
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                when (msg.securityClassification) {
                                                    "CONFIDENTIAL" -> CyberSecondary.copy(alpha = 0.2f)
                                                    "SECRET" -> CyberWarning.copy(alpha = 0.2f)
                                                    else -> CyberCritical.copy(alpha = 0.2f)
                                                },
                                                shape = RoundedCornerShape(3.dp)
                                            )
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = msg.securityClassification,
                                            fontSize = 7.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = when (msg.securityClassification) {
                                                "CONFIDENTIAL" -> CyberSecondary
                                                "SECRET" -> CyberWarning
                                                else -> CyberCritical
                                            }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth(0.9f)
                                        .border(1.dp, textBorderCol, RoundedCornerShape(10.dp)),
                                    colors = bubbleColors,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        // Dynamic Decryption process
                                        val decryptedText = vm.decryptMessage(msg, masterKey)
                                        val isDecryptedSuccess = decryptedText != "DECRYPTION_FORBIDDEN (Invalid Code/Key)"

                                        if (isDecryptedSuccess) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.LockOpen,
                                                    contentDescription = "Decrypted Node",
                                                    tint = bubbleStatusColor,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Text(
                                                    text = "DECRYPTED (E2EE ACTIVE)",
                                                    fontSize = 8.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    color = bubbleStatusColor,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = decryptedText,
                                                color = bubbleContentColor,
                                                fontSize = 12.sp,
                                                fontFamily = FontFamily.SansSerif
                                            )
                                        } else {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Lock,
                                                    contentDescription = "Encrypted Node",
                                                    tint = bubbleCriticalColor,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Text(
                                                    text = "CRYPTED CIPHER (ACCESS LOCKED)",
                                                    fontSize = 8.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    color = bubbleCriticalColor,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            // Show the Hex ciphertext beautifully
                                            Text(
                                                text = msg.hexCipherText,
                                                color = bubbleSecondaryColor,
                                                fontSize = 11.sp,
                                                fontFamily = FontFamily.Monospace,
                                                lineHeight = 14.sp,
                                                maxLines = 3,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Divider(
                                            color = if (isMe) Color(0xFF00315C).copy(alpha = 0.15f) else CyberBorder.copy(alpha = 0.5f),
                                            thickness = 1.dp,
                                            modifier = Modifier.padding(vertical = 6.dp)
                                        )

                                        // Metadata Integrity Sign
                                        Column {
                                            Text(
                                                text = "SHA-256 CHECK: " + msg.sha256Digest.take(24) + "...",
                                                fontSize = 8.sp,
                                                fontFamily = FontFamily.Monospace,
                                                color = bubbleMutedColor
                                            )
                                            Text(
                                                text = "ENCRYPTED VIA PASSPHRASE REF: " + if (msg.passphraseUsed == masterKey) "MATCHING (ACTIVE)" else "MUTATED",
                                                fontSize = 8.sp,
                                                fontFamily = FontFamily.Monospace,
                                                color = if (msg.passphraseUsed == masterKey) bubbleStatusColor else bubbleWarningColor,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // CHAT INPUT BOX
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextField(
                value = chatInput,
                onValueChange = { vm.setChatInput(it) },
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, CyberBorder, RoundedCornerShape(8.dp))
                    .testTag("chat_message_input"),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = CyberSurface,
                    unfocusedContainerColor = CyberSurface,
                    focusedTextColor = CyberTextPrimary,
                    unfocusedTextColor = CyberTextPrimary,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                shape = RoundedCornerShape(8.dp),
                placeholder = {
                    Text(
                        "Transmit encrypted payload...",
                        color = CyberTextMuted,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                },
                textStyle = LocalTextStyle.current.copy(fontSize = 13.sp, fontFamily = FontFamily.SansSerif),
                maxLines = 2
            )

            Button(
                onClick = { vm.sendPrivateMessage(selectedClassification) },
                colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .height(50.dp)
                    .testTag("send_pm_button"),
                enabled = chatInput.isNotBlank()
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Transmit",
                    tint = CyberBg,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun VaultSection(
    vm: SecureIntranetViewModel
) {
    val files by vm.fileVaultList.collectAsStateWithLifecycle()
    val isUploading by vm.isUploading.collectAsStateWithLifecycle()
    val uploadProgress by vm.uploadProgress.collectAsStateWithLifecycle()
    val uploadRate by vm.uploadRate.collectAsStateWithLifecycle()
    val masterKey by vm.securityKey.collectAsStateWithLifecycle()

    var fileNameInput by remember { mutableStateOf("") }
    var fileTypeInput by remember { mutableStateOf("PDF") }
    var fileContentInput by remember { mutableStateOf("") }
    var fileClassification by remember { mutableStateOf("SECRET") }
    var viewFileModalContent by remember { mutableStateOf<SecureFile?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollStateForPad())
    ) {
        // SECURE FILE CONJECTURE FORM
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CyberBorder, RoundedCornerShape(10.dp)),
            colors = CardDefaults.cardColors(containerColor = CyberSurface),
            shape = RoundedCornerShape(10.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "🔒 ENCRYPTED CLOUD TRANSMITTER",
                    fontSize = 11.sp,
                    color = CyberPrimary,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )

                Spacer(modifier = Modifier.height(10.dp))

                // File name & type selection
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextField(
                        value = fileNameInput,
                        onValueChange = { fileNameInput = it },
                        modifier = Modifier
                            .weight(2f)
                            .border(1.dp, CyberBorder, RoundedCornerShape(6.dp))
                            .testTag("file_name_input"),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = CyberSurfaceVariant,
                            unfocusedContainerColor = CyberSurfaceVariant,
                            focusedTextColor = CyberTextPrimary,
                            unfocusedTextColor = CyberTextPrimary,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        placeholder = {
                            Text(
                                "File name...",
                                color = CyberTextMuted,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        },
                        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, fontFamily = FontFamily.Monospace),
                        shape = RoundedCornerShape(6.dp),
                        singleLine = true
                    )

                    // Format extension picker
                    val types = listOf("ZIP", "PDF", "DAT", "SQL")
                    var formatExpanded by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .background(CyberSurfaceVariant, RoundedCornerShape(6.dp))
                                .border(1.dp, CyberBorder, RoundedCornerShape(6.dp))
                                .clickable { formatExpanded = true }
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "." + fileTypeInput,
                                color = CyberSecondary,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Ext type dropdown",
                                tint = CyberSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = formatExpanded,
                            onDismissRequest = { formatExpanded = false },
                            modifier = Modifier
                                .background(CyberSurfaceVariant)
                                .border(1.dp, CyberBorder)
                        ) {
                            types.forEach { t ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            ".$t",
                                            color = CyberTextPrimary,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp
                                        )
                                    },
                                    onClick = {
                                        fileTypeInput = t
                                        formatExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // File contents (represented as highly classified sensitive text)
                TextField(
                    value = fileContentInput,
                    onValueChange = { fileContentInput = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .border(1.dp, CyberBorder, RoundedCornerShape(6.dp))
                        .testTag("file_content_textarea"),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = CyberSurfaceVariant,
                        unfocusedContainerColor = CyberSurfaceVariant,
                        focusedTextColor = CyberTextPrimary,
                        unfocusedTextColor = CyberTextPrimary,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    placeholder = {
                        Text(
                            "Insert highly sensitive file configuration payloads here...",
                            color = CyberTextMuted,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.SansSerif
                        )
                    },
                    textStyle = LocalTextStyle.current.copy(fontSize = 11.sp),
                    shape = RoundedCornerShape(6.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Classification selection row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "CLEARANCE:",
                        fontSize = 9.sp,
                        color = CyberTextSecondary,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )

                    val classifications = listOf("CONFIDENTIAL", "SECRET", "TOP-SECRET")
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        classifications.forEach { c ->
                            val isSel = fileClassification == c
                            val activeCol = when (c) {
                                "CONFIDENTIAL" -> CyberSecondary
                                "SECRET" -> CyberWarning
                                else -> CyberCritical
                            }
                            val containerCol = if (isSel) activeCol.copy(alpha = 0.2f) else CyberSurfaceVariant
                            val borderCol = if (isSel) activeCol else CyberBorder
                            val textCol = if (isSel) activeCol else CyberTextSecondary

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(containerCol)
                                    .border(1.dp, borderCol, RoundedCornerShape(4.dp))
                                    .clickable { fileClassification = c }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = c,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = textCol
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // UPLOAD TELEMETRY PROGRESS METRICS
                if (isUploading) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CyberSurfaceVariant, RoundedCornerShape(8.dp))
                            .border(1.dp, CyberPrimary.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "UPLOADING PROTOCOL ENCRYPTED ACTIVE...",
                                fontSize = 9.sp,
                                color = CyberPrimary,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                String.format("%.1f MB/s", uploadRate),
                                fontSize = 9.sp,
                                color = CyberSecondary,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        LinearProgressIndicator(
                            progress = { uploadProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = CyberPrimary,
                            trackColor = CyberBorder
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "COMPUTING HASH & SAVING SYMMETRIC AES KEY PACKETS...",
                            fontSize = 7.sp,
                            color = CyberTextMuted,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                } else {
                    Button(
                        onClick = {
                            vm.uploadFileSecurely(
                                fileName = fileNameInput,
                                fileType = fileTypeInput,
                                classification = fileClassification,
                                fileContent = fileContentInput,
                                onSuccess = {
                                    fileNameInput = ""
                                    fileContentInput = ""
                                }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberSecondary),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("upload_file_button"),
                        enabled = fileNameInput.isNotBlank() && fileContentInput.isNotBlank()
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudUpload,
                            contentDescription = "Upload secure file",
                            tint = CyberBg,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "INITIALIZE SECURE UPLOAD",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = CyberBg
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // PERSISTED FILES LIST
        Text(
            text = "SECURE CLOUD STORAGE LOGS (${files.size} FILES)",
            fontSize = 10.sp,
            color = CyberTextSecondary,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(vertical = 4.dp)
        )

        if (files.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(CyberSurface, RoundedCornerShape(10.dp))
                    .border(1.dp, CyberBorder, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(20.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = "No secure file uploaded",
                        tint = CyberBorder,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "CLOUD VAULT EMPTIED",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = CyberTextSecondary
                    )
                    Text(
                        "No file matrices uploaded to secure intranet node. Configure parameters and upload sensitive text files above.",
                        fontSize = 9.sp,
                        color = CyberTextMuted,
                        textAlign = TextAlign.Center,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                files.forEach { file ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CyberBorder, RoundedCornerShape(8.dp)),
                        colors = CardDefaults.cardColors(containerColor = CyberSurface),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (file.fileType == "ZIP") Icons.Default.FolderZip else Icons.Default.Description,
                                    contentDescription = "File Format type icon",
                                    tint = CyberPrimary,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(CyberSurfaceVariant, shape = RoundedCornerShape(4.dp))
                                        .padding(6.dp)
                                )

                                Spacer(modifier = Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = file.fileName + "." + file.fileType.lowercase(),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CyberTextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        // Badge
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    when (file.classification) {
                                                        "CONFIDENTIAL" -> CyberSecondary.copy(alpha = 0.2f)
                                                        "SECRET" -> CyberWarning.copy(alpha = 0.2f)
                                                        else -> CyberCritical.copy(alpha = 0.2f)
                                                    },
                                                    shape = RoundedCornerShape(3.dp)
                                                )
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = file.classification,
                                                fontSize = 6.sp,
                                                fontFamily = FontFamily.Monospace,
                                                color = when (file.classification) {
                                                    "CONFIDENTIAL" -> CyberSecondary
                                                    "SECRET" -> CyberWarning
                                                    else -> CyberCritical
                                                }
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(2.dp))

                                    Text(
                                        text = "Size: ${file.sizeBytes} B | Node: ${file.intranetGateway}",
                                        fontSize = 8.sp,
                                        color = CyberTextSecondary,
                                        fontFamily = FontFamily.Monospace
                                    )

                                    Text(
                                        text = "Hash: " + file.sha256Checksum.take(16) + "...",
                                        fontSize = 8.sp,
                                        color = CyberTextMuted,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            // Interactive decryption buttons
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { viewFileModalContent = file },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(CyberSurfaceVariant, CircleShape)
                                        .testTag("decrypt_file_${file.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Visibility,
                                        contentDescription = "Decrypt and view",
                                        tint = CyberPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                IconButton(
                                    onClick = { vm.deleteFile(file.id, file.fileName) },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(Color(0x22FF1744), CircleShape)
                                        .testTag("delete_file_${file.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Wipe file matrices",
                                        tint = CyberCritical,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // VIEW SECURE FILE MODAL DIALOG DISPLAY
        viewFileModalContent?.let { file ->
            AlertDialog(
                onDismissRequest = { viewFileModalContent = null },
                modifier = Modifier
                    .background(CyberSurface)
                    .border(1.dp, CyberBorder, RoundedCornerShape(14.dp)),
                properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
                content = {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CyberSurface),
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .padding(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "FILE DECRYPTION CONSOLE",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = CyberPrimary
                                )
                                IconButton(
                                    onClick = { viewFileModalContent = null },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Close",
                                        tint = CyberTextSecondary
                                    )
                                }
                            }

                            Divider(color = CyberBorder, modifier = Modifier.padding(vertical = 10.dp))

                            Text(
                                text = "FILE: ${file.fileName}.${file.fileType.lowercase()}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = CyberTextPrimary
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Crypt lock state check
                            val decContent = vm.decryptFileContent(file, masterKey)
                            val isSuccessful = decContent != "DECRYPTION_FORBIDDEN (Invalid Code/Key)"

                            if (isSuccessful) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0x1A00E676)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, CyberSecondary, RoundedCornerShape(8.dp))
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = "Key Decrypted",
                                                tint = CyberSecondary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "INTEGRITY DIGEST VERIFIED",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace,
                                                color = CyberSecondary
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Text(
                                            text = decContent,
                                            fontSize = 12.sp,
                                            color = CyberTextPrimary,
                                            fontFamily = FontFamily.SansSerif,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Text(
                                            text = "SHA-256 Checksum: ${file.sha256Checksum}",
                                            fontSize = 8.sp,
                                            color = CyberTextSecondary,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                            } else {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0x1AFF1744)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, CyberCritical, RoundedCornerShape(8.dp))
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Warning,
                                                contentDescription = "Decryption Forbidden Warning",
                                                tint = CyberCritical,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "ACCESS DENIED : CIPHER KEY MISMATCH",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace,
                                                color = CyberCritical
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        Text(
                                            text = "The file payload remains securely encrypted in local Room block. Try entering the original cipher passphrase used at upload to decode.",
                                            fontSize = 10.sp,
                                            color = CyberTextSecondary,
                                            fontFamily = FontFamily.Monospace
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        Text(
                                            text = "RAW CIPHERTEXT ENVELOPE:",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            color = CyberTextMuted
                                        )

                                        Text(
                                            text = file.encryptedContent,
                                            fontSize = 9.sp,
                                            color = CyberTextSecondary,
                                            fontFamily = FontFamily.Monospace,
                                            maxLines = 4,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Button(
                                    onClick = { viewFileModalContent = null },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberSurfaceVariant),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        "CLOSE",
                                        color = CyberTextPrimary,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun LogsSection(
    vm: SecureIntranetViewModel
) {
    val auditLogs by vm.auditLogs.collectAsStateWithLifecycle()
    val scrollState = rememberLazyListState()

    Column(modifier = Modifier.fillMaxSize()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CyberBorder, RoundedCornerShape(10.dp)),
            colors = CardDefaults.cardColors(containerColor = CyberSurface),
            shape = RoundedCornerShape(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "🔒 SECURITY TRANSACTION AUDITS",
                        fontSize = 11.sp,
                        color = CyberPrimary,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Real-time records of cryptographic transactions",
                        fontSize = 8.sp,
                        color = CyberTextSecondary,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Button(
                    onClick = { vm.factoryReset() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x33FF1744)),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.border(1.dp, CyberCritical, RoundedCornerShape(6.dp)),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Factory Intranet reset",
                        tint = CyberCritical,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "HARD RESET",
                        fontSize = 8.sp,
                        color = CyberCritical,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .border(1.dp, CyberBorder, RoundedCornerShape(10.dp)),
            colors = CardDefaults.cardColors(containerColor = CyberSurface),
            shape = RoundedCornerShape(10.dp)
        ) {
            if (auditLogs.isEmpty()) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = "NO NETWORK EVENT PACKETS LOGGED",
                        color = CyberTextMuted,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            } else {
                LazyColumn(
                    state = scrollState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(auditLogs) { log ->
                        val severityColor = when (log.severity) {
                            "SUCCESS" -> CyberSecondary
                            "WARNING" -> CyberWarning
                            "CRITICAL" -> CyberCritical
                            else -> CyberTextSecondary
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(CyberSurfaceVariant, RoundedCornerShape(6.dp))
                                .border(1.2.dp, severityColor.copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                .padding(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    // Log category badge
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                severityColor.copy(alpha = 0.15f),
                                                RoundedCornerShape(3.dp)
                                            )
                                            .border(1.dp, severityColor, RoundedCornerShape(3.dp))
                                            .padding(horizontal = 5.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = log.eventType,
                                            fontSize = 7.sp,
                                            fontFamily = FontFamily.Monospace,
                                            color = severityColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(log.timestamp),
                                        fontSize = 7.sp,
                                        color = CyberTextMuted,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = log.details,
                                        fontSize = 11.sp,
                                        color = CyberTextPrimary,
                                        fontFamily = FontFamily.Monospace,
                                        lineHeight = 14.sp
                                    )

                                    Spacer(modifier = Modifier.height(2.dp))

                                    Text(
                                        text = "Routing Node: ${log.ipAddress}",
                                        fontSize = 8.sp,
                                        color = CyberTextMuted,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun shareAppApk(context: android.content.Context) {
    try {
        val srcFile = java.io.File(context.applicationInfo.sourceDir)
        val cacheDir = context.cacheDir
        val destFile = java.io.File(cacheDir, "SecureShareIntranet.apk")
        srcFile.copyTo(destFile, overwrite = true)
        
        val uri = androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            destFile
        )
        val shareIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "application/vnd.android.package-archive"
            putExtra(android.content.Intent.EXTRA_STREAM, uri)
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(android.content.Intent.createChooser(shareIntent, "Download/Export SecureShare App APK"))
    } catch (e: Exception) {
        android.widget.Toast.makeText(context, "Export error: ${e.localizedMessage}", android.widget.Toast.LENGTH_LONG).show()
    }
}

@Composable
fun DriveSyncSection(
    vm: com.example.ui.SecureIntranetViewModel
) {
    val context = LocalContext.current
    val driveAccount by vm.googleDriveAccount.collectAsStateWithLifecycle()
    val isSyncing by vm.isDriveSyncing.collectAsStateWithLifecycle()
    val lastSyncTime by vm.lastDriveSyncTime.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollStateForPad())
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // GOOGLE DRIVE INTEGRATION CARD
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CyberBorder, RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = CyberSurface),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Cloud,
                            contentDescription = "Cloud Icon",
                            tint = CyberPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "GOOGLE DRIVE BACKUP DIRECTIVE",
                            fontSize = 12.sp,
                            color = CyberPrimary,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(
                                if (isSyncing) CyberWarning.copy(alpha = 0.15f) else CyberSecondary.copy(alpha = 0.15f),
                                RoundedCornerShape(6.dp)
                            )
                            .border(
                                1.dp,
                                if (isSyncing) CyberWarning else CyberSecondary,
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isSyncing) "SYNCING..." else "SYNCED",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = if (isSyncing) CyberWarning else CyberSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Account Information
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CyberSurfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "AUTHORIZED CLOUD CREDENTIAL",
                            fontSize = 8.sp,
                            color = CyberTextMuted,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = driveAccount ?: "No Account Connected",
                            fontSize = 12.sp,
                            color = CyberTextPrimary,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Authorized State",
                        tint = CyberSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Last Sync Timestamp
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "LAST DB BACKUP LOCK:",
                        fontSize = 9.sp,
                        color = CyberTextSecondary,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = lastSyncTime ?: "Never synced",
                        fontSize = 9.sp,
                        color = CyberPrimary,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                HorizontalDivider(color = CyberBorder, thickness = 1.dp)

                Spacer(modifier = Modifier.height(16.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { vm.backupToGoogleDrive() },
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, CyberPrimary, RoundedCornerShape(8.dp)),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberSurfaceVariant),
                        shape = RoundedCornerShape(8.dp),
                        enabled = !isSyncing
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                color = CyberPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Cloud,
                                    contentDescription = "Backup Database",
                                    tint = CyberPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "BACKUP DB",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberPrimary
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { vm.restoreFromGoogleDrive() },
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, CyberSecondary, RoundedCornerShape(8.dp)),
                        colors = ButtonDefaults.buttonColors(containerColor = CyberSurfaceVariant),
                        shape = RoundedCornerShape(8.dp),
                        enabled = !isSyncing
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Cloud,
                                contentDescription = "Restore Database",
                                tint = CyberSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "RESTORE DB",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = CyberSecondary
                            )
                        }
                    }
                }
            }
        }

        // DIRECT DOWNLOAD APK & INSTALLER EXPORT CARD
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CyberPrimary.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = CyberSurface),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Android,
                        contentDescription = "Install Apk Icon",
                        tint = CyberPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "DIRECT INSTALLER EXPORT (.APK)",
                        fontSize = 12.sp,
                        color = CyberPrimary,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Extract the current live application binary package (.apk) securely. You can side-load, backup, or share it with other secure network terminals wirelessly.",
                    fontSize = 10.sp,
                    color = CyberTextSecondary,
                    fontFamily = FontFamily.SansSerif,
                    lineHeight = 14.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { shareAppApk(context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("download_apk_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowDownward,
                            contentDescription = "Download Installer",
                            tint = Color(0xFF00315C),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "DOWNLOAD EXPORT APPLICATION APK",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00315C)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // OTA Web distribution detail
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CyberBorder, RoundedCornerShape(6.dp))
                        .background(CyberBg.copy(alpha = 0.6f))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "📡 OVER-THE-AIR INSTANT INSTALL LINK",
                        fontSize = 8.sp,
                        color = CyberTextMuted,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "https://ais-pre-riymuq5ibcualapucnfiyp-53919365139.us-east1.run.app",
                        fontSize = 9.sp,
                        color = CyberSecondary,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Open this address on any network-connected device's web browser to operate the cloud environment or inspect server nodes directly.",
                        fontSize = 8.sp,
                        color = CyberTextMuted,
                        fontFamily = FontFamily.SansSerif,
                        lineHeight = 12.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Beautiful Cyber Grid QR visual decor representing encrypted installation binary
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = ":: CONTAINER SIGNATURE INTEGRITY MATRIX ::",
                        fontSize = 7.sp,
                        color = CyberTextMuted,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        repeat(5) { rowIndex ->
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                repeat(5) { colIndex ->
                                    val isFilled = (rowIndex + colIndex) % 2 == 0 || (rowIndex == 0 && colIndex == 0) || (rowIndex == 4 && colIndex == 4) || (rowIndex == 0 && colIndex == 4) || (rowIndex == 4 && colIndex == 0)
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .background(
                                                if (isFilled) CyberPrimary.copy(alpha = 0.8f) else CyberSurfaceVariant,
                                                RoundedCornerShape(2.dp)
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Fallback helper to prevent scroll crashes if columns become excessively large on pads
@Composable
fun rememberScrollStateForPad(): ScrollState {
    return androidx.compose.foundation.rememberScrollState()
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(text = "Hello $name!", modifier = modifier)
}
