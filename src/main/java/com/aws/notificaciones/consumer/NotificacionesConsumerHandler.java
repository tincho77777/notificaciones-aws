package com.aws.notificaciones.consumer;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.aws.notificaciones.models.Transaccion;
import com.google.gson.Gson;

public class NotificacionesConsumerHandler implements RequestHandler<SQSEvent, Void> {

	private final Gson gson = new Gson();

	//SQSEvent: Esta vez, el evento de entrada es de tipo SQSEvent. Este objeto contiene una lista de mensajes que la
	// cola de SQS ha entregado a nuestra función.
	//handleRequest(SQSEvent event, Context context): Este método se ejecutará automáticamente cada vez que haya nuevos
	// mensajes en la cola. Recibe el evento de SQS como entrada y no necesita devolver nada (Void).
	@Override
	public Void handleRequest(SQSEvent event, Context context) {

		// La información relevante viene en el evento de SQS
		context.getLogger().log("Recibiendo " + event.getRecords().size() + " mensajes de SQS");

		// Itera sobre cada mensaje en el evento
		for (SQSEvent.SQSMessage meesage : event.getRecords()) {

			// El cuerpo del mensaje es el contenido que enviamos desde el Producer
			var messageBody = meesage.getBody();

			context.getLogger().log("Procesando mensaje con ID: " + meesage.getMessageId());
			context.getLogger().log("Cuerpo del mensaje: " + messageBody);

			try {
				// Aquí iría tu lógica de negocio
				// Por ejemplo:

				// 1. Deserializar el JSON del mensaje
				var transaccion = gson.fromJson(messageBody, Transaccion.class);

				// 2. Extraer los datos de la transacción (monto, usuario, etc.)
				context.getLogger().log("ID de transacción: " + transaccion.getIdTransaccion());
				context.getLogger().log("Monto: " + transaccion.getMonto());
				context.getLogger().log("Usuario: " + transaccion.getUsuario());

				// 3. Simulación del envío de notificación
				context.getLogger().log("Enviando notificación al usuario " + transaccion.getUsuario() + "...");

				// 4. Aquí iría el código real para enviar un email, SMS, etc.
				// Por ahora, el log en CloudWatch nos sirve de confirmación.
				context.getLogger().log("Notificación enviada con éxito para la transacción en el mensaje.");
			} catch (Exception e) {
				// Si algo falla, Lambda marcará el mensaje como fallido y SQS lo volverá a entregar.
				context.getLogger().log("Error al procesar el mensaje: " + e.getMessage());
				// No necesitamos relanzar la excepción para que SQS lo re-intente.
			}
		}
		return null;
	}

}
