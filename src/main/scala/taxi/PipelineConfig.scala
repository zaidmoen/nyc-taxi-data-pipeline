package taxi

import java.time.YearMonth

final case class PipelineConfig(input: String, output: String, month: YearMonth, master: Option[String], partitions: Int) {
  def monthKey: String = month.toString
  def path(layer: String): String = output.stripSuffix("/") + "/" + monthKey + "/" + layer
}

object PipelineConfig {
  def parse(args: Array[String]): PipelineConfig = {
    require(args.length % 2 == 0, "Arguments must be --key value pairs")
    val pairs = args.grouped(2).map { a =>
      require(a(0).startsWith("--"), s"Invalid argument: ${a(0)}")
      a(0).drop(2) -> a(1)
    }.toVector
    require(pairs.map(_._1).distinct.size == pairs.size, "Duplicate arguments")
    val opts = pairs.toMap
    require(opts.keySet.subsetOf(Set("input", "output", "month", "master", "partitions")), "Unknown argument")
    def required(k: String): String = opts.get(k).filter(_.trim.nonEmpty).getOrElse(
      throw new IllegalArgumentException(s"Missing --$k"))
    val input = required("input")
    val output = required("output")
    require(input.stripSuffix("/") != output.stripSuffix("/"), "Input and output must differ")
    val monthText = required("month")
    require(monthText.matches("[0-9]{4}-[0-9]{2}"), "Month must use YYYY-MM")
    val partitions = opts.getOrElse("partitions", "8").toInt
    require(partitions > 0, "partitions must be positive")
    PipelineConfig(input, output, YearMonth.parse(monthText), opts.get("master"), partitions)
  }
}
