package taxi

import org.scalatest.funsuite.AnyFunSuite

class PipelineConfigSpec extends AnyFunSuite {
  private val args = Array("--input", "raw.parquet", "--output", "lake", "--month", "2025-01")

  test("constructs deterministic month-scoped output paths") {
    val config = PipelineConfig.parse(args)
    assert(config.path("silver") == "lake/2025-01/silver")
    assert(config.partitions == 8)
  }

  test("rejects duplicate options and invalid partition count") {
    intercept[IllegalArgumentException](PipelineConfig.parse(args ++ Array("--month", "2025-02")))
    intercept[IllegalArgumentException](PipelineConfig.parse(args ++ Array("--partitions", "0")))
  }

  test("rejects unknown options and identical source and destination") {
    intercept[IllegalArgumentException](PipelineConfig.parse(args ++ Array("--extra", "x")))
    intercept[IllegalArgumentException](PipelineConfig.parse(Array("--input", "lake", "--output", "lake", "--month", "2025-01")))
  }
}
