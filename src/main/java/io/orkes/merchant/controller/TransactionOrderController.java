package io.orkes.merchant.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import io.orkes.merchant.model.TransactionOrderRequest;
import io.orkes.merchant.services.WorkflowService;

@RestController
public class TransactionOrderController {
	private final WorkflowService workflowService;

	public TransactionOrderController(WorkflowService workflowService) {
		this.workflowService = workflowService;
	}

	@PostMapping(value = "/triggerTransactionOrderFlow", produces = "application/json")
	public ResponseEntity<Map<String, Object>> triggerTransactionOrderFlow(
			@RequestBody TransactionOrderRequest transactionOrderRequest) {
		return ResponseEntity.ok(workflowService.startTransactionWorkflow(transactionOrderRequest));
	}
}
