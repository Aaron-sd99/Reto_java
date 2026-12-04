# Reto Java - Sistema bancario con microservicios

Solución del ejercicio técnico Backend implementada con Java 21 y Spring Boot. La solución separa el dominio en dos microservicios y usa mensajería asíncrona para propagar cambios de clientes.

## Arquitectura

| Componente | Puerto | Responsabilidad |
|---|---:|---|
| `customer-service` | 8081 | Clientes y Persona (herencia JPA) |
| `account-service` | 8082 | Cuentas, movimientos y reportes |
| PostgreSQL | 5432 | Persistencia relacional |
| RabbitMQ | 5673 / 15673 | Eventos internos / consola de administración |

Cuando se crea o actualiza un cliente, `customer-service` publica un evento en RabbitMQ. `account-service` lo consume y actualiza su proyección local, sin una llamada HTTP síncrona entre ambos servicios.

## Requisitos para ejecutar en otra computadora

- Docker Desktop o Docker Engine con Docker Compose v2.
- Internet la primera vez, para descargar las imágenes de Docker.

No es necesario instalar Java ni Maven para usar Docker. Para ejecutar las pruebas fuera de Docker se necesita Java 21 y Maven 3.9+.

## Inicio rápido

```bash
git clone https://github.com/Aaron-sd99/Reto_java.git
cd Reto_java
docker compose up --build -d
docker compose ps
```

Espere hasta que los cuatro servicios estén en estado `Up`. Para detenerlos:

```bash
docker compose down
```

Para reiniciar también la base de datos creada por Docker:

```bash
docker compose down -v
```

## Endpoints

Todos retornan JSON y usan el prefijo `/api`.

| Servicio | Operaciones |
|---|---|
| `http://localhost:8081/api/clientes` | CRUD de clientes: GET, POST, PUT, PATCH, DELETE |
| `http://localhost:8082/api/cuentas` | CRUD de cuentas: GET, POST, PUT, PATCH, DELETE |
| `http://localhost:8082/api/movimientos` | GET, PUT, PATCH y DELETE de movimientos |
| `http://localhost:8082/api/movimientos/cuenta/{accountId}` | POST para registrar un movimiento |
| `http://localhost:8082/api/reportes?clienteId={id}&fechaInicio=YYYY-MM-DD&fechaFin=YYYY-MM-DD` | Estado de cuenta por rango de fechas |

Un movimiento positivo es un depósito y uno negativo es un retiro. La operación actualiza el saldo en una transacción. Si el retiro deja el saldo por debajo de cero, devuelve HTTP `422` con el mensaje `Saldo no disponible`.

## Prueba manual rápida

1. Importe `postman/Reto-Bancario.postman_collection.json` en Postman.
2. Ejecute **Crear cliente**. Espere uno o dos segundos para que el evento sea procesado.
3. Ejecute **Crear cuenta**, cambiando `customerId` si el cliente creado no recibió el identificador `1`.
4. Ejecute **Depositar** y ajuste el identificador de cuenta en la URL si es necesario.
5. Ejecute **Reporte**.

Ejemplo de cliente:

```json
{
  "name": "Marianela Montalvo",
  "gender": "Femenino",
  "age": 35,
  "identification": "1711111111",
  "address": "Amazonas y NNUU",
  "phone": "097548965",
  "password": "5678",
  "active": true
}
```

## Pruebas y base de datos

El esquema solicitado se encuentra en `BaseDatos.sql`. Docker crea las tablas mediante JPA al iniciar los servicios.

Con Maven instalado, desde la raíz del proyecto las pruebas se ejecutan así:

```powershell
mvn test
```

Las pruebas cubren la entidad de dominio Cliente, el endpoint de creación de clientes y una integración del endpoint de movimientos que valida el error por saldo insuficiente.
