![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=flat&logo=jetpackcompose&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=flat&logo=kotlin&logoColor=white)
![Android Studio](https://img.shields.io/badge/Android%20Studio-2E9E55?style=flat&logo=androidstudio&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=flat&logo=postgresql&logoColor=white)
# App Kaiju

## Integrantes

| Nombre completo                 | Correo                 |
| ------------------------------- | ---------------------- |
| Luis Antonio Álvarez Requejo    | luis.alvarez@duocuc.cl |
| Mario Ignacio Andrade Salinas   | mar.andrades@duocuc.cl |
| Bayron Alexander Urrutia Flores | bay.urrutia@duocuc.cl  |

- **Repositorio Backend:** [Kaiju - Backend](https://github.com/Bayron-png/Kaiju-Backend)
- **Documentación - Drive** [Documentación Técnica](https://drive.google.com/drive/u/1/folders/1SBgqw4FWNAprm5aMHPZnBIjEqLdFEtUN)
- **Video Presentación EFT** [Video EFT](https://drive.google.com/file/d/1o_zyEUG3KDfKqXhBjax0dZds4-PTpvVb/view?usp=drive_link)

## **Contexto**
El caso de la tienda Kaiju solicita desarrollar una aplicación móvil Android. El objetivo principal  es automatizar y optimizar el registro, la trazabilidad y la gestión del inventario y ventas, reemplazando el control manual actual por uno actualizado en tiempo real.

## **Funcionalidades implementadas**
La aplicación móvil **Kaiju** permite consultar y administrar el catálogo de productos de la tienda, controlar el inventario y gestionar a los usuarios que la utilizan. Cada usuario ve solo lo que le corresponde según su perfil.

### Inicio de sesión y perfiles
- Inicio de sesión con correo y contraseña, validado contra el backend. Un usuario inexistente o con la clave incorrecta es rechazado.
- La aplicación reconoce el perfil activo y muestra únicamente las pantallas y acciones que le corresponden.
- Acceso en **modo invitado**: permite consultar el catálogo y el detalle de los productos, sin registrar nada.

| Función | Administrador | Encargado de inventario | Personal de ventas (Vendedor) | Invitado |
| --- | :---: | :---: | :---: | :---: |
| Ver catálogo, buscar, filtrar y ver detalle | ✔ | ✔ | ✔ | ✔ |
| Crear y editar productos | ✔ | | | |
| Registrar **entradas** de mercadería | ✔ | ✔ | | |
| Registrar **salidas** (venta o consumo) | | ✔ | ✔ | |
| Registrar **ajustes** de inventario (con motivo) | ✔ | ✔ | | |
| Ver la pantalla de **alertas** de stock | ✔ | ✔ | | |
| Gestionar usuarios (crear, listar, editar, eliminar) | ✔ | | | |

### Catálogo de productos
- Listado con nombre, SKU, categoría, precio y cantidad disponible.
- Búsqueda por nombre o código y filtro por categoría.
- Detalle de cada producto con su información básica (nombre, SKU, categoría, precio y cantidad disponible). Es lo único que ve el modo invitado.
- Escáner de códigos de QR/de barras para buscar productos por código.

### Códigos de prueba para escanear
<img width="795" height="428" alt="image" src="https://github.com/user-attachments/assets/90528dae-c930-4acc-94bb-14f58ef181e4" />

### Administración del catálogo
- Registro de productos mediante un formulario validado.
- Edición de los productos existentes (el SKU no se modifica).
- Configuración del stock mínimo de cada producto.

### Gestión de inventario
- Tres tipos de movimiento: **Entrada** (suma), **Salida** (resta) y **Ajuste** (corrige la cantidad, con motivo obligatorio).
- Cada movimiento guarda fecha, tipo, cantidad, motivo y el usuario que lo registró. Los movimientos no se editan ni se eliminan.
- Todos los datos de inventario (productos, categorías y movimientos) se guardan en la base de datos local **Room** y se mantienen al cerrar y volver a abrir la app.

### Alertas de stock
- Identificación de productos agotados y con stock bajo (cantidad disponible igual o menor al stock mínimo).
- Pantalla de alertas que lista esos productos y permite abrir su detalle.
- Al registrar un movimiento que deja un producto en alerta, se muestra una **notificación** y el dispositivo **vibra** (en Android 13 o superior se solicita el permiso de notificaciones).

### Gestión de usuarios (Administrador)
- Listado, creación, edición y eliminación de usuarios, conectados al backend con Retrofit.
- Asignación de perfil (rol) a cada usuario. En la edición, la contraseña es opcional: si queda vacía no se modifica.
- La contraseña debe tener al menos 8 caracteres.

### Reglas de negocio
| ID | Regla |
| --- | --- |
| RN-01 | Una salida no puede dejar la cantidad disponible bajo cero. |
| RN-02 | El precio debe ser mayor que cero y el stock mínimo no puede ser negativo. |
| RN-03 | El código (SKU) de un producto no se puede repetir. |
| RN-04 | Un ajuste de inventario exige indicar el motivo. |
| RN-05 | Cada movimiento queda registrado con fecha y usuario, y no se elimina. |
| RN-06 | Un producto está en alerta cuando su cantidad disponible es igual o menor a su stock mínimo. |

### Dónde se guarda cada dato
- **Backend (PostgreSQL):** usuarios, roles y autenticación (token JWT).
- **App (Room, local):** productos, categorías y movimientos.
- **API externa (PokeAPI):** solo consulta; no se mezcla con los datos del backend.

## Endpoints

### Backend de Kaiju
Base: `http://<IP_DEL_SERVIDOR>:3000/api/v1/` (la configuración de la URL se explica más abajo). El detalle completo y la forma de ejecutarlo están en el [README del backend](https://github.com/Bayron-png/Kaiju-Backend).

| Método | Endpoint | Descripción | Acceso |
| --- | --- | --- | --- |
| `POST` | `auth/login` | Inicia sesión con correo y contraseña. Devuelve el token JWT y los datos del usuario, incluido su rol. | Público |
| `GET` | `usuarios` | Lista los usuarios. | Administrador |
| `POST` | `usuarios` | Crea un usuario (`nombre`, `correo`, `password`, `rol_id`). | Administrador |
| `PUT` | `usuarios/{id}` | Actualiza nombre, correo, rol y/o contraseña de un usuario. | Administrador |
| `DELETE` | `usuarios/{id}` | Elimina un usuario. | Administrador |
| `GET` | `roles` | Lista los roles disponibles (para el selector de perfil). | Administrador |

Las rutas protegidas reciben el token en el encabezado `Authorization: Bearer <token>`, que la app agrega automáticamente.

### API externa: PokeAPI
La aplicación consume además la API pública **PokeAPI**, con información de pokemones para uso público, mediante un cliente Retrofit independiente del backend.

| URL del Endpoint | Descripción |
| --- | --- |
| `https://pokeapi.co/api/v2/` | Base de la API externa. |
| `https://pokeapi.co/api/v2/pokemon/{nombreOId}` | Devuelve el pokemón cuyo nombre o ID se ingresa, si existe. |

#### Descripción del Easter Egg
La función secreta es una pantalla de **Pokédex** que se abre pulsando repetidamente el logo de Kaiju en la pantalla de inicio de sesión. Esta pantalla provee información de pokemones como su:
- ID
- Nombre
- Tipo
- Altura
- Peso
- Imagen del mismo

#### Cómo activar el Easter Egg
Al pulsar **10 veces seguidas** el logo de la pantalla de inicio de sesión (*Login*), la app abre la pantalla oculta de la Pokédex.

#### Cómo probarlo
1. Verifica que el dispositivo tenga conexión a internet.
2. Ingresa el nombre de un pokemón (por ejemplo: `pikachu`, `charizard`, `bulbasaur`) o su ID numérico (por ejemplo: `25`, `1`).
3. Presiona **Buscar**.
4. La app consulta PokeAPI y muestra la tarjeta con ID, nombre, tipo, altura, peso e imagen.

### Captura del Easter-Egg
<img width="1080" height="2216" alt="Screenshot_2026-11-04-20-57-57-835_cl kaiju appkaiju-edit" src="https://github.com/user-attachments/assets/1641cb7a-4505-489b-8f55-7bc495aefe34" />

## Instrucciones para configurar y ejecutar la aplicación

### Requisitos previos
Antes de ejecutar el proyecto, es necesario contar con:
- Android Studio instalado.
- JDK 17 o superior (el que trae Android Studio sirve) y Gradle 9.6.0 (el proyecto lo descarga con el *wrapper*).
- Android SDK (la app usa `minSdk` 24).
- Un dispositivo Android con la depuración USB habilitada, o un emulador creado desde Device Manager.
- El **backend de Kaiju** en ejecución. Se levanta siguiendo el [README del backend](https://github.com/Bayron-png/Kaiju-Backend) (Node.js, PostgreSQL, script SQL y `npm run seed`). Sin el backend, el inicio de sesión y la gestión de usuarios no funcionan; el modo invitado sí.

### Pasos para ejecutar el proyecto
1. **Obtener el código.** Clonar el repositorio del proyecto o descargarlo desde GitHub.
```bash
git clone https://github.com/Bayron-png/App-Kaiju
cd App-Kaiju
```
2. **Abrir el proyecto.** En Android Studio elegir **Open** y seleccionar la carpeta **`Kaiju`** que está dentro del repositorio (`App-Kaiju/Kaiju`), no la carpeta raíz: ahí se encuentra el proyecto de Gradle.

3. **Sincronizar Gradle.** Esperar a que Android Studio descargue las dependencias necesarias y complete la sincronización del proyecto. Si aparece una solicitud para instalar componentes del SDK, instalarlos según corresponda.

4. **Configurar la URL del backend** (ver tabla siguiente).

5. **Iniciar el backend** en el equipo o tener la instancia de AWS en funcionamiento.

6. **Ejecutar la aplicación.** Elegir el módulo `app`, el dispositivo o emulador, y presionar **Run**.

### Configurar la URL del backend
La URL está en la constante `BASE_URL` del archivo `Kaiju/app/src/main/java/cl/kaiju/appkaiju/data/remote/KaijuApiClient.kt`. Debe terminar en `/`.

| Cómo se ejecuta la app | Valor de `BASE_URL` |
| --- | --- |
| Celular por USB, con el backend en el PC (valor actual) | `http://localhost:3000/api/v1/` y ejecutar antes `adb reverse tcp:3000 tcp:3000` |
| Emulador de Android Studio, con el backend en el PC | `http://10.0.2.2:3000/api/v1/` |
| Backend en la instancia de AWS | `http://<IP_PUBLICA>:3000/api/v1/` (el puerto 3000 debe estar abierto en el grupo de seguridad) |

La app permite tráfico HTTP (`usesCleartextTraffic`) porque el backend no usa HTTPS.

### Usuarios de prueba
Se crean con `npm run seed` en el backend:

| Perfil | Correo | Contraseña |
| --- | --- | --- |
| Administrador | `admin@kaiju.local` | `Admin123!` |
| Encargado de inventario | `encargado@kaiju.local` | `Stock123!` |
| Personal de ventas (Vendedor) | `vendedor@kaiju.local` | `Ventas123!` |

Son solo para desarrollo y pruebas. Los datos de ejemplo del catálogo (5 productos) se crean la primera vez que se abre la app; para volver a ellos hay que desinstalarla o borrar sus datos.

### Pruebas
- **Unitarias** (JUnit y MockK, sobre ViewModels con el repositorio simulado): `./gradlew test`

### Tecnologías
Kotlin 2.2, Jetpack Compose, arquitectura MVVM, Room (datos locales), Retrofit con Gson (backend y API externa), Navigation Compose, JUnit y MockK. Android Gradle Plugin 9.4, `minSdk` 24 y `targetSdk` 37.

### **Carpetas del equipo:**
- [Drive/Documentación Kaiju](https://drive.google.com/drive/u/1/folders/1SBgqw4FWNAprm5aMHPZnBIjEqLdFEtUN)
- [Video EFT](videopendiente)
- [Tablero Trello](https://trello.com/b/rKnWL8ft/caso-kaiju-desarrollo-apps-moviles)

## Capturas del APK firmado
<img width="698" height="133" alt="image" src="https://github.com/user-attachments/assets/4a514756-0585-45eb-9d44-abeb1a1660f6" />
