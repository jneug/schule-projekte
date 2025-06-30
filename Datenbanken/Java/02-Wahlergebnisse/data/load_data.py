import sqlite3
import csv
import re


conn = sqlite3.connect("../wahlergebnisse.db")
cursor = conn.cursor()

with open("Bundestagswahl_2021.csv", encoding="UTF-8") as f:
    # data = csv.DictReader(f, delimiter=";")
    data = csv.reader(f, delimiter=";")

    first = next(data)
    for cell in first:
        if cell.startswith("D"):
            if m := re.match(r"D\d+ - (.+) Erstimmen", cell):
                print(m.group(1))
        elif cell.startswith("F"):
            if m := re.match(r"F\d+ - (.+) Zweitstimmen", cell):
                print(m.group(1))

    for row in data:
        # cursor.execute("SELECT * FROM parteien WHERE kuerzel = ?", (row[],))
        # print(row[16])
        pass

cursor.close()
conn.commit()
conn.close()
