package io.orkes.merchant.services;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.netflix.conductor.common.metadata.workflow.StartWorkflowRequest;

import io.orkes.conductor.client.WorkflowClient;
import io.orkes.merchant.model.TransactionOrderRequest;

@Service
public class WorkflowService {

	@Autowired
	private WorkflowClient workflowClient;

	@Value("${conductor.worker.all.domain}")
	private String domain;

	public Map<String, Object> startTransactionWorkflow(TransactionOrderRequest transactionOrderRequest) {
		StartWorkflowRequest request = new StartWorkflowRequest();
		request.setName("merchantTransactionFlow");
		request.setVersion(1);
		request.setCorrelationId("api-triggered");

		if (!domain.isEmpty()) {
			Map<String, String> taskToDomain = new HashMap<>();
			taskToDomain.put("*", domain);
			request.setTaskToDomain(taskToDomain);
		}

		Map<String, Object> inputData = new HashMap<>();

		inputData.put("value", transactionOrderRequest.getValue());
		inputData.put("description", transactionOrderRequest.getDescription());
		inputData.put("method", transactionOrderRequest.getMethod());
		inputData.put("cardNumber", transactionOrderRequest.getCardNumber());
		inputData.put("cardHolderName", transactionOrderRequest.getCardHolderName());
		inputData.put("cardExpirationDate", transactionOrderRequest.getCardExpirationDate());
		inputData.put("cardCvv", transactionOrderRequest.getCardCvv());

		request.setInput(inputData);

		String workflowId = "";
		try {
			workflowId = workflowClient.startWorkflow(request);
			// log.info("Workflow id: {}", workflowId);
		} catch (Exception ex) {
			ex.printStackTrace(System.out);
			return Map.of("error", "Order creation failure", "detail", ex.toString());
		}

		return Map.of("workflowId", workflowId);
	}
}
