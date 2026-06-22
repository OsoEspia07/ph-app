# 🚀 GUÍA DE INICIO - ph-app

## 🔧 Requisitos

✅ Java 21 (Eclipse Adoptium)  
✅ Node.js v18+  
✅ PostgreSQL con BD `prados_country` creada  
✅ npm instalado  

---

## 📌 PROBLEMAS SOLUCIONADOS

### ❌ JAVA_HOME no definido
**Solución**: Configurado automáticamente en los scripts.

### ❌ Usuario/Contraseña al acceder
**Solución**: Deshabilitado HTTP Basic Auth en Spring Security.

### ❌ Puerto 5173 ocupado
**Solución**: Vite usa automáticamente el siguiente puerto disponible (5174, 5175, etc).

---

## ✅ OPCIÓN 1: Usar script batch (MÁS FÁCIL)

### Paso 1: Ejecutar script
```
DOBLE CLIC en:
C:\Users\juanc\OneDrive\Escritorio\ph-app\INICIAR_CON_JAVA_HOME.bat
```

**Qué hace**:
- ✅ Configura `JAVA_HOME` automáticamente
- ✅ Inicia Backend en otra ventana
- ✅ Inicia Frontend en otra ventana
- ✅ Abre el navegador automáticamente

### Paso 2: Esperar a que carguen
```
Backend:  http://localhost:8080 (4-5 segundos)
Frontend: http://localhost:5173 (2-3 segundos)
```

### Paso 3: Acceder
```
El navegador se abrirá automáticamente en http://localhost:5173
Si no, abre manualmente: http://localhost:5173
```

---

## ✅ OPCIÓN 2: Manual (PowerShell)

### Terminal 1 - Backend:
```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.10.7-hotspot'
cd "C:\Users\juanc\OneDrive\Escritorio\ph-app"
.\mvnw.cmd spring-boot:run
```

Espera a que veas:
```
Started PHAppApplication in X.XXX seconds
```

### Terminal 2 - Frontend:
```powershell
cd "C:\Users\juanc\OneDrive\Escritorio\ph-app\ph-app-frontend"
npm run dev
```

Verás:
```
VITE v8.0.1  ready in XXX ms
➜  Local:   http://localhost:5173/
```

### Acceder:
```
http://localhost:5173
```

---

## 🔍 VERIFICACIÓN

| Servicio | URL | Estado |
|----------|-----|--------|
| Frontend | http://localhost:5173 | ✅ Debe mostrar UI sin pedir usuario |
| Backend | http://localhost:8080/api/apartamentos | ✅ Debe devolver JSON |
| BD | PostgreSQL `prados_country` | ✅ Debe tener datos |

---

## ❌ SI HAY PROBLEMAS

### "No se puede acceder a este sitio - ERR_CONNECTION_REFUSED"
- ✅ Backend no está corriendo
- Solución: Inicia backend desde Terminal 1

### "JAVA_HOME not defined"
- ✅ No configuraste la variable
- Solución: Usa el script batch `INICIAR_CON_JAVA_HOME.bat`

### "Puerto 5173 está en uso"
- ✅ Hay otra instancia de npm corriendo
- Solución: `netstat -ano | findstr :5173` y `taskkill /PID XXX /F`

### "Pide usuario/contraseña al acceder"
- ✅ Spring Security aún pide Basic Auth
- Solución: Ya está deshabilitado, recarga la página (F5)

### BD vacía / No muestra datos
- ✅ La BD no tiene datos
- Solución: Carga el script `init-db.sql` en pgAdmin 4

---

## 📋 ESTADO ACTUAL

- ✅ Frontend en puerto **5173** (o siguiente disponible)
- ✅ Backend en puerto **8080**
- ✅ CORS configurado para todos los puertos 5173-5175
- ✅ HTTP Basic Auth deshabilitado
- ✅ Proxy de Vite redirige `/api/*` → `http://localhost:8080/api/*`
- ✅ Base de datos PostgreSQL lista
