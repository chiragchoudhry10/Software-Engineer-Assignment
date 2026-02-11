-- Create DBMS Job to call SP_SUMMARIZE_EMPLOYEE_HOURS procedure weekly at 2AM IST
BEGIN
  DBMS_SCHEDULER.CREATE_JOB (
    job_name        => 'JOB_SUMMARIZE_EMP_HOURS',
    job_type        => 'STORED_PROCEDURE',
    job_action      => 'SP_SUMMARIZE_EMPLOYEE_HOURS',
    start_date      => SYSTIMESTAMP,  -- starts from now; next fire is the next matching window
    repeat_interval => 'FREQ=WEEKLY;BYDAY=MON;BYHOUR=02;BYMINUTE=00;BYSECOND=00;TZ=Asia/Kolkata',
    auto_drop       => FALSE,
    enabled         => TRUE,
    comments        => 'Weekly employee-hours summary for prior week (Mon–Sun)'
  );
END;
/