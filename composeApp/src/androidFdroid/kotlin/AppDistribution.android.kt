package io.github.vrcmteam.vrcm

// F-Droid 分发的纯开源包：更新完全交由 F-Droid 客户端处理，不在应用内检查、下载或安装更新。

internal fun AndroidAppPlatform.distributionUpdateSource(): AppUpdateSource? = null

internal fun AndroidAppPlatform.distributionUpdateInstaller(): AppUpdateInstaller? = null
