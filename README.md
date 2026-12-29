# PulseVisuals Lite (Fabric 1.21)

Готовый шаблон клиентского мода на визуалы в стиле Pulse Visuals.

## Что внутри
- **HUD**: неоновый Watermark, FPS, координаты.
- **Target Ring**: анимированное кольцо вокруг цели под прицелом.
- **China Hat**: полупрозрачная шляпа в виде конуса (видна от 3-го лица).
- **Jump Circles**: расходящиеся круги при прыжке.
- **Меню настроек**: открывается на `Right Shift`, все переключатели сохраняются в `config/pulsevisuals.json`.

## Как собрать в `.jar`
1. Установи **JDK 21**.
2. Открой папку в IntelliJ IDEA (или выполни в терминале `./gradlew build`, если добавлен Gradle Wrapper).
3. Готовый мод появится в `build/libs/pulsevisuals-lite-1.0.0.jar`.
4. Положи его в папку `.minecraft/mods` вместе с **Fabric API** для 1.21.
