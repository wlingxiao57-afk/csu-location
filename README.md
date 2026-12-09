# CSU 智慧校园助手

Android Kotlin 项目，目标 Android 8.0 及以上。

## 功能
- 读取设备真实 GPS / 网络定位并显示经纬度、精度。
- 手动输入经纬度并交给地图应用预览（仅地图预览，不注入系统定位）。
- 打开中南大学智慧学工：https://zhxg.csu.edu.cn

## 自动构建 APK
提交到 main 分支后，GitHub Actions 自动运行：
1. 打开仓库的 Actions 页面。
2. 选择 **Build Android APK** 工作流。
3. 如果尚未自动运行，点击 **Run workflow**，选择 main，再点击确认。
4. 等待绿色成功标记后，进入运行详情页的 **Artifacts**。
5. 下载 **csu-location-debug-apk**，解压后安装 app-debug.apk。

如果 Actions 首次使用时要求确认启用，请按 GitHub 页面提示启用 Actions。

本应用只显示设备实际定位，并提供坐标地图预览；不会注入虚假 GPS、代替登录或自动提交健康打卡。请按学校要求使用真实位置。
