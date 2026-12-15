# Trade Processing Application

A simple backend messaging and database application built with **Scala**, **60East AMPS**, and **SQL Server**. It takes trade data from a user, sends it through an AMPS messaging pipeline, validates each trade, saves valid trades into SQL Server, and displays the processing status for every trade.

## End-to-End Pipeline Diagram

```text
+-----------------------+
|   User / Starter      |  1. Choose option (Manual trade or Batch trades)
+-----------+-----------+
            |
            v
+-----------------------+
|     Serialization     |  2. Convert Trade objects into JSON
+-----------+-----------+
            |
            v
+-----------------------+
|  DatabaseConnection   |  3. Connect to SQL Server & create DB/Table
+-----------+-----------+
            |
            v
+-----------------------+       Topic: "Trades"       +-----------------------+
|     AmpsPublisher     | --------------------------> |    AmpsSubscriber     |
+-----------+-----------+   4. Publish trade JSON     +-----------+-----------+
            ^                                                     |
            |                                   5. Deserialize JSON & validate trades
            |                                                     |
            |                                         +-----------+-----------+
            |                                         |                       |
            |                                         v (Valid)               v (Invalid)
            |                             +--------------------+   +--------------------+
            |                             | SQL Server (Trades)|   | Mark as REJECTED   |
            |                             +---------+----------+   +---------+----------+
            |                                         |                       |
            |       Topic: "TradesResponse"           +-----------+-----------+
            +-----------------------------------------------------+
            |                   6. Publish TradeResponse JSON
            v
+-----------------------+
|    Console Output     |  7. Publisher receives & displays responses
+-----------------------+
```

## How It Works (Step-by-Step)

1. **User Selection (`Starter`):** When the application starts, the user chooses an option—either to enter a single trade manually (where a random `tradeId` is generated automatically) or to process a pre-defined batch of sample trades.
2. **Serialization (`Serialization`):** The selected trade(s) are converted (serialized) from Scala objects into a JSON string.
3. **Database Setup (`DatabaseConnection`):** The application connects to SQL Server and creates the `TradeDetails` database and `Trades` table if they do not already exist.
4. **Publishing Trades (`AmpsPublisher`):** The subscriber starts in the background and signals readiness using a `CountDownLatch`. Once ready, the publisher subscribes to the `TradesResponse` topic and publishes the trade JSON to the `Trades` topic.
5. **Receiving & Validating (`AmpsSubscriber` & `TradeValidation`):** The subscriber listens to the `Trades` topic, receives the JSON data, converts (deserializes) it back into `Trade` objects, and checks each trade against the validation rules.
6. **Storing Valid Trades (`DatabaseConnection`):** All valid trades are inserted into the SQL Server `Trades` table. Duplicate trade IDs are safely ignored without crashing the application.
7. **Publishing & Displaying Responses (`AmpsSubscriber` -> `AmpsPublisher`):** The subscriber publishes a JSON response (`SUCCESS`, `DUPLICATE`, `REJECTED`, or `FAILED`) for every trade to the `TradesResponse` topic. Finally, the initial publisher receives these responses and displays them on the console.

## Validation Rules

A trade is considered **valid** only if:
* `tradeId` and `symbol` are not empty or null
* `quantity` is greater than `0`
* `price` is greater than `0`
* `side` is either `BUY` or `SELL`
* `status` is `NEW`

## Project Structure

```text
Trade Processing Application/
└── app/
    ├── build.gradle                      # Gradle build configuration and dependencies
    └── src/
        ├── main/
        │   └── scala/
        │       ├── org/example/
        │       │   ├── App.scala         # Main entry point orchestrating the pipeline
        │       │   └── Starter.scala     # CLI menu for manual trade entry or batch selection
        │       └── com/
        │           ├── database/
        │           │   └── DatabaseConnection.scala  # SQL Server setup and batch trade inserts
        │           ├── messaging/
        │           │   ├── AmpsPublisher.scala       # Publishes trades & listens for responses
        │           │   └── AmpsSubscriber.scala      # Consumes trades, processes & sends responses
        │           ├── model/
        │           │   ├── Trade.scala               # Trade data model and sample batch data
        │           │   └── TradeResponse.scala       # Response data model (tradeId, status, message)
        │           ├── serialization/
        │           │   └── Serialization.scala       # JSON serialization/deserialization (Jackson)
        │           └── service/
        │               └── TradeValidation.scala     # Business rules for validating trades
        └── test/                                     # Unit and integration tests
```

## Technologies Used

* **Language:** Scala
* **Build Tool:** Gradle
* **Messaging:** 60East AMPS (`com.crankuptheamps.client`)
* **Database:** Microsoft SQL Server (JDBC with Windows Integrated Security)
* **JSON Serialization:** Jackson (`jackson-module-scala`)

## Prerequisites

Before running this project, make sure you have:
* **JDK 21** (or compatible Java version)
* **Gradle**
* **60East AMPS Server** running locally on `tcp://localhost:9007/amps/json`
* **Microsoft SQL Server** running locally on `localhost:1433` with Integrated Security enabled

## How to Run

1. Clone this repository:
   ```bash
   git clone <your-repo-url>
   cd <your-project-folder>
   ```
2. Start your local **AMPS server** and **SQL Server**.
3. Run the application using Gradle:
   ```bash
   ./gradlew run
   ```
   *(Or open the project in IntelliJ IDEA and run `org.example.App`.)*

## Sample Output

When you run the application and choose an option, you will see database initialization logs, an insertion summary, and the JSON responses returned from `TradesResponse`:

```json
{"tradeId":"TRD10001","status":"SUCCESS","message":"Trade successfully inserted"}
{"tradeId":"TRD10004","status":"REJECTED","message":"Invalid trade details"}
{"tradeId":"TRD10001","status":"DUPLICATE","message":"Trade ID already exists"}
```
