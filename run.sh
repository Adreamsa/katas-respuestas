#!/usr/bin/env bash
#
# Compila y ejecuta las katas sin necesidad de abrir IntelliJ.
# Version para Git Bash, macOS y Linux. En PowerShell usa run.ps1.
#
#     ./run.sh              # compila y corre las tres
#     ./run.sh 2            # solo la kata 2
#     ./run.sh 2b           # la version express de la kata 2 (Notificador)
#     ./run.sh -d           # muestra todas las lineas de prueba
#
set -u

RAIZ="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SRC="$RAIZ/src"
BIN="$RAIZ/out/production/katas"

DETALLE=0
KATA="todas"
for arg in "$@"; do
    case "$arg" in
        -d|--detalle) DETALLE=1 ;;
        1|2|2b|3)     KATA="$arg" ;;
        *) echo "Uso: ./run.sh [1|2|2b|3] [-d]"; exit 1 ;;
    esac
done

# ---------------------------------------------------------------- comprobaciones

if ! command -v javac > /dev/null 2>&1; then
    echo "No encontre 'javac' en el PATH."
    echo "Instala un JDK (21 o mas nuevo) o agrega \$JAVA_HOME/bin al PATH."
    exit 1
fi

if [ ! -d "$SRC" ]; then
    echo "No encontre la carpeta 'src' junto a este script."
    exit 1
fi

# ---------------------------------------------------------------- compilar

echo ""
echo "Compilando..."

mkdir -p "$BIN"
FUENTES=$(find "$SRC" -name '*.java')
if [ -z "$FUENTES" ]; then
    echo "No hay archivos .java bajo 'src'."
    exit 1
fi

if ! javac -d "$BIN" $FUENTES; then
    echo ""
    echo "La compilacion fallo. No se ejecuto ninguna kata."
    exit 1
fi
echo "  $(echo "$FUENTES" | wc -l | tr -d ' ') clases compiladas"

# ---------------------------------------------------------------- ejecutar

correr_kata () {
    local nombre="$1" main="$2"

    echo ""
    printf '=%.0s' {1..62}; echo ""
    echo "$nombre"
    printf '=%.0s' {1..62}; echo ""

    local salida ok falla
    salida=$(java -cp "$BIN" "$main" 2>&1)
    ok=$(echo "$salida"    | grep -c '^OK')
    falla=$(echo "$salida" | grep -c '^FALLA')

    if [ "$DETALLE" -eq 1 ]; then
        echo "$salida"
    else
        echo "$salida" | grep '^FALLA' || true
        if [ "$falla" -eq 0 ]; then
            echo "  $ok aserciones, ninguna fallo"
        fi
    fi

    echo ""
    if [ "$falla" -eq 0 ]; then
        echo "  PASARON   ($ok OK, $falla FALLA)"
    else
        echo "  FALLARON  ($ok OK, $falla FALLA)"
    fi

    TOTAL_OK=$((TOTAL_OK + ok))
    TOTAL_FALLA=$((TOTAL_FALLA + falla))
}

TOTAL_OK=0
TOTAL_FALLA=0

case "$KATA" in
    1)     correr_kata "Kata 1 - TarjetaPrepago" "kata1_tarjeta.MainTarjeta" ;;
    2)     correr_kata "Kata 2 - Cobrador"       "kata2_cobrador.MainCobrador" ;;
    2b)    correr_kata "Kata 2B - Notificador"   "kata2b_notificador.MainNotificador" ;;
    3)     correr_kata "Kata 3 - AgendaDeSala"   "kata3_agenda.MainAgenda" ;;
    todas)
        correr_kata "Kata 1 - TarjetaPrepago" "kata1_tarjeta.MainTarjeta"
        correr_kata "Kata 2 - Cobrador"       "kata2_cobrador.MainCobrador"
        correr_kata "Kata 3 - AgendaDeSala"   "kata3_agenda.MainAgenda"
        ;;
esac

# ---------------------------------------------------------------- resumen

echo ""
printf '=%.0s' {1..62}; echo ""
if [ "$TOTAL_FALLA" -eq 0 ]; then
    echo "TODO EN VERDE - $TOTAL_OK aserciones"
    exit 0
else
    echo "HAY FALLAS - $TOTAL_FALLA aserciones fallidas de $((TOTAL_OK + TOTAL_FALLA))"
    echo "Corre con -d para ver todas las lineas."
    exit 1
fi
