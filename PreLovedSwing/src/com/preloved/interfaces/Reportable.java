package com.preloved.interfaces;
public interface Reportable {
    void submitReport(int reporterId, Integer orderId, String subject, String description) throws Exception;
}
