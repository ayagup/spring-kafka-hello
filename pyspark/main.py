import os
from pyspark.sql import SparkSession


def main():
    spark_master = os.environ.get("SPARK_MASTER_URL", "spark://spark-master:7077")
    hdfs_url = os.environ.get("HDFS_URL", "hdfs://namenode:9000")

    spark = (
        SparkSession.builder
        .appName("PySpark Docker Job")
        .master("local[*]")
        .config("spark.hadoop.fs.defaultFS", hdfs_url)
        .getOrCreate()
    )

    # Sample job: create a DataFrame, transform, and show results
    data = [
        ("Alice", 34, "Engineering"),
        ("Bob", 45, "Marketing"),
        ("Charlie", 29, "Engineering"),
        ("Diana", 31, "Marketing"),
        ("Eve", 38, "Engineering"),
    ]
    columns = ["name", "age", "department"]

    df = spark.createDataFrame(data, columns)
    print("=== Input Data ===")
    df.show()

    # Group by department and compute average age
    result = df.groupBy("department").avg("age")
    print("=== Average Age by Department ===")
    result.show()

    # Write result to HDFS
    output_path = f"{hdfs_url}/output/avg_age_by_dept"
    result.write.mode("overwrite").csv(output_path, header=True)
    print(f"Results written to {output_path}")

    spark.stop()
    print("Spark job completed successfully.")


if __name__ == "__main__":
    main()
