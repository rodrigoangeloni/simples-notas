# 📝 Simples Notas

> Una aplicación móvil minimalista y enfocada en la privacidad para crear, guardar y gestionar notas de texto plano de forma rápida y sencilla. 

## 📱 Capturas de Pantalla

<p align="center">
  <img src="screenshot/1-menu-inicio.png" alt="Menú de inicio" width="300"/>
  <img src="screenshot/2-crear-notas.png" alt="Crear notas" width="300"/>
</p>

## ✨ Características

- 🎨 **Minimalismo**: Interfaz limpia y libre de distracciones
- 📴 **Offline-First**: Toda la funcionalidad es local, sin dependencias de internet
- 🔒 **Privacidad**: Datos almacenados de forma segura en el dispositivo
- 👤 **Gestión de Usuarios**: Registro e inicio de sesión local con contraseñas hasheadas
- 🔐 **Autenticación Biométrica**: Soporte para inicio de sesión mediante huella dactilar o reconocimiento facial
- 📋 **Gestión de Notas**: Crear, editar, eliminar y listar notas con título y contenido
- 🐱 **Icono Personalizado**: Diseño único con iconografía de gato

## 🏗️ Arquitectura

La aplicación sigue el patrón **MVVM (Model-View-ViewModel)**, garantizando una clara separación de responsabilidades y alta mantenibilidad.

### 📐 Componentes Principales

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
  - Contraseñas hasheadas con SHA-256
  - Sal aleatoria por usuario
  - Autenticación biométrica opcional
- **📱 Actividades (View)**:
  - `MainActivity` - Punto de entrada y routing inicial
  - `WelcomeActivity` - Pantalla de bienvenida con branding
  - `RegisterActivity` - Registro de nuevos usuarios
  - `LoginActivity` - Autenticación (contraseña/biometría)
  - `NotesListActivity` - Lista principal de notas
  - `NoteEditActivity` - Edición y eliminación de notas

## 🛠️ Tecnologías

- ☕ **Lenguaje**: Java
- 🤖 **Framework**: Android SDK (minSdk 28)
- 🏛️ **Arquitectura**: Android Architecture Components (ViewModel, LiveData)
- 💾 **Base de Datos**: SQLite
- 🎨 **UI**: Material Design Components, RecyclerView
- 🔐 **Seguridad**: AndroidX Biometric Library

## 🚀 Instalación y Configuración

1. 📥 Clona o descarga el proyecto
2. 🔧 Abre en Android Studio
3. 🔄 Sincroniza el proyecto con Gradle
4. ▶️ Ejecuta en un emulador o dispositivo Android (API 28+)

## 📱 Uso

1. 🎬 **Primera vez**: Pantalla de bienvenida con el icono del gato
2. 📝 **Registro**: Crea una cuenta con usuario único y contraseña (mín. 6 caracteres)
3. 🔐 **Autenticación opcional**: Activa el inicio de sesión biométrico para mayor rapidez y seguridad
4. ➕ **Crear notas**: Usa el botón flotante (+) para añadir nuevas notas
5. ✏️ **Editar**: Toca cualquier nota para editarla o modificarla
6. 🗑️ **Eliminar**: Usa el botón "Eliminar" en modo edición (con confirmación de seguridad)
7. 🚪 **Cierre de sesión**: Protege tus notas al salir de la aplicación

## 📂 Estructura del Proyecto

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

## 🔒 Seguridad y Privacidad

- 🔐 **Cifrado de contraseñas**: SHA-256 con sal aleatoria única por usuario
- 🔒 **Cifrado de notas**: Título y contenido cifrados con AES/GCM (256 bits) y clave guardada en Android Keystore
- 👤 **Datos locales**: Toda la información permanece en el dispositivo
- 🔑 **Autenticación biométrica**: Opcional, utilizando AndroidX Biometric API
- 📴 **Sin conexión**: No se requiere internet ni servidores externos
- 🚫 **Sin tracking**: Cero analíticas, publicidad o rastreadores de terceros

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
