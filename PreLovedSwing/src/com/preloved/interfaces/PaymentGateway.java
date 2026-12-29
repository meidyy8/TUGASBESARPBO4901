package com.preloved.interfaces;
public interface PaymentGateway {
    String createReference(int orderId);
    boolean settlePayment(String referenceCode, String outcome) throws Exception;
}
