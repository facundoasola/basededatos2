package com.dbtest.dao.mongo;

import com.dbtest.db.MongoConnectionManager;
import com.dbtest.model.mongo.Message;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.mongodb.client.model.Filters.*;

/**
 * DAO para la colección Message en MongoDB.
 * Maneja mensajes internos entre usuarios del sistema.
 */
public class MessageDAO {
    private static final String COLLECTION_NAME = "message";
    private MongoCollection<Document> collection;

    public MessageDAO() {
        MongoDatabase database = MongoConnectionManager.getDatabase();
        this.collection = database.getCollection(COLLECTION_NAME);
    }

    /**
     * Elimina la colección completa (para reinicialización).
     */
    public void dropCollection() {
        collection.drop();
        System.out.println("Colección '" + COLLECTION_NAME + "' eliminada.");
    }

    /**
     * Inserta un documento Message en la colección.
     */
    public void insert(Message message) {
        Document doc = messageToDocument(message);
        collection.insertOne(doc);
    }

    /**
     * Inserta datos de muestra en la colección.
     */
    public void insertSampleData() {
        System.out.println("\n=== Insertando datos de muestra en Message ===");

        List<Message> messageList = new ArrayList<>();

        // Mensaje 1: Privado de USR-101 a USR-102
        messageList.add(createMessage("USR-101", "USR-102", "privado",
            "Hola, ¿has revisado las alertas del sensor SENSOR-001?", new Date()));

        // Mensaje 2: Privado de USR-102 a USR-101
        messageList.add(createMessage("USR-102", "USR-101", "privado",
            "Sí, ya lo revisé. La temperatura está muy alta en Madrid.", new Date()));

        // Mensaje 3: Grupal - Grupo Admin/Operadores (admin, jperez, mgarcia)
        Message msg3 = createMessage("admin", null, "grupal",
            "Recordatorio: Mañana tenemos mantenimiento programado de sensores.", new Date());
        msg3.setParticipantesGrupo(java.util.Arrays.asList("admin", "jperez", "mgarcia"));
        messageList.add(msg3);

        // Mensaje 4: Privado de admin a jperez
        messageList.add(createMessage("admin", "jperez", "privado",
            "Necesito acceso al proceso PROC-004 para revisar el error.", new Date()));

        // Mensaje 5: Grupal - Grupo Técnico (jperez, mgarcia, lrodriguez)
        Message msg5 = createMessage("jperez", null, "grupal",
            "Nueva versión del sistema disponible. Por favor actualicen sus clientes.", new Date());
        msg5.setParticipantesGrupo(java.util.Arrays.asList("jperez", "mgarcia", "lrodriguez"));
        messageList.add(msg5);

        // Mensaje 6: Privado de mgarcia a jperez
        messageList.add(createMessage("mgarcia", "jperez", "privado",
            "El reporte mensual ya está listo. Te lo envío por correo.", new Date()));
        
        // Mensaje 7: Grupal - Todos los usuarios (admin, jperez, mgarcia, lrodriguez)
        Message msg7 = createMessage("admin", null, "grupal",
            "Reunión general este viernes a las 15:00. Es obligatoria.", new Date());
        msg7.setParticipantesGrupo(java.util.Arrays.asList("admin", "jperez", "mgarcia", "lrodriguez"));
        messageList.add(msg7);

        for (Message msg : messageList) {
            insert(msg);
        }

        System.out.println("✓ " + messageList.size() + " documentos insertados en Message.");
    }

    /**
     * Obtiene todos los documentos de la colección.
     */
    public List<Message> findAll() {
        List<Message> result = new ArrayList<>();
        for (Document doc : collection.find()) {
            result.add(documentToMessage(doc));
        }
        return result;
    }

    /**
     * Busca mensajes por destinatario.
     */
    public List<Message> findByDestinatario(String destinatarioId) {
        List<Message> result = new ArrayList<>();
        for (Document doc : collection.find(eq("destinatarioId", destinatarioId))) {
            result.add(documentToMessage(doc));
        }
        return result;
    }

    /**
     * Busca mensajes por tipo (privado o grupal).
     */
    public List<Message> findByTipo(String tipo) {
        List<Message> result = new ArrayList<>();
        for (Document doc : collection.find(eq("tipo", tipo))) {
            result.add(documentToMessage(doc));
        }
        return result;
    }

    /**
     * Obtiene los chats grupales únicos donde participa un usuario.
     * Retorna un mensaje representativo de cada grupo.
     */
    public List<Message> findGruposDelUsuario(String usuarioId) {
        List<Message> todosGrupales = findByTipo("grupal");
        List<Message> gruposDelUsuario = new ArrayList<>();
        
        // Agrupa por lista de participantes única
        java.util.Set<String> gruposVistos = new java.util.HashSet<>();
        
        for (Message msg : todosGrupales) {
            if (msg.getParticipantesGrupo() != null && 
                msg.getParticipantesGrupo().contains(usuarioId)) {
                
                // Crear una clave única para este grupo ordenando los participantes
                java.util.List<String> participantesOrdenados = new java.util.ArrayList<>(msg.getParticipantesGrupo());
                java.util.Collections.sort(participantesOrdenados);
                String claveGrupo = String.join(",", participantesOrdenados);
                
                if (!gruposVistos.contains(claveGrupo)) {
                    gruposVistos.add(claveGrupo);
                    gruposDelUsuario.add(msg);
                }
            }
        }
        
        return gruposDelUsuario;
    }

    /**
     * Imprime todos los mensajes en formato legible.
     */
    public void printAll() {
        List<Message> mensajes = findAll();
        System.out.println("\n=== Lista de Mensajes (" + mensajes.size() + " documentos) ===");
        for (Message msg : mensajes) {
            System.out.println(msg);
        }
    }

    // ========== Métodos de conversión ==========

    private Message createMessage(String remitenteId, String destinatarioId, 
                                  String tipo, String contenido, Date fechaEnvio) {
        Message msg = new Message();
        msg.setId(new ObjectId());
        msg.setRemitenteId(remitenteId);
        msg.setDestinatarioId(destinatarioId);
        msg.setTipo(tipo);
        msg.setContenido(contenido);
        msg.setFechaEnvio(fechaEnvio);
        return msg;
    }

    private Document messageToDocument(Message msg) {
        Document doc = new Document("_id", msg.getId())
            .append("remitenteId", msg.getRemitenteId())
            .append("tipo", msg.getTipo())
            .append("contenido", msg.getContenido())
            .append("fechaEnvio", msg.getFechaEnvio());

        // destinatarioId puede ser null para mensajes grupales
        if (msg.getDestinatarioId() != null) {
            doc.append("destinatarioId", msg.getDestinatarioId());
        }

        // participantesGrupo solo para mensajes grupales
        if (msg.getParticipantesGrupo() != null && !msg.getParticipantesGrupo().isEmpty()) {
            doc.append("participantesGrupo", msg.getParticipantesGrupo());
        }

        return doc;
    }

    private Message documentToMessage(Document doc) {
        Message msg = new Message();
        msg.setId(doc.getObjectId("_id"));
        msg.setRemitenteId(doc.getString("remitenteId"));
        msg.setDestinatarioId(doc.getString("destinatarioId")); // puede ser null
        msg.setTipo(doc.getString("tipo"));
        msg.setContenido(doc.getString("contenido"));
        msg.setFechaEnvio(doc.getDate("fechaEnvio"));
        
        // participantesGrupo puede ser null
        @SuppressWarnings("unchecked")
        List<String> participantes = (List<String>) doc.get("participantesGrupo");
        msg.setParticipantesGrupo(participantes);
        
        return msg;
    }
}
