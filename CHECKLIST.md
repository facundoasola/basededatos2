# 🚀 Checklist de Instalación

## ☑️ Pre-requisitos

- [ ] Java JDK 11+ instalado
- [ ] Maven instalado y en PATH
- [ ] DolphinDB MySQL corriendo (verifica tu puerto configurado)
- [ ] MongoDB corriendo en puerto 27017
- [ ] Redis/Memurai corriendo en puerto 6379

## 📥 Paso 1: Descargar ObjectDB

- [ ] Ir a: https://www.objectdb.com/object/db/database/download
- [ ] Descargar el archivo ZIP
- [ ] Extraer el ZIP
- [ ] Buscar `objectdb.jar` en la carpeta `bin`
- [ ] Copiar `objectdb.jar` a `libs/` del proyecto

## ⚙️ Paso 2: Instalar ObjectDB en Maven

- [ ] Abrir CMD/PowerShell en la raíz del proyecto
- [ ] Ejecutar: `install-objectdb.bat`
- [ ] Verificar mensaje: "ObjectDB instalado correctamente!"

## 🔧 Paso 3: Configurar conexiones

- [ ] Abrir `src\main\resources\application.properties`
- [ ] Actualizar URL de DolphinDB MySQL: `sql.url=jdbc:mysql://localhost:PUERTO/poliglota` (reemplaza PUERTO)
- [ ] Actualizar usuario MySQL: `sql.user=tu_usuario`
- [ ] Actualizar contraseña MySQL: `sql.password=tu_password`
- [ ] Verificar/ajustar URIs de MongoDB y Redis si es necesario

## 🗄️ Paso 4: Crear base de datos SQL

- [ ] Conectar a MySQL: `mysql -u root -p`
- [ ] Ejecutar: `CREATE DATABASE poliglota;`
- [ ] Verificar: `SHOW DATABASES;`

## ▶️ Paso 5: Ejecutar el test

- [ ] Ejecutar: `run-test.bat`
- [ ] Verificar salida: todas las líneas deben mostrar "OK"

## ✅ Resultado esperado

```
=== Database Connection Test ===

SQL: OK
MongoDB: OK
ObjectDB: OK
Redis: OK

=== Test Completed ===
✓ All connections successful!
```

## 🆘 Si algo falla

| Error | Solución |
|-------|----------|
| `Could not load application.properties` | Verificar que el archivo exista en `src/main/resources/` |
| `Communications link failure` (SQL) | Verificar que MySQL esté corriendo y credenciales sean correctas |
| `Connection refused` (MongoDB/Redis) | Verificar que los servicios estén corriendo |
| `ObjectDB cannot be resolved` | Ejecutar nuevamente `install-objectdb.bat` |

Ver **README.md** para más detalles.

## 📝 Comandos útiles

### Verificar servicios en Windows

```cmd
REM MySQL
netstat -ano | findstr :3306

REM MongoDB
netstat -ano | findstr :27017

REM Redis
netstat -ano | findstr :6379
```

### Compilar sin ejecutar

```cmd
mvn clean compile
```

### Ejecutar sin recompilar

```cmd
mvn exec:java -Dexec.mainClass="com.dbtest.Main"
```

### Limpiar y reinstalar dependencias

```cmd
mvn clean install
```
