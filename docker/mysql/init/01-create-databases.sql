CREATE DATABASE IF NOT EXISTS financial_structure_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS financial_commitment_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS financial_projection_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS financial_planning_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS financial_analytics_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS asset_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS identity_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'financial_structure_user'@'%' IDENTIFIED BY 'structure_password';
CREATE USER IF NOT EXISTS 'financial_commitment_user'@'%' IDENTIFIED BY 'commitment_password';
CREATE USER IF NOT EXISTS 'financial_projection_user'@'%' IDENTIFIED BY 'projection_password';
CREATE USER IF NOT EXISTS 'financial_planning_user'@'%' IDENTIFIED BY 'planning_password';
CREATE USER IF NOT EXISTS 'financial_analytics_user'@'%' IDENTIFIED BY 'analytics_password';
CREATE USER IF NOT EXISTS 'asset_user'@'%' IDENTIFIED BY 'asset_password';
CREATE USER IF NOT EXISTS 'identity_user'@'%' IDENTIFIED BY 'identity_password';

GRANT ALL PRIVILEGES ON financial_structure_db.* TO 'financial_structure_user'@'%';
GRANT ALL PRIVILEGES ON financial_commitment_db.* TO 'financial_commitment_user'@'%';
GRANT ALL PRIVILEGES ON financial_projection_db.* TO 'financial_projection_user'@'%';
GRANT ALL PRIVILEGES ON financial_planning_db.* TO 'financial_planning_user'@'%';
GRANT ALL PRIVILEGES ON financial_analytics_db.* TO 'financial_analytics_user'@'%';
GRANT ALL PRIVILEGES ON asset_db.* TO 'asset_user'@'%';
GRANT ALL PRIVILEGES ON identity_db.* TO 'identity_user'@'%';

FLUSH PRIVILEGES;
