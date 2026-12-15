package org.example

import com.database.DatabaseConnection
import com.messaging.{AmpsPublisher, AmpsSubscriber}
import com.serialization.Serialization
import java.util.concurrent.CountDownLatch
import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.Future

object App {
  def main(args: Array[String]): Unit = {
    // form the starter we got the trades we have to process
    // the starter is like the ui in cmd from there the user choose the operations interact with app
    val tradesToProcess = Starter.starter()

    // Convert case class list into JSON
    val jsonData = Serialization.toJson(tradesToProcess)

    // DB creation and table creation
    DatabaseConnection.dbConnection()
    DatabaseConnection.createTable()

    // Wait for subscriber to subscribe before publishing

    /*
    * At first i use Thread.sleep() to stop the main thread for fixed time but later i recall amar told us not use the
    * thread.sleep()  so search for other alternatives i found this CountDouwnLatch*/

    val latch = new CountDownLatch(1)
    Future {
      AmpsSubscriber.subscriber(latch)
    }
    println("Waiting for subscriber to subscribe to the topic...")
    latch.await()

    // Publish the JSON data
    AmpsPublisher.publisher(jsonData)
  }

}