-- LAB 4: Tao tai khoan SQL Server (lab4_user) chi co quyen SELECT va INSERT tren dbo.EventHistory.
-- LUU Y BAO MAT: Khong ghi cung mat khau that trong script nop bai hay Git.
-- Khong cap quyen db_owner hoac sysadmin cho tai khoan ung dung.
-- Yeu cau: SQL Server da bat Mixed Mode (SQL Server and Windows Authentication mode) va TCP/IP cong 14333.
--
-- Cach chay bang sqlcmd:
--   sqlcmd -S .\SQLEXPRESS -E -i SQL\02_Tao_User_SQL.sql -v SQL_PASSWORD="<MatKhauThucHanh>"
--
-- Cach chay bang SSMS:
--   Bat Query -> SQLCMD Mode, bo dau '--' o dong :setvar ben duoi va thay mat khau thuc hanh truoc khi bam Execute (F5).

-- :setvar SQL_PASSWORD "THAY_BANG_MAT_KHAU_THUC_HANH"

USE master;
GO

IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = N'lab4_user')
BEGIN
    CREATE LOGIN lab4_user WITH PASSWORD = N'$(SQL_PASSWORD)', CHECK_POLICY = ON;
END
ELSE
BEGIN
    ALTER LOGIN lab4_user WITH PASSWORD = N'$(SQL_PASSWORD)', CHECK_POLICY = ON;
END;
GO

USE LAB4_DHSocket;
GO

IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'lab4_user')
BEGIN
    CREATE USER lab4_user FOR LOGIN lab4_user;
END;
GO

GRANT SELECT, INSERT ON OBJECT::dbo.EventHistory TO lab4_user;
GO
