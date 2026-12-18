package org.example

import com.database.DatabaseConnection.getdata
import com.model.Trade
import com.model.Trade.sampleTrades
import com.service.CsvTradeReader
import java.nio.file.{Files, Path, Paths}
import scala.io.StdIn
import scala.util.Random
object Starter {

  // this is the ui the user will see in while run the project
  def starter():Iterator[List[Trade]]={
    println("=" * 50)
    println("     Welcome To Trade Processing Application     ")
    println("-" * 50)

    println("Select an option:")
    println("1) Enter a single trade manually")
    println("2) Process batch of sample trades")
    println("3) Process trades from the csv file ")
    println("4) To Display The Stored Data in DB")
    print("Enter your choice (1 , 2 ,3 or 4): ")

    val tradesToProcess: Iterator[List[Trade]] = StdIn.readLine().trim match {
      case "1" => Iterator(List(readSingleTrade()))
      case "2" => Iterator(sampleTrades)
      case "3" => print("Enter the CSV file Location (ex :- c:/xyz/xyz/data.csv)")
                  val filepath = StdIn.readLine().trim.stripPrefix("\"").stripSuffix("\"")
                  if(!Files.exists(Paths.get(filepath))){
                    println(s"file not found in the location $filepath")
                    Iterator.empty
                  }else{
                    print("Enter the chunk size [By default chunk size is 1000 press enter for default]")
                    val chunkInput =StdIn.readLine().trim
                    val chunkSize = if(chunkInput.isEmpty) 1000 else chunkInput.toInt
                    CsvTradeReader.readChunks(filepath, chunkSize)
                  }
      case "4" => printing(Iterator(getdata()))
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
  def printing(tradeChunks: Iterator[List[Trade]]): Iterator[List[Trade]] = {
    val allChunks = tradeChunks.filter(_.nonEmpty).toList

    if (allChunks.isEmpty) {
      println("No trades found in database.")
    } else {
      allChunks.foreach { trades =>
        println("-" * 80)
        println("Trade ID\t\t|Symbol\t\t|Qty\t\t|Price\t\t\t|Side\t\t|Status")
        println("-" * 80)
        trades.foreach { t =>
          println(s"${t.tradeId}\t\t|${t.symbol}\t\t|${t.quantity}\t\t|${t.price}\t\t\t|${t.side}\t\t|${t.status}")
        }
        println("-" * 80)
      }
    }

    allChunks.iterator
  }


}
