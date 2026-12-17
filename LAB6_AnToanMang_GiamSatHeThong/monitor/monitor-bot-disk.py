import asyncio
from datetime import datetime
from getpass import getpass
from pathlib import Path
import psutil
from telegram import Bot
from telegram.error import InvalidToken, TelegramError


async def main():
    token = getpass("Bot token (hidden): ").strip()
    chat_id = int(input("Your chat ID: ").strip())
    async with Bot(token=token) as bot:
        for i in range(3):
            cpu = psutil.cpu_percent(interval=1)
            ram = psutil.virtual_memory().percent
            disk = psutil.disk_usage(Path.home().anchor).percent
            now = datetime.now().strftime("%Y-%m-%d %H:%M:%S")
            text = (
                "LAB 6 - SYSTEM MONITOR\n"
                "Nguyễn Ngọc Tú Vy\n"
                "MSSV: 1150070050\n"
                f"Sample: {i + 1}/3\n"
                f"CPU: {cpu:.1f}%\n"
                f"RAM: {ram:.1f}%\n"
                f"Disk: {disk:.1f}%\n"
                f"Thời gian đo: {now}"
            )
            await bot.send_message(chat_id=chat_id, text=text)
            print("Sent:", text.replace("\n", " | "), flush=True)
            if i < 2:
                await asyncio.sleep(60)


if __name__ == "__main__":
    try:
        asyncio.run(main())
    except KeyboardInterrupt:
        print("Stopped by user.")
    except ValueError:
        print("[LOI] Chat ID phai la so.")
    except InvalidToken:
        print("[LOI] Token sai. Sao chep lai token tu BotFather.")
    except TelegramError as error:
        print("[LOI] Telegram:", type(error).__name__)
