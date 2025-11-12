# 🔑 Credenciales de Prueba - Sistema de Autenticación

---

| Username | Password | Rol | Estado | Saldo | Crédito | Disponible | Permisos |
|----------|----------|-----|--------|-------|---------|------------|----------|
| admin | 123 | ADMIN | ✅ | N/A | N/A | N/A | 11/11 (100%) |
| mgarcia | 789 | OPERADOR | ✅ | N/A | N/A | N/A | 8/11 (73%) |
| jperez | 456 | USUARIO | ✅ | N/A | N/A | N/A | 4/11 (36%) |
| lrodriguez | 012 | CLIENTE | ✅ | N/A | N/A | N/A | 2/11 (18%) |
| asanchez | 345 | USUARIO | ❌ | N/A | N/A | N/A | 0/11 (0%) |
| **cliente_rico** | **rico123** | **CLIENT** | ✅ | **$15,000** | **$20,000** | **$35,000** | **8 consultas** |
| **cliente_credito** | **credito123** | **CLIENT** | ✅ | **$300** | **$5,000** | **$5,300** | **8 consultas** |
| **cliente** | **cliente123** | **CLIENT** | ✅ | **$50** | **$100** | **$150** | **8 consultas** |

---

## 💳 Tabla de Costos de Consultas

| Opción | Descripción | Costo | Cliente Rico | Cliente Crédito | Cliente Pobre |
|--------|-------------|-------|--------------|-----------------|---------------|
| 8 | Consultar Caché Redis | $100.00 | ✅ Paga | ✅ Paga | ⚠️ Usa crédito |
| 14 | Ver Alertas MongoDB | $200.00 | ✅ Paga | ✅ Paga | ❌ Rechazado |
| 7 | Ver Estadísticas Sensores | $250.00 | ✅ Paga | ⚠️ Usa crédito | ❌ Rechazado |
| 18 | Informe Max/Min Sensores | $500.00 | ✅ Paga | ⚠️ Usa crédito | ❌ Rechazado |
| 20 | Consulta Rango Fechas | $750.00 | ✅ Paga | ⚠️ Usa crédito | ❌ Rechazado |
| 23 | Estadísticas País/Zona | $1,000.00 | ✅ Paga | ⚠️ Usa crédito | ❌ Rechazado |
| 21 | Reporte Mensualizado | $1,200.00 | ✅ Paga | ⚠️ Usa crédito | ❌ Rechazado |
| 22 | Reporte Anualizado | $1,500.00 | ✅ Paga | ⚠️ Usa crédito | ❌ Rechazado |

**Leyenda:**
- ✅ **Paga**: Tiene saldo suficiente, factura PAGADA
- ⚠️ **Usa crédito**: Saldo insuficiente pero crédito disponible, factura PENDIENTE, saldo queda negativo
- ❌ **Rechazado**: Saldo + crédito insuficiente, consulta no se ejecuta

---

---

