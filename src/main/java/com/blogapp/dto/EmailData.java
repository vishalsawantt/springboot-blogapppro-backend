package com.blogapp.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class EmailData {
	String email;
    String toName;
    String orderNumber;
    BigDecimal amount;
    String emailType;
    int otp;
    String deliveryDate;
    String dispatchDate;
    String trackingLink;
    String websiteLink;
    String sellerLink;
    String buyerName;
    String productName;
    String itemList;
}
