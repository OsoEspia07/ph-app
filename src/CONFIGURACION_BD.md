# 🗄️ Configuración de Base de Datos

## 📋 Requisitos

- MySQL 8.0 o superior
- pgAdmin4 (opcional, para gestionar la BD visualmente)
- El proyecto Spring Boot

---

## 1️⃣ Instalar MySQL

### Windows

#### Opción A: MySQL Community Server (Recomendado)
1. Descarga desde: https://dev.mysql.com/downloads/mysql/
2. Ejecuta el instalador `.msi`
3. Durante la instalación:
   - **Config Type**: Server Machine
   - **MySQL Port**: 3306 (default)
   - **Username**: root
   - **Password**: (deja en blanco o usa una contraseña)
4. Finaliza la instalación

#### Opción B: Con Chocolatey (si ya está instalado)
```powershell
choco install mysql -y
```

---

## 2️⃣ Configurar application.properties

El archivo ya está configurado en:
```
src/main/resources/application.properties
```

**Si usaste una contraseña en MySQL, actualiza esto:**
```properties
spring.datasource.password=tu_contraseña_aqui
```

**Si no usaste contraseña, deja:**
```properties
spring.datasource.password=
```

---

## 3️⃣ Crear la Base de Datos

### Opción A: Con MySQL Command Line

1. Abre **Command Prompt** o **PowerShell**
2. Conecta a MySQL:
```bash
mysql -u root -p
```
(Presiona Enter si no tiene contraseña)

3. Ejecuta el script:
```sql
source C:\Users\juanc\OneDrive\Escritorio\ph-app\init-db.sql
```

### Opción B: Con un cliente gráfico

Si ya tienes **pgAdmin4** o **MySQL Workbench**:
1. Abre el cliente
2. Crea nueva conexión a `localhost:3306`
3. Usuario: `root`
4. Abre `init-db.sql` desde el cliente
5. Ejecuta el script

---

## 4️⃣ Verificar la Conexión

Una vez que inicies el Backend Spring Boot, si ves en los logs:

```
[main] INFO org.hibernate.engine.transaction.internal.TransactionFactoryInitiator : HHH000399: Using default transaction factory (JdbcTransactionFactory)
[main] INFO o.h.engine.jdbc.connections.internal.DriverManagerConnectionProvider : HHH000130: Pooling DataSource initialized
```

✅ **¡Significa que está conectado!**

---

## 5️⃣ Instalar pgAdmin4 (Opcional)

Para gestionar la BD visualmente:

### Windows

1. Descarga desde: https://www.pgadmin.org/download/pgadmin-4-windows/
2. Ejecuta el instalador
3. Durante la instalación:
   - **Installation mode**: Desktop mode (más simple)
4. Abre pgAdmin4

**Nota:** pgAdmin4 es para PostgreSQL. Para MySQL usa:
- **MySQL Workbench** (oficial de MySQL): https://dev.mysql.com/downloads/workbench/
- **DBeaver** (gratuito, versátil): https://dbeaver.io/

### Usar MySQL Workbench (Recomendado para MySQL)

1. Descarga desde: https://dev.mysql.com/downloads/workbench/
2. Instala
3. Abre y crea conexión:
   - **Connection Name**: ph-app
   - **Hostname**: localhost
   - **Port**: 3306
   - **Username**: root
   - **Password**: (tu contraseña)
4. Haz clic en la conexión para conectar
5. Abre `File → Open SQL Script` y selecciona `init-db.sql`

---

## 6️⃣ Script SQL Incluido

El archivo `init-db.sql` contiene:

✅ Creación de la BD `ph_db`
✅ Creación de 3 tablas (apartamentos, residentes, cuotas)
✅ 6 apartamentos de ejemplo
✅ 6 residentes de ejemplo
✅ 12 cuotas de ejemplo (algunas pagadas, pendientes, vencidas)
✅ Consultas de verificación

---

## 7️⃣ Datos de Ejemplo Incluidos

### Apartamentos
```
Bloque A: 101, 102, 103
Bloque B: 201, 202
Bloque C: 301
```

### Residentes
- Juan García (Propietario) → Apto 101
- María López (Inquilino) → Apto 101
- Carlos Rodríguez (Propietario) → Apto 102
- Ana Martínez (Inquilino) → Apto 102
- Pedro Sánchez (Propietario) → Apto 201
- Laura Fernández (Propietario) → Apto 301

### Cuotas de Ejemplo
- Algunas **PAGADAS** (marzo, abril)
- Algunas **PENDIENTES** (mayo)
- Algunas **VENCIDAS** (junio)

---

## 8️⃣ Iniciar la Aplicación

### En NetBeans

1. Click derecho en el proyecto
2. **Run** → o presiona **F6**
3. La aplicación se abre en `http://localhost:8080`

### Logs esperados

```
[main] INFO com.ph.phapp.PHAppApplication : Starting PHAppApplication
[main] INFO o.s.b.w.embedded.tomcat.TomcatWebServer : Tomcat initialized
[main] INFO o.s.b.w.embedded.tomcat.TomcatWebServer : Tomcat started on port(s): 8080
```

---

## 9️⃣ Probar los Endpoints

Una vez que el backend esté corriendo, puedes probar en:

### Con Postman

1. **GET** → `http://localhost:8080/api/apartamentos`
2. **GET** → `http://localhost:8080/api/residentes`
3. **GET** → `http://localhost:8080/api/cuotas/estado/pendientes`

Deberías ver los datos de ejemplo en JSON.

### Con cURL (PowerShell)

```powershell
# Ver todos los apartamentos
curl http://localhost:8080/api/apartamentos | ConvertFrom-Json | ConvertTo-Json

# Ver cuotas pendientes
curl http://localhost:8080/api/cuotas/estado/pendientes | ConvertFrom-Json | ConvertTo-Json
```

---

## 🚨 Solucionar Problemas

### "Cannot find database"
- ✓ Verifica que MySQL está corriendo
- ✓ Ejecuta el script `init-db.sql`
- ✓ Verifica la contraseña en `application.properties`

### "Connection refused"
- ✓ MySQL no está corriendo
- ✓ En Windows: abre Service Manager y verifica que el servicio MySQL está activo

### "Port 3306 already in use"
- ✓ Otro servicio usa el puerto
- ✓ Cambia el puerto en `application.properties`

---

## 📚 Próximos Pasos

1. ✅ Backend configurado y corriendo
2. ⏳ React Frontend (tú lo harás con otra IA)
3. ⏳ Integración Backend-Frontend
4. ⏳ Agregar validaciones
5. ⏳ Autenticación JWT

¡Tu backend está listo para conectarse con React! 🚀
