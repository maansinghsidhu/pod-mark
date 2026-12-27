package com.northfield.podmark.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.podmark.domain.AppTier
import com.northfield.podmark.domain.ProPlanType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class BillingUiState(
    val isConnected: Boolean = false,
    val hasActiveSubscription: Boolean = false,
    val hasLifetimeUnlock: Boolean = false,
    val isProPreviewEnabled: Boolean = false,
    val pendingProductIds: Set<String> = emptySet(),
    val monthlyPrice: String = "$4.99/mo",
    val yearlyPrice: String = "$29.99/yr",
    val lifetimePrice: String = "$54.99",
    val statusMessage: String? = null,
) {
    val effectiveTier: AppTier
        get() = if (hasActiveSubscription || hasLifetimeUnlock || isProPreviewEnabled) {
            AppTier.PRO
        } else {
            AppTier.FREE
        }
}

class BillingEntitlementManager(
    context: Context,
) : PurchasesUpdatedListener {

    private val appContext = context.applicationContext
    private val _state = MutableStateFlow(BillingUiState())
    val state: StateFlow<BillingUiState> = _state.asStateFlow()

    private val productDetailsById = mutableMapOf<String, ProductDetails>()

    private val billingClient: BillingClient by lazy {
        BillingClient.newBuilder(appContext)
            .setListener(this)
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .build(),
            )
            .build()
    }

    fun startAndRefresh() {
        if (billingClient.isReady) {
            queryProductsAndPurchases()
            return
        }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(billingResult: BillingResult) {
                        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            _state.update { it.copy(isConnected = true) }
                            queryProductsAndPurchases()
                        } else {
                            _state.update {
                                it.copy(
                                    isConnected = false,
                                    statusMessage = billingResult.debugMessage.ifBlank { null },
                                )
                            }
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        _state.update { it.copy(isConnected = false) }
                    }
                },
            )
        }
    }

    fun refreshOnResume() {
        if (billingClient.isReady) {
            queryActivePurchases()
        } else {
            startAndRefresh()
        }
    }

    fun restorePurchases() {
        if (billingClient.isReady) {
            queryActivePurchases()
        } else {
            startAndRefresh()
        }
    }

    fun setProPreviewEnabled(enabled: Boolean) {
        _state.update { it.copy(isProPreviewEnabled = enabled) }
    }

    fun clearStatusMessage() {
        _state.update { it.copy(statusMessage = null) }
    }

    fun launchPurchase(
        activity: Activity,
        planType: ProPlanType,
    ): Boolean {
        if (!billingClient.isReady) {
            startAndRefresh()
            _state.update {
                it.copy(statusMessage = "Google Play Billing unavailable offline. Use Preview Pro to test.")
            }
            return false
        }
        val details = productDetailsById[planType.productId]
        if (details == null) {
            queryProductsAndPurchases()
            _state.update {
                it.copy(statusMessage = "Loading Play Store offer details. Please try again.")
            }
            return false
        }

        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)

        if (planType != ProPlanType.LIFETIME) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                _state.update { it.copy(statusMessage = "No active subscription offer found.") }
                return false
            }
            productParamsBuilder.setOfferToken(offerToken)
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()

        val result = billingClient.launchBillingFlow(activity, flowParams)
        return result.responseCode == BillingClient.BillingResponseCode.OK
    }

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?,
    ) {
        when (billingResult.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases != null) {
                    processNewPurchases(purchases)
                }
                queryActivePurchases()
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = "Purchase canceled.") }
            }
            else -> {
                _state.update {
                    it.copy(statusMessage = billingResult.debugMessage.ifBlank { "Billing update error." })
                }
            }
        }
    }

    private fun queryProductsAndPurchases() {
        querySubscriptionProducts()
        queryInAppProducts()
        queryActivePurchases()
    }

    private fun querySubscriptionProducts() {
        val subs = listOf(ProPlanType.MONTHLY.productId, ProPlanType.YEARLY.productId).map { id ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(id)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder().setProductList(subs).build()
        billingClient.queryProductDetailsAsync(params) { result, queryResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                queryResult.productDetailsList.forEach { details ->
                    productDetailsById[details.productId] = details
                    val price = details.subscriptionOfferDetails
                        ?.firstOrNull()
                        ?.pricingPhases
                        ?.pricingPhaseList
                        ?.firstOrNull()
                        ?.formattedPrice
                    if (!price.isNullOrBlank()) {
                        when (details.productId) {
                            ProPlanType.MONTHLY.productId -> _state.update { it.copy(monthlyPrice = "$price/mo") }
                            ProPlanType.YEARLY.productId -> _state.update { it.copy(yearlyPrice = "$price/yr") }
                        }
                    }
                }
            }
        }
    }

    private fun queryInAppProducts() {
        val inApps = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(ProPlanType.LIFETIME.productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build(),
        )
        val params = QueryProductDetailsParams.newBuilder().setProductList(inApps).build()
        billingClient.queryProductDetailsAsync(params) { result, queryResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                queryResult.productDetailsList.forEach { details ->
                    productDetailsById[details.productId] = details
                    val price = details.oneTimePurchaseOfferDetails?.formattedPrice
                    if (!price.isNullOrBlank()) {
                        _state.update { it.copy(lifetimePrice = price) }
                    }
                }
            }
        }
    }

    private fun queryActivePurchases() {
        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        billingClient.queryPurchasesAsync(subsParams) { subsResult, subsPurchases ->
            val inAppParams = QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
            billingClient.queryPurchasesAsync(inAppParams) { inAppResult, inAppPurchases ->
                val validSubs = if (subsResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    subsPurchases
                } else {
                    emptyList()
                }
                val validInApp = if (inAppResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    inAppPurchases
                } else {
                    emptyList()
                }
                processNewPurchases(validSubs + validInApp)
                applyPurchaseSnapshots(
                    subs = validSubs.map { PurchaseRecord(it.products, it.purchaseState) },
                    inApps = validInApp.map { PurchaseRecord(it.products, it.purchaseState) },
                )
            }
        }
    }

    private fun processNewPurchases(purchases: List<Purchase>) {
        purchases.filter {
            it.purchaseState == Purchase.PurchaseState.PURCHASED && !it.isAcknowledged
        }.forEach { purchase ->
            val ack = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
            billingClient.acknowledgePurchase(ack) {}
        }
    }

    internal data class PurchaseRecord(
        val productIds: List<String>,
        val purchaseState: Int,
    )

    internal fun applyPurchaseSnapshots(
        subs: List<PurchaseRecord>,
        inApps: List<PurchaseRecord>,
    ) {
        val activeSub = subs.any { rec ->
            rec.purchaseState == Purchase.PurchaseState.PURCHASED &&
                rec.productIds.any {
                    it == ProPlanType.MONTHLY.productId || it == ProPlanType.YEARLY.productId
                }
        }
        val activeLifetime = inApps.any { rec ->
            rec.purchaseState == Purchase.PurchaseState.PURCHASED &&
                rec.productIds.contains(ProPlanType.LIFETIME.productId)
        }
        val pendingIds = (subs + inApps)
            .filter { it.purchaseState == Purchase.PurchaseState.PENDING }
            .flatMap { it.productIds }
            .toSet()

        _state.update {
            it.copy(
                hasActiveSubscription = activeSub,
                hasLifetimeUnlock = activeLifetime,
                pendingProductIds = pendingIds,
                statusMessage = if (pendingIds.isNotEmpty()) {
                    "Pending purchase awaiting Google Play confirmation."
                } else {
                    it.statusMessage
                },
            )
        }
    }
}
