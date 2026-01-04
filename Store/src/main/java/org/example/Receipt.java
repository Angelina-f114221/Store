package org.example;

import java.util.List;

public record Receipt(String customerName, String threadName, List<ReceiptItem> items) {}

