package io.orkes.merchant.services;

import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import io.orkes.merchant.model.Transaction;
import io.orkes.merchant.model.TransactionOrderRequest;

@Service
public class TransactionService {

	private RestClient restClient;

	public TransactionService(RestClient.Builder restClientBuilder) {
		this.restClient = restClientBuilder.baseUrl("http://localhost:8080").build();
	}

	public Transaction create(String id, TransactionOrderRequest transactionOrderRequest) {
		System.out.println("creating Transaction");

		Transaction transaction = new Transaction();
		transaction.setId(id);
		transaction.setValue(transactionOrderRequest.getValue());
		transaction.setDescription(transactionOrderRequest.getDescription());
		transaction.setCardCvv(transactionOrderRequest.getCardCvv());
		transaction.setCardExpirationDate(transactionOrderRequest.getCardExpirationDate());
		transaction.setCardHolderName(transactionOrderRequest.getCardHolderName());
		transaction.setCardNumber(transactionOrderRequest.getCardNumber()
				.substring(transactionOrderRequest.getCardNumber().length() - 4));
		transaction.setMethod(transactionOrderRequest.getMethod());

		return restClient.post().uri("/transactions").body(transaction).retrieve()
				.toEntity(Transaction.class).getBody();
	}

	public void cancel(String transactionId) {
		System.out.println("reverting Transaction");
		
		restClient.delete().uri("/transactions/{id}", transactionId).retrieve()
				.onStatus(HttpStatusCode::isError, (request, res) -> {
				}).toBodilessEntity();
	}
}
