package com.dyashin.baselayer.queue;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import com.dyashin.baselayer.dto.OrderRequestDTO;

public class PaymentQueue {

	
	    // Thread-safe queue
	    private static final Queue<OrderRequestDTO> queue = new ConcurrentLinkedQueue<>();

	    // Add order to queue
	    public static String enqueue(OrderRequestDTO order) {
	        queue.add(order);
	        System.out.println("Order added to queue: " + order.getProductName());
	        return "Done Adding";
	    }

	    // Remove order from queue
	    public static OrderRequestDTO dequeue() {
	        return queue.poll();
	    }
	}

