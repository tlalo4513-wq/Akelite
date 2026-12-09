package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CartItem
import com.example.data.model.JerseyViewSide
import com.example.ui.CheckoutFormState
import com.example.ui.CheckoutStep
import com.example.ui.components.AtelierPrimaryButton
import com.example.ui.components.JerseyVectorCanvas
import com.example.ui.theme.LocalAtelierColors

@Composable
fun CartScreen(
    cartItems: List<CartItem>,
    checkoutStep: CheckoutStep,
    checkoutForm: CheckoutFormState,
    onUpdateQuantity: (String, Int) -> Unit,
    onRemoveItem: (String) -> Unit,
    onSetCheckoutStep: (CheckoutStep) -> Unit,
    onUpdateCheckoutForm: ((CheckoutFormState) -> CheckoutFormState) -> Unit,
    onConfirmSimulatedOrder: () -> Unit,
    onFinishAndReturnToStudio: () -> Unit,
    onExploreCollection: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        when (checkoutStep) {
            CheckoutStep.BAG -> onFinishAndReturnToStudio()
            CheckoutStep.SHIPPING -> onSetCheckoutStep(CheckoutStep.BAG)
            CheckoutStep.REVIEW -> onSetCheckoutStep(CheckoutStep.SHIPPING)
            CheckoutStep.CONFIRMED -> onFinishAndReturnToStudio()
        }
    }

    val extended = LocalAtelierColors.current
    val subtotalUsd = cartItems.sumOf { it.lineTotalUsd }
    val totalUnits = cartItems.sumOf { it.quantity }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
        ) {
            when (checkoutStep) {
                CheckoutStep.BAG -> {
                    if (cartItems.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(28.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ShoppingBag,
                                contentDescription = null,
                                tint = extended.mutedText,
                                modifier = Modifier.size(44.dp)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "TU BOLSA ESTÁ VACÍA",
                                style = MaterialTheme.typography.titleLarge.copy(letterSpacing = 1.2.sp),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Personaliza un jersey en el Estudio o selecciona una pieza base de la Colección.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = extended.mutedText
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = onExploreCollection,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, extended.hairlineBorder),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("VER COLECCIÓN", color = MaterialTheme.colorScheme.onBackground)
                                }
                                AtelierPrimaryButton(
                                    text = "IR AL ESTUDIO",
                                    onClick = onFinishAndReturnToStudio
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Text(
                                    text = "BOLSA DE COMPRA ($totalUnits)",
                                    style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 0.8.sp),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }

                            items(cartItems, key = { it.id }) { item ->
                                CartItemCard(
                                    item = item,
                                    onDecrease = { onUpdateQuantity(item.id, item.quantity - 1) },
                                    onIncrease = { onUpdateQuantity(item.id, item.quantity + 1) },
                                    onRemove = { onRemoveItem(item.id) }
                                )
                            }
                        }

                        HorizontalDivider(color = extended.hairlineBorder)
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Envío asegurado Atelier", style = MaterialTheme.typography.bodySmall, color = extended.mutedText)
                                    Text("CORTESÍA", style = MaterialTheme.typography.labelMedium, color = extended.success)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Subtotal estimado", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                    Text("$$subtotalUsd USD", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                                }
                                AtelierPrimaryButton(
                                    text = "CONTINUAR AL ENVÍO (PASO 1/2)",
                                    onClick = { onSetCheckoutStep(CheckoutStep.SHIPPING) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("checkout_step1_button")
                                )
                            }
                        }
                    }
                }

                CheckoutStep.SHIPPING -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CheckoutHeader(
                            stepLabel = "PASO 1 DE 2 · ENVÍO",
                            title = "Datos de Entrega",
                            onBack = { onSetCheckoutStep(CheckoutStep.BAG) }
                        )

                        OutlinedTextField(
                            value = checkoutForm.fullName,
                            onValueChange = { value -> onUpdateCheckoutForm { it.copy(fullName = value) } },
                            label = { Text("Nombre completo") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = extended.hairlineBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_name_input")
                        )

                        OutlinedTextField(
                            value = checkoutForm.email,
                            onValueChange = { value -> onUpdateCheckoutForm { it.copy(email = value) } },
                            label = { Text("Correo electrónico") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = extended.hairlineBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = checkoutForm.cityAndAddress,
                            onValueChange = { value -> onUpdateCheckoutForm { it.copy(cityAndAddress = value) } },
                            label = { Text("Dirección y ciudad") },
                            maxLines = 2,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = extended.hairlineBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = checkoutForm.atelierNotes,
                            onValueChange = { value -> onUpdateCheckoutForm { it.copy(atelierNotes = value) } },
                            label = { Text("Notas de sastrería o empaque (opcional)") },
                            maxLines = 2,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = extended.hairlineBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.weight(1f))

                        val canProceed = checkoutForm.fullName.isNotBlank() && checkoutForm.cityAndAddress.isNotBlank()
                        AtelierPrimaryButton(
                            text = "REVISAR PEDIDO (PASO 2/2)",
                            onClick = { onSetCheckoutStep(CheckoutStep.REVIEW) },
                            enabled = canProceed,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_step2_button")
                        )
                    }
                }

                CheckoutStep.REVIEW -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CheckoutHeader(
                            stepLabel = "PASO 2 DE 2 · CONFIRMACIÓN",
                            title = "Resumen Técnico",
                            onBack = { onSetCheckoutStep(CheckoutStep.SHIPPING) }
                        )

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extended.hairlineBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("DESTINATARIO", style = MaterialTheme.typography.labelSmall, color = extended.mutedText)
                                Text(checkoutForm.fullName, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                Text(checkoutForm.cityAndAddress, style = MaterialTheme.typography.bodySmall, color = extended.mutedText)
                                if (checkoutForm.email.isNotBlank()) {
                                    Text(checkoutForm.email, style = MaterialTheme.typography.bodySmall, color = extended.mutedText)
                                }
                                HorizontalDivider(color = extended.hairlineBorder, modifier = Modifier.padding(vertical = 4.dp))
                                Text("CONFECCIÓN BESPOKE", style = MaterialTheme.typography.labelSmall, color = extended.mutedText)
                                Text(
                                    text = "Producción bajo demanda · Entrega estimada en 5–7 días hábiles en estuche rígido Atelier.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extended.hairlineBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                cartItems.forEach { item ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${item.quantity}x ${item.design.title} (${item.design.size.label})",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "$${item.lineTotalUsd} USD",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                HorizontalDivider(color = extended.hairlineBorder)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("TOTAL SIMULADO", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                    Text("$$subtotalUsd USD", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        AtelierPrimaryButton(
                            text = "CONFIRMAR PEDIDO",
                            onClick = onConfirmSimulatedOrder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("confirm_order_button")
                        )
                    }
                }

                CheckoutStep.CONFIRMED -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(28.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, extended.hairlineBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = extended.success,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "ORDEN REGISTRADA",
                            style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 1.2.sp),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Referencia ${checkoutForm.orderReference}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Simulación completada. Tu especificación técnica ha sido preparada para sastrería Atelier Kit.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = extended.mutedText
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        AtelierPrimaryButton(
                            text = "VOLVER AL ESTUDIO",
                            onClick = onFinishAndReturnToStudio,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CheckoutHeader(
    stepLabel: String,
    title: String,
    onBack: () -> Unit
) {
    val extended = LocalAtelierColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.minimumInteractiveComponentSize()
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Volver al paso anterior",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }
        Column {
            Text(
                text = stepLabel,
                style = MaterialTheme.typography.labelSmall,
                color = extended.mutedText
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
private fun CartItemCard(
    item: CartItem,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onRemove: () -> Unit
) {
    val extended = LocalAtelierColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extended.hairlineBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 78.dp, height = 92.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, extended.hairlineBorder, RoundedCornerShape(10.dp))
                        .padding(4.dp)
                ) {
                    JerseyVectorCanvas(
                        design = item.design,
                        side = JerseyViewSide.FRONT,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.design.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = onRemove,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Quitar de la bolsa",
                                tint = extended.mutedText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Text(
                        text = item.design.technicalSummary(),
                        style = MaterialTheme.typography.bodySmall,
                        color = extended.mutedText,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            HorizontalDivider(color = extended.hairlineBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        onClick = onDecrease,
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, extended.hairlineBorder),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Remove,
                                contentDescription = "Disminuir cantidad",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = item.quantity.toString(),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    Surface(
                        onClick = onIncrease,
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, extended.hairlineBorder),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = "Aumentar cantidad",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Text(
                    text = "$${item.lineTotalUsd} USD",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
