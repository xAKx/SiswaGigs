-- Local disposable database only; run once after full_schema.sql.
-- Fixture accounts cannot log in. Register a real local test account for UI tests.
INSERT INTO USERS (full_name,email,password_hash,role) VALUES ('Dashboard fixture','dashboard.fixture@example.invalid','DISABLED','STUDENT');
INSERT INTO USERS (full_name,email,password_hash,role) VALUES ('Owner fixture','owner.fixture@example.invalid','DISABLED','STUDENT');
INSERT INTO EMPLOYER (user_id,company_name) SELECT user_id,'Fixture owner' FROM USERS WHERE email='owner.fixture@example.invalid';
INSERT INTO JOB (employer_id,job_title,hourly_rate,required_hours) SELECT e.employer_id,'Fixture job',20.00,5 FROM EMPLOYER e JOIN USERS u ON e.user_id=u.user_id WHERE u.email='owner.fixture@example.invalid';
INSERT INTO APPLICATION (user_id,job_id,application_status,cover_letter) SELECT u.user_id,j.job_id,'Hired','Fixture application' FROM USERS u, JOB j WHERE u.email='dashboard.fixture@example.invalid' AND j.job_title='Fixture job';
INSERT INTO WAGE (application_id,hours_worked,hourly_rate,gross_pay,platform_fee,net_pay,payment_status,payment_date) SELECT a.application_id,2,20,40,4,36,'Paid',CURRENT_DATE FROM APPLICATION a JOIN USERS u ON a.user_id=u.user_id WHERE u.email='dashboard.fixture@example.invalid';
INSERT INTO WAGE (application_id,hours_worked,hourly_rate,gross_pay,platform_fee,net_pay,payment_status) SELECT a.application_id,3,20,60,6,54,'Pending' FROM APPLICATION a JOIN USERS u ON a.user_id=u.user_id WHERE u.email='dashboard.fixture@example.invalid';
