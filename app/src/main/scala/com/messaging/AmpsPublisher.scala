package com.messaging

import com.crankuptheamps.client.Client
import com.model.Trade
import com.serialization.Serialization
object AmpsPublisher{

  val client = new Client("Publisher")

  def publisher(tradechunks:Iterator[List[Trade]], url:String ="tcp://localhost:9007/amps/json" ): Unit = {
    val startTime = System.currentTimeMillis()
    var totalSent = 0
    var totalSuccess = 0
    var totalDuplicate = 0
    var totalRejected = 0
    var totalFailed = 0
    var chunkNumber = 0
    try {
      client.connect(url)
      client.logon()
      // subscribe to the response
      val responseStream = client.subscribe("TradesResponse")

      // publish the data
      while (tradechunks.hasNext){
        val chunk = tradechunks.next()
        if (chunk.nonEmpty){
          chunkNumber+=1
          val json =Serialization.toJson(chunk)

          // published one chunk of trades
          client.publish("Trades", json)
          client.publishFlush()
          totalSent+=chunk.size

          val isSmallBatch = chunk.size<=50
          if(isSmallBatch){
            println("the publisher published the json data")
          }
          // 2. Wait for all responses of this chunk before sending the next chunk
          var receivedInChunk = 0
          var chunkFailed = false

          while (receivedInChunk < chunk.size && !chunkFailed && responseStream.hasNext) {
            val responseJson = responseStream.next().getData
            val response = Serialization.jsonToResponse(responseJson)
            receivedInChunk += 1

            if (isSmallBatch) {
              println(responseJson)
            }

            response.status match {
              case "SUCCESS"   => totalSuccess += 1
              case "DUPLICATE" => totalDuplicate += 1
              case "REJECTED"  => totalRejected += 1
              case _ =>
                totalFailed += 1
                if (response.tradeId == "UNKNOWN") {
                  chunkFailed = true
                }
            }
          }

          if (!isSmallBatch) {
            println(s"Chunk #$chunkNumber processed ($totalSent trades sent so far)...")
          }
        }
      }

      val TimeTaken = (System.currentTimeMillis() - startTime) / 1000.0
      println("=" * 50)
      println(f"Processing Complete in $TimeTaken%.2f seconds")
      println(s"Total Trades Sent : $totalSent")
      println(s"SUCCESS           : $totalSuccess")
      println(s"DUPLICATE         : $totalDuplicate")
      println(s"REJECTED          : $totalRejected")
      println(s"FAILED            : $totalFailed")
      println("=" * 50)

    } catch {
      case e: Exception => println(s"Publisher error := ${e.getMessage}")
    } finally {
      client.close()
    }
  }
}
