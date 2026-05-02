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
        .config("spark.jars", "/opt/spark/jars/mysql-connector-java-8.0.30.jar,/opt/spark/jars/spark-bigquery-with-dependencies_2.12-0.32.2.jar")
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
    result = df.groupBy("department").avg("age").withColumnRenamed("avg(age)", "avg_age")
    print("=== Average Age by Department ===")
    result.show()

    # Write result to MySQL
    mysql_url = os.environ.get("MYSQL_URL", "jdbc:mysql://mysql:3306/sparkdb")
    mysql_user = os.environ.get("MYSQL_USER", "sparkuser")
    mysql_password = os.environ.get("MYSQL_PASSWORD", "sparkpassword")

    result.write \
        .format("jdbc") \
        .option("url", mysql_url) \
        .option("dbtable", "avg_age_by_dept") \
        .option("user", mysql_user) \
        .option("password", mysql_password) \
        .option("driver", "com.mysql.cj.jdbc.Driver") \
        .mode("overwrite") \
        .save()
    print("Results written to MySQL table 'avg_age_by_dept'")

    # Write result to BigQuery
    bq_table = os.environ.get("BQ_TABLE", "translateqna.bls_qcew.avg_age_by_dept")
    credentials_file = os.environ.get("GOOGLE_APPLICATION_CREDENTIALS", "/app/credentials/translateqna-d8eb7f0291e8.json")

    result.write \
        .format("bigquery") \
        .option("table", bq_table) \
        .option("credentialsFile", credentials_file) \
        .option("writeMethod", "direct") \
        .mode("overwrite") \
        .save()
    print(f"Results written to BigQuery table '{bq_table}'")

    spark.stop()
    print("Spark job completed successfully.")


if __name__ == "__main__":
    main()
