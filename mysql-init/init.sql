-- initialize additional databases and privileges for services
CREATE DATABASE IF NOT EXISTS authdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS productdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS paymentsdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- create a user if not exists and grant privileges
CREATE USER IF NOT EXISTS 'user'@'%' IDENTIFIED BY 'pass';
GRANT ALL PRIVILEGES ON authdb.* TO 'user'@'%';
GRANT ALL PRIVILEGES ON productdb.* TO 'user'@'%';
GRANT ALL PRIVILEGES ON paymentsdb.* TO 'user'@'%';
FLUSH PRIVILEGES;
