# 🚀 Guía de Ejecución: Backend + Frontend

## 📁 Ubicaciones

```
Backend:  C:\Users\juanc\OneDrive\Escritorio\ph-app
Frontend: C:\Users\juanc\OneDrive\Escritorio\ph-app\ph-app-frontend
```

---

## ✅ Requisitos Previos

### Backend
- ✅ Java 17 o superior
- ✅ Maven (mvnw.cmd incluido)
- ✅ MySQL corriendo
- ✅ script `init-db.sql` ejecutado

### Frontend
- ✅ Node.js 16+ (LTS recomendado)
- ✅ npm 8+ (incluido con Node.js)
- ✅ Dependencias instaladas (`npm install` ya ejecutado)

---

## 1️⃣ Verificar MySQL

Una vez que tengas MySQL instalado:

```bash
# En Command Prompt o PowerShell
mysql -u root -p
# (Presiona Enter si no tiene contraseña)
```

Ejecuta el script:
```sql
source C:\Users\juanc\OneDrive\Escritorio\ph-app\init-db.sql
# O en Windows:
source C:/Users/juanc/OneDrive/Escritorio/ph-app/init-db.sql
```

Verifica que la BD se creó:
```sql
SHOW DATABASES;
USE ph_db;
SHOW TABLES;
```

---

## 2️⃣ Iniciar Backend (Spring Boot)

### Opción A: Desde NetBeans (Recomendado)

1. Abre NetBeans
2. **File → Open Project**
3. Selecciona: `C:\Users\juanc\OneDrive\Escritorio\ph-app`
4. Click derecho en el proyecto → **Run**
5. O presiona **F6**

Deberías ver en la consola:
```
[main] INFO o.s.b.w.embedded.tomcat.TomcatWebServer : Tomcat started on port(s): 8080
```

### Opción B: Desde PowerShell

```powershell
cd C:\Users\juanc\OneDrive\Escritorio\ph-app

# Compilar
.\mvnw.cmd clean compile

# Ejecutar
.\mvnw.cmd spring-boot:run
```

**Espera a ver:**
```
[main] INFO com.ph.phapp.PHAppApplication : Started PHAppApplication
```

---

## 3️⃣ Iniciar Frontend (React + Vite)

En **otra terminal** (PowerShell o CMD):

```powershell
cd C:\Users\juanc\OneDrive\Escritorio\ph-app\ph-app-frontend

# Si es la primera vez, instala dependencias
npm install

# Inicia el servidor de desarrollo
npm run dev
```

Deberías ver:
```
  VITE v8.0.1  ready in 123 ms
  
  ➜  Local:   http://localhost:5173/
  ➜  press h to show help
```

---

## 📂 Terminal Setup Recomendado

Para desarrollo, usa **dos ventanas de PowerShell/CMD**:

**Ventana 1 - Backend:**
```powershell
cd C:\Users\juanc\OneDrive\Escritorio\ph-app
.\mvnw.cmd spring-boot:run
# Port: 8080
```

**Ventana 2 - Frontend:**
```powershell
cd C:\Users\juanc\OneDrive\Escritorio\ph-app\ph-app-frontend
npm run dev
# Port: 5173
```

---

## 🌐 Acceder a la Aplicación

Abre tu navegador en:
```
http://localhost:5173/
```

Deberías ver:
- ✅ **Dashboard** con datos de ejemplo
- ✅ **Sidebar** con navegación
- ✅ Vista de **Apartamentos**, **Residentes**, **Cuotas**

---

## 🔗 URLs Disponibles

### Backend (Rest API)
```
http://localhost:8080/api/apartamentos
http://localhost:8080/api/residentes
http://localhost:8080/api/cuotas
```

### Frontend
```
http://localhost:5173/                → Dashboard
http://localhost:5173/apartamentos    → Lista de Apartamentos
http://localhost:5173/residentes      → Lista de Residentes
http://localhost:5173/cuotas          → Lista de Cuotas
```

---

## 📊 Probar la Conexión

### Con el Frontend

1. Abre `http://localhost:5173`
2. Ve a **Apartamentos** → debes ver los 6 apartamentos de ejemplo
3. Ve a **Residentes** → debes ver los 6 residentes
4. Ve a **Cuotas** → debes ver las 12 cuotas

Si ves los datos ✅ = **Backend y Frontend conectados correctamente**

### Con cURL (Backend solo)

```powershell
# Desde PowerShell
curl http://localhost:8080/api/apartamentos | ConvertFrom-Json | ConvertTo-Json
```

---

## 🐛 Troubleshooting

### Error: "Cannot GET http://localhost:5173/"
- ✓ Verifica que ejecutaste `npm run dev` en la carpeta frontend
- ✓ Espera 2-3 segundos para que Vite inicie

### Error: "Failed to fetch apartamentos"
- ✓ El Backend no está corriendo → Ejecuta en NetBeans o `mvnw spring-boot:run`
- ✓ MySQL no está corriendo
- ✓ Verifica `application.properties` tiene credenciales correctas

### Error en consola: "CORS error"
- ✓ El backend está rechazando peticiones del frontend
- ✓ Verifica que los Controllers tienen `@CrossOrigin(origins = "*")`
- ✓ (Ya está configurado en tu proyecto)

### Error: "No database selected"
- ✓ El script `init-db.sql` no se ejecutó
- ✓ Ejecuta el script en MySQL

---

## 📈 Orden Recomendado para Desarrollo

1. **MySQL corriendo** ✅
2. **Backend en NetBeans** (F6) o terminal (mvnw) ✅
3. **Frontend en otra terminal** (`npm run dev`) ✅
4. **Abre http://localhost:5173** en el navegador ✅

---

## 🎯 Próximos Pasos Después de Funcionando

1. ✅ Backend y Frontend conectados
2. ⏳ Agregar validaciones en Frontend
3. ⏳ Agregar formularios para crear/editar
4. ⏳ Agregar autenticación JWT
5. ⏳ Desplegar en servidor (Heroku, Railway, AWS, etc)

---

## 📝 Notas Importantes

- **No cierres ninguna ventana** mientras desarrollas
- **Si cambias el Backend**, guarda y recarga el Frontend (F5 en el navegador)
- **Si cambias el Frontend**, Vite se recarga automáticamente
- **Base de datos MySQL** debe estar corriendo siempre

---

¡Tu aplicación está lista para funcionar! 🚀
