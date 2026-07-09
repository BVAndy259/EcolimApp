# Ecolim App - Gestión de Residuos Sólidos

Ecolim App es una aplicación móvil nativa para Android diseñada para optimizar y digitalizar el control del servicio de limpieza y mantenimiento. La aplicación permite a los trabajadores registrar, monitorear y visualizar en tiempo real la recolección de diferentes tipos de residuos sólidos mediante estadísticas y reportes gráficos.

---

## Características Principales

* **Autenticación Segura:** Sistema de login para trabajadores utilizando Firebase Authentication.
* **Dashboard Interactivo:** Panel de inicio que muestra estadísticas diarias de registros y kilogramos recolectados en tiempo real.
* **Gestión de Registros:** Formulario validado para el ingreso de nuevas recolecciones, categorizando por tipo de residuo (Orgánico, Plástico, Metal, Vidrio, Peligroso), peso y ubicación.
* **Historial de Actividades:** Lista optimizada con `RecyclerView` que permite buscar y filtrar registros pasados por tipo de residuo o ubicación.
* **Generación de Reportes:** Módulo de análisis que permite filtrar datos por rangos de fechas y genera gráficos de barras interactivos utilizando MPAndroidChart.
* **Gestión de Perfil:** Visualización de los datos del usuario, rol y área de trabajo asignada.

---

## Stack Tecnológico y Herramientas

El proyecto fue desarrollado utilizando estándares modernos de desarrollo Android nativo:

* **Lenguaje Base:** Java.
* **Toolchain de Java:** Versión 21.
* **Framework:** Android SDK.
* **Arquitectura de Navegación:** Single-Activity Architecture utilizando Jetpack Navigation Component (`NavHostFragment`, `NavController`).
* **Interfaz de Usuario (UI):** XML, Material Design Components (v1.13.0) y ConstraintLayout (v2.2.1).
* **Backend as a Service (BaaS):**
* **Firebase Authentication:** Para el control de acceso mediante correo y contraseña.
* **Firebase Realtime Database:** Base de datos NoSQL para sincronización de datos en la nube en tiempo real.
* **Gráficos y Visualización de Datos:** Librería MPAndroidChart.
* **Experiencia de Usuario (UX):** Implementación de la API oficial `SplashScreen` de AndroidX.
* **Sistema de Construcción:** Gradle (Versión 9.3.1) con Android Gradle Plugin (AGP) 9.1.0.

---

## Arquitectura y Patrones de Diseño

* **Patrón Model-View (MV):** Separación lógica mediante paquetes `ui` (para Fragmentos y Actividades) y `model` (para entidades de datos como `Registro` y `Usuario`).
* **Patrón Adapter / ViewHolder:** Uso eficiente de memoria en listas dinámicas mediante `RegistroAdapter`, reciclando las vistas del historial de recolección.
* **Navegación Desacoplada:** Uso de `nav_graph.xml` para gestionar las transiciones de pantallas de forma visual y centralizada, eliminando el exceso de `Intents`.
* **Listeners de Firebase:** Implementación asíncrona de `ValueEventListener` para mantener la interfaz actualizada de manera reactiva sin bloquear el hilo principal (Main Thread).

---

## Capturas de Pantalla
*(Aquí puedes visualizar el flujo de la aplicación)*

| Login | Dashboard | Registro | Reportes |
| :---: | :---: | :---: | :---: |
| <img src="URL_IMAGEN_LOGIN" width="200"/> | <img src="URL_IMAGEN_HOME" width="200"/> | <img src="URL_IMAGEN_REGISTRO" width="200"/> | <img src="URL_IMAGEN_REPORTES" width="200"/> |

---

## Configuración y Ejecución local

Para probar este proyecto en tu entorno local:

1. Clona el repositorio:
   ```bash
   git clone [https://github.com/tu-usuario/ecolim-app.git](https://github.com/tu-usuario/ecolim-app.git)
   ```
2. Abre el proyecto utilizando **Android Studio**.
3. El archivo `google-services.json` ya está configurado para conectarse al entorno de Firebase de desarrollo.
4. Sincroniza el proyecto con Gradle.
5. Ejecuta los siguientes comandos en la terminal (o usa el botón "Run" de Android Studio):
   ```bash
   ./gradlew :app:assembleDebug
   ./gradlew :app:installDebug
   ```
### Credenciales de Prueba
Puedes probar las funcionalidades de la aplicación con las siguientes cuentas pre-configuradas:

**Usuario 1 (Trabajador):** 
* **Correo:** `trabajador@ecolim.com` 
* **Contraseña:** `123456`
  
**Usuario 2 (Supervisora):**
* **Correo:** `mercedes@ecolim.com` 
* **Contraseña:** `meche12345` 

*(Nota: Si las credenciales en el backend de Firebase son modificadas, este archivo debe ser actualizado para mantener la sincronización)*.

---

**Desarrollado por Andy Barreda / BVAndy259** - *Estudiante de Ingeniería de Software*
