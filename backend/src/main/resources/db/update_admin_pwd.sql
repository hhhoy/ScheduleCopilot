-- Reset admin password (default demo: 123456)
USE schedule_db;

UPDATE sys_user
SET password = '/mdou7c.ctOs.JzdhxBhvzlfBptK'
WHERE username = 'admin';

SELECT username, password FROM sys_user WHERE username = 'admin';
