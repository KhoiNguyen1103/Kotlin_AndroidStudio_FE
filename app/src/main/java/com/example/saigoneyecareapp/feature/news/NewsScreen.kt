package com.example.saigoneyecareapp.feature.news

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import com.example.saigoneyecareapp.domain.model.News
import com.example.saigoneyecareapp.domain.model.NewsCategory

// Colors
private val BrandGreen = Color(0xFF006241)
private val CardBg = Color(0xFFF5F5F5)
private val LightGray = Color(0xFFE0E0E0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsScreen(
    navController: NavController,
    viewModel: NewsViewModel = hiltViewModel()
) {
    val newsList by viewModel.newsList.collectAsState()
    val featuredNews by viewModel.featuredNews.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    var showSearch by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Tin tức",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showSearch = !showSearch }) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BrandGreen,
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            // Search bar
            if (showSearch) {
                SearchBar(
                    query = searchQuery ?: "",
                    onQueryChange = { viewModel.searchNews(it) },
                    onClose = {
                        showSearch = false
                        viewModel.searchNews("")
                    }
                )
            }

            // Loading
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = BrandGreen)
                }
                return@Column
            }

            // Content
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {

                if (featuredNews.isNotEmpty() && searchQuery.isBlank()) {
                    item {
                        Text(
                            text = "Tin nổi bật",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandGreen,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                    item {
                        FeaturedNewsCarousel(
                            featuredNews = featuredNews,
                            onNewsClick = { navController.navigate("newsDetail/${it.id}") }
                        )
                    }
                }

                if (searchQuery.isNullOrBlank()) {
                    item {
                        CategoryList(
                            categories = categories,
                            selectedCategory = selectedCategory,
                            onCategorySelected = { viewModel.selectCategory(it) }
                        )
                    }
                }

                item {
                    Text(
                        text = if (searchQuery.isNullOrBlank()) "Tất cả tin tức" else "Kết quả tìm kiếm",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandGreen,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }

                if (newsList.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Không có tin tức nào", color = Color.Gray)
                        }
                    }
                } else {
                    items(newsList) { news ->
                        NewsItem(
                            news = news,
                            categories = categories,
                            onClick = { navController.navigate("newsDetail/${news.id}") }
                        )
                    }
                }
            }
        }
    }
}

// ---------------- Search Bar ----------------
@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        placeholder = { Text("Tìm kiếm tin tức...") },
        trailingIcon = {
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = null)
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = CardBg,
            unfocusedContainerColor = CardBg
        )
    )
}

// ---------------- Featured News Carousel ----------------
@Composable
private fun FeaturedNewsCarousel(
    featuredNews: List<News>,
    onNewsClick: (News) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(featuredNews) { item ->
            FeaturedNewsCard(
                news = item,
                onClick = { onNewsClick(item) }
            )
        }
    }
}

// ---------------- Featured News Card ----------------
@Composable
private fun FeaturedNewsCard(
    news: News,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.width(300.dp).height(180.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp)
    ) {
        Box {
            SubcomposeAsyncImage(
                model = news.imageUrl,
                loading = {
                    Box(
                        modifier = Modifier.fillMaxSize().background(LightGray)
                    )
                },
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.35f))
                    .padding(14.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                Column {
                    Text(
                        news.title ?: "Không có tiêu đề",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        news.publishedDate ?: "",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

// ---------------- Category List ----------------
@Composable
private fun CategoryList(
    categories: List<NewsCategory>,
    selectedCategory: String?,
    onCategorySelected: (String?) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        item {
            CategoryChip(
                text = "Tất cả",
                isSelected = selectedCategory == null,
                onClick = { onCategorySelected(null) }
            )
        }

        items(categories) { cat ->
            CategoryChip(
                text = cat.name ?: "",
                isSelected = selectedCategory == cat.id,
                onClick = { onCategorySelected(cat.id) }
            )
        }
    }
}

// ---------------- Category Chip ----------------
@Composable
private fun CategoryChip(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = isSelected,
        onClick = onClick,
        label = { Text(text) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = BrandGreen,
            selectedLabelColor = Color.White,
            containerColor = CardBg,
            labelColor = Color.Black
        )
    )
}

// ---------------- News Item ----------------
@Composable
private fun NewsItem(
    news: News,
    categories: List<NewsCategory>,
    onClick: () -> Unit
) {
    val categoryName = categories.find { it.id == news.categoryId }?.name ?: ""

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg)
    ) {
        Row(modifier = Modifier.padding(12.dp)) {

            AsyncImage(
                model = news.imageUrl,
                contentDescription = null,
                modifier = Modifier.size(95.dp).clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {

                Text(
                    news.title ?: "Không có tiêu đề",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    news.shortDescription ?: "",
                    fontSize = 13.sp,
                    color = Color.Gray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(categoryName, color = BrandGreen, fontSize = 12.sp)
                    Text(news.publishedDate ?: "", color = Color.Gray, fontSize = 12.sp)
                }
            }
        }
    }
}
