package com.f19.designsystem.components.sheet

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.svg.SvgDecoder
import com.f19.model.response.CountryData
import com.f19.resource.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CountrySheetContent(
    selectedCountry: CountryData,
    countrySearchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    countrySearch: List<CountryData>,
    suggested: List<CountryData>,
    filtered: List<CountryData>,
    onCountrySelected: (CountryData) -> Unit,
    onClose: () -> Unit,
    sheetHeight: Dp,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(sheetHeight)
            .padding(20.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = "Đóng",
            colorFilter = ColorFilter.tint(Color.Black),
            modifier = Modifier
                .size(12.dp)
                .align(Alignment.End)
                .clickable { onClose() }
        )

        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = countrySearchQuery,
            onValueChange = {
                onSearchQueryChanged(it)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            placeholder = {
                Text(
                    stringResource(id = com.f19.l10n.R.string.checkPhoneScreen_countrySearchPlaceholder),
                    color = Color(0xFF8E8E93)
                )
            },
            trailingIcon = {
                if (countrySearchQuery.isNotEmpty()) {
                    IconButton(onClick = {onSearchQueryChanged("")}) {
                        Icon(Icons.Default.Close, contentDescription = "Xóa")
                    }
                }
            },

            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF595959))
            },
            singleLine = true,
            shape = RoundedCornerShape(100.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                cursorColor = Color.Black,
                focusedTextColor = Color.Black,
                focusedBorderColor = Color.Transparent,
                unfocusedBorderColor = Color.Transparent
            )
        )

        Spacer(Modifier.height(24.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            if (countrySearch.isNotEmpty()) {
                itemsIndexed(countrySearch) { index, c ->
                    val isFirst = index == 0
                    val isLast = index == countrySearch.lastIndex
                    val cornerRadius = when {
                        countrySearch.size == 1 -> RoundedCornerShape(20.dp)
                        isFirst -> RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                        isLast -> RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
                        else -> RoundedCornerShape(0.dp)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(cornerRadius)
                            .background(Color.White)
                    ) {
                        CountryOption(
                            imageUrl = c.imageUrl,
                            countryName = "${c.name} (${c.code})",
                            isSelected = c.code == selectedCountry.code,
                            onClick = {
                                onCountrySelected(c)
                            },
                        )
                    }
                }
            } else {
                if (suggested.isNotEmpty()) {
                    item {
                        Text(
                            stringResource(id = com.f19.l10n.R.string.checkPhoneScreen_suggestedCountries),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color(0xFF595959)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item {
                        Spacer(Modifier.height(8.dp))
                    }

                    itemsIndexed(suggested) { index, c ->
                        val isFirst = index == 0
                        val isLast = index == suggested.lastIndex
                        val cornerRadius = when {
                            suggested.size == 1 -> RoundedCornerShape(20.dp)
                            isFirst -> RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                            isLast -> RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
                            else -> RoundedCornerShape(0.dp)
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(cornerRadius)
                                .background(Color.White)
                        ) {
                            CountryOption(
                                imageUrl = c.imageUrl,
                                countryName = "${c.name} (${c.code})",
                                isSelected = c.code == selectedCountry.code,
                                onClick = {
                                    onCountrySelected(c)
                                })
                        }
                    }

                    item {
                        Spacer(Modifier.height(24.dp))
                    }
                }

                item {
                    Text(
                        stringResource(id = com.f19.l10n.R.string.checkPhoneScreen_allCountries),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFF595959)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Spacer(Modifier.height(8.dp))
                }

                itemsIndexed(filtered) { index, c ->
                    val isFirst = index == 0
                    val isLast = index == filtered.lastIndex
                    val cornerRadius = when {
                        filtered.size == 1 -> RoundedCornerShape(20.dp)
                        isFirst -> RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                        isLast -> RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)
                        else -> RoundedCornerShape(0.dp)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(cornerRadius)
                            .background(Color.White)
                    ) {
                        CountryOption(
                            imageUrl = c.imageUrl,
                            countryName = "${c.name} (${c.code})",
                            isSelected = c.code == selectedCountry.code,
                            onClick = {
                                onCountrySelected(c)
                            }
                        )
                    }
                }

                item {
                    Spacer(Modifier.height(48.dp))
                }
            }
        }
    }
}


@Composable
fun CountryOption(
    imageUrl: String,
    countryName: String,
    onClick: () -> Unit,
    isSelected: Boolean,
) {
    val imageLoader = ImageLoader.Builder(LocalContext.current)
        .components {
            add(SvgDecoder.Factory())
        }
        .build()

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(vertical = 16.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(imageUrl)
                    .crossfade(true)
                    .build(),
                imageLoader = imageLoader,
                contentDescription = "Cờ của $countryName",
                modifier = Modifier
                    .size(width = 28.dp, height = 20.dp)
                    .clip(RoundedCornerShape(4.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(12.dp))

            Text(
                text = countryName,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = Color(0xFF131313),
                    textAlign = TextAlign.Start
                ),
                modifier = Modifier.weight(1f)
            )

            if (isSelected) {
                Icon(
                    painter = painterResource(id = R.drawable.check),
                    contentDescription = "Đã chọn",
                    modifier = Modifier.size(20.dp),
                    tint = Color(0xFF24A85D)
                )
            }
        }
    }
}