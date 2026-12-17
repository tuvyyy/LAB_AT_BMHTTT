import socket
from os import getenv
import tkinter as tk

TARGET = "127.0.0.1"
PORT = int(getenv("LAB6_PORT", "8080"))
PORTS = [80, 443, PORT]


def scan():
    output.delete("1.0", tk.END)
    for port in PORTS:
        try:
            with socket.create_connection((TARGET, port), timeout=3):
                state = "OPEN"
        except ConnectionRefusedError:
            state = "CLOSED (refused)"
        except OSError as error:
            state = f"UNKNOWN ({error})"
        output.insert(tk.END, f"{TARGET}:{port} {state}\n")


window = tk.Tk()
window.title("Lab 6 - Port Scanner")
window.configure(bg="#f4f7fb")

tk.Label(
    window,
    text="LAB 6 - PORT SCANNER",
    font=("Segoe UI", 12, "bold"),
    fg="#174b76",
    bg="#f4f7fb",
).pack(padx=14, pady=(10, 2))

tk.Label(
    window,
    text="Nguyễn Ngọc Tú Vy - 1150070050",
    font=("Segoe UI", 10, "bold"),
    fg="#1f2937",
    bg="#f4f7fb",
).pack(padx=14, pady=(0, 4))

tk.Label(
    window,
    text="Kiem tra 3 cong tren may minh (127.0.0.1)",
    font=("Segoe UI", 9),
    fg="#4b5563",
    bg="#f4f7fb",
).pack(padx=14, pady=(0, 6))

tk.Button(
    window,
    text="Quet",
    command=scan,
    width=14,
    bg="#174b76",
    fg="#ffffff",
    font=("Segoe UI", 10, "bold"),
    relief="flat",
    padx=8,
    pady=4,
).pack(pady=4)

output = tk.Text(
    window,
    width=56,
    height=7,
    font=("Consolas", 10),
    bg="#ffffff",
    fg="#111827",
    relief="solid",
    borderwidth=1,
)
output.pack(padx=14, pady=(6, 14))
window.mainloop()
