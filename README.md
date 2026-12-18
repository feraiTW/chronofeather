# ChronoFeather (Перо Времени) — Fabric 1.21.11

Шаблон мода **ChronoFeather** для Minecraft **1.21.11** на загрузчике **Fabric** (Java 21, Official Mojang Mappings).

## Как собрать .jar и запустить
1. Откройте папку проекта в IntelliJ IDEA или VS Code (либо используйте установленный Gradle).
2. Для сборки `.jar` в `build/libs/` выполните:
   ```bash
   gradle build
   ```
   *(Если у вас нет локального Gradle wrapper `gradlew`, установите Gradle и выполните `gradle build`.)*
3. Для запуска тестового клиента из IDE используйте задачу `runClient`.

## Что пока не добавлено
- Текстура `src/main/resources/assets/chronofeather/textures/item/chrono_feather.png` (16x16 PNG). Можно нарисовать свою и положить по указанному пути.
