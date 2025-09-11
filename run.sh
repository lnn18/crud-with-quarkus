#!/bin/bash

# =====================================================
# Script de ejecución para CRUD Products API
# =====================================================

echo "==================================================="
echo "       CRUD Products API - Quarkus Application"
echo "==================================================="

# Exportar variables de entorno para la base de datos
export QUARKUS_DATASOURCE_USERNAME=${QUARKUS_DATASOURCE_USERNAME:-products_user}
export QUARKUS_DATASOURCE_PASSWORD=${QUARKUS_DATASOURCE_PASSWORD:-products_password}
export QUARKUS_DATASOURCE_JDBC_URL=${QUARKUS_DATASOURCE_JDBC_URL:-jdbc:mariadb://168.231.70.237:3300/products_db?allowPublicKeyRetrieval=true&useSSL=false}

# Configuración del servidor
export QUARKUS_HTTP_PORT=${QUARKUS_HTTP_PORT:-8081}
export QUARKUS_HTTP_HOST=${QUARKUS_HTTP_HOST:-0.0.0.0}

# Profile de la aplicación (mariadb o mongodb)
export QUARKUS_PROFILE=${QUARKUS_PROFILE:-mariadb}

# Configuración de MongoDB (si se usa)
export QUARKUS_MONGODB_CONNECTION_STRING=${QUARKUS_MONGODB_CONNECTION_STRING:-mongodb://products_user:products_password@168.231.70.237:37018/products_db}
export QUARKUS_MONGODB_DATABASE=${QUARKUS_MONGODB_DATABASE:-products_db}

# Configuración de logging
export QUARKUS_LOG_LEVEL=${QUARKUS_LOG_LEVEL:-INFO}

echo "Iniciando el microservicio Quarkus..."
echo ""
echo "Variables de entorno configuradas:"
echo "  - QUARKUS_DATASOURCE_USERNAME: $QUARKUS_DATASOURCE_USERNAME"
echo "  - QUARKUS_DATASOURCE_JDBC_URL: $QUARKUS_DATASOURCE_JDBC_URL"
echo "  - QUARKUS_HTTP_PORT: $QUARKUS_HTTP_PORT"
echo "  - QUARKUS_HTTP_HOST: $QUARKUS_HTTP_HOST"
echo "  - QUARKUS_PROFILE: $QUARKUS_PROFILE"
echo "  - QUARKUS_LOG_LEVEL: $QUARKUS_LOG_LEVEL"
echo ""
echo "Swagger UI disponible en: http://localhost:$QUARKUS_HTTP_PORT/swagger-ui"
echo ""

# Ejecutar la aplicación en modo desarrollo
echo "Ejecutando: ./mvnw quarkus:dev"
echo "==================================================="
./mvnw quarkus:dev
