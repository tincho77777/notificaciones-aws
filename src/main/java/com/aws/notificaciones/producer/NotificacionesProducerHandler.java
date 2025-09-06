package com.aws.notificaciones.producer;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyRequestEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayProxyResponseEvent;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

import java.util.Collections;

//RequestHandler: Es la interfaz que todas las funciones Lambda en Java deben implementar. El primer tipo genérico
// (APIGatewayProxyRequestEvent) es el tipo de la petición de entrada, y el segundo
// (APIGatewayProxyResponseEvent) es el tipo de la respuesta que se devuelve.
//APIGatewayProxyRequestEvent: Representa la petición que nos envía API Gateway, con detalles como el cuerpo (getBody()), las cabeceras, etc.
public class NotificacionesProducerHandler implements RequestHandler<APIGatewayProxyRequestEvent, APIGatewayProxyResponseEvent> {

	// Reemplaza con el nombre de tu cola de SQS
	private final String queueUrl = "";

	@Override
	public APIGatewayProxyResponseEvent handleRequest(APIGatewayProxyRequestEvent request, Context context) {

		var response = new APIGatewayProxyResponseEvent();

		//SqsClient: Es la clase del SDK de AWS que nos permite comunicarnos con SQS.
		// Inicializa el cliente de SQS
		// El cliente de SQS se puede reutilizar en múltiples invocaciones de Lambda para mejorar el rendimiento
		// Utilizamos 'try-with-resources' para asegurar que el SqsClient se cierre automáticamente.
		try (var sqsClient = SqsClient.builder()
				.region(Region.US_EAST_1)
				.credentialsProvider(DefaultCredentialsProvider.create())
				.build()) {

			// El cuerpo de la petición (JSON) viene en el atributo 'body'
			var requestBody = request.getBody();

			// Crea la petición para enviar el mensaje a la cola de SQS
			var sendMessageRequest = SendMessageRequest.builder()
					.queueUrl(queueUrl)
					.messageBody(requestBody)
					.build();

			// Envía el mensaje y registra la respuesta
			var sendMessageResponse = sqsClient.sendMessage(sendMessageRequest);
			context.getLogger().log("Mensaje enviado a SQS: " + sendMessageResponse.messageId());

			// Devuelve una respuesta HTTP 200 (OK)
			response.setStatusCode(200);
			response.setBody("{\"message\": \"Solicitud de notificación recibida. ID: " + sendMessageResponse.messageId() + "\"}");
			response.setHeaders(Collections.singletonMap("Content-Type", "application/json"));
		} catch (Exception e) {
			// Manejo de errores
			context.getLogger().log("Error al enviar el mensaje a SQS: " + e.getMessage());
			response.setStatusCode(500);
			response.setBody("{\"error\": \"Error interno\"}");
		}
		return response;
	}
}
