package com.dbtest.dao;

import java.util.*;

/**
 * Gestor de permisos basado en roles (RBAC - Role-Based Access Control).
 * Define qué acciones puede realizar cada rol en el sistema.
 * 
 * Arquitectura:
 * - ADMIN: Acceso completo a todas las funcionalidades (sin cobro)
 * - OPERADOR: Puede gestionar sensores, procesos y ver datos operativos (sin cobro)
 * - USUARIO: Solo lectura de datos generales (sin cobro)
 * - CLIENT: Clientes externos con acceso a consultas (CON COBRO AUTOMÁTICO)
 * 
 * Diferencia entre USUARIO y CLIENT:
 * - USUARIO: Empleados/usuarios internos → acceso gratuito
 * - CLIENT: Clientes externos → se les cobra por cada consulta realizada
 */
public class PermissionManager {
    
    // Definición de acciones del sistema
    public static final String VER_ESTADO_SISTEMA = "VER_ESTADO_SISTEMA";
    public static final String REGISTRAR_MEDICION = "REGISTRAR_MEDICION";
    public static final String VER_ESTADISTICAS_SENSORES = "VER_ESTADISTICAS_SENSORES";
    public static final String CONSULTAR_CACHE_REDIS = "CONSULTAR_CACHE_REDIS";
    public static final String VER_PROCESOS_OBJECTDB = "VER_PROCESOS_OBJECTDB";
    public static final String CREAR_PROCESO_OBJECTDB = "CREAR_PROCESO_OBJECTDB";
    public static final String VER_HISTORIAL_EJECUCIONES = "VER_HISTORIAL_EJECUCIONES";
    public static final String VER_USUARIOS = "VER_USUARIOS";
    public static final String VER_FACTURAS = "VER_FACTURAS";
    public static final String VER_MENSAJES = "VER_MENSAJES";
    public static final String ENVIAR_MENSAJE = "ENVIAR_MENSAJE";
    public static final String VER_ALERTAS = "VER_ALERTAS";
    public static final String VER_SESIONES_ACTIVAS = "VER_SESIONES_ACTIVAS";
    public static final String REGISTRAR_FACTURA = "REGISTRAR_FACTURA";
    
    // Matriz de permisos: Rol -> Lista de acciones permitidas
    private static final Map<String, Set<String>> PERMISOS_POR_ROL = new HashMap<>();
    
    static {
        // ========== ROL: ADMIN (Acceso Total) ==========
        Set<String> permisosAdmin = new HashSet<>();
        permisosAdmin.add(VER_ESTADO_SISTEMA);
        permisosAdmin.add(REGISTRAR_MEDICION);
        permisosAdmin.add(VER_ESTADISTICAS_SENSORES);
        permisosAdmin.add(CONSULTAR_CACHE_REDIS);
        permisosAdmin.add(VER_PROCESOS_OBJECTDB);
        permisosAdmin.add(CREAR_PROCESO_OBJECTDB);
        permisosAdmin.add(VER_HISTORIAL_EJECUCIONES);
        permisosAdmin.add(VER_USUARIOS);
        permisosAdmin.add(VER_FACTURAS);
        permisosAdmin.add(VER_MENSAJES);
        permisosAdmin.add(ENVIAR_MENSAJE);
        permisosAdmin.add(VER_ALERTAS);
        permisosAdmin.add(VER_SESIONES_ACTIVAS);
        permisosAdmin.add(REGISTRAR_FACTURA);
        PERMISOS_POR_ROL.put("ADMIN", permisosAdmin);
        
        // ========== ROL: OPERADOR (Gestión Operativa) ==========
        Set<String> permisosOperador = new HashSet<>();
        permisosOperador.add(VER_ESTADO_SISTEMA);
        permisosOperador.add(REGISTRAR_MEDICION);
        permisosOperador.add(VER_ESTADISTICAS_SENSORES);
        permisosOperador.add(CONSULTAR_CACHE_REDIS);
        permisosOperador.add(VER_PROCESOS_OBJECTDB);
        permisosOperador.add(CREAR_PROCESO_OBJECTDB);
        permisosOperador.add(VER_HISTORIAL_EJECUCIONES);
        permisosOperador.add(VER_MENSAJES);
        permisosOperador.add(ENVIAR_MENSAJE);
        permisosOperador.add(VER_ALERTAS);
        PERMISOS_POR_ROL.put("OPERADOR", permisosOperador);
        
        // ========== ROL: USUARIO (Solo Lectura General - Sin Cobro) ==========
        Set<String> permisosUsuario = new HashSet<>();
        permisosUsuario.add(VER_ESTADO_SISTEMA);
        permisosUsuario.add(VER_ESTADISTICAS_SENSORES);
        permisosUsuario.add(CONSULTAR_CACHE_REDIS);
        permisosUsuario.add(VER_MENSAJES);
        permisosUsuario.add(ENVIAR_MENSAJE);
        permisosUsuario.add(VER_ALERTAS);
        PERMISOS_POR_ROL.put("USUARIO", permisosUsuario);
        
        // ========== ROL: CLIENT (Cliente Externo - Con Cobro Automático) ==========
        // Los CLIENT son clientes externos que pagan por cada consulta realizada
        // Tienen los mismos permisos de consulta que USUARIO, pero se les cobra
        Set<String> permisosCliente = new HashSet<>();
        permisosCliente.add(VER_ESTADO_SISTEMA);
        permisosCliente.add(VER_ESTADISTICAS_SENSORES);  // ← SE COBRA
        permisosCliente.add(CONSULTAR_CACHE_REDIS);      // ← SE COBRA
        permisosCliente.add(VER_ALERTAS);                // ← SE COBRA
        permisosCliente.add(VER_FACTURAS);               // Ver sus propias facturas (sin cobro)
        permisosCliente.add(VER_MENSAJES);               // Ver sus mensajes (sin cobro)
        permisosCliente.add(ENVIAR_MENSAJE);             // Enviar mensajes (sin cobro)
        PERMISOS_POR_ROL.put("CLIENT", permisosCliente);
    }
    
    /**
     * Verifica si un rol tiene permiso para realizar una acción.
     * 
     * @param rol el nombre del rol (ADMIN, OPERADOR, USUARIO, CLIENTE)
     * @param accion la acción a verificar (constantes definidas en esta clase)
     * @return true si el rol tiene permiso, false en caso contrario
     */
    public static boolean tienePermiso(String rol, String accion) {
        if (rol == null || accion == null) {
            return false;
        }
        
        Set<String> permisos = PERMISOS_POR_ROL.get(rol.toUpperCase());
        if (permisos == null) {
            return false;
        }
        
        return permisos.contains(accion);
    }
    
    /**
     * Obtiene todas las acciones permitidas para un rol.
     * 
     * @param rol el nombre del rol
     * @return conjunto de acciones permitidas
     */
    public static Set<String> obtenerPermisos(String rol) {
        if (rol == null) {
            return Collections.emptySet();
        }
        
        Set<String> permisos = PERMISOS_POR_ROL.get(rol.toUpperCase());
        return permisos != null ? new HashSet<>(permisos) : Collections.emptySet();
    }
    
    /**
     * Imprime la matriz de permisos completa (útil para debugging).
     */
    public static void imprimirMatrizPermisos() {
        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
        System.out.println("║         MATRIZ DE PERMISOS - RBAC SYSTEM                  ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝\n");
        
        for (String rol : Arrays.asList("ADMIN", "OPERADOR", "USUARIO", "CLIENT")) {
            System.out.println("🔐 ROL: " + rol);
            System.out.println("─".repeat(60));
            
            Set<String> permisos = PERMISOS_POR_ROL.get(rol);
            if (permisos != null && !permisos.isEmpty()) {
                for (String permiso : permisos) {
                    System.out.println("   ✅ " + permiso);
                }
            } else {
                System.out.println("   ❌ Sin permisos asignados");
            }
            System.out.println();
        }
    }
    
    /**
     * Genera un mensaje de acceso denegado.
     * 
     * @param rol el rol del usuario
     * @param accion la acción que intentó realizar
     * @return mensaje formateado
     */
    public static String mensajeAccesoDenegado(String rol, String accion) {
        return String.format(
            "\n❌ ACCESO DENEGADO\n" +
            "   Tu rol: %s\n" +
            "   Acción solicitada: %s\n" +
            "   Esta función requiere permisos superiores.\n",
            rol, accion
        );
    }
}
