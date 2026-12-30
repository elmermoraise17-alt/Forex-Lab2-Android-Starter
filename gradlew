#!/bin/sh

# Gradle Wrapper script
APP_HOME=$(cd "$(dirname "$0")" && pwd)
APP_NAME="Gradle"
APP_BASE_NAME=$(basename "$0")

# Configurações do wrapper
GRADLE_USER_HOME="${GRADLE_USER_HOME:-$HOME/.gradle}"
DISTRIBUTION_URL="https://services.gradle.org/distributions/gradle-8.9-bin.zip"
DISTRIBUTION_SHA256=""

# Diretório de download do wrapper
WRAPPER_DIST_PATH="$GRADLE_USER_HOME/wrapper/dists"
WRAPPER_JAR_PATH="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"

# Determina o comando Java
if [ -n "$JAVA_HOME" ]; then
    JAVACMD="$JAVA_HOME/bin/java"
else
    JAVACMD="java"
fi

if [ ! -x "$JAVACMD" ]; then
    echo "ERRO: JAVA_HOME não está definido ou o java não foi encontrado em $JAVACMD" >&2
    exit 1
fi

# Baixa a distribuição do Gradle se necessário
download_distribution() {
    local dist_zip="$WRAPPER_DIST_PATH/gradle-8.9-bin.zip"
    local dist_dir="$WRAPPER_DIST_PATH/gradle-8.9"
    
    if [ -d "$dist_dir" ] && [ -x "$dist_dir/bin/gradle" ]; then
        echo "$dist_dir/bin/gradle"
        return
    fi
    
    mkdir -p "$WRAPPER_DIST_PATH"
    
    if [ ! -f "$dist_zip" ]; then
        echo "Baixando Gradle 8.9..."
        if command -v curl >/dev/null 2>&1; then
            curl -sL -o "$dist_zip.part" "$DISTRIBUTION_URL"
        elif command -v wget >/dev/null 2>&1; then
            wget -q -O "$dist_zip.part" "$DISTRIBUTION_URL"
        else
            echo "ERRO: nem curl nem wget estão disponíveis" >&2
            exit 1
        fi
        mv "$dist_zip.part" "$dist_zip"
    fi
    
    # Extrai
    unzip -q -o "$dist_zip" -d "$WRAPPER_DIST_PATH"
    
    if [ -x "$dist_dir/bin/gradle" ]; then
        echo "$dist_dir/bin/gradle"
    else
        echo "ERRO: falha ao extrair o Gradle" >&2
        exit 1
    fi
}

GRADLE_CMD=$(download_distribution)
exec "$GRADLE_CMD" "$@"
