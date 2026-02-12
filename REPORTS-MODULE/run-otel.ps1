$env:JAVA_TOOL_OPTIONS = `
"-javaagent:`"D:/work space/middleware-common-fork/REPORTS-MODULE/opentelemetry-javaagent.jar`" " +
        "-Dotel.service.name=reports-module " +
        "-Dotel.traces.exporter=otlp " +
        "-Dotel.logs.exporter=otlp " +
        "-Dotel.exporter.otlp.endpoint=http://192.168.12.243:4318 " +
        "-Dotel.exporter.otlp.protocol=http/protobuf " +
        "-Dotel.exporter.logging.enabled=false " +
        "-Dotel.metrics.exporter=none " +
        "-Dotel.instrumentation.jdbc.enabled=true " +
        "-Dotel.instrumentation.jdbc.statement-sanitizer.enabled=false " +
        "-Dotel.instrumentation.jboss-logmanager-mdc.enabled=true " +
        "-Dotel.instrumentation.agroal.enabled=true " +     # Enable Agroal (Quarkus DB pool) instrumentation for DB traces
"-Dotel.instrumentation.jdbc-datasource.enabled=true " + # Enable JDBC datasource spans
"-Dotel.instrumentation.java-util-logging.enabled=true"   # Enable OTEL → JUL/JBoss logging MDC so traceId/spanId appear in logs


.\mvnw quarkus:dev -Ddebug=5006
