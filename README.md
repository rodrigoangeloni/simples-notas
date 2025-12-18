# Simples Notas

Una aplicación móvil minimalista y enfocada en la privacidad para crear, guardar y gestionar notas de texto plano de forma rápida y sencilla. Funciona completamente offline, sin necesidad de conexión a internet ni registros con correo electrónico.

## Características

- **Minimalismo**: Interfaz limpia y libre de distracciones.
- **Offline-First**: Toda la funcionalidad es local, sin dependencias de internet.
- **Privacidad**: Datos almacenados de forma segura en el dispositivo.
- **Gestión de Usuarios**: Registro y inicio de sesión local con contraseñas hasheadas.
- **Notas**: Crear, editar y listar notas con título y contenido de texto plano.

## Arquitectura

- **Base de Datos**: SQLite local con tablas para usuarios y notas.
- **Seguridad**: Contraseñas hasheadas con SHA-256 y sal aleatoria.
- **Actividades**:
  - `MainActivity`: Punto de entrada, redirige según sesión.
  - `WelcomeActivity`: Pantalla de bienvenida.
  - `RegisterActivity`: Registro de usuario.
  - `LoginActivity`: Inicio de sesión.
  - `NotesListActivity`: Lista de notas del usuario.
  - `NoteEditActivity`: Crear/editar nota.
- **Adaptador**: `NotesAdapter` para RecyclerView de notas.

## Tecnologías

- **Lenguaje**: Java
- **Framework**: Android SDK
- **Base de Datos**: SQLite
- **UI**: Material Design (básico)

## Instalación y Configuración

1. Clona o descarga el proyecto.
2. Abre en Android Studio.
3. Sincroniza el proyecto con Gradle.
4. Ejecuta en un emulador o dispositivo Android (API 21+ recomendado).

## Uso

1. Al abrir la app, ve a la pantalla de bienvenida.
2. Regístrate con un nombre de usuario único y contraseña (mín. 6 caracteres).
3. Inicia sesión en usos posteriores.
4. Desde la lista de notas, crea nuevas notas con el FAB (+) o edita existentes tocándolas.
5. Cierra sesión para proteger tus notas.

## Estructura del Proyecto

```
app/
├── src/main/
│   ├── AndroidManifest.xml
│   ├── java/com/rodrigoangeloni/simplesnotas/
│   │   ├── DatabaseHelper.java
│   │   ├── MainActivity.java
│   │   ├── WelcomeActivity.java
│   │   ├── RegisterActivity.java
│   │   ├── LoginActivity.java
│   │   ├── NotesListActivity.java
│   │   ├── NoteEditActivity.java
│   │   └── NotesAdapter.java
│   └── res/
│       ├── layout/
│       │   ├── activity_welcome.xml
│       │   ├── activity_register.xml
│       │   ├── activity_login.xml
│       │   ├── activity_notes_list.xml
│       │   ├── activity_note_edit.xml
│       │   └── item_note.xml
│       └── ...
```

## Licencia

Este proyecto es de código abierto. Úsalo bajo tu propio riesgo.
