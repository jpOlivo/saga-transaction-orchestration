package io.orkes.merchant.services;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import io.orkes.merchant.model.NumeratorRequest;
import io.orkes.merchant.model.NumeratorResponse;

@Service
public class NumeratorService {
	private RestClient restClient;

	public NumeratorService(RestClient.Builder restClientBuilder) {
		this.restClient = restClientBuilder.baseUrl("http://localhost:3000").build();
	}

	public Integer getId() {
		System.out.println("getting id");

		// 1. Obtener el valor actual (el ID a usar)
		int oldValue = restClient.get().uri("/numerator").retrieve()
				.toEntity(NumeratorResponse.class).getBody().getNumerator();

		// 2. Calcular el siguiente valor
		int newValue = oldValue + 1;

		// 3. Intentar establecer el nuevo valor atómicamente (Test-and-Set)
		return restClient.put().uri("/numerator/test-and-set").body(new NumeratorRequest(oldValue, newValue)).retrieve()
				.toEntity(NumeratorResponse.class).getBody().getNumerator();

	}
}
