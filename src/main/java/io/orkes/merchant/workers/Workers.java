package io.orkes.merchant.workers;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import com.netflix.conductor.client.http.TaskClient;
import com.netflix.conductor.common.metadata.tasks.TaskResult;
import com.netflix.conductor.sdk.workflow.task.InputParam;
import com.netflix.conductor.sdk.workflow.task.WorkerTask;

import io.orkes.merchant.model.Receivable;
import io.orkes.merchant.model.Transaction;
import io.orkes.merchant.model.TransactionOrderRequest;
import io.orkes.merchant.services.NumeratorService;
import io.orkes.merchant.services.ReceivableService;
import io.orkes.merchant.services.TransactionService;

@Component
public class Workers {

	private final TransactionService transactionService;
	private final ReceivableService receivableService;
	private final NumeratorService numeratorService;

	@Autowired
	private TaskClient taskClient;

	public Workers(TransactionService transactionService, ReceivableService receivableService,
			NumeratorService numeratorService) {

		this.transactionService = transactionService;
		this.receivableService = receivableService;
		this.numeratorService = numeratorService;
	}

	@WorkerTask(value = "getId")
	public TaskResult getId() {

		TaskResult result = new TaskResult();
		Map<String, Object> output = new HashMap<>();

		try {
			Integer id = numeratorService.getId();
			output.put("id", id);
			result.setStatus(TaskResult.Status.COMPLETED);
		} catch (RestClientException e) {
			output.put("id", null);
			result.setStatus(TaskResult.Status.FAILED);
			output.put("error", "Get ID failed");
		}

		result.setOutputData(output);
		return result;
	}

	@WorkerTask(value = "createTransaction")
	public TaskResult createTransaction(@InputParam("id") String id,
			@InputParam("transactionOrderRequest") TransactionOrderRequest transactionOrderRequest) {

		TaskResult result = new TaskResult();
		Map<String, Object> output = new HashMap<>();
		try {
			Transaction transaction = transactionService.create(id, transactionOrderRequest);
			//Integer numero = null;
			//numero.doubleValue();
			output.put("transactionId", transaction.getId());
			result.setStatus(TaskResult.Status.COMPLETED);
		} catch (Exception e) {
			output.put("transactionId", id);
			result.setStatus(TaskResult.Status.FAILED_WITH_TERMINAL_ERROR);
			output.put("error", "Transaction creation failed");
		}

		result.setOutputData(output);
		return result;

	}

	@WorkerTask(value = "createReceivable")
	public TaskResult createReceivable(@InputParam("id") String id, @InputParam("transactionId") String transactionId,
			@InputParam("transactionOrderRequest") TransactionOrderRequest transactionOrderRequest) {

		TaskResult result = new TaskResult();
		Map<String, Object> output = new HashMap<>();

		try {
			Receivable receivable = receivableService.create(id, transactionId, transactionOrderRequest);
			//Integer numero = null;
			//numero.doubleValue();
			output.put("receivableId", receivable.getId());
			result.setStatus(TaskResult.Status.COMPLETED);
		} catch (Exception e) {
			output.put("receivableId", id);
			output.put("transactionId", transactionId);
			result.setStatus(TaskResult.Status.FAILED_WITH_TERMINAL_ERROR);
			output.put("error", "Receivable creation failed");
		}

		result.setOutputData(output);
		return result;
	}

	@WorkerTask(value = "setReferenceTaskName")
	public TaskResult setReferenceTaskName(@InputParam("failureTaskId") String failureTaskId) {
		//System.out.println(failureTask.getReferenceTaskName());

		TaskResult result = new TaskResult();
		Map<String, Object> output = new HashMap<>();
		output.put("referenceTaskName", taskClient.getTaskDetails(failureTaskId).getReferenceTaskName());
		output.put("receivableId", taskClient.getTaskDetails(failureTaskId).getOutputData().get("receivableId"));
		output.put("transactionId", taskClient.getTaskDetails(failureTaskId).getOutputData().get("transactionId"));
		
		result.setOutputData(output);
		result.setStatus(TaskResult.Status.COMPLETED);
		
		return result;
	}
	
	@WorkerTask(value = "revertAll")
	public TaskResult revertAll(@InputParam("transactionId") String transactionId, @InputParam("receivableId") String receivableId) {
		
		transactionService.cancel(transactionId);
		receivableService.cancel(receivableId);

		TaskResult result = new TaskResult();
		result.setStatus(TaskResult.Status.COMPLETED);
		
		return result;
	}
	
	@WorkerTask(value = "revertTransaction")
	public TaskResult revertTransaction(@InputParam("transactionId") String transactionId) {
		
		transactionService.cancel(transactionId);

		TaskResult result = new TaskResult();
		result.setStatus(TaskResult.Status.COMPLETED);
		
		return result;
	}

}
