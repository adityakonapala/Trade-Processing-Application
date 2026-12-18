package com.service
import com.model.Trade
import scala.io.Source
object CsvTradeReader {
  def readChunks(filepath:String , chunkSize:Int):Iterator[List[Trade]]={
    val source = Source.fromFile(filepath)
    val tradeIterator = source.getLines()
      .map(_.trim)  // remove un wanted spaces
      .drop(1) // drop the 1 st line which is header
      .filter(_.nonEmpty)
      .map{
        line => val col = line.split(",")
          Trade(
            tradeId = col(0),
            symbol = col(1).toUpperCase,
            quantity = col(2).toInt,
            price = BigDecimal(col(3)),
            side = col(4).toUpperCase,
            status = col(5).toUpperCase
          )
      }
    val chunked = tradeIterator.grouped(chunkSize).map(_.toList)
    chunked
  }
}
