package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.firebase.configureAppCheck
import com.example.ui.AtelierTab
import com.example.ui.AtelierViewModel
import com.example.ui.components.AtelierTopBar
import com.example.ui.components.SizeGuideDialog
import com.example.ui.screens.AdvisorScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CollectionScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.AtelierKitTheme
import com.example.ui.theme.LocalAtelierColors

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check before UI, ViewModels, or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            val viewModel: AtelierViewModel = viewModel()
            val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()

            AtelierKitTheme(darkTheme = isDarkTheme) {
                AtelierAppRoot(viewModel = viewModel, isDarkTheme = isDarkTheme)
            }
        }
    }
}

@Composable
private fun AtelierAppRoot(
    viewModel: AtelierViewModel,
    isDarkTheme: Boolean
) {
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val currentDesign by viewModel.currentDesign.collectAsStateWithLifecycle()
    val viewSide by viewModel.viewSide.collectAsStateWithLifecycle()
    val activeSection by viewModel.activeCustomizerSection.collectAsStateWithLifecycle()
    val selectedColorTarget by viewModel.selectedColorTarget.collectAsStateWithLifecycle()
    val isCustomizerExpanded by viewModel.isCustomizerExpanded.collectAsStateWithLifecycle()
    val showSizeGuide by viewModel.showSizeGuide.collectAsStateWithLifecycle()
    val isExporting by viewModel.isExporting.collectAsStateWithLifecycle()
    val savedDesigns by viewModel.savedDesigns.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val checkoutStep by viewModel.checkoutStep.collectAsStateWithLifecycle()
    val checkoutForm by viewModel.checkoutForm.collectAsStateWithLifecycle()
    val aiMode by viewModel.aiMode.collectAsStateWithLifecycle()
    val aiTextState by viewModel.aiTextState.collectAsStateWithLifecycle()
    val aiConceptState by viewModel.aiConceptState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeSnackbar()
        }
    }

    val totalCartCount = remember(cartItems) { cartItems.sumOf { it.quantity } }
    val extended = LocalAtelierColors.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            AtelierTopBar(
                priceUsd = currentDesign.unitPriceUsd,
                cartCount = totalCartCount,
                isDarkTheme = isDarkTheme,
                onToggleTheme = viewModel::toggleTheme,
                onOpenCart = { viewModel.selectTab(AtelierTab.CART) }
            )
        },
        bottomBar = {
            Column {
                HorizontalDivider(thickness = 1.dp, color = extended.hairlineBorder)
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    AtelierTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        val activeIcon = when (tab) {
                            AtelierTab.STUDIO -> Icons.Filled.Checkroom
                            AtelierTab.COLLECTION -> Icons.Filled.GridView
                            AtelierTab.ADVISOR -> Icons.Filled.AutoAwesome
                            AtelierTab.CART -> Icons.Filled.ShoppingBag
                        }
                        val inactiveIcon = when (tab) {
                            AtelierTab.STUDIO -> Icons.Outlined.Checkroom
                            AtelierTab.COLLECTION -> Icons.Outlined.GridView
                            AtelierTab.ADVISOR -> Icons.Outlined.AutoAwesome
                            AtelierTab.CART -> Icons.Outlined.ShoppingBag
                        }

                        NavigationBarItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(tab) },
                            icon = {
                                if (tab == AtelierTab.CART && totalCartCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                contentColor = MaterialTheme.colorScheme.onPrimary
                                            ) {
                                                Text(totalCartCount.toString())
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) activeIcon else inactiveIcon,
                                            contentDescription = tab.labelEs,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = if (selected) activeIcon else inactiveIcon,
                                        contentDescription = tab.labelEs,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            },
                            label = {
                                Text(
                                    text = tab.labelEs,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                indicatorColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = extended.mutedText,
                                unselectedTextColor = extended.mutedText
                            ),
                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                AtelierTab.STUDIO -> StudioScreen(
                    design = currentDesign,
                    viewSide = viewSide,
                    activeSection = activeSection,
                    selectedColorTarget = selectedColorTarget,
                    isCustomizerExpanded = isCustomizerExpanded,
                    isExporting = isExporting,
                    onSelectCategory = viewModel::switchCategory,
                    onToggleSide = viewModel::toggleViewSide,
                    onSelectSection = viewModel::selectCustomizerSection,
                    onToggleExpanded = viewModel::toggleCustomizerExpanded,
                    onUpdatePattern = viewModel::updatePattern,
                    onUpdateCollar = viewModel::updateCollar,
                    onUpdateSleeveTrim = viewModel::updateSleeveTrim,
                    onUpdateSize = viewModel::updateSize,
                    onUpdateCut = viewModel::updateCut,
                    onOpenSizeGuide = { viewModel.setShowSizeGuide(true) },
                    onSelectColorTarget = viewModel::selectColorTarget,
                    onApplyPalette = viewModel::applyCuratedPalette,
                    onApplySwatch = viewModel::applySwatchToTarget,
                    onSelectCrest = viewModel::selectCrest,
                    onUploadCustomLogo = viewModel::setCustomLogoUri,
                    onUpdateLogoPlacement = viewModel::updateLogoPlacement,
                    onUpdateLogoScale = viewModel::updateLogoScale,
                    onUpdateSponsorStyle = viewModel::updateSponsorStyle,
                    onUpdateSponsorText = viewModel::updateSponsorText,
                    onUpdatePlayerName = viewModel::updatePlayerName,
                    onUpdatePlayerNumber = viewModel::updatePlayerNumber,
                    onUpdateDorsalFont = viewModel::updateDorsalFont,
                    onUpdateSleevePatch = viewModel::updateSleevePatch,
                    onSaveDesign = viewModel::saveCurrentDesign,
                    onSavePngGallery = { viewModel.exportAndShareJersey(saveOnlyToGallery = true) },
                    onSharePng = { viewModel.exportAndShareJersey(saveOnlyToGallery = false) },
                    onOpenAiAdvisor = { viewModel.selectTab(AtelierTab.ADVISOR) },
                    onAddToCart = viewModel::addCurrentDesignToCart
                )

                AtelierTab.COLLECTION -> CollectionScreen(
                    designs = savedDesigns,
                    onLoadDesign = viewModel::loadDesignIntoStudio,
                    onDeleteDesign = viewModel::deleteSavedDesign,
                    onBackToStudio = { viewModel.selectTab(AtelierTab.STUDIO) }
                )

                AtelierTab.ADVISOR -> AdvisorScreen(
                    currentDesign = currentDesign,
                    aiMode = aiMode,
                    aiTextState = aiTextState,
                    aiConceptState = aiConceptState,
                    onSelectMode = viewModel::selectAiMode,
                    onRunGroundedSearch = viewModel::runGroundedTrendSearch,
                    onRunDeepCritique = viewModel::runDeepDesignCritique,
                    onGenerateConcept = viewModel::generateAiConcept,
                    onApplyConcept = viewModel::applyConceptToStudio,
                    onBackToStudio = { viewModel.selectTab(AtelierTab.STUDIO) }
                )

                AtelierTab.CART -> CartScreen(
                    cartItems = cartItems,
                    checkoutStep = checkoutStep,
                    checkoutForm = checkoutForm,
                    onUpdateQuantity = viewModel::updateCartItemQuantity,
                    onRemoveItem = viewModel::removeCartItem,
                    onSetCheckoutStep = viewModel::setCheckoutStep,
                    onUpdateCheckoutForm = viewModel::updateCheckoutForm,
                    onConfirmSimulatedOrder = viewModel::confirmSimulatedOrder,
                    onFinishAndReturnToStudio = viewModel::resetCheckoutToBag,
                    onExploreCollection = { viewModel.selectTab(AtelierTab.COLLECTION) }
                )
            }
        }
    }

    if (showSizeGuide) {
        SizeGuideDialog(onDismiss = { viewModel.setShowSizeGuide(false) })
    }
}
