package taxi

import org.apache.spark.sql.DataFrame
import org.apache.spark.sql.functions._

object Silver {
  def enrich(accepted: DataFrame): DataFrame = accepted
    .withColumn("pickup_date", to_date(col("pickup_at")))
    .withColumn("pickup_hour", hour(col("pickup_at")))
    .withColumn("pickup_weekday", dayofweek(col("pickup_at")))
    .withColumn("duration_minutes", expr("timestampdiff(SECOND, pickup_at, dropoff_at)") / 60.0)
}
