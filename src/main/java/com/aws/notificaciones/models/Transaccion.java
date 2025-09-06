package com.aws.notificaciones.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Transaccion {

	private String idTransaccion;
	private BigDecimal monto;
	private String usuario;
	private String tipo;
}
