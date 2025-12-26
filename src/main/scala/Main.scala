import scala.annotation.meta.field
import scala.util.matching.Regex
import scala.util.parsing.combinator._
import scala.util.Random
import scala.collection.mutable
import scala.io.Source
import scala.util.{Try, Using}
import java.sql.{Connection, DriverManager}

object ScalaJdbcConnectSelect:
  def connect(): scala.collection.mutable.Map[String, List[String]] =
    //not safe use .env file!!!
    val url = "jdbc:mysql://localhost:3306/codetest"

    val username = "codetest"
    val password = "swordfish"

    var connection: Connection = null

    import scala.collection.mutable.Map
    import scala.collection.mutable.ListBuffer

    try {
      connection = DriverManager.getConnection(url, username, password)
      println("Connection successful!")
      val acc = scala.collection.mutable.Map.empty[String, List[String]]
      val stmt = connection.createStatement()
      val results = stmt.executeQuery("SHOW TABLES")
      while (results.next()) {
        val tableName = results.getString(1)
        val stmt2 = connection.createStatement()
        val results2 = stmt2.executeQuery(s"SHOW COLUMNS FROM $tableName")
        val buffer = ListBuffer[String]()
        while (results2.next()) {
          buffer += results2.getString(1)
        }
        acc += (tableName -> buffer.toList) 
      }
      return acc
    } catch {
      case e: Exception => 
        e.printStackTrace()
        scala.collection.mutable.Map.empty[String, List[String]]
    } finally {
      if (connection != null) connection.close()
    }





object JsonParser extends RegexParsers:
  override def skipWhitespace = true
  override val whiteSpace: Regex = "( |\t|\n)+".r

  enum Json_KEY:
    case Key(id:String)

  enum Json_VALUE:
    case JSTRING(value:String)
    case JNUMBER(value:Double)
    case JBOOL(value:Boolean)
    case JLIST(value:List[Json_VALUE])
    case JOBJECT(fields: List[(Json_KEY, Json_VALUE)])
    case JNULL

    
  //extension (p: Json_VALUE)
  //  def show_me : String = p.value

  def show_me_final(vales: Json_VALUE): String | Double | Boolean | Null = vales.match{
    case Json_VALUE.JSTRING(value) => value
    case Json_VALUE.JNUMBER(value) => value
    case Json_VALUE.JBOOL(value) => value
    case Json_VALUE.JNULL => null
  }
  

  trait Show[A]:
    type Out
    def show(x: A): Out


  given Show[Json_VALUE.JSTRING] with {
    type Out = String
    def show(x: Json_VALUE.JSTRING): String = x.value
  }

  given Show[Json_VALUE.JNUMBER] with {
    type Out = Double
    def show(x: Json_VALUE.JNUMBER): Double = x.value
  }

  given Show[Json_VALUE.JBOOL] with {
    type Out = Boolean
    def show(x: Json_VALUE.JBOOL): Boolean = x.value
  }

  given Show[Json_VALUE.JLIST] with {
    type Out = List[Json_VALUE]
    def show(x: Json_VALUE.JLIST): List[Json_VALUE] = x.value
  }

  given Show[Json_VALUE.JOBJECT] with {
    type Out = List[(Json_KEY, Json_VALUE)]
    def show(x: Json_VALUE.JOBJECT): List[(Json_KEY, Json_VALUE)] = x.fields
  }

  import Json_VALUE._
  given Show[JNULL.type] with {
    type Out = Null
    def show(x: JNULL.type): Null = null
  }

  def extractValue[A <: Json_VALUE](json: A)(using showInst: Show[A]): showInst.Out = 
    showInst.show(json)


  def show_Json(j: Json_VALUE): String = j match
    case Json_VALUE.JSTRING(value) => "\"" + value + "\""
    case Json_VALUE.JNUMBER(value) => value.toString
    case Json_VALUE.JBOOL(value) => value.toString
    case Json_VALUE.JLIST(values) =>
      values.map(show_Json).mkString("[", ",", "]")
    case Json_VALUE.JOBJECT(fields) =>
      fields.map { case (Json_KEY.Key(k), v) => "\"" + k + "\":" + show_Json(v) }
            .mkString("{", ",", "}")

  def getField(obj: Json_VALUE, key: String): Option[String] = obj match
    case Json_VALUE.JOBJECT(fields) =>
      fields.collectFirst {
        case (Json_KEY.Key(k), v) if k == key => show_Json(v)
      }
    case _ => None

  def allFields(obj: Json_VALUE): List[String] =obj match
    case Json_VALUE.JOBJECT(fields) =>
      fields.flatMap{
        case (Json_KEY.Key(k), v) => k :: allFields(v)
      }
    case _ => Nil

  //def field2value_v3_old_old(fields_target: List[String], obj: Json_VALUE): Map[String, Json_VALUE] = obj match
  //  case Json_VALUE.JOBJECT(fields) =>
  //      fields.flatMap{
  //        case (Json_KEY.Key(k), v) => if fields_target.contains(k) then (k,v) +: field2value_v3(fields_target,v).toList else field2value_v3(fields_target, v).toList
  //      }.foldLeft(Map.empty[String, Json_VALUE]){
  //        case (acc, (key, value)) => acc + (key -> value)
  //      }
  //  case _ => Map.empty

  //def field2value_v3_old(fields_target: List[String], obj: Json_VALUE): Map[String, Json_VALUE] = obj match
  //  case Json_VALUE.JOBJECT(fields) =>
  //      println(s"🔍 Analisando objeto com ${fields.length} campos")
  //      println(s"   Campos alvo: $fields_target")
  //      
  //      val resultado = fields.flatMap{
  //        case (Json_KEY.Key(k), v) => 
  //          val aux = show_Json
  //          println(s"   - Campo atual: '$k'")
  //          if fields_target.contains(k.replace("\"", "")) then 
  //            println(s"     ✅ ENCONTRADO! Adicionando '$k'")
  //            (k,v) +: field2value_v3(fields_target,v).toList 
  //          else 
  //            println(s"     ❌ Não é alvo. Buscando recursivamente...")
  //            field2value_v3(fields_target, v).toList
  //      }.foldLeft(Map.empty[String, Json_VALUE]){
  //        case (acc, (key, value)) => 
  //          println(s"   📥 Fold: adicionando '$key' ao acumulador")
  //          acc + (key -> value)
  //      }
  //      println(s"   📊 Resultado deste nível: $resultado")
  //      resultado

  //  case Json_VALUE.JLIST(l) => 
  //      println(s"📋 Analisando lista com ${l.length} elementos")
  //      // Combinar todos os Maps da lista em um único Map
  //      l.foldLeft(Map.empty[String, Json_VALUE]) {
  //        case (acc, item) => acc ++ field2value_v3(fields_target, item)
  //      }
        
  //  case _ => 
  //      println(s"   💤 Não é um objeto, retornando vazio")
  //      Map.empty

  //def field2value_v3_old(fields_target: List[String], obj: Json_VALUE): Map[String, List[Json_VALUE]] = obj match
  //  case Json_VALUE.JOBJECT(fields) =>
  //      println(s"🔍 Analisando objeto com ${fields.length} campos")
  //      println(s"   Campos alvo: $fields_target")
        
  //      val resultado = fields.flatMap{
  //        case (Json_KEY.Key(k), v) => 
  //          val aux = show_Json
  //          println(s"   - Campo atual: '$k'")
  //          if fields_target.contains(k.replace("\"", "")) then 
  //            println(s"     ✅ ENCONTRADO! Adicionando '$k'")
  //            List((k,v)) +: field2value_v3(fields_target,v).toList 
  //          else 
  //            println(s"     ❌ Não é alvo. Buscando recursivamente...")
  //            field2value_v3(fields_target, v).toList
  //      }.foldLeft(Map.empty[String, List[Json_VALUE]]){
  //        case (acc, (key: String, value: Json_VALUE)) => 
  //          println(value)
  //          acc.get(key) match
  //            case Some(existingValues) => 
  //              println(s"     📦 Chave existente, adicionando à lista (total: ${existingValues.length + 1})")
  //              acc + (key -> (value :: existingValues))
  //            case None => 
  //              println(s"     🆕 Nova chave, criando lista")
  //              acc + (key -> List(value))
  //      }
  //      println(s"   📊 Resultado deste nível: $resultado")
  //      resultado

//    case Json_VALUE.JLIST(l) => 
//        println(s"📋 Analisando lista com ${l.length} elementos")
//        l.foldLeft(Map.empty[String, List[Json_VALUE]]) {
//          case (acc, item) => 
//            val itemMap = field2value_v3(fields_target, item)
//            itemMap.foldLeft(acc) {
//              case (innerAcc, (key, values)) =>
//                innerAcc.get(key) match
//                  case Some(existingValues) => innerAcc + (key -> (values ::: existingValues))
//                  case None => innerAcc + (key -> values)
//            }
//        }
        
//    case _ => 
//        println(s"   💤 Não é um objeto, retornando vazio")
//        Map.empty

  def wrapper(lista: List[(String,Json_VALUE)]): Map[String, List[Json_VALUE]] =
    lista.foldLeft(Map.empty[String, List[Json_VALUE]]) {
      case (acc, (key: String, value: Json_VALUE)) =>
        acc.get(key) match
          case Some(existingValues) => 
            val new_list = value :: existingValues
            acc - key.replace("\"", "") + (key.replace("\"", "") -> new_list)
          case None =>
            acc + (key.replace("\"", "") -> List(value)) 
    }

  def field2value_v2_5(fields_target: List[String], obj: Json_VALUE): List[(String,Json_VALUE)] = obj match
    case Json_VALUE.JOBJECT(fields) =>
        println(s"🔍 Analisando objeto com ${fields.length} campos")
        println(s"   Campos alvo: $fields_target")
        
        val resultado = fields.flatMap{
          case (Json_KEY.Key(k), v) => 
            val aux = show_Json
            println(s"   - Campo atual: '$k'")
            if fields_target.contains(k.replace("\"", "")) then 
              println(s"     ✅ ENCONTRADO! Adicionando '$k'")
              (k,v) :: field2value_v2_5(fields_target,v)
            else 
              println(s"     ❌ Não é alvo. Buscando recursivamente...")
              field2value_v2_5(fields_target, v)
        }
        println(s"   📊 Resultado deste nível: $resultado")
        resultado

    case Json_VALUE.JLIST(l) => 
        println(s"📋 Analisando lista com ${l.length} elementos")
        l.foldLeft(List.empty[(String,Json_VALUE)]) {
          case (acc, item) => 
            val itemMap = field2value_v2_5(fields_target, item)
            acc ++ itemMap
        }
        
    case _ => 
        println(s"   💤 Não é um objeto, retornando vazio")
        List.empty[(String,Json_VALUE)]

//  def field2value_v3(fields_target: List[String], obj: Json_VALUE): Map[String, List[Json_VALUE]] = obj match
//    case Json_VALUE.JOBJECT(fields) =>
//        println(s"🔍 Analisando objeto com ${fields.length} campos")
//        println(s"   Campos alvo: $fields_target")
        
//        val resultado = fields.flatMap{
//          case (Json_KEY.Key(k), v) => 
//            val aux = show_Json
//            println(s"   - Campo atual: '$k'")
//            if fields_target.contains(k.replace("\"", "")) then 
//              println(s"     ✅ ENCONTRADO! Adicionando '$k'")
//              field2value_v3(fields_target,v) + (k -> List(v)) 
//            else 
//              println(s"     ❌ Não é alvo. Buscando recursivamente...")
//              field2value_v3(fields_target, v)
//        }.foldLeft(Map.empty[String, List[Json_VALUE]]){
//          case (acc, (key: String, value: List[Json_VALUE])) => 
//            println(value)
//            acc.get(key) match
//              case Some(existingValues) => 
//                println(s"     📦 Chave existente, adicionando à lista (total: ${existingValues.length + 1})")
//                acc + (key -> (value :: existingValues))
//              case None => 
//                println(s"     🆕 Nova chave, criando lista")
//                acc + (key -> List(value))

          //case (acc, (key: String, value: List[Json_VALUE])) =>
          //  println(key)
          //  acc.get(key) match
          //    case Some(existingValues) =>
          //      acc + (key -> (value :: existingValues))
          //    case None =>
          //      acc + (key -> value)
//        }
//        println(s"   📊 Resultado deste nível: $resultado")
//        resultado

//    case Json_VALUE.JLIST(l) => 
//        println(s"📋 Analisando lista com ${l.length} elementos")
//        l.foldLeft(Map.empty[String, List[Json_VALUE]]) {
//          case (acc, item) => 
//            val itemMap = field2value_v3(fields_target, item)
//            itemMap.foldLeft(acc) {
//              case (innerAcc, (key, values)) =>
//                innerAcc.get(key) match
//                  case Some(existingValues) => innerAcc + (key -> (values ::: existingValues))
//                  case None => innerAcc + (key -> values)
//            }
//        }
        
//    case _ => 
//        println(s"   💤 Não é um objeto, retornando vazio")
//        Map.empty

  def subField(obj: Json_VALUE, key:String, new_content: Json_VALUE): Json_VALUE = obj match
    case Json_VALUE.JOBJECT(fields) => 
      val new_fields = fields.map{
        case (Json_KEY.Key(k), v) if k == key => (Json_KEY.Key(k),new_content)
        case pair => pair
      }
      Json_VALUE.JOBJECT(new_fields)
    case _ => obj

  def subField_v2(obj: Json_VALUE, key:String, new_content: Json_VALUE): Json_VALUE = obj match
    case Json_VALUE.JOBJECT(fields) => 
      val new_fields = fields.map{
        case (Json_KEY.Key(k), v) if k == key => (Json_KEY.Key(k),new_content)
        case (Json_KEY.Key(k), v) if k != key => (Json_KEY.Key(k),subField(v,key,new_content))
        case pair => pair
      }
      Json_VALUE.JOBJECT(new_fields)
    case _ => obj 
    
    
  def key_parser: Parser[Json_KEY] =
    """[\"a-zA-Z_][\"a-zA-Z0-9_-]*""".r ^^ (s => Json_KEY.Key(s))

  def string_value: Parser[Json_VALUE] =
    "\"" ~> """[^"]*""".r <~ "\"" ^^ (s => Json_VALUE.JSTRING(s))

  def number_value: Parser[Json_VALUE] =
    """-?\d+(\.\d+)?""".r ^^ (n => Json_VALUE.JNUMBER(n.toDouble))

  def literal_value: Parser[Json_VALUE] =
    "true"  ^^^ Json_VALUE.JBOOL(true)  |
    "false" ^^^ Json_VALUE.JBOOL(false)

  def list_value: Parser[Json_VALUE] =
    "[" ~> repsep(value, ",") <~ "]" ^^ (lst => Json_VALUE.JLIST(lst))

  def null_value: Parser[Json_VALUE] =
    "null" ^^^ Json_VALUE.JNULL

  def value: Parser[Json_VALUE] =
    null_value | literal_value | string_value | number_value | list_value | start_parser

  def member: Parser[(Json_KEY, Json_VALUE)] =
    key_parser ~ ":" ~ value ^^ { case k ~ ":" ~ v => (k, v) }

  def start_parser: Parser[Json_VALUE] =
    "{" ~> repsep(member, ",") <~ "}" ^^ (pairs => Json_VALUE.JOBJECT(pairs))



@main def testJsonParser(): Unit =
    import JsonParser._
    import ScalaJdbcConnectSelect._
    import java.nio.file.{Files, Paths}

    def readJsonFileBasic(filePath: String): String = 
      Source.fromFile(filePath).mkString

    println("Begin")

    val input2 = """[{"id":4 , "person": [{"name": "Maria", "age": 25},{"name": "Tiago", "age": 35}]}, {"id":4 , "person": [{"name": "Maria", "age": 25},{"name": "Tiago", "age": 35}]}]"""

    //val res1 = wrapper(field2value_v2_5(List("id","age"),parseAll(start_parser, input2).get))

    //val res = parseAll(start_parser, input2)

    //println(res1)
    //println(res)

    //val jsonString = readJsonFileBasic("data.json").toString()
    //println(jsonString.map(x => field2value_v3(List("Property_Title","Rehab_Calculation"),parseAll(start_parser, x).get)))

    val content: String = Files.readString(Paths.get("test-data.json"))

    val res = wrapper(field2value_v2_5(List("Underwriting_Rehab","Property_Title"),parseAll(start_parser, content).get))
    println(res)

    val valores = connect()

    valores.map{
      case (tabelas,colunas) =>
        val s = wrapper(field2value_v2_5(colunas,parseAll(start_parser, content).get)).map{case (tab,col) => (tab,col.map{x => show_me_final(x)})}
        println(s)
        val chaves = s.keys.mkString(",")
        println(s.values.map(x => x.head))
        val valoresHead = s.values.map { lista =>
          lista.headOption.getOrElse("VALOR_PADRAO") // Evita NoSuchElementException
        }
        println(colunas.map(_ => "?").mkString(", "))
        println(valoresHead)
        println(tabelas)
    }

    //println(connect())


