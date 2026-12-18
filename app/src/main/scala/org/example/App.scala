package org.example

import com.database.DatabaseConnection
import com.messaging.{AmpsPublisher, AmpsSubscriber}
import java.util.concurrent.CountDownLatch
import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.Future

object App {
  def main(args: Array[String]): Unit = {
    // DB creation and table creation
    DatabaseConnection.dbConnection()
    DatabaseConnection.createTable()


    // form the starter we got the trades we have to process
    // the starter is like the ui in cmd from there the user choose the operations interact with app
    val tradeChunks = Starter.starter()

    // Wait for subscriber to subscribe before publishing

    /*
    * Initially I use Thread.sleep() to stop the main thread for some time But it is not the good approach in production
    * So I came up with this approach CountDownLatch
     * */

    val latch = new CountDownLatch(1)
    Future {
      AmpsSubscriber.subscriber(latch)
    }
    println("Waiting for subscriber to subscribe to the topic...")
    latch.await()

    // Publish the JSON data
    AmpsPublisher.publisher(tradeChunks)
  }

}