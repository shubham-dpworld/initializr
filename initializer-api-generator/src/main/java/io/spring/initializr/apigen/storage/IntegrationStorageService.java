package io.spring.initializr.apigen.storage;

import io.spring.initializr.apigen.model.GeneratedIntegration;

import java.util.List;

public interface IntegrationStorageService {

	String storeIntegration(GeneratedIntegration integration);

	GeneratedIntegration loadIntegration(String integrationId);

	List<GeneratedIntegration> listAllIntegrations();

	void deleteIntegration(String integrationId);

	boolean exists(String integrationId);

}