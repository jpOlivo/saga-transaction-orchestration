package io.orkes.merchant.model;

public enum TransactionType {
	DEBIT("debit_card", "paid", 0, 0.02), CREDIT("credit_card", "waiting_funds", 30, 0.04);

	private String name;
	private String status;
	private int daysUntilCharge;
	private double fee;

	private TransactionType(String name, String status, int daysUntilCharge, double fee) {
		this.name = name;
		this.status = status;
		this.daysUntilCharge = daysUntilCharge;
		this.fee = fee;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public int getDaysUntilCharge() {
		return daysUntilCharge;
	}

	public void setDaysUntilCharge(int daysUntilCharge) {
		this.daysUntilCharge = daysUntilCharge;
	}

	public double getFee() {
		return fee;
	}

	public void setFee(double fee) {
		this.fee = fee;
	}

}
