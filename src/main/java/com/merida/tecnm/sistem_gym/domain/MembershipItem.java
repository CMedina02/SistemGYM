package com.merida.tecnm.sistem_gym.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public class MembershipItem {
    private Integer itemId;
    private Integer planId;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal appliedPrice;

    public Integer getItemId() { return itemId; }
    public void setItemId(Integer itemId) { this.itemId = itemId; }
    public Integer getPlanId() { return planId; }
    public void setPlanId(Integer planId) { this.planId = planId; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public BigDecimal getAppliedPrice() { return appliedPrice; }
    public void setAppliedPrice(BigDecimal appliedPrice) { this.appliedPrice = appliedPrice; }
}
