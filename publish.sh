#!/usr/bin/env bash
# =====================================================================
# Сборка и ручная публикация DmNBytecodeUtils в Maven Central (OSSRH)
#
# Требования:
#   - Java 17+ (Gradle 8.10 не поддерживает Java 27 — используйте Java 17/21)
#   - GPG-ключ настроен (gpg --full-generate-key)
#   - Учётные данные Sonatype OSSRH (MAVEN_USERNAME / MAVEN_PASSWORD)
#
# Переменные окружения (или укажите в gradle.properties):
#   MAVEN_USERNAME  — логин Sonatype OSSRH
#   MAVEN_PASSWORD  — пароль/токен Sonatype OSSRH
#   GPG_PASSPHRASE  — парольная фраза GPG-ключа (если есть)
#   JAVA_HOME       — путь к JDK 17+
# =====================================================================
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

echo "============================================================"
echo "  DmNBytecodeUtils — ручная публикация в Maven Central"
echo "============================================================"
echo

# Проверка Java
if [[ -z "${JAVA_HOME:-}" ]]; then
    echo "⚠  JAVA_HOME не задан. Пытаюсь найти Java 17/21..."
    if [[ -d /usr/lib/jvm/java-21-temurin ]]; then
        export JAVA_HOME=/usr/lib/jvm/java-21-temurin
    elif [[ -d /usr/lib/jvm/java-17-temurin ]]; then
        export JAVA_HOME=/usr/lib/jvm/java-17-temurin
    elif command -v java &>/dev/null; then
        export JAVA_HOME=$(dirname $(dirname $(readlink -f $(which java))))
    fi
fi

echo "JAVA_HOME=$JAVA_HOME"
"$JAVA_HOME/bin/java" -version 2>&1 | head -1
echo

# Проверка GPG ключа (обязателен для Maven Central)
echo "▶ Проверка GPG-ключа..."
if ! gpg --list-secret-keys --keyid-format LONG &>/dev/null; then
    echo "❌ GPG-ключ не найден! Создайте его перед публикацией:"
    echo "    gpg --full-generate-key"
    echo "    gpg --list-secret-keys --keyid-format LONG"
    echo
    echo "  Затем укажите в gradle.properties (или переменных окружения):"
    echo "    signing.gnupg.keyName=<ID вашего ключа>"
    echo "    signing.gnupg.passphrase=<парольная фраза>"
    echo
    exit 1
fi
echo "✓ GPG-ключ найден."
echo

# Проверка учётных данных
if [[ -z "${MAVEN_USERNAME:-}" || -z "${MAVEN_PASSWORD:-}" ]]; then
    echo "⚠  MAVEN_USERNAME / MAVEN_PASSWORD не заданы как переменные окружения."
    echo "    Они будут взяты из gradle.properties (заполните mavenUsername / mavenPassword)."
    echo
fi

echo "▶ Запуск ./gradlew publishToMavenCentral ..."
echo

JAVA_HOME="$JAVA_HOME" ./gradlew publishToMavenCentral --no-daemon

echo
echo "============================================================"
echo "  Готово! Теперь залогиньтесь на https://central.sonatype.org/"
echo "  и нажмите 'Release' в staging-репозитории, чтобы артефакт"
echo "  попал в Центраьный репозиторий Maven."
echo "============================================================"
