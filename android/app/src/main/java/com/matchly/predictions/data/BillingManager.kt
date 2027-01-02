package com.matchly.predictions.data

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class BillingManager(context: Context) {

    private val TAG = "BillingManager"
    
    // PRODUCT IDs FROM GOOGLE PLAY CONSOLE
    private val WEEKLY_ID = "matchly_weekly_vip"
    private val MONTHLY_ID = "matchly_monthly_vip"
    private val YEARLY_ID = "matchlyearly"

    // Basketball IDs
    private val BB_WEEKLY_ID = "matchlyweeklybasket"
    private val BB_MONTHLY_ID = "matchlymonthlybasket"
    private val BB_YEARLY_ID = "matchlyyearlybasket"
    
    // CREDIT PACKS (IN-APP PRODUCTS)
    private val CREDIT_200 = "creditsmallpackage"
    private val CREDIT_500 = "creditpack500"
    private val CREDIT_1000 = "credit1000"

    private val billingClient = BillingClient.newBuilder(context)
        .setListener { billingResult, purchases ->
            when (billingResult.responseCode) {
                BillingClient.BillingResponseCode.OK -> {
                    if (purchases != null) {
                        for (purchase in purchases) {
                            handlePurchase(purchase)
                        }
                    }
                }
                BillingClient.BillingResponseCode.USER_CANCELED -> {
                    Log.i(TAG, "Purchase canceled by user")
                }
                BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                    Log.i(TAG, "Item already owned")
                    queryAndRestorePurchases()
                }
                else -> {
                    Log.e(TAG, "OnPurchasesUpdated error: ${billingResult.responseCode} - ${billingResult.debugMessage}")
                }
            }
        }
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .build()

    private val _isVipPurchased = MutableStateFlow(false)
    val isVipPurchased = _isVipPurchased.asStateFlow()

    private val _isVipPurchasedBB = MutableStateFlow(false)
    val isVipPurchasedBB = _isVipPurchasedBB.asStateFlow()

    private val _onCreditsPurchased = MutableStateFlow<Int?>(null)
    val onCreditsPurchased = _onCreditsPurchased.asStateFlow()

    fun resetCreditPurchase() {
        _onCreditsPurchased.value = null
    }

    fun setTestVip(status: Boolean) {
        _isVipPurchased.value = status
    }

    private val _productDetailsList = MutableStateFlow<List<ProductDetails>>(emptyList())
    val productDetailsList = _productDetailsList.asStateFlow()

    init {
        startConnection()
    }

    private fun startConnection() {
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    Log.d(TAG, "Billing Setup Success")
                    queryAndRestorePurchases()
                    queryProductDetails()
                } else {
                    Log.e(TAG, "Billing Setup Failed: ${billingResult.debugMessage}")
                }
            }
            override fun onBillingServiceDisconnected() {
                Log.w(TAG, "Billing Service Disconnected. Reconnecting...")
                startConnection()
            }
        })
    }

    private fun queryProductDetails() {
        val subsList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(WEEKLY_ID)
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(MONTHLY_ID)
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(YEARLY_ID)
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(BB_WEEKLY_ID)
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(BB_MONTHLY_ID)
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(BB_YEARLY_ID)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        )

        val inAppList = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(CREDIT_200)
                .setProductType(BillingClient.ProductType.INAPP)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(CREDIT_500)
                .setProductType(BillingClient.ProductType.INAPP)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(CREDIT_1000)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        )

        val combinedList = subsList + inAppList
        val params = QueryProductDetailsParams.newBuilder().setProductList(combinedList).build()
        
        billingClient.queryProductDetailsAsync(params) { billingResult, result ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val list = result.productDetailsList
                _productDetailsList.value = list
                Log.d(TAG, "Product details loaded: ${list.size} products")
            } else {
                Log.e(TAG, "QueryProductDetails Failed: ${billingResult.debugMessage}")
            }
        }
    }

    fun queryAndRestorePurchases() {
        if (!billingClient.isReady) {
            startConnection()
            return
        }
        
        val types = listOf(BillingClient.ProductType.SUBS, BillingClient.ProductType.INAPP)
        var anyPurchased = false
        var responsesReceived = 0

        for (type in types) {
            val params = QueryPurchasesParams.newBuilder()
                .setProductType(type)
                .build()

            billingClient.queryPurchasesAsync(params) { billingResult, purchases ->
                responsesReceived++
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    purchases.forEach { purchase ->
                        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                            if (purchase.products.contains(BB_WEEKLY_ID) || 
                                purchase.products.contains(BB_MONTHLY_ID) || 
                                purchase.products.contains(BB_YEARLY_ID)) {
                                _isVipPurchasedBB.value = true
                            }
                            if (purchase.products.contains(WEEKLY_ID) || 
                                purchase.products.contains(MONTHLY_ID) || 
                                purchase.products.contains(YEARLY_ID)) {
                                _isVipPurchased.value = true
                                anyPurchased = true
                            }
                        }
                    }
                } else if (billingResult.responseCode == BillingClient.BillingResponseCode.SERVICE_DISCONNECTED) {
                    startConnection()
                }
                
                if (responsesReceived == types.size) {
                    Log.d(TAG, "Restore check complete. FB VIP: ${_isVipPurchased.value}, BB VIP: ${_isVipPurchasedBB.value}")
                }
            }
        }
    }

    fun launchPurchaseFlow(activity: Activity, productId: String) {
        val details = _productDetailsList.value.find { it.productId == productId }
        if (details == null) {
            Log.e(TAG, "LaunchPurchaseFlow: ProductDetails not found for $productId. Retrying query...")
            queryProductDetails()
            android.widget.Toast.makeText(activity, "Google Play Billing connecting... Please try again in 2 seconds.", android.widget.Toast.LENGTH_SHORT).show()
            return
        }
        
        val productDetailsParamsList = listOf(
            BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(details)
                .apply {
                    val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
                    if (offerToken != null) {
                        setOfferToken(offerToken)
                    }
                }
                .build()
        )

        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(productDetailsParamsList)
            .build()

        val billingResult = billingClient.launchBillingFlow(activity, billingFlowParams)
        if (billingResult.responseCode != BillingClient.BillingResponseCode.OK) {
            Log.e(TAG, "LaunchBillingFlow Error: ${billingResult.debugMessage}")
        }
    }

    private fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
            val isCreditPack = purchase.products.any { it == CREDIT_200 || it == CREDIT_500 || it == CREDIT_1000 }
            val isBBVip = purchase.products.any { it == BB_WEEKLY_ID || it == BB_MONTHLY_ID || it == BB_YEARLY_ID }
            
            if (isCreditPack) {
                consumePurchase(purchase)
            } else {
                if (!purchase.isAcknowledged) {
                    val acknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder()
                        .setPurchaseToken(purchase.purchaseToken)
                        .build()
                    billingClient.acknowledgePurchase(acknowledgePurchaseParams) { billingResult ->
                        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                            if (isBBVip) _isVipPurchasedBB.value = true else _isVipPurchased.value = true
                            Log.d(TAG, "VIP Purchase Acknowledged successfully")
                        }
                    }
                } else {
                    if (isBBVip) _isVipPurchasedBB.value = true else _isVipPurchased.value = true
                }
            }
        }
    }

    private fun consumePurchase(purchase: Purchase) {
        val consumeParams = ConsumeParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        
        billingClient.consumeAsync(consumeParams) { billingResult, _ ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val productId = purchase.products.firstOrNull()
                val creditsToAdd = when (productId) {
                    CREDIT_200 -> 200
                    CREDIT_500 -> 500
                    CREDIT_1000 -> 1000
                    else -> 0
                }
                if (creditsToAdd > 0) {
                    _onCreditsPurchased.value = creditsToAdd
                    Log.d(TAG, "Credit pack consumed: $creditsToAdd credits")
                }
            } else {
                Log.e(TAG, "Consume failed: ${billingResult.debugMessage}")
            }
        }
    }
}
