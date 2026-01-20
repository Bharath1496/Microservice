package com.dyashin.paymentservice.util;

import java.util.UUID;

public class CouponValidation {
	private CouponValidation() {
		
	}

	public static double costReductionOnCoupon(String coupon,double price ,int quantity) {
		switch (coupon) {
		case "SALE50": {
			double discount=(price*quantity)*0.5; 
			return discount	;
		}
		case "SALE30": {
			double discount=(price*quantity)*0.3;
			return discount	;
		}
		case "DIWALI10": {
			double discount=(price*quantity)*0.1;
			return discount	;
		}
		default:
			double discount=(price*quantity);
			System.out.println("no discount availebele for these product");
			return discount	;
		} 
		
		
	}
	
	 public static long getOrderId() {
	        UUID uuid = UUID.randomUUID();
	        // Mask the most significant bits to ensure a positive long
	        return uuid.getMostSignificantBits() & Long.MAX_VALUE;
	    }
	
}
