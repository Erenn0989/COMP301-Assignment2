package com.example.product.client;

import com.example.product.Product;
import com.example.product.ProductListRequest;
import com.example.product.ProductRequest;
import com.example.product.ProductServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;

import java.util.Iterator;
import java.util.concurrent.TimeUnit;

/**
 * TODO: Connect to localhost:9090 using a ManagedChannel and generated stub(s).
 * Implement the unary calls, NOT_FOUND handling, a two-second deadline,
 * server-streaming consumption and graceful channel shutdown.
 */
public class ProductClient {

    public static final String HOST = "localhost";
    public static final int PORT = 9090;

    public static void main(String[] args) throws Exception {
        // TODO: Create ManagedChannel.
        ManagedChannel channel = ManagedChannelBuilder.forAddress(HOST, PORT).usePlaintext().build();
        try {
            // TODO: Create generated blocking/asynchronous stub(s).
            ProductServiceGrpc.ProductServiceBlockingStub stub = ProductServiceGrpc.newBlockingStub(channel);
            ProductListRequest empty = ProductListRequest.newBuilder().build();

            // TODO: Test GetProduct and GetAvailableProducts.
            for (int id : new int[]{101, 103, 105}) {
                print("GetProduct", stub.getProduct(ProductRequest.newBuilder().setProductId(id).build()));
            }
            for (Product p : stub.getAvailableProducts(empty).getProductsList()) {
                print("GetAvailableProducts", p);
            }

            // TODO: Test NOT_FOUND and withDeadlineAfter(2, TimeUnit.SECONDS).
            try {
                stub.getProduct(ProductRequest.newBuilder().setProductId(999).build());
            } catch (StatusRuntimeException e) {
                System.out.println("Unknown ID -> " + e.getStatus().getCode());
            }
            try {
                stub.withDeadlineAfter(2, TimeUnit.SECONDS).getAvailableProducts(empty);
                System.out.println("Deadline call finished in time");
            } catch (StatusRuntimeException e) {
                System.out.println("Deadline call -> " + e.getStatus().getCode());
            }

            // TODO: Consume StreamProducts and display products as they arrive.
            Iterator<Product> stream = stub.streamProducts(empty);
            while (stream.hasNext()) {
                print("Stream", stream.next());
            }

            byte[] data = ProductRequest.newBuilder().setProductId(150).build().toByteArray();
            for (byte value : data) {
                System.out.printf("%02X ", value & 0xFF);
            }
            System.out.println("-> parsed back: " + ProductRequest.parseFrom(data).getProductId());
        } finally {
            // TODO: Shut down the channel in a finally block.
            channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
        }
    }

    private static void print(String call, Product p) {
        System.out.println(call + ": " + p.getProductId() + " " + p.getName() + " (" + p.getCategory() + ") " + p.getPrice() + " rating=" + p.getRating());
    }
}
