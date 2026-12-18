package com.service

import com.model.Trade

object TradeValidation {

  def isValid(trade:Trade):Boolean={

        trade.tradeId != null && trade.tradeId.trim.nonEmpty &&
        trade.symbol != null &&  trade.symbol.trim.nonEmpty &&
        trade.quantity > 0 &&
        trade.price > 0 &&
        (trade.side == "BUY" || trade.side == "SELL") &&
        trade.status == "NEW"

  }
}
