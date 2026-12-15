package com.database

import com.model.{Trade, TradeResponse}
import scala.collection.mutable.ListBuffer
import java.sql.DriverManager
object DatabaseConnection {

  val url: String =
    "jdbc:sqlserver://localhost:1433;" +
      "databaseName=master;" +
      "integratedSecurity=true;" +
      "encrypt=true;" +
      "trustServerCertificate=true;"

  // database creation and connection  it creat the database if not exists. If exists it will use it
  def dbConnection(): Unit = {
    val con = DriverManager.getConnection(url)
    try {
      val st = con.createStatement()
      st.executeUpdate("IF DB_ID('TradeDetails') IS NULL CREATE DATABASE TradeDetails")
      st.close()
      println("Successfully connected to database......")
    } finally {
      con.close()
    }
  }

// db tables creation   it creat the table  if not exists. If exists it will use it

  def createTable(): Unit = {
    val mydb = DriverManager.getConnection(url.replace("master", "TradeDetails"))
    try {
      val st = mydb.createStatement()
      try {
        st.executeUpdate(
          """
            |IF OBJECT_ID('Trades', 'U') IS NULL
            |BEGIN
            |  CREATE TABLE Trades (
            |    trade_id VARCHAR(50) NOT NULL,
            |    symbol VARCHAR(20) NOT NULL,
            |    quantity INT NOT NULL,
            |    price DECIMAL(18, 2) NOT NULL,
            |    side VARCHAR(10) NOT NULL,
            |    status VARCHAR(20) NOT NULL,
            |    CONSTRAINT PK_Trades PRIMARY KEY (trade_id) WITH (IGNORE_DUP_KEY = ON)
            |  )
            |END
        """.stripMargin
        )
        println("Loading Table.........")
      } finally {
        st.close()
      }
    } finally {
      mydb.close()
    }
  }


  // Insert case class objects  (inserting the valid trade details into the db)
  def insertTrades(trades: List[Trade]): List[TradeResponse] = {
    if (trades.isEmpty) {
      println("No valid Trades to Insert")
      return List.empty
    }

    val mydb = DriverManager.getConnection(url.replace("master", "TradeDetails"))
    try {
      val query =
        """
          INSERT INTO Trades
          (trade_id, symbol, quantity, price, side, status)
          VALUES (?, ?, ?, ?, ?, ?)
        """
      val ps = mydb.prepareStatement(query)

      try {
        trades.foreach { trade =>
          ps.setString(1, trade.tradeId)
          ps.setString(2, trade.symbol)
          ps.setInt(3, trade.quantity)
          ps.setBigDecimal(4, trade.price.bigDecimal)
          ps.setString(5, trade.side)
          ps.setString(6, trade.status)
          ps.addBatch()
        }

        val counts = ps.executeBatch()
        print("*"*13)
        print("Trades insertion Summary")
        println("*"*13)
        println(s"Total Valid Trades    :${trades.size}")
        println(s"Successfully Inserted :${counts.count(_ > 0)}")
        println(s"Duplicate trades      :${counts.count(_==0)}")
        println(s"Failed trades         :${counts.count(_<0)}")
        println("*"*50)
        println("The Responses of Published Trades ..........")
        println("*"*50)
        trades.zip(counts).map { case (trade, count) =>
          if (count > 0) {
            TradeResponse(trade.tradeId, "SUCCESS", "Trade successfully inserted")
          } else {
            TradeResponse(trade.tradeId, "DUPLICATE", "Trade ID already exists")
          }
        }

      } catch {
        case e: Exception =>
          println(s"${e.getMessage}")
          trades.map(t => TradeResponse(t.tradeId, "FAILED", s"Database error: ${e.getMessage}"))
      } finally {
        ps.close()
      }
    } finally {
      mydb.close()
    }
  }

  // get the inserted trade data from db

  def getdata():List[Trade]={
    val mydb = DriverManager.getConnection(url.replace("master","TradeDetails"))
    val st = mydb.createStatement()
    val data=st.executeQuery("select * from Trades")
    var trades=ListBuffer[Trade]()
    try{
      while(data.next()){
        val trade = Trade(
          data.getString("trade_id"),
          data.getString("symbol"),
          data.getInt("quantity"),
          BigDecimal(data.getBigDecimal("price")),
          data.getString("side"),
          data.getString("status")
        )
        trades = trades:+ trade
      }
    }finally {
      data.close()
      st.close()
      mydb.close()
    }
    trades.toList
  }
}
