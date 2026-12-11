package taxi

import java.time.YearMonth
import org.apache.spark.sql.SparkSession
import org.apache.spark.sql.functions._
import org.scalatest.BeforeAndAfterAll
import org.scalatest.funsuite.AnyFunSuite

class TransformationsSpec extends AnyFunSuite with BeforeAndAfterAll {
  private var spark: SparkSession = _

  override protected def beforeAll(): Unit = {
    super.beforeAll()
    spark = SparkRuntime.open(PipelineConfig("raw", "lake", YearMonth.of(2025, 1), Some("local[2]"), 2))
    spark.sparkContext.setLogLevel("ERROR")
  }

  override protected def afterAll(): Unit = {
    try { if (spark != null) spark.stop() } finally super.afterAll()
  }

  private def fixture() = {
    val session = spark
    import session.implicits._
    Seq(
      ("2025-01-01 10:00:00", "2025-01-01 10:20:00", 10, 20, 1, 3.0, 12.0, 2.0, 15.0, 1),
      ("2025-01-01 10:30:00", "2025-01-01 10:40:00", 10, 20, 1, 2.0, -5.0, 0.0, -5.0, 1),
      ("2025-01-01 12:00:00", "2025-01-01 11:00:00", 10, 20, 1, 1.0, 8.0, 0.0, 8.0, 2)
    ).toDF("tpep_pickup_datetime", "tpep_dropoff_datetime", "PULocationID", "DOLocationID",
      "passenger_count", "trip_distance", "fare_amount", "tip_amount", "total_amount", "payment_type")
      .withColumn("_source_file", lit("fixture.parquet"))
      .withColumn("_batch_month", lit("2025-01"))
  }

  test("classifies invalid durations without dropping signed fare adjustments") {
    val classified = Quality.classify(TripSchema.normalize(fixture()))
    assert(Quality.accepted(classified).count() == 2)
    val rejected = Quality.rejected(classified).first()
    assert(rejected.getAs[Seq[String]]("rejection_reasons").contains("nonpositive_duration"))
  }

  test("computes daily and hourly metrics from accepted rows only") {
    val trips = Silver.enrich(Quality.accepted(Quality.classify(TripSchema.normalize(fixture()))))
    val daily = Gold.daily(trips).first()
    assert(daily.getAs[Long]("trip_count") == 2)
    assert(daily.getAs[java.math.BigDecimal]("net_reported_total").compareTo(new java.math.BigDecimal("10.00")) == 0)
    assert(math.abs(daily.getAs[Double]("avg_duration_minutes") - 15.0) < 0.0001)
    assert(Gold.hourly(trips).count() == 1)
    assert(Gold.zoneRanking(trips).first().getAs[Int]("zone_rank") == 1)
  }
}
