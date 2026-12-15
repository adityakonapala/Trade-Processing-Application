package org.example

import com.database.DatabaseConnection
import com.model.Trade
import com.model.Trade.sampleTrades

import scala.io.StdIn
import scala.util.Random
object Starter {

  // this is the ui the user will see in while run the project
  def starter():List[Trade]={
    println("=" * 50)
    println("     Welcome To Trade Processing Application     ")
    println("-" * 50)

    println("Select an option:")
    println("1) Enter a single trade manually")
    println("2) Process batch of sample trades")
    println("3) To Display The Stored Data in DB")
    print("Enter your choice (1 or 2 or 3): ")

    val tradesToProcess: List[Trade] = StdIn.readLine().trim match {
      case "1" => List(readSingleTrade())
      case "2" => sampleTrades
      case "3" => printing(DatabaseConnection.getdata())
      starter()
      case _ => println("InValid Input  Please Try Again")
      starter()
    }
    tradesToProcess

  }
  // allow user to enter the single trade data
  def readSingleTrade(): Trade = {
    // generate a random trade id while inserting single trade
    val tradeId = s"TRD${10000 + Random.nextInt(90000)}"
    println(s"\nGenerated a Unique Trade ID: $tradeId")

    print("Enter Symbol : ")
    val symbol = StdIn.readLine().trim.toUpperCase

    print("Enter Quantity : ")
    val quantity = StdIn.readLine().trim.toInt

    print("Enter Price : ")
    val price = BigDecimal(StdIn.readLine().trim)

    print("Enter Side (BUY/SELL): ")
    val side = StdIn.readLine().trim.toUpperCase

    print("Enter Status (ex: NEW): ")
    val status = StdIn.readLine().trim.toUpperCase

    Trade(tradeId, symbol, quantity, price, side, status)
  }

  // this is used to display the data in structured formate while get data from the db
  def printing(list: List[Trade]): Unit = {
    if (list.isEmpty) {
      println("No trades found in database.")
    } else {
      println("-"*80)
      println("Trade ID\t\t|Symbol\t\t|Qty\t\t|Price|\t\t\tSide|\t\tStatus")
      println("-----------------------------------------------------------------")
      for (t <- list) {
        println(s"${t.tradeId}\t\t|${t.symbol}\t\t|${t.quantity}\t\t|${t.price}\t\t\t|${t.side}\t\t|${t.status}")
      }
      println("-"*80)
    }
  }

}
