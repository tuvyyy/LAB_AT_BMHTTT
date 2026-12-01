-- LAB 4: Kiem tra du lieu lich su thao tac trong dbo.EventHistory
USE LAB4_DHSocket;
GO

SELECT TOP (20) id, event_time, actor, action_name, result_status
FROM dbo.EventHistory
ORDER BY id DESC;
GO

SELECT COUNT_BIG(*) AS TotalEvents
FROM dbo.EventHistory;
GO

SELECT actor, result_status, COUNT(*) AS EventCount
FROM dbo.EventHistory
GROUP BY actor, result_status
ORDER BY actor, result_status;
GO
