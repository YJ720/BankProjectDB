package com.bank.model.dto;

public class Member {
    private String custId; // custid
    private String name;   // name
    private String phone;  // phone

    public Member() {}

    public Member(String custId, String name, String phone) {
        this.custId = custId;
        this.name = name;
        this.phone = phone;
    }

    public String getCustId() { return custId; }
    public void setCustId(String custId) { this.custId = custId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    @Override
    public String toString() {
        return "Member [custId=" + custId + ", name=" + name + ", phone=" + phone + "]";
    }
}