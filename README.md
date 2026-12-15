# Trade Processing Application

A simple backend application built with **Scala**, **60East AMPS**, and **SQL Server**. It sends trade data through a messaging system, validates each trade, saves valid trades to a database, and sends back a status response for every trade.

## How It Works

1. **Prepare Trades:** The application takes trade data (either a single trade entered manually or a sample batch of trades) and converts it into JSON.
2. **Database Setup:** It connects to SQL Server and automatically creates the `TradeDetails` database and `Trades` table if they do not exist.
3. **Publish & Subscribe (AMPS):**
   * The **Subscriber** listens to the `Trades` topic.
   * The **Publisher** sends the JSON trade data to the `Trades` topic and listens to the `TradesResponse` topic for results.
4. **Validate & Save:**
   * The Subscriber converts the JSON back into `Trade` objects.
   * Each trade is checked using validation rules.
   * **Valid trades** are saved into the SQL Server `Trades` table.
   * **Invalid trades** are rejected.
   * **Duplicate trades** (same `tradeId`) are skipped safely without crashing.
5. **Send Responses:** The Subscriber sends a JSON response (`SUCCESS`, `DUPLICATE`, `REJECTED`, or `FAILED`) back to the `TradesResponse` topic, and the Publisher prints it to the console.

## Validation Rules

A trade is considered **valid** only if:
* `tradeId` and `symbol` are not empty/null
* `quantity` is greater than `0`
* `price` is greater than `0`
* `side` is either `BUY` or `SELL`
* `status` is `NEW`

## Project Structure

```text
src/main/scala/
├── org/example/
│   └── App.scala                  # Main entry point of the application
└── com/
    ├── database/
    │   └── DatabaseConnection.scala  # Connects to SQL Server, creates DB/table, inserts trades
    ├── messaging/
    │   ├── AmpsPublisher.scala       # Publishes trades and prints responses
    │   └── AmpsSubscriber.scala      # Receives trades, validates, saves to DB, sends responses
    ├── model/
    │   ├── Trade.scala               # Trade data model and sample data
    │   └── TradeResponse.scala       # Response data model (tradeId, status, message)
    ├── serialization/
    │   └── Serialization.scala       # Converts between Scala objects and JSON (Jackson)
    └── service/
        └── TradeValidation.scala     # Business rules to validate each trade
