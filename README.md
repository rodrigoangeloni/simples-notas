# 📝 Simples Notas

> Tus notas, simples y privadas. Sin internet, sin anuncios y sin complicaciones.

Simples Notas es una app para Android para crear y guardar notas personales directamente en tu teléfono. No necesitás crear cuentas online ni conectarte a internet: lo que escribís queda solo en tu dispositivo.

## ✨ Lo más importante

- 🔒 **Privadas**: las notas se guardan cifradas en el teléfono. Si alguien se lleva el teléfono bloqueado, no puede leer la base de datos.
- 📴 **Funciona sin internet**: no hay servidores, cuentas online, publicidad ni rastreadores.
- 👤 **Protegidas con contraseña**: cada usuario entra con su contraseña; también podés activar huella o reconocimiento facial.
- ⏱️ **Se bloquea sola**: si dejás la app en segundo plano, la sesión se cierra a los 5 minutos.
- 🐱 **Simple**: crear, editar y borrar notas con título y contenido, sin distracciones.

## 📱 Capturas de Pantalla

<p align="center">
  <img src="screenshot/1-menu-inicio.png" alt="Menú de inicio" width="300"/>
  <img src="screenshot/2-crear-notas.png" alt="Crear notas" width="300"/>
</p>

## 📥 Descargar e instalar

🌐 Página web oficial: [rodrigoangeloni.github.io/simples-notas](https://rodrigoangeloni.github.io/simples-notas/)

1. Descargá el último APK desde [Releases](https://github.com/rodrigoangeloni/simples-notas/releases/latest).
2. En el teléfono, permití instalar apps desde fuentes desconocidas si Android lo pide.
3. Abrí el APK e instalá.

- Requiere Android 9 o superior.
- Si ya tenés instalada la v2.2 o superior, la actualización conserva tus usuarios y notas.

## 📖 Cómo se usa

1. 🎬 **Primera vez**: pantalla de bienvenida con el icono del gato
2. 📝 **Registro**: creá una cuenta con usuario único y contraseña (mín. 6 caracteres)
3. 🔐 **Autenticación opcional**: activá el inicio de sesión biométrico para mayor rapidez y seguridad
4. ➕ **Crear notas**: usá el botón flotante (+) para añadir nuevas notas
5. ✏️ **Editar**: tocá cualquier nota para editarla o modificarla
6. 🗑️ **Eliminar**: usá el botón "Eliminar" en modo edición (con confirmación de seguridad)
7. 🚪 **Cierre de sesión**: protegé tus notas al salir de la aplicación

## 🔒 Seguridad y privacidad

- 🔐 **Cifrado de notas**: el título y el contenido se guardan cifrados con AES-256 y una clave propia del teléfono (Android Keystore). La app los muestra legibles solo a vos.
- 📝 **Notas anteriores**: si tenés notas de versiones viejas, se siguen viendo igual; al editarlas y guardarlas quedan cifradas.
- 🔑 **Cifrado de contraseñas**: SHA-256 con sal aleatoria única por usuario, nunca en texto legible.
- 📴 **Sin conexión**: la app no pide permiso de internet; no envía datos a ningún lado.
- 🚫 **Sin tracking**: cero analíticas, publicidad o rastreadores de terceros.
- ⚠️ **Importante**: si desinstalás la app o cambiás de teléfono, las notas cifradas no se pueden recuperar porque la clave vive en el teléfono.

## 🛠️ Para desarrolladores

### Arquitectura

La aplicación sigue el patrón **MVVM (Model-View-ViewModel)**, garantizando una clara separación de responsabilidades y alta mantenibilidad.

#### Componentes Principales

- **🎯 Patrón de Diseño**: MVVM (Model-View-ViewModel)
- **💾 Base de Datos**: SQLite local con `DatabaseHelper`
- **📦 Repositorios**:
  - `UserRepository` - Gestión de usuarios y autenticación
  - `NotesRepository` - CRUD de notas
  - Operaciones ejecutadas en hilos secundarios (background threads)
- **🔄 ViewModels**:
  - `UserViewModel` - Lógica de usuario y sesión
  - `NotesViewModel` - Lógica de notas
  - Datos expuestos mediante `LiveData`
- **🔐 Seguridad**:
  - Contraseñas hasheadas con SHA-256 y sal aleatoria por usuario
  - Notas cifradas con AES/GCM y clave en Android Keystore
  - Autenticación biométrica opcional
- **📱 Actividades (View)**:
  - `MainActivity` - Punto de entrada y routing inicial
  - `WelcomeActivity` - Pantalla de bienvenida con branding
  - `RegisterActivity` - Registro de nuevos usuarios
  - `LoginActivity` - Autenticación (contraseña/biometría)
  - `NotesListActivity` - Lista principal de notas
  - `NoteEditActivity` - Edición y eliminación de notas

### Tecnologías

- ☕ **Lenguaje**: Java
- 🤖 **Framework**: Android SDK (minSdk 28)
- 🏛️ **Arquitectura**: Android Architecture Components (ViewModel, LiveData)
- 💾 **Base de Datos**: SQLite
- 🎨 **UI**: Material Design Components, RecyclerView
- 🔐 **Seguridad**: AndroidX Biometric Library, Android Keystore

### Compilar el proyecto

1. 📥 Cloná o descargá el proyecto
2. 🔧 Abrí en Android Studio
3. 🔄 Sincronizá el proyecto con Gradle
4. ▶️ Ejecutá en un emulador o dispositivo Android (API 28+)

También se puede compilar desde consola con `gradlew assembleRelease` (requiere Android SDK y un JDK compatible con Gradle 8.13).

### Estructura del Proyecto

```
app/
├── 📋 src/main/
│   ├── 📄 AndroidManifest.xml
│   ├── ☕ java/com/rodrigoangeloni/simplesnotas/
│   │   ├── 💾 DatabaseHelper.java
│   │   ├── 📦 Nota.java                 # Modelo de datos
│   │   ├── 🗂️ NotesRepository.java      # Repositorio de notas
│   │   ├── 👥 UserRepository.java       # Repositorio de usuarios
│   │   ├── 🔄 NotesViewModel.java       # ViewModel para notas
│   │   ├── 🔄 UserViewModel.java        # ViewModel para usuarios
│   │   ├── 🚪 MainActivity.java
│   │   ├── 👋 WelcomeActivity.java
│   │   ├── ✍️ RegisterActivity.java
│   │   ├── 🔑 LoginActivity.java
│   │   ├── 📋 NotesListActivity.java
│   │   ├── ✏️ NoteEditActivity.java
│   │   └── 🔌 NotesAdapter.java
│   └── 🎨 res/
│       ├── 🖼️ drawable/
│       │   └── cat.png
│       ├── 📐 layout/
│       └── ...
```

## 🎯 Futuras Mejoras

- [ ] 🌓 Modo oscuro/claro automático
- [ ] 🔍 Búsqueda de notas por título o contenido
- [ ] 🏷️ Etiquetas y categorías para organizar notas
- [ ] 📌 Notas fijadas en la parte superior
- [ ] 📤 Exportar/importar notas en formato JSON
- [ ] ✅ Soporte para listas de tareas (checkboxes)

## 👨‍💻 Desarrollador

**Rodrigo Angeloni**
- 📧 Email: [rodrigoangeloni@gmail.com](mailto:rodrigoangeloni@gmail.com)
- 🐙 GitHub: [https://github.com/rodrigoangeloni](https://github.com/rodrigoangeloni)

## 📄 Licencia

Este proyecto es de código abierto. Úsalo bajo tu propio riesgo.

---

<div align="center">

**Hecho con ❤️ para la privacidad y simplicidad**

🐱 *Simples Notas* - Tu espacio personal para pensamientos y ideas

</div>
