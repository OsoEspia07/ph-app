# 🏢 Guía de Transformación: Clínica → Propiedad Horizontal

## ✅ Cambios Realizados

- ✓ Actualizado `pom.xml`: Group ID `com.ph`, Artifact ID `ph-app`
- ✓ Renombrado paquete principal: `com.clinica.clinica_app` → `com.ph.phapp`
- ✓ Actualizada clase principal: `ClinicaAppApplication` → `PHAppApplication`
- ✓ Actualizado archivo de propiedades: `spring.application.name=ph-app`
- ✓ Renombrados tests: `ClinicaAppApplicationTests` → `PHAppApplicationTests`

---

## 📚 Próximos Pasos: Estructura Recomendada

Una aplicación de Propiedad Horizontal típicamente maneja:

### 1. **Modelos (Entities)**
Crea carpeta `src/main/java/com/ph/phapp/model/` con:

```java
@Entity
public class Apartamento {
    @Id
    private Long id;
    private String numero;      // Ej: "101", "202"
    private Double area;        // Área en m²
    private String bloque;      // Ej: "A", "B", "C"
    private Boolean ocupado;
    private LocalDateTime fechaRegistro;
    // getters y setters
}
```

```java
@Entity
public class Residente {
    @Id
    private Long id;
    private String nombre;
    private String email;
    private String telefono;
    @ManyToOne
    private Apartamento apartamento;
    private String roles;      // inquilino, propietario, administrador
    // getters y setters
}
```

```java
@Entity
public class Cuota {
    @Id
    private Long id;
    private Double monto;
    private LocalDate mesPago;
    @ManyToOne
    private Apartamento apartamento;
    private String estado;     // PAGADA, PENDIENTE, VENCIDA
    private LocalDateTime fechaCreacion;
    // getters y setters
}
```

```java
@Entity
public class Servicio {
    @Id
    private Long id;
    private String nombre;     // "Agua", "Luz", "Gas", "Vigilancia"
    private Double costo;
    private String descripcion;
    // getters y setters
}
```

### 2. **Repositories**
Crea carpeta `src/main/java/com/ph/phapp/repository/` con interfaces que extienda `JpaRepository`:

```java
public interface ApartamentoRepository extends JpaRepository<Apartamento, Long> {
    List<Apartamento> findByBloque(String bloque);
    List<Apartamento> findByOcupado(Boolean ocupado);
}
```

### 3. **Services**
Crea carpeta `src/main/java/com/ph/phapp/service/` con la lógica de negocio:

```java
@Service
public class CuotaService {
    @Autowired
    private CuotaRepository cuotaRepository;
    
    public void generarCuotasMensuales() {
        // Lógica para generar cuotas
    }
    
    public void registrarPago(Long cuotaId) {
        // Registrar pago
    }
    
    public List<Cuota> obtenerCuotasPendientes() {
        // Obtener cuotas sin pagar
    }
}
```

### 4. **Controllers**
Crea carpeta `src/main/java/com/ph/phapp/controller/` con endpoints REST:

```java
@RestController
@RequestMapping("/api/apartamentos")
public class ApartamentoController {
    @Autowired
    private ApartamentoService apartamentoService;
    
    @GetMapping
    public List<Apartamento> listarApartamentos() { }
    
    @PostMapping
    public Apartamento crearApartamento(@RequestBody Apartamento apartamento) { }
    
    @GetMapping("/{id}")
    public Apartamento obtenerApartamento(@PathVariable Long id) { }
}
```

---

## 🔧 Pasos Implementación Recomendada

1. **Crear Models**: Apartamento, Residente, Cuota, Servicio
2. **Crear Repositories**: JPA Repositories para cada entidad
3. **Configurar Base de Datos**: En `application.properties`
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/ph_db
   spring.datasource.username=root
   spring.datasource.password=password
   spring.jpa.hibernate.ddl-auto=update
   spring.jpa.show-sql=true
   ```
4. **Crear Services**: Lógica de negocio
5. **Crear Controllers**: Endpoints REST
6. **Agregar Tests**: Para cada servicio

---

## 💡 Funcionalidades Clave

- 🔐 **Autenticación**: Spring Security ya está configurado
- 📊 **Reportes de Cuotas**: Listar cuotas pendientes, pagadas, vencidas
- 👥 **Gestión de Residentes**: CRUD de apartamentos y residentes
- 📝 **Validaciones**: Con `spring-boot-starter-validation` ya incluido
- 📅 **Auditoría**: JPA con fechas de creación/modificación

---

## 📦 Dependencias ya Incluidas

- ✅ Spring Boot Data JPA (para base de datos)
- ✅ Spring Security (para seguridad)
- ✅ Validation (para validar datos)
- ✅ Web MVC (para APIs REST)

¿Quieres que te ayude a crear alguno de estos componentes? 🚀
