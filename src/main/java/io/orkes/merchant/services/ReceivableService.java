package io.orkes.merchant.services;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import io.orkes.merchant.model.Receivable;
import io.orkes.merchant.model.TransactionOrderRequest;
import io.orkes.merchant.model.TransactionType;

@Service
public class ReceivableService {
	private RestClient restClient;

	public ReceivableService(RestClient.Builder restClientBuilder) {
		this.restClient = restClientBuilder.baseUrl("http://localhost:8080").build();
	}

	public Receivable create(String id, String transactionId,
			TransactionOrderRequest transactionOrderRequest) {
		System.out.println("creating Receivable");

		// TODO:
		Receivable receivable = new Receivable();
		receivable.setId(id);
		receivable.setTransactionId(transactionId);
		receivable.setSubtotal(transactionOrderRequest.getValue());

		TransactionType type = getTransactionType(transactionOrderRequest);
		if (type != null) {
			receivable.setCreateDate(LocalDate.now().plusDays(type.getDaysUntilCharge())
					.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
			receivable.setDiscount(String.valueOf(type.getFee() * 100));
			receivable.setStatus(type.getStatus());
			receivable.setTotal(
					transactionOrderRequest.getValue() - (transactionOrderRequest.getValue() * type.getFee()));
		}

		return restClient.post().uri("/receivables").body(receivable).retrieve()
				.toEntity(Receivable.class).getBody();
	}

	public void cancel(String receivableId) {
		System.out.println("reverting receivable");
		restClient.delete().uri("/receivables/{id}", receivableId).retrieve()
				.onStatus(HttpStatusCode::isError, (request, res) -> {
					// Handle 4xx client and 5xx server errors

				}).toBodilessEntity();
	}

	private TransactionType getTransactionType(TransactionOrderRequest transactionOrderRequest) {
		TransactionType type = null;
		if (TransactionType.CREDIT.getName().equals(transactionOrderRequest.getMethod())) {
			type = TransactionType.CREDIT;
		} else if (TransactionType.DEBIT.getName().equals(transactionOrderRequest.getMethod())) {
			type = TransactionType.DEBIT;
		}
		return type;
	}
}
