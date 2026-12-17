import asyncio
from datetime import datetime
from getpass import getpass
from telegram import Bot
from telegram.error import InvalidToken, TelegramError


async def main():
    token = getpass("Bot token (hidden): ").strip()
    chat_id = int(input("Your chat ID: ").strip())
    now = datetime.now().strftime("%Y-%m-%d %H:%M:%S")
    async with Bot(token=token) as bot:
        text = (
            "LAB 6 - SYSTEM MONITOR\n"
            "Nguyễn Ngọc Tú Vy\n"
            "MSSV: 1150070050\n"
            "Tin nhắn thử nghiệm kết nối Telegram Bot\n"
            f"Thời gian đo: {now}"
        )
        await bot.send_message(chat_id=chat_id, text=text)
        print("[OK] Da gui. Mo Telegram de kiem tra.")


if __name__ == "__main__":
    try:
        asyncio.run(main())
    except ValueError:
        print("[LOI] Chat ID phai la so (vi du 123456789).")
    except InvalidToken:
        print("[LOI] Token sai. Sao chep lai token tu BotFather.")
    except TelegramError as error:
        print("[LOI] Telegram:", type(error).__name__)
    except KeyboardInterrupt:
        print("Stopped by user.")
