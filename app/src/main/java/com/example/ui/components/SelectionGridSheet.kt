package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp

data class GridSelectorItem(
    val id: Int,
    val title: String,
    val emoji: String? = null
)

@Composable
fun GridSelectorField(
    title: String,
    value: String,
    selectedId: Int?,
    items: List<GridSelectorItem>,
    columns: Int = 3,
    emoji: String? = null,
    onSelect: (GridSelectorItem) -> Unit,
    onClear: (() -> Unit)? = null,
    headerAction: (@Composable () -> Unit)? = null
) {

    var showSheet by remember {
        mutableStateOf(false)
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            headerAction?.invoke()
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    showSheet = true
                },
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(12.dp),
            border = CardDefaults.outlinedCardBorder()
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement =
                    Arrangement.SpaceBetween,
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    emoji?.let {

                        Text(
                            text = it,
                            fontSize = 20.sp,
                            modifier =
                                Modifier.padding(
                                    end = 8.dp
                                )
                        )
                    }

                    Text(
                        text = value,
                        fontWeight = FontWeight.Medium
                    )
                }

                Icon(
                    imageVector =
                        Icons.Default.KeyboardArrowUp,
                    contentDescription = null
                )
            }
        }
    }

    if (showSheet) {
        GridSelectorSheet(
            title = title,
            items = items,
            selectedId = selectedId,
            columns = columns,

            onSelect = {
                onSelect(it)
                showSheet = false
            },

            onClear =
                if (onClear != null) {
                    {
                        onClear()
                        showSheet = false
                    }
                } else {
                    null
                       },

            onDismiss = {
                showSheet = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GridSelectorSheet(
    title: String,
    items: List<GridSelectorItem>,
    selectedId: Int?,
    columns: Int = 3,
    onSelect: (GridSelectorItem) -> Unit,
    onDismiss: () -> Unit,
    onClear: (() -> Unit)? = null,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                if (onClear != null) {
                    TextButton(
                        onClick = onClear
                    ) {
                        Text("Clear")
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
            ) {

                items(items) { item ->

                    val isSelected =
                        item.id == selectedId

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSelect(item)
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor =
                                if (isSelected)
                                    MaterialTheme.colorScheme.surfaceVariant
                                else
                                    MaterialTheme.colorScheme.surface
                        ),
                        border =
                            if (isSelected)
                                BorderStroke(
                                    2.dp,
                                    MaterialTheme.colorScheme.primary
                                )
                            else
                                BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                )
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    vertical = 14.dp,
                                    horizontal = 8.dp
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {

                            item.emoji?.let {

                                Text(
                                    text = it,
                                    fontSize = 28.sp
                                )

                                Spacer(
                                    modifier = Modifier.height(6.dp)
                                )
                            }

                            Text(
                                text = item.title,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(24.dp)
            )
        }
    }
}