package taxi

import org.apache.spark.sql.DataFrame
import org.apache.spark.sql.functions._
import org.apache.spark.sql.types._

object TripSchema {
  private val fields = Seq(
    ("tpep_pickup_datetime", "pickup_at", TimestampNTZType),
    ("tpep_dropoff_datetime", "dropoff_at", TimestampNTZType),
    ("PULocationID", "pickup_zone_id", IntegerType),
    ("DOLocationID", "dropoff_zone_id", IntegerType),
    ("passenger_count", "passenger_count", IntegerType),
    ("trip_distance", "trip_distance_miles", DoubleType),
    ("fare_amount", "fare_amount", DecimalType(18, 2)),
    ("tip_amount", "tip_amount", DecimalType(18, 2)),
    ("total_amount", "total_amount", DecimalType(18, 2)),
    ("payment_type", "payment_type", IntegerType)
  )

  def normalize(raw: DataFrame): DataFrame = {
    val missing = fields.map(_._1).filterNot(raw.columns.contains)
    require(missing.isEmpty, s"Missing TLC columns: ${missing.mkString(", ")}")
    raw.select((fields.map { case (source, target, dataType) =>
      col(source).cast(dataType).as(target)
    } ++ Seq(col("_source_file"), col("_batch_month"))): _*)
  }
}
