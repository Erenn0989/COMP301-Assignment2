# Student Info
**Name :** Eren Tutgun

**Student Number :** 20231602072

# COMP301 – gRPC Product Service

**Course:** COMP301 Software Architectures and Tools

**Assignment:** Assignment 2 – gRPC Product Service Lab

A Product Service built with plain gRPC Java and Protocol Buffers. The server keeps eight products in memory
(Electronics, Books, Home, Accessories; some unavailable) and exposes unary and server-streaming RPCs.
The client calls every RPC, handles `NOT_FOUND` and a two-second deadline, consumes the stream and
demonstrates Protobuf serialization.

## Prerequisites

- JDK 21 or later
- Maven 3.9.x

## Project structure

| File | Purpose |
|---|---|
| `src/main/proto/product.proto` | Contract: `Product`, `ProductRequest`, `ProductListRequest`, `ProductListResponse`, `ProductService` |
| `repository/ProductRepository.java` | In-memory products: `findById`, `findAll`, `findAvailable` |
| `server/ProductServiceImpl.java` | `GetProduct`, `GetAvailableProducts`, `StreamProducts` |
| `server/ProductServer.java` | Starts the gRPC server on port 9090 |
| `client/ProductClient.java` | Calls all RPCs and runs the serialization test |

## Build

```bash
mvn clean compile
```

Java classes for the messages and the service are generated from `product.proto` under `target/generated-sources/`.

## Run

Host: `localhost` – Port: `9090`. Open two terminals in the project root.

**Terminal 1 – server**

```bash
mvn exec:java -Dexec.mainClass="com.example.product.server.ProductServer"
```

**Terminal 2 – client**

```bash
mvn exec:java -Dexec.mainClass="com.example.product.client.ProductClient"
```

## Client output

```
GetProduct: 101 Laptop (Electronics) 2500.0 rating=4.5
GetProduct: 103 Game Of Thrones (Books) 15.0 rating=3.9
GetProduct: 105 Desk Lamp (Home) 35.0 rating=4.2
GetAvailableProducts: 101 Laptop (Electronics) 2500.0 rating=4.5
GetAvailableProducts: 102 Ram (Electronics) 450.0 rating=3.7
GetAvailableProducts: 103 Game Of Thrones (Books) 15.0 rating=3.9
GetAvailableProducts: 105 Desk Lamp (Home) 35.0 rating=4.2
GetAvailableProducts: 107 Ring (Accessories) 20.0 rating=4.5
Unknown ID -> NOT_FOUND
Deadline call finished in time
Stream: 101 Laptop (Electronics) 2500.0 rating=4.5
Stream: 102 Ram (Electronics) 450.0 rating=3.7
Stream: 103 Game Of Thrones (Books) 15.0 rating=3.9
Stream: 105 Desk Lamp (Home) 35.0 rating=4.2
Stream: 107 Ring (Accessories) 20.0 rating=4.5
08 96 01 -> parsed back: 150
```

## Deadline test

The client calls `GetAvailableProducts` with `withDeadlineAfter(2, TimeUnit.SECONDS)`. To test expiration, a
temporary delay was added at the start of `getAvailableProducts` in `ProductServiceImpl`:

```java
try { Thread.sleep(3000); } catch (InterruptedException e) { }
```

With the delay the client printed `Deadline call -> DEADLINE_EXCEEDED`. The delay was then removed, so the
normal run finishes in time.

## Serialization

`ProductRequest` with `productId = 150` serialized with `toByteArray()`:

```
08 96 01
```

`08` is field number 1 with wire type varint, `96 01` is 150 encoded as a varint.
`ProductRequest.parseFrom(data)` reads the bytes back and returns `productId = 150`.

## Schema evolution

`float rating = 7` was added to `Product` using the next unused field number. Existing field numbers 1–6 were
not changed. Every sample product has a rating and the client prints it.

## Incomplete features

None.
