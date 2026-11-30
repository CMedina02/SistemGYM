package com.merida.tecnm.sistem_gym.domain;

import java.time.LocalDateTime;
import java.util.List;

public class Membership {
    private Integer membershipId;
    private Integer memberId;
    private LocalDateTime registeredAt;
    private Boolean active;
    private List<MembershipItem> items;

    public Integer getMembershipId() { return membershipId; }
    public void setMembershipId(Integer membershipId) { this.membershipId = membershipId; }
    public Integer getMemberId() { return memberId; }
    public void setMemberId(Integer memberId) { this.memberId = memberId; }
    public LocalDateTime getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(LocalDateTime registeredAt) { this.registeredAt = registeredAt; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
    public List<MembershipItem> getItems() { return items; }
    public void setItems(List<MembershipItem> items) { this.items = items; }
}
