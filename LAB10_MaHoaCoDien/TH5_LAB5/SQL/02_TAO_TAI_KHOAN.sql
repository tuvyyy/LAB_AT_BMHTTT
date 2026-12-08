-- Thực hiện bằng tài khoản quản trị (Windows Authentication) sau khi chạy 01_TAO_CSDL.sql.
-- Chạy bằng sqlcmd với biến mật khẩu:
--   sqlcmd -S .\SQLEXPRESS -E -i SQL\02_TAO_TAI_KHOAN.sql -v SQL_PASSWORD="<MatKhauThucHanh>"
-- Hoặc trong SSMS: bật Query -> SQLCMD Mode và khai báo :setvar SQL_PASSWORD "<MatKhauThucHanh>" trước khi Execute.
-- Lưu ý: Không đưa mật khẩu thực tế vào mã nguồn, script nộp bài hay repository công khai.

USE master;
GO

IF NOT EXISTS (SELECT 1 FROM sys.sql_logins WHERE name = N'lab5_user')
BEGIN
    DECLARE @pwd NVARCHAR(128) = N'$(SQL_PASSWORD)';
    IF @pwd = N'' OR @pwd = N'$' + N'(SQL_PASSWORD)'
    BEGIN
        RAISERROR(N'Vui lòng truyền biến SQL_PASSWORD khi chạy script.', 16, 1);
        RETURN;
    END
    DECLARE @sql NVARCHAR(MAX) = N'CREATE LOGIN [lab5_user] WITH PASSWORD = ' + QUOTENAME(@pwd, '''') + N', CHECK_POLICY = ON;';
    EXEC sp_executesql @sql;
END
GO

USE LAB5_HamBam;
GO

IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'lab5_user')
    CREATE USER [lab5_user] FOR LOGIN [lab5_user];
GO

GRANT SELECT, INSERT ON OBJECT::dbo.HashHistory TO [lab5_user];
GRANT SELECT, INSERT ON OBJECT::dbo.PasswordUsers TO [lab5_user];
GRANT SELECT, INSERT ON OBJECT::dbo.CertificateHistory TO [lab5_user];
GO
