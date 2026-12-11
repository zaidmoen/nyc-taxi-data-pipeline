package taxi

import org.apache.spark.sql.DataFrame
import org.apache.spark.sql.expressions.Window
import org.apache.spark.sql.functions._

object Gold {
  def daily(trips: DataFrame): DataFrame = trips.groupBy("pickup_date")
    .agg(count(lit(1)).as("trip_count"), sum("fare_amount").as("net_reported_fares"),
      sum("total_amount").as("net_reported_total"), avg("duration_minutes").as("avg_duration_minutes"),
      avg("trip_distance_miles").as("avg_distance_miles"))

  def hourly(trips: DataFrame): DataFrame = trips.groupBy("pickup_date", "pickup_hour")
    .agg(count(lit(1)).as("trip_count"), sum("total_amount").as("net_reported_total"))

  def zoneRanking(trips: DataFrame): DataFrame = {
    val counts = trips.groupBy("pickup_date", "pickup_zone_id")
      .agg(count(lit(1)).as("trip_count"))
    val ranking = Window.partitionBy("pickup_date").orderBy(desc("trip_count"), asc("pickup_zone_id"))
    counts.withColumn("zone_rank", row_number().over(ranking))
  }
}
