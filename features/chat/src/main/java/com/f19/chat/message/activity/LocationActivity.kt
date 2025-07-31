package com.f19.chat.message.activity

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import fzPoppins
import com.f19.resource.R
import java.util.Locale

class LocationActivity : ComponentActivity() {
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var geocoder: Geocoder
    private var currentLocation: Location? = null
    private var isLoadingLocation: Boolean = true
    
    // Use mutableStateOf to trigger recomposition
    private val _isLoadingLocation = mutableStateOf(true)
    private val _currentLocation = mutableStateOf<Location?>(null)
    private val _currentAddress = mutableStateOf<String?>(null)
    
    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        when {
            permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false) ||
            permissions.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false) -> {
                // Permission granted, get location
                getCurrentLocation()
            }
            else -> {
                Toast.makeText(this, "Cần quyền vị trí để hiển thị bản đồ", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        geocoder = Geocoder(this, Locale.getDefault())
        
                setContent {
            LocationScreen(
                onBackClick = { finish() },
                onShareClick = { 
                    currentLocation?.let { location ->
                        val latLng = LatLng(location.latitude, location.longitude)
                        val googleMapsUrl = "https://www.google.com/maps?q=${latLng.latitude},${latLng.longitude}"
                        
                        // Return the location URL to the calling activity
                        val resultIntent = Intent().apply {
                            putExtra("location_url", googleMapsUrl)
                        }
                        setResult(android.app.Activity.RESULT_OK, resultIntent)
                        finish()
                    } ?: run {
                        Toast.makeText(this, "Không thể lấy vị trí hiện tại", Toast.LENGTH_SHORT).show()
                    }
                },
                onExternalShareClick = {
                    currentLocation?.let { location ->
                        val latLng = LatLng(location.latitude, location.longitude)
                        val googleMapsUrl = "https://www.google.com/maps?q=${latLng.latitude},${latLng.longitude}"
                        
                        val shareIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, "Vị trí của tôi: $googleMapsUrl")
                            type = "text/plain"
                        }
                        startActivity(Intent.createChooser(shareIntent, "Chia sẻ vị trí"))
                    } ?: run {
                        Toast.makeText(this, "Không thể lấy vị trí hiện tại", Toast.LENGTH_SHORT).show()
                    }
                },
                onLocationUpdate = { location ->
                    // This will be called when location is available
                    currentLocation = location
                },
                isLoadingLocation = _isLoadingLocation.value,
                currentLocation = _currentLocation.value,
                currentAddress = _currentAddress.value
            )
        
        // Set the callback for location updates
        setLocationUpdateCallback { location ->
            // This will be called from getCurrentLocation()
            currentLocation = location
        }
        

        }
        
        // Request location permission
        if (hasLocationPermission()) {
            getCurrentLocation()
        } else {
            locationPermissionRequest.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }
    
    // Callback to notify composable when location is available
    private var locationUpdateCallback: ((Location) -> Unit)? = null
    
    fun setLocationUpdateCallback(callback: (Location) -> Unit) {
        locationUpdateCallback = callback
    }
    
    private fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    private fun getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                currentLocation = location
                _currentLocation.value = location
                if (location != null) {
                    // Get address from coordinates
                    try {
                        val addresses = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                        if (!addresses.isNullOrEmpty()) {
                            val address = addresses[0]
                            val addressText = buildString {
                                if (address.thoroughfare != null) append(address.thoroughfare)
                                if (address.subThoroughfare != null) append(", ${address.subThoroughfare}")
                                if (address.locality != null) append(", ${address.locality}")
                                if (address.adminArea != null) append(", ${address.adminArea}")
                            }
                            _currentAddress.value = addressText
                        } else {
                            _currentAddress.value = "Không thể lấy địa chỉ"
                        }
                    } catch (e: Exception) {
                        _currentAddress.value = "Không thể lấy địa chỉ"
                        android.util.Log.e("LocationActivity", "Error getting address: ${e.message}")
                    }
                    
                    Toast.makeText(this, "Đã lấy được vị trí hiện tại", Toast.LENGTH_SHORT).show()
                    isLoadingLocation = false
                    _isLoadingLocation.value = false
                    android.util.Log.d("LocationActivity", "Location obtained: ${location.latitude}, ${location.longitude}")
                    android.util.Log.d("LocationActivity", "isLoadingLocation set to: false")
                    locationUpdateCallback?.invoke(location)
                } else {
                    Toast.makeText(this, "Không thể lấy vị trí hiện tại", Toast.LENGTH_SHORT).show()
                    isLoadingLocation = false
                    _isLoadingLocation.value = false
                    android.util.Log.d("LocationActivity", "Location is null, isLoadingLocation set to: false")
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Lỗi khi lấy vị trí: ${e.message}", Toast.LENGTH_SHORT).show()
                isLoadingLocation = false
                _isLoadingLocation.value = false
                android.util.Log.d("LocationActivity", "Location failed, isLoadingLocation set to: false")
            }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationScreen(
    onBackClick: () -> Unit,
    onShareClick: () -> Unit,
    onExternalShareClick: () -> Unit,
    onLocationUpdate: (Location) -> Unit,
    isLoadingLocation: Boolean,
    currentLocation: Location?,
    currentAddress: String?
) {
    val context = LocalContext.current
    var mapView by remember { mutableStateOf<MapView?>(null) }
    var googleMap by remember { mutableStateOf<GoogleMap?>(null) }
    
    // Remember the state to trigger recomposition
    val loadingState = remember { isLoadingLocation }
    val locationState = remember { currentLocation }
    
    DisposableEffect(Unit) {
        mapView = MapView(context).apply {
            onCreate(null)
            getMapAsync { map ->
                googleMap = map
                map.uiSettings.isZoomControlsEnabled = true
                map.uiSettings.isMyLocationButtonEnabled = true
                
                // Enable my location if permission is granted
                if (ActivityCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    map.isMyLocationEnabled = true
                }
                
                // Don't get location here, let LocationActivity handle it
                // Location will be set via onLocationUpdate callback
            }
        }
        
        onDispose {
            mapView?.onDestroy()
        }
    }
    
    // Handle MapView lifecycle
    LaunchedEffect(Unit) {
        mapView?.onResume()
    }
    
    DisposableEffect(Unit) {
        onDispose {
            mapView?.onPause()
        }
    }
    
    // Update map when location is available
    LaunchedEffect(currentLocation) {
        currentLocation?.let { location ->
            googleMap?.let { map ->
                // Add marker at current location
                val latLng = LatLng(location.latitude, location.longitude)
                val marker = map.addMarker(
                    MarkerOptions()
                        .position(latLng)
                        .title("📍 Vị trí hiện tại")
                        .snippet(currentAddress ?: "Bạn đang ở đây")
                        .draggable(false)
                )
                
                // Move camera to current location with animation
                map.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 17f), 1000, null)
                
                // Show marker info window
                marker?.showInfoWindow()
            }
        }
    }
    

    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Vị trí hiện tại",
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontFamily = fzPoppins,
                            fontWeight = FontWeight(500),
                            color = Color(0xFF333333)
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Quay lại"
                        )
                    }
                },
                actions = {
                    // Button to copy location to chat
                    IconButton(onClick = onShareClick) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Gửi vị trí vào chat"
                        )
                    }
                    // Button to share location externally
                    IconButton(onClick = onExternalShareClick) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Chia sẻ vị trí"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color(0xFF333333)
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            mapView?.let { map ->
                AndroidView(
                    factory = { map },
                    modifier = Modifier.fillMaxSize()
                )
            }
            
            // Display current coordinates or loading
            android.util.Log.d("LocationScreen", "isLoadingLocation: $isLoadingLocation, currentLocation: ${currentLocation != null}")
            if (isLoadingLocation) {
                Card(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.9f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF24A85D)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Đang lấy vị trí...",
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(500),
                                color = Color(0xFF333333)
                            )
                        )
                    }
                }
            } else if (currentLocation != null) {
                Card(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.9f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = "Vị trí hiện tại",
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(600),
                                color = Color(0xFF333333)
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currentAddress ?: "Đang lấy địa chỉ...",
                            style = TextStyle(
                                fontSize = 12.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(400),
                                color = Color(0xFF666666)
                            )
                        )
                    }
                }
            } else {
                // Show error message when location is not available
                Card(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFEBEE).copy(alpha = 0.9f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Error",
                            tint = Color(0xFFE53E3E),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Không thể lấy vị trí",
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(500),
                                color = Color(0xFFE53E3E)
                            )
                        )
                    }
                }
            }
            
            // Floating action button to center on current location (only show when location is available)
            if (currentLocation != null) {
                FloatingActionButton(
                    onClick = {
                        // Center map on current location
                        val latLng = LatLng(currentLocation!!.latitude, currentLocation!!.longitude)
                        googleMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f))
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                    containerColor = Color(0xFF24A85D)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Vị trí hiện tại",
                        tint = Color.White
                    )
                }
            }
        }
    }
} 