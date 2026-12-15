package com.messaging

import com.crankuptheamps.client.Client

object AmpsPublisher{

  val client = new Client("Publisher")

  def publisher(value: String,url:String ="tcp://localhost:9007/amps/json" ): Unit = {
    try {
      client.connect(url)
      client.logon()
      // subscribe to the response
      val data = client.subscribe("TradesResponse")
      // publish the data
      client.publish("Trades", value)
      client.publishFlush()
      println("The publisher publish the json data....")
      while (data.hasNext){
        val mesg = data.next()
        val tradedata = mesg.getData
        println(s"${tradedata}")
      }
    } catch {
      case e: Exception => println(s"error:= ${e.getMessage}")
    } finally {
      client.close()
    }
  }


}
