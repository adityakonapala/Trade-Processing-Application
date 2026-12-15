package com.messaging
import scala.jdk.CollectionConverters._
import com.crankuptheamps.client.Client
import com.database.DatabaseConnection
import com.model.TradeResponse
import com.serialization.Serialization
import com.service.TradeValidation

import java.util.concurrent.CountDownLatch

object AmpsSubscriber {

  val client = new Client("Subscriber")

  def subscriber(latch:CountDownLatch):Unit= {
    try{
      client.connect("tcp://localhost:9007/amps/json")
      client.logon()
      println("Subscriber Ready to Receive the Message")
      val data = client.subscribe("Trades")
     // informing main thread that now you can run
      latch.countDown()
      data.iterator().asScala.foreach{
        x => val data = x.getData
          try{
            val classobj = Serialization.toObj(data)
            val (validTrades, invalidTrades) = classobj.partition(TradeValidation.isValid)
            val rejectedResponses = invalidTrades.map { trade =>
              TradeResponse(trade.tradeId, "REJECTED", "Invalid trade details")
            }

            val dbResponses = DatabaseConnection.insertTrades(validTrades)

            val allResponses = dbResponses ++ rejectedResponses
            allResponses.foreach { res =>
              val responseJson = Serialization.resobjtojson(res)
              client.publish("TradesResponse", responseJson)
            }

            client.publishFlush()
//            println(s"Published ${allResponses.size} response(s) successfully")
          }catch {
            case e: Exception =>
              val failResponse = TradeResponse("UNKNOWN", "FAILED", s"Processing error: ${e.getMessage}")
              val failJson = Serialization.resobjtojson(failResponse)
              client.publish("TradesResponse", failJson)
              client.publishFlush()
          }
      }

    }catch {
      case e:Exception => println(s"error := ${e.getMessage}")
    }finally {
      client.close()
    }
  }

}
