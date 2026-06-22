# ✅ PROBLEMA 502 BAD GATEWAY - SOLUCIONADO

## 🔴 PROBLEMA (SolucionadO)

Los endpoints `/estado/ocupados` y `/estado/disponibles` no existían en ApartamentoController.

**Errores que viste**:
```
:5173/api/apartamentos/estado/ocupados:1  Failed to load resource: the server responded with a status of 502 (Bad Gateway)
:5173/api/apartamentos/estado/disponibles:1  Failed to load resource: the server responded with a status of 502 (Bad Gateway)
```

---

## ✅ SOLUCIONES APLICADAS

### 1. Agregados nuevos endpoints a ApartamentoController

```java
@GetMapping("/estado/ocupados")
public ResponseEntity<List<Apartamento>> obtenerOcupados()

@GetMapping("/estado/disponibles")
public ResponseEntity<List<Apartamento>> obtenerDisponibles()
```

### 2. Agregada propiedad `ocupado` al modelo Apartamento

```java
@Column(name = "ocupado")
private Boolean ocupado;
```

---

## 🚀 PASOS PARA REINICIAR

### ⚠️ DETENER LOS SERVICIOS ACTUALES

1. **Cierra Terminal 1 (Backend)**
   - Presiona `Ctrl + C` en la ventana del backend
   - Escribe `exit`

2. **Cierra Terminal 2 (Frontend)**
   - Presiona `Ctrl + C` en la ventana del frontend
   - Escribe `exit`

3. **Espera 3 segundos** a que se liberen los puertos

---

### ✅ REINICIA BACKEND (Necesario hacer clean build)

**Terminal 1 - Backend:**
```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.10.7-hotspot'
cd "C:\Users\juanc\OneDrive\Escritorio\ph-app"
.\mvnw.cmd clean spring-boot:run
```

**Qué haces** `clean`:
- Borra archivos compilados anteriores
- Recompila todo desde cero
- Asegura que los cambios se incluyan

**Espera a ver:**
```
2024-03-24 XX:XX:XX.XXX  INFO XX.XXX.XXX - Started PHAppApplication in XX.XXX seconds
```

---

### ✅ REINICIA FRONTEND (Sin cambios)

**Terminal 2 - Frontend:**
```powershell
cd "C:\Users\juanc\OneDrive\Escritorio\ph-app\ph-app-frontend"
npm run dev
```

Verás:
```
VITE v8.0.1  ready in XXX ms
➜  Local:   http://localhost:5173/
```

---

### ✅ ACCEDE

```
http://localhost:5173
```

---

## ✅ VERIFICACIÓN

Si todo funciona correctamente:

### ✅ Dashboard debe mostrar datos
- [x] Apartamentos ocupados (número > 0 si hay datos)
- [x] Apartamentos disponibles (número > 0 si hay datos)
- [x] Residentes activos (número > 0 si hay datos)
- [x] Cuotas pendientes (número > 0 si hay datos)
- [x] Cuotas vencidas (número > 0 si hay datos)

### ❓ Si sigue mostrando CEROS

Significa que **la base de datos está vacía**. Necesitas cargar datos:

```sql
-- En pgAdmin 4, abre una query y ejecuta:
INSERT INTO apartamentos (apto_id, propietario, ocupado) VALUES 
(101, 'Juan Pérez', true),
(102, 'María García', false),
(103, 'Carlos López', true);
```

---

## 📋 CAMBIOS REALIZADOS

### ✅ ApartamentoController.java
```diff
+ @GetMapping("/estado/ocupados")
+ public ResponseEntity<List<Apartamento>> obtenerOcupados()

+ @GetMapping("/estado/disponibles")
+ public ResponseEntity<List<Apartamento>> obtenerDisponibles()
```

### ✅ Apartamento.java
```diff
+ @Column(name = "ocupado")
+ private Boolean ocupado;
```

---

## 🎯 ANTES vs DESPUÉS

| Aspecto | Antes ❌ | Ahora ✅ |
|---------|----------|---------|
| Endpoint `/estado/ocupados` | No existe (502) | Existe |
| Endpoint `/estado/disponibles` | No existe (502) | Existe |
| Propiedad `ocupado` | No tenía | Sí tiene |
| Dashboard | Vacío | Debe mostrar datos |

---

**¡Ahora debería funcionar!** 🎉
