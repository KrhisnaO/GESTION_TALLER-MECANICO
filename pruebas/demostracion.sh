#!/usr/bin/env bash
set -uo pipefail

cd "$(dirname "$0")"
RAIZ=$(cd .. && pwd)
BASE=${BASE:-http://localhost:8080}
AZURE=${AZURE:-}
ENLACE=${ENLACE:-}
BUSQUEDA=${BUSQUEDA:-}
LOCAL=0
[[ $BASE == http://localhost* ]] && LOCAL=1
[[ $LOCAL -eq 0 && -z $AZURE ]] && AZURE=$BASE
LENTO=${LENTO:-700}
CLAVE=${CLAVE:-Taller2026}
RESUMEN=()
NUMERO=0

paso() {
  NUMERO=$((NUMERO + 1))
  echo
  echo "=============================================================="
  echo " $NUMERO. $1"
  echo " Requisitos: $2"
  echo "=============================================================="
  read -r -p "Presione Enter para comenzar..." _
}

registrar() {
  local resultado="NO CUMPLE"
  [[ $1 -eq 0 ]] && resultado="CUMPLE"
  RESUMEN+=("$(printf '%-10s %s (%s)' "$resultado" "$2" "$3")")
}

if [[ $LOCAL -eq 1 ]]; then
  paso "Reglas de negocio y permisos (JUnit, Mockito, MockMvc)" \
       "F01 a F09: permisos por perfil, RUT, precios, estados, presupuestos con IVA, stock, enlaces, pagos e indicadores"
  (cd "$RAIZ" && mvn test | grep -E "Tests run:|BUILD"; exit "${PIPESTATUS[0]}")
  registrar $? "F01 a F09 reglas de negocio y permisos" "43 pruebas automatizadas"
  open "$RAIZ/target/site/jacoco/index.html" 2>/dev/null
fi

if [[ $LOCAL -eq 1 ]]; then
  echo
  echo "Inicie el sistema en otra terminal, desde la carpeta del proyecto:"
  echo "  mvn spring-boot:run -Dspring-boot.run.profiles=dev,rendimiento"
  read -r -p "Cuando aparezca 'Started TallerMecanicoApplication', presione Enter..." _
fi
until curl -fs "$BASE/actuator/health" >/dev/null; do
  echo "Esperando que el sistema responda en $BASE..."
  sleep 3
done

paso "Recorrido completo de una orden (CP26)" \
     "F01 a F09: recepción, diagnóstico, presupuesto, enlace privado, aprobación del cliente, repuestos, pago y entrega"
python3 e2e_recorrido.py --base "$BASE" --clave "$CLAVE" --visible --lento "$LENTO"
registrar $? "F01 a F09 recorrido de recepción a entrega" "CP26 en el navegador"

paso "Consumos simultáneos de inventario (CP16)" \
     "F06: el stock nunca queda negativo, aun con dos consumos al mismo tiempo"
python3 concurrencia_stock.py --base "$BASE" --clave "$CLAVE"
registrar $? "F06 stock nunca negativo" "CP16 concurrencia"

[[ -z $ENLACE ]] && ENLACE=$(head -1 "$RAIZ/datos/archivos/enlace-rendimiento.txt")
OPCIONES_CP31=()
[[ -n $BUSQUEDA ]] && OPCIONES_CP31=(--busqueda "$BUSQUEDA")
paso "Tiempo de respuesta y recursos (CP31)" \
     "E5: al menos 95 de 100 consultas en 3 segundos o menos, con 5 usuarios simultáneos en $BASE"
python3 rendimiento_cp31.py --base "$BASE" --clave "$CLAVE" --enlace "$ENLACE" ${OPCIONES_CP31[@]+"${OPCIONES_CP31[@]}"}
registrar $? "E5 tiempo de respuesta" "CP31 rendimiento"

if [[ -n $AZURE ]]; then
  paso "Sistema publicado en Azure con base Oracle (Postman)" \
       "Oracle como base de datos, HTTPS, saldos correctos, stock sin negativos y acceso solo con credenciales"
  npx --yes newman run "$RAIZ/postman/taller-mecanico.postman_collection.json" \
    -e "$RAIZ/postman/taller-azure.postman_environment.json" \
    --env-var "baseUrl=$AZURE" --env-var "clave=$CLAVE"
  registrar $? "Oracle, HTTPS y acceso autorizado en Azure" "Postman (16 verificaciones)"
fi

echo
echo "=============================================================="
echo " Requisitos verificados"
echo "=============================================================="
printf '%s\n' "${RESUMEN[@]}"
echo
echo "Informes y capturas en pruebas/resultados/."
