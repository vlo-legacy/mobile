package com.f19.chat.message.view.widget

import android.content.Intent
import android.location.Geocoder
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import fzPoppins
import java.util.Locale

@Composable
fun LocationPreview(
    latitude: Double,
    longitude: Double,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var mapView by remember { mutableStateOf<MapView?>(null) }
    var googleMap by remember { mutableStateOf<GoogleMap?>(null) }
    var address by remember { mutableStateOf<String?>(null) }
    
    DisposableEffect(Unit) {
        mapView = MapView(context).apply {
            onCreate(null)
            getMapAsync { map ->
                googleMap = map
                map.uiSettings.isZoomControlsEnabled = false
                map.uiSettings.isMyLocationButtonEnabled = false
                map.uiSettings.isMapToolbarEnabled = false
                map.uiSettings.isCompassEnabled = false
                
                // Add marker at the location
                val latLng = LatLng(latitude, longitude)
                map.addMarker(
                    MarkerOptions()
                        .position(latLng)
                        .title("Vị trí")
                )
                
                // Move camera to location
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15f))
                
                // Get address from coordinates
                try {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    val addresses = geocoder.getFromLocation(latitude, longitude, 1)
                    if (!addresses.isNullOrEmpty()) {
                        val addressObj = addresses[0]
                        val addressText = buildString {
                            if (addressObj.thoroughfare != null) append(addressObj.thoroughfare)
                            if (addressObj.subThoroughfare != null) append(", ${addressObj.subThoroughfare}")
                            if (addressObj.locality != null) append(", ${addressObj.locality}")
                            if (addressObj.adminArea != null) append(", ${addressObj.adminArea}")
                        }
                        address = addressText
                    } else {
                        address = "Không thể lấy địa chỉ"
                    }
                } catch (e: Exception) {
                    address = "Không thể lấy địa chỉ"
                    android.util.Log.e("LocationPreview", "Error getting address: ${e.message}")
                }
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
    
    Box(
        modifier = modifier
            .width(260.dp)
            .height(180.dp)
            .clickable {
                // Open Google Maps when clicked
                val gmmIntentUri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude")
                val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                mapIntent.setPackage("com.google.android.apps.maps")
                if (mapIntent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(mapIntent)
                } else {
                    // Fallback to browser
                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps?q=$latitude,$longitude"))
                    context.startActivity(browserIntent)
                }
            }
    ) {
        Column {
            // Map preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                mapView?.let { map ->
                    AndroidView(
                        factory = { map },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                

            }
            
            // Location text
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(16.dp)
                        )
                Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                            text = address ?: "Đang lấy địa chỉ...",
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontFamily = fzPoppins,
                                fontWeight = FontWeight(500),
                                color = Color.Black
                            ),
                            maxLines = 2,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                        )
            }
        }
    }
} 