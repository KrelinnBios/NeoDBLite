package com.krelinnbios.neodblite.ui.page

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.krelinnbios.neodblite.data.model.Collection
import com.krelinnbios.neodblite.ui.UiState
import com.krelinnbios.neodblite.ui.component.EmptyBox
import com.krelinnbios.neodblite.ui.component.ErrorBox
import com.krelinnbios.neodblite.ui.component.LoadingBox
import com.krelinnbios.neodblite.ui.i18n.LocalAppStrings
import com.krelinnbios.neodblite.ui.vm.FeaturedCollectionsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeaturedCollectionsPage(
    listVM: FeaturedCollectionsViewModel,
    onBack: () -> Unit,
    onOpenCollection: (Collection) -> Unit,
    onOpenMyCollections: () -> Unit
) {
    val strings = LocalAppStrings.current
    val state by listVM.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                title = {
                    Text(
                        strings.featuredCollections,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.back)
                    }
                },
                actions = {
                    IconButton(onClick = onOpenMyCollections) {
                        Icon(
                            imageVector = Icons.Filled.Person,
                            contentDescription = strings.collections,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val s = state) {
                is UiState.Loading -> LoadingBox()
                is UiState.Error -> ErrorBox(s.message, onRetry = { listVM.load() })
                is UiState.Success -> {
                    if (s.data.isEmpty()) {
                        EmptyBox(strings.noContent)
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(s.data) { c ->
                                CollectionRow(collection = c, showDefaultCover = true, onClick = { onOpenCollection(c) })
                            }
                        }
                    }
                }
            }
        }
    }
}
