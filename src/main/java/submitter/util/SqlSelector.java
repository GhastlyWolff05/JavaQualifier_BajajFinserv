package src.main.java.submitter.util;

public class SqlSelector {

  // Q1 (PostgreSQL)
  private static final String SQL_Q1_PG = """
WITH nf AS (
  SELECT
    p.amount AS SALARY,
    e.first_name,
    e.last_name,
    e.dob,
    d.department_name
  FROM payments p
  JOIN employee e   ON e.emp_id = p.emp_id
  JOIN department d ON d.department_id = e.department
  WHERE EXTRACT(DAY FROM p.payment_time) <> 1
)
SELECT
  SALARY,
  (first_name || ' ' || last_name) AS NAME,
  DATE_PART('year', AGE(CURRENT_DATE, dob)) AS AGE,
  department_name AS DEPARTMENT_NAME
FROM nf
ORDER BY SALARY DESC
LIMIT 1;
""";

  // Q1 (MySQL)
  private static final String SQL_Q1_MYSQL = """
SELECT
  p.amount AS SALARY,
  CONCAT(e.first_name, ' ', e.last_name) AS NAME,
  TIMESTAMPDIFF(YEAR, e.dob, CURDATE()) AS AGE,
  d.department_name AS DEPARTMENT_NAME
FROM payments p
JOIN employee e   ON e.emp_id = p.emp_id
JOIN department d ON d.department_id = e.department
WHERE DAY(p.payment_time) <> 1
ORDER BY p.amount DESC
LIMIT 1;
""";

  // Placeholder for Q2 (if your paper had a second question; add actual SQL here)
  private static final String SQL_Q2_PG = "-- TODO: Provide Q2 PostgreSQL SQL here";
  private static final String SQL_Q2_MYSQL = "-- TODO: Provide Q2 MySQL SQL here";

  private static boolean isOddLastTwo(String regNo) {
    String digits = regNo.replaceAll("\\D+", "");
    if (digits.length() < 2) return Integer.parseInt(digits) % 2 == 1;
    int lastTwo = Integer.parseInt(digits.substring(digits.length() - 2));
    return (lastTwo % 2) == 1;
  }

  public static String selectSql(String regNo, String dialect) {
    boolean odd = isOddLastTwo(regNo);
    boolean pg  = "postgres".equalsIgnoreCase(dialect);
    if (odd) {
      return pg ? SQL_Q1_PG : SQL_Q1_MYSQL;
    } else {
      return pg ? SQL_Q2_PG : SQL_Q2_MYSQL;
    }
  }
}

