package org.acme.infrastructure.adapter.external.products;

public class DiscountDto {
    public Double percentage; // 0.10 = 10%
    public Double getPercentage() { return percentage; }
    public void setPercentage(Double percentage) { this.percentage = percentage; }
}