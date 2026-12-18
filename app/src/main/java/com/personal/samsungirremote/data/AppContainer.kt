package com.personal.samsungirremote.data

import android.content.Context
import com.personal.samsungirremote.ir.TvRemoteRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Hand-rolled dependency holder: one repository for IR, one for settings, one for the
 * user's own data, and the catalog loaded once from the asset.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val repository = TvRemoteRepository(appContext)
    val settings = SettingsRepository(appContext, scope)
    val userData = UserDataRepository(appContext, scope)

    private val catalogResult: Result<Catalog> = CatalogRepository(appContext).load()

    val catalog: Catalog? = catalogResult.getOrNull()

    val catalogError: String? = catalogResult.exceptionOrNull()?.let { it.message ?: it.javaClass.simpleName }
}
