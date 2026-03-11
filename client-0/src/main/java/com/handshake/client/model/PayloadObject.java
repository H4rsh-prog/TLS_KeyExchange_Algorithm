package com.handshake.client.model;


import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PayloadObject implements Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = -666291505289438765L;
	private final String status = "encrypted using symmetric key";
	private byte[] payload;
}
