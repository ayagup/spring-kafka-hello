FROM python:3.10-slim-bullseye

# Install Java and MySQL client (required for PySpark)
RUN apt-get update && \
    apt-get install -y --no-install-recommends openjdk-11-jre-headless procps default-mysql-client ca-certificates-java openssl && \
    rm -rf /var/lib/apt/lists/* && \
    update-ca-certificates

ENV JAVA_HOME=/usr/lib/jvm/java-11-openjdk-amd64

# Fetch Google OAuth token endpoint cert (including proxy/intermediate certs) and import into Java keystore
RUN openssl s_client -showcerts -connect oauth2.googleapis.com:443 </dev/null 2>/dev/null | \
    awk '/BEGIN CERTIFICATE/,/END CERTIFICATE/{ print }' > /tmp/google-chain.pem && \
    csplit -z -f /tmp/cert- /tmp/google-chain.pem '/-----BEGIN CERTIFICATE-----/' '{*}' && \
    for cert in /tmp/cert-*; do \
      keytool -importcert -noprompt -trustcacerts \
        -alias "google-$(basename $cert)" \
        -file "$cert" \
        -keystore $JAVA_HOME/lib/security/cacerts \
        -storepass changeit 2>/dev/null || true; \
    done && \
    rm -f /tmp/cert-* /tmp/google-chain.pem

# Install PySpark
RUN pip install --no-cache-dir --trusted-host pypi.org --trusted-host pypi.python.org --trusted-host files.pythonhosted.org pyspark==3.3.0

# Download MySQL JDBC driver and BigQuery connector
RUN mkdir -p /opt/spark/jars && \
    apt-get update && apt-get install -y --no-install-recommends wget && \
    wget --no-check-certificate -O /opt/spark/jars/mysql-connector-java-8.0.30.jar \
      https://repo1.maven.org/maven2/mysql/mysql-connector-java/8.0.30/mysql-connector-java-8.0.30.jar && \
    wget --no-check-certificate -O /opt/spark/jars/spark-bigquery-with-dependencies_2.12-0.32.2.jar \
      https://repo1.maven.org/maven2/com/google/cloud/spark/spark-bigquery-with-dependencies_2.12/0.32.2/spark-bigquery-with-dependencies_2.12-0.32.2.jar && \
    apt-get purge -y wget && apt-get autoremove -y && rm -rf /var/lib/apt/lists/*

ENV SPARK_CLASSPATH=/opt/spark/jars/mysql-connector-java-8.0.30.jar:/opt/spark/jars/spark-bigquery-with-dependencies_2.12-0.32.2.jar

WORKDIR /app

COPY main.py .

# Keep container running so you can exec into it
CMD ["tail", "-f", "/dev/null"]