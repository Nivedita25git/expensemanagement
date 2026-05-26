package com.nidu.em.dto;

import java.math.BigDecimal;

public class ExpenseRequest {

    private String category;
    private BigDecimal amount;
    private String comments;

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }
}
