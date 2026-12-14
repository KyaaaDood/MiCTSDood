[🇬🇧 English](README.md) | 🇲🇽 Español

# ⚡ MiCTSDood: recupera Circle to Search con un toque

**MiCTSDood** vuelve a aplicar Google como asistente digital cuando [MiCTS](https://github.com/parallelcc/MiCTS) deja de funcionar tras un reinicio o una actualización. Sin root.

Hecha para el **vivo X200 Ultra**. Puede servir en otros teléfonos con Android 10 o superior, pero no está probado.

## ✨ Funciones

- 🔘 **Un toque** con botón animado
- 🧩 **Botón en ajustes rápidos**
- 🔁 **Arreglo automático al reiniciar**
- 📅 **Arreglo diario** opcional
- 📖 **Guía integrada** para dar el permiso (celular o PC)
- 🌎 Inglés y español, según el idioma del teléfono
- 🪶 Sin servicio en segundo plano y sin permiso de internet

## 📦 Instalación

1. Instala el APK (ver [Compilar](#-compilar)).
2. Da el permiso **una sola vez**:

```
adb shell pm grant com.kyaaadood.mictsdood android.permission.WRITE_SECURE_SETTINGS
```

Sin PC, ejecuta el mismo comando sin `adb shell` en LADB, o en aShell You con Shizuku.

3. En vivo, activa el **inicio automático** de MiCTSDood para que actúe tras reiniciar.

## 🔧 Cómo funciona

Pone `assistant` y `voice_interaction_service` en `none`, espera 2 segundos y los devuelve a la app de Google. Equivale a elegir *Ninguno* y luego *Google* en **App de asistente digital predeterminada**.

> ⚠️ Siempre restaura **Google**. Una futura actualización de Google o vivo podría cambiar este comportamiento.

## 🛠 Compilar

En Windows con Android Studio instalado, ejecuta `compilar.bat`. Genera `MiCTSDood.apk` y, si hay un teléfono conectado con depuración USB, la instala y le da el permiso.

## 💜 Apoya

Hecho por **KyaaaDood** con Claude AI.
[GitHub](https://github.com/kyaaadood) | [Patreon](https://www.patreon.com/cw/KyaaaDood)

MiCTSDood no está afiliada a MiCTS, Google ni vivo.

## 📄 Licencia

[MIT](LICENSE)
