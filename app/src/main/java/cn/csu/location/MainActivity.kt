package cn.csu.location

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.view.ViewGroup
import android.graphics.Color

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var locationManager: LocationManager
    private val requestCode = 42

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        locationManager = getSystemService(LOCATION_SERVICE) as LocationManager

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 42, 36, 30)
            setBackgroundColor(Color.rgb(12, 24, 42))
        }
        fun label(text: String, size: Float = 16f): TextView =
            TextView(this).apply {
                this.text = text
                textSize = size
                setTextColor(Color.WHITE)
                setPadding(0, 12, 0, 12)
            }
        fun button(text: String, action: () -> Unit) =
            Button(this).apply {
                this.text = text
                setOnClickListener { action() }
            }
        root.addView(label("CSU 智慧校园助手", 24f))
        root.addView(label("真实 GPS 定位 · 校园导航 · 智慧学工入口", 14f))
        status = label("定位状态：尚未获取")
        root.addView(status)
        root.addView(button("获取当前真实 GPS 位置") { obtainLocation() })

        root.addView(label("坐标查看（仅用于地图预览，不会修改系统 GPS）"))
        val lat = EditText(this).apply { hint = "纬度"; setSingleLine(true) }
        val lon = EditText(this).apply { hint = "经度"; setSingleLine(true) }
        root.addView(lat, ViewGroup.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT))
        root.addView(lon, ViewGroup.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT))
        root.addView(button("在地图中查看坐标") {
            val a = lat.text.toString().toDoubleOrNull()
            val b = lon.text.toString().toDoubleOrNull()
            if (a == null || b == null || a !in -90.0..90.0 || b !in -180.0..180.0) {
                status.text = "请输入有效的纬度和经度"
            } else {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:$a,$b?q=$a,$b")))
            }
        })
        root.addView(button("打开中南大学智慧学工") {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://zhxg.csu.edu.cn")))
        })
        root.addView(label("说明：本应用只显示设备实际定位，并提供地图坐标预览。不会注入虚假 GPS、代替登录或自动提交健康打卡。", 13f))
        setContentView(root)
    }

    private fun obtainLocation() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION), requestCode)
            return
        }
        try {
            val providers = locationManager.getProviders(true)
            val last = providers.mapNotNull { provider ->
                try { locationManager.getLastKnownLocation(provider) } catch (_: SecurityException) { null }
            }.maxByOrNull { it.time }
            if (last != null) showLocation(last) else status.text = "暂时没有缓存位置，请到室外开启定位后重试"
            val listener = object : LocationListener {
                override fun onLocationChanged(location: Location) { showLocation(location) }
            }
            val provider = when {
                locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
                else -> null
            }
            if (provider == null) status.text = "请在系统设置中开启定位服务"
            else locationManager.requestLocationUpdates(provider, 2000L, 1f, listener, mainLooper)
        } catch (_: SecurityException) {
            status.text = "没有定位权限，请在系统设置中允许定位"
        } catch (e: Exception) {
            status.text = "定位失败：${e.localizedMessage ?: "未知错误"}"
        }
    }

    private fun showLocation(location: Location) {
        status.text = "真实位置：\n纬度：${location.latitude}\n经度：${location.longitude}\n精度：约 ${location.accuracy.toInt()} 米"
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == this.requestCode && grantResults.any { it == PackageManager.PERMISSION_GRANTED }) obtainLocation()
        else status.text = "定位权限未授予"
    }
}
