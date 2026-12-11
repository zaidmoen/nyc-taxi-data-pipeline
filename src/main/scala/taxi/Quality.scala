package taxi

import org.apache.spark.sql.{Column, DataFrame}
import org.apache.spark.sql.functions._

object Quality {
  private def invalidZone(c: Column): Column = c.isNull || c < 1 || c > 265

  def classify(trips: DataFrame): DataFrame = {
    val reasons = Seq(
      when(col("pickup_at").isNull || col("dropoff_at").isNull, lit("missing_timestamp")),
      when(col("dropoff_at") <= col("pickup_at"), lit("nonpositive_duration")),
      when(date_format(col("pickup_at"), "yyyy-MM") =!= col("_batch_month"), lit("outside_batch_month")),
      when(col("trip_distance_miles").isNull || isnan(col("trip_distance_miles")) ||
        abs(col("trip_distance_miles")) === lit(Double.PositiveInfinity) ||
        col("trip_distance_miles") < 0, lit("invalid_distance")),
      when(invalidZone(col("pickup_zone_id")) || invalidZone(col("dropoff_zone_id")), lit("invalid_zone")),
      when(col("fare_amount").isNull || col("total_amount").isNull, lit("missing_financial_amount")),
      when(col("passenger_count") < 0, lit("negative_passenger_count"))
    )
    trips.withColumn("rejection_reasons", filter(array(reasons: _*), x => x.isNotNull))
      .withColumn("is_valid", size(col("rejection_reasons")) === 0)
  }

  def accepted(classified: DataFrame): DataFrame = classified.filter(col("is_valid"))
    .drop("is_valid", "rejection_reasons")
  def rejected(classified: DataFrame): DataFrame = classified.filter(!col("is_valid"))
}
