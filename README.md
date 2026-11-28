# gucalculator

Современный Android-калькулятор на Kotlin + Jetpack Compose.

## Архитектура

- **MVVM** — `CalculatorViewModel` хранит состояние и обрабатывает действия UI.
- **Unidirectional Data Flow** — UI отправляет `CalculatorAction`, ViewModel обновляет `CalculatorUiState`.
- **Repository/Engine boundary** — вычисления вынесены в `CalculatorEngine`, чтобы UI не зависел от деталей вычислений.
- **Jetpack Compose + Material 3** — интерфейс полностью декларативный.
- **GitHub Actions** — debug APK собирается автоматически при push и pull request.

## Возможности

- базовые арифметические операции;
- скобки, проценты, смена знака;
- `sin`, `cos`, `tan`, `log`, `ln`;
- `√`, `∛`, факториал, `π`, `e`;
- переключение DEG/RAD;
- история вычислений;
- очистка истории;
- чёрно-синий neon UI;
- адаптивная раскладка.

## Сборка

Требования: Android Studio Ladybug или новее, JDK 17, Android SDK 35.

Откройте проект в Android Studio и запустите конфигурацию `app`.

Для GitHub Actions используется workflow:
`.github/workflows/android.yml`.

После успешной сборки APK доступен в artifacts как `gucalculator-debug-apk`.

## GitHub

```bash
git init
git add .
git commit -m "Initial gucalculator app"
git branch -M main
git remote add origin https://github.com/<YOUR_USER>/gucalculator.git
git push -u origin main
```
