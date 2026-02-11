CREATE OR REPLACE PROCEDURE SP_SUMMARIZE_EMPLOYEE_HOURS (
  p_from_date IN DATE DEFAULT TRUNC(SYSDATE, 'IW') - 7,  -- last week's Monday
  p_to_date   IN DATE DEFAULT TRUNC(SYSDATE, 'IW') - 1   -- last week's Sunday
) IS
  v_from DATE := TRUNC(p_from_date);
  v_to   DATE := TRUNC(p_to_date);
BEGIN
  IF v_from > v_to THEN
    RAISE_APPLICATION_ERROR(-20001, 'p_from_date cannot be after p_to_date');
  END IF;

  /* Upsert per employee per ISO week */
  MERGE INTO EMP_HOURS_SUMMARY s
  USING (
    SELECT
      TRUNC(work_date, 'IW')                    AS week_start_date,
      TRUNC(TRUNC(work_date, 'IW') + 6)         AS week_end_date,   -- Monday + 6 = Sunday
      employee_id,
      ROUND(SUM(hours_worked), 2)               AS total_hours
    FROM EMP_TIME_LOG
    WHERE work_date BETWEEN v_from AND v_to
    GROUP BY TRUNC(work_date, 'IW'), employee_id
  ) src
  ON (s.week_start_date = src.week_start_date
      AND s.employee_id = src.employee_id)
  WHEN MATCHED THEN UPDATE SET
    s.total_hours   = src.total_hours,
    s.week_end_date = src.week_end_date,
    s.row_update_ts = SYSTIMESTAMP
  WHEN NOT MATCHED THEN INSERT (
    week_start_date, week_end_date, employee_id, total_hours, row_insert_ts
  ) VALUES (
    src.week_start_date, src.week_end_date, src.employee_id, src.total_hours, SYSTIMESTAMP
  );

  COMMIT;
EXCEPTION
  WHEN OTHERS THEN
    ROLLBACK;
    RAISE;
END SP_SUMMARIZE_EMPLOYEE_HOURS;
/