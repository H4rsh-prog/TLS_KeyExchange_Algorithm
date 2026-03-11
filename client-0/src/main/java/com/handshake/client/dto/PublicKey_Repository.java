package com.handshake.client.dto;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.handshake.client.model.PublicKey_Entity;

@Repository
public interface PublicKey_Repository extends CrudRepository<PublicKey_Entity, String> {
}
