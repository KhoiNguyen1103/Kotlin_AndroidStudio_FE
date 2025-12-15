package com.example.saigoneyecareapp.feature.home

import android.app.Activity
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.saigoneyecareapp.R
import com.example.saigoneyecare.feature.home.HomeViewModel
import com.example.saigoneyecareapp.data.repositoryImpl.LanguageRepositoryImpl
import com.example.saigoneyecareapp.domain.model.News
import com.example.saigoneyecareapp.domain.model.Service
import com.example.saigoneyecareapp.feature.news.NewsViewModel
import com.example.saigoneyecareapp.feature.profile.ProfileViewModel
import com.example.saigoneyecareapp.feature.services.ServiceTranslations


@Composable
fun HomeScreen(
    navController: NavController,
    homeViewModel: HomeViewModel = hiltViewModel(),
    newsViewModel: NewsViewModel = hiltViewModel(), // <-- thêm
    profileViewModel: ProfileViewModel = hiltViewModel() // thêm đây
) {
    val context = LocalContext.current
    val languageRepo = LanguageRepositoryImpl()

    var notifyExpanded by remember { mutableStateOf(false) }

    // Danh sách thông báo giả lập
    val notifications = listOf(
        "KhoiNX3"
    )

    // Trạng thái menu
    var menuExpanded by remember { mutableStateOf(false) }
    var languageMenuExpanded by remember { mutableStateOf(false) }

    //Lấy dữ liệu tin tức
    val newsList by newsViewModel.newsList.collectAsState()
    val featuredNews by newsViewModel.featuredNews.collectAsState()
    val isLoading by newsViewModel.isLoading.collectAsState()

    fun changeLanguage(langCode: String, onComplete: () -> Unit) {
        languageRepo.setLanguage(context, langCode)
        onComplete() // recreate Activity sẽ áp dụng locale mới
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // --- HEADER ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logobv),
                    contentDescription = "Logo",
                    modifier = Modifier.size(48.dp)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Language switch
                    Box {
                        OutlinedButton(
                            onClick = { languageMenuExpanded = true },
                            border = BorderStroke(1.dp, Color(0xFF006241)),
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = Color.Transparent,
                                contentColor = Color(0xFF006241)
                            )
                        ) {
                            Icon(
                                painter = painterResource(
                                    id = if (languageRepo.getLanguage(context) == "vi")
                                        R.drawable.ic_vietnam else R.drawable.ic_uk
                                ),
                                contentDescription = "Language",
                                modifier = Modifier.size(16.dp),
                                tint = Color.Unspecified
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                if (languageRepo.getLanguage(context) == "vi") "VN" else "EN",
                                fontSize = 14.sp
                            )
                        }

                        DropdownMenu(
                            expanded = languageMenuExpanded,
                            onDismissRequest = { languageMenuExpanded = false },
                            modifier = Modifier.background(Color.White)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Tiếng Việt") },
                                onClick = {
                                    changeLanguage("vi") {
                                        (context as? Activity)?.recreate()
                                    }
                                    languageMenuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("English") },
                                onClick = {
                                    changeLanguage("en") {
                                        (context as? Activity)?.recreate()
                                    }
                                    languageMenuExpanded = false
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))
                    // Notification Bell
                    Box {
                        IconButton(onClick = { notifyExpanded = !notifyExpanded }) {
                            BadgedBox(
                                badge = {
                                    if (notifications.isNotEmpty()) {
                                        Badge(
                                            containerColor = Color.Red,
                                            contentColor = Color.White
                                        ) { Text("${notifications.size}") }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = "Notifications",
                                    tint = Color(0xFF006241),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = notifyExpanded,
                            onDismissRequest = { notifyExpanded = false }
                        ) {
                            if (notifications.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("Không có thông báo") },
                                    onClick = {}
                                )
                            } else {
                                notifications.forEach { msg ->
                                    DropdownMenuItem(
                                        text = { Text(msg) },
                                        onClick = { notifyExpanded = false }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))
                    // Menu button
                    Box {
                        IconButton(onClick = { menuExpanded = !menuExpanded }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = Color(0xFF006241))
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            modifier = Modifier.background(Color.White)
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(id = R.string.profile)) },
                                onClick = {
                                    menuExpanded = false
                                    // Chỉ navigate sang ProfileScreen nếu user đã login, ngược lại chuyển sang LoginScreen
                                    if (profileViewModel.currentUser.value != null) {
                                        navController.navigate("profile")
                                    } else {
                                        navController.navigate("login")
                                    }
                                }
                            )

                            DropdownMenuItem(
                                text = { Text(stringResource(id = R.string.logout)) },
                                onClick = {
                                    profileViewModel.logout()  // xóa user khi logout
                                    navController.navigate("login") {
                                        popUpTo("home") { inclusive = true } // tránh back
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // --- BANNER, SERVICE, FACILITY ---
            BannerSection(homeViewModel)
            ServiceSection(homeViewModel, navController)
            FacilitySection(homeViewModel)

            //PHẦN TIN TỨC BÊN DƯỚI
            NewsSection(
                featuredNews = featuredNews,
                newsList = newsList,
                navController = navController
            )

            Spacer(modifier = Modifier.height(100.dp))
        }

        // --- NÚT ĐẶT LỊCH NHANH NỔI ---
        Button(
            onClick = { navController.navigate("booking") },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006241)),
            shape = RoundedCornerShape(50)
        ) {
            Icon(Icons.Default.DateRange, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(stringResource(id = R.string.quick_booking), color = Color.White, fontSize = 16.sp)
        }
    }
}


// --- Các phần Banner, Service, Facility giữ nguyên ---
@Composable
fun BannerSection(viewModel: HomeViewModel) {
    val currentIndex by viewModel.currentBannerIndex.collectAsState()
    val banners = viewModel.bannerImages

    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .aspectRatio(16 / 9f)
    ) {
        AsyncImage(
            model = banners.getOrNull(currentIndex),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        banners.forEachIndexed { index, _ ->
            Box(
                modifier = Modifier
                    .padding(4.dp)
                    .size(if (index == currentIndex) 10.dp else 7.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (index == currentIndex) Color(0xFF006241)
                        else Color.LightGray
                    )
            )
        }
    }
}


@Composable
fun ServiceSection(viewModel: HomeViewModel, navController: NavController) {
    val services by viewModel.services.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(id = R.string.featured_services),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF006241),
            )
            TextButton(onClick = { navController.navigate("services") }) {
                Text(
                    text = stringResource(id = R.string.see_all),
                    color = Color(0xFF006241)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(services) { service ->
                ServiceCard(service) {
                    navController.navigate("serviceDetail/${service.id}")
                }
            }
        }
    }
}

@Composable
fun ServiceCard(
    service: Service,       // trước là ServiceItem
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val lang = LanguageRepositoryImpl().getLanguage(context)

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .width(130.dp)
            .height(180.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .padding(10.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            AsyncImage(
                model = service.imageUrl,
                contentDescription = service.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(105.dp)
                    .clip(RoundedCornerShape(14.dp))
            )

            Text(
                text = ServiceTranslations.translate(service.name, lang),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF006241),
                maxLines = 2,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}


@Composable
fun FacilitySection(viewModel: HomeViewModel) {
    Text(
        text = stringResource(id = R.string.facility_images),
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF006241),
        modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 8.dp)
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 500.dp)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        userScrollEnabled = false
    ) {
        items(viewModel.facilityImages) { imageUrl ->
            FacilityImage(imageUrl)
        }
    }
}

@Composable
fun FacilityImage(imageUrl: String) {
    AsyncImage(
        model = imageUrl,
        contentDescription = "Cơ sở",
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp))
    )
}
//News
@Composable
fun NewsSection(
    featuredNews: List<News>,
    newsList: List<News>,
    navController: NavController
) {
    Column(modifier = Modifier.padding(16.dp)) {

        Text(
            text = "Tin tức mới nhất",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF006241),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // --- Tin nổi bật ---
        if (featuredNews.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(featuredNews) { news ->
                    FeaturedNewsCard(
                        news = news,
                        onClick = { navController.navigate("newsDetail/${news.id}") }
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // --- Danh sách tin mới ---
        newsList.take(5).forEach { news ->
            NewsItem(
                news = news,
                onClick = { navController.navigate("newsDetail/${news.id}") }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(onClick = { navController.navigate("news") }) {
            Text("Xem tất cả", color = Color(0xFF006241))
        }
    }
}
@Composable
fun FeaturedNewsCard(news: News, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .width(260.dp)
            .height(160.dp),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Box {
            AsyncImage(
                model = news.imageUrl,
                contentDescription = news.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))
                        )
                    )
            )

            Text(
                text = news.title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            )
        }
    }
}
@Composable
fun NewsItem(news: News, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .clickable { onClick() }
    ) {
        AsyncImage(
            model = news.imageUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(90.dp)
                .clip(RoundedCornerShape(10.dp))
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .align(Alignment.CenterVertically)
        ) {
            Text(
                text = news.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF006241),
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = news.publishedDate,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}



