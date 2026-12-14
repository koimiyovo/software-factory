package com.kyovo.template.infrastructure.system

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import com.kyovo.template.domain.model.app.AppIdentity
import com.kyovo.template.domain.model.app.AppName
import com.kyovo.template.domain.model.app.AppVersion
import com.kyovo.template.domain.port.secondary.AppIdentitySource

class AndroidAppIdentitySource(private val context: Context) : AppIdentitySource {
    override fun identity(): AppIdentity {
        val packageManager = context.packageManager
        val name = context.applicationInfo.loadLabel(packageManager).toString()
        val version = packageInfo(packageManager).versionName.orEmpty()
        return AppIdentity(AppName(name), AppVersion(version))
    }

    private fun packageInfo(packageManager: PackageManager): PackageInfo {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            packageManager.getPackageInfo(context.packageName, 0)
        }
    }
}
