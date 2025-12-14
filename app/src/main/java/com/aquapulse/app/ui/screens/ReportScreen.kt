package com.aquapulse.app.ui.screens

import android.Manifest
import android.content.Context
import android.location.Geocoder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.aquapulse.app.data.model.IssueSeverity
import com.aquapulse.app.data.model.WaterIssueType
import com.aquapulse.app.data.model.WaterSourceType
import com.aquapulse.app.ui.components.GradientButton
import com.aquapulse.app.ui.theme.GradientUtils
import com.aquapulse.app.ui.viewmodel.AuthViewModel
import com.aquapulse.app.ui.viewmodel.ReportViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    navController: NavController,
    viewModel: ReportViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val reportState by viewModel.reportState.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()
    val submitSuccess by viewModel.submitSuccess.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isLoadingLocation by remember { mutableStateOf(false) }

    // Get actual user ID from Firebase Auth
    val userId = currentUser?.uid ?: ""

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.addPhoto(it) }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            // Permission granted, get location
            scope.launch {
                getCurrentLocation(context, viewModel) { isLoadingLocation = false }
            }
        } else {
            isLoadingLocation = false
        }
    }

    LaunchedEffect(submitSuccess) {
        if (submitSuccess) {
            navController.navigateUp()
            // Reset form after navigation
            viewModel.resetForm()
        }
    }

    Scaffold(
        containerColor = Color.Black,
        topBar = {
            TopAppBar(
                title = { Text("Report Water Issue") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Header
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(4.dp, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Report,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = "Report Water Issue",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Help your community stay safe",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Location Section
                item {
                    Text(
                        text = "📍 Location",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(4.dp, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Place,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = reportState.address.ifEmpty { "No location set" },
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            GradientButton(
                                text = if (isLoadingLocation) "Getting Location..." else "Use Current Location",
                                onClick = {
                                    isLoadingLocation = true
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !isLoadingLocation,
                                icon = Icons.Default.LocationOn
                            )
                        }
                    }
                }

                // Water Source Type
                item {
                    Text(
                        text = "💧 Water Source Type",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                item {
                    WaterSourceTypeSelector(
                        selectedType = reportState.sourceType,
                        onTypeSelected = { viewModel.updateSourceType(it) }
                    )
                }

                // Issue Types
                item {
                    Text(
                        text = "⚠️ Issue Types (Select all that apply)",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                item {
                    IssueTypeSelector(
                        selectedIssues = reportState.issueTypes,
                        onIssueToggled = { viewModel.toggleIssueType(it) }
                    )
                }

                // Severity
                item {
                    Text(
                        text = "🔥 Severity Level",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                item {
                    SeveritySelector(
                        selectedSeverity = reportState.severity,
                        onSeveritySelected = { viewModel.updateSeverity(it) }
                    )
                }

                // Description
                item {
                    Text(
                        text = "📝 Description",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(4.dp, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        OutlinedTextField(
                            value = reportState.description,
                            onValueChange = { viewModel.updateDescription(it) },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Describe the water quality issue in detail...") },
                            minLines = 4,
                            maxLines = 6,
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }

                // Photos
                item {
                    Text(
                        text = "📷 Photos (Optional)",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                item {
                    OutlinedButton(
                        onClick = { imagePickerLauncher.launch("image/*") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(28.dp)
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Photo", fontWeight = FontWeight.Medium)
                    }
                }

                // Submit Button
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    GradientButton(
                        text = if (isSubmitting) "Submitting..." else "Submit Report",
                        onClick = { viewModel.submitReport(userId) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isSubmitting && reportState.issueTypes.isNotEmpty(),
                        icon = Icons.Default.Send
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WaterSourceTypeSelector(
    selectedType: WaterSourceType,
    onTypeSelected: (WaterSourceType) -> Unit
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        WaterSourceType.values().forEach { type ->
            FilterChip(
                selected = selectedType == type,
                onClick = { onTypeSelected(type) },
                label = { Text(type.name.replace("_", " ")) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IssueTypeSelector(
    selectedIssues: List<WaterIssueType>,
    onIssueToggled: (WaterIssueType) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        WaterIssueType.values().toList().chunked(2).forEach { rowIssues ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowIssues.forEach { issue ->
                    FilterChip(
                        selected = selectedIssues.contains(issue),
                        onClick = { onIssueToggled(issue) },
                        label = { Text(issue.name.replace("_", " ")) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeveritySelector(
    selectedSeverity: IssueSeverity,
    onSeveritySelected: (IssueSeverity) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IssueSeverity.values().forEach { severity ->
            FilterChip(
                selected = selectedSeverity == severity,
                onClick = { onSeveritySelected(severity) },
                label = {
                    Text(
                        text = severity.name,
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

suspend fun getCurrentLocation(
    context: Context,
    viewModel: ReportViewModel,
    onComplete: () -> Unit
) {
    try {
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
        val cancellationTokenSource = CancellationTokenSource()

        val location = fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            cancellationTokenSource.token
        ).await()

        location?.let {
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses = geocoder.getFromLocation(it.latitude, it.longitude, 1)
            val address = addresses?.firstOrNull()?.let { addr ->
                buildString {
                    addr.featureName?.let { append(it).append(", ") }
                    addr.locality?.let { append(it).append(", ") }
                    addr.adminArea?.let { append(it).append(", ") }
                    addr.countryName?.let { append(it) }
                }.trim().trimEnd(',')
            } ?: "Unknown location"

            viewModel.updateLocation(it.latitude, it.longitude, address)
        }
    } catch (e: Exception) {
        e.printStackTrace()
        // Fallback to a default location if permission denied or error
        viewModel.updateLocation(0.0, 0.0, "Location unavailable")
    } finally {
        onComplete()
    }
}

