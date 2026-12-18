package com.serialization

import com.fasterxml.jackson.core.`type`.TypeReference
import com.fasterxml.jackson.databind.json.JsonMapper
import com.fasterxml.jackson.module.scala.DefaultScalaModule
import com.model.Trade
import com.model.TradeResponse

object Serialization {
  val mapper = JsonMapper.builder().addModule(DefaultScalaModule).build()

  // obj --> json
  def toJson(data:List[Trade]):String={
    mapper.writeValueAsString(data)
  }

  //json ---> obj
  def toObj(data:String):List[Trade]={
    mapper.readValue(data,new TypeReference[List[Trade]] {} )
  }

  // obj --> json for trade response
  def resobjtojson(data:TradeResponse):String={
    mapper.writeValueAsString(data)
  }

  // json --> obj for trade response
  def jsonToResponse(data: String): TradeResponse = {
    mapper.readValue(data, classOf[TradeResponse])
  }
}
