package com.nebula.telegram.plugins

data class PluginDescriptor(
    val id: String,
    val name: String,
    val description: String
)

/**
 * Only trusted built-in modules are registered in this first milestone.
 * Do not load arbitrary code from downloaded APKs or remote URLs.
 */
class PluginRegistry private constructor(val plugins: List<PluginDescriptor>) {
    companion object {
        fun builtIns() = PluginRegistry(
            listOf(
                PluginDescriptor("themes", "Theme Studio", "Редактор цветовых схем и оформления"),
                PluginDescriptor("motion", "Motion Lab", "Настройка анимаций и переходов"),
                PluginDescriptor("privacy", "Privacy Center", "Центр настроек приватности"),
                PluginDescriptor("layout", "Layout Designer", "Настройка элементов интерфейса")
            )
        )
    }
}
